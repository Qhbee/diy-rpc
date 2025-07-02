package org.marshive.rpc.proxy;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.github.rholder.retry.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.annotation.Async;
import org.marshive.rpc.annotation.Breaker;
import org.marshive.rpc.annotation.Retry;
import org.marshive.rpc.async.AsyncUncaughtExceptionHandler;
import org.marshive.rpc.breaker.CircuitBreaker;
import org.marshive.rpc.breaker.CircuitBreakerManager;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.enums.RpcRespStatus;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.transmission.RpcClient;
import org.marshive.rpc.util.ThreadPoolUtil;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 服务代理，只在客户端使用。
 * 使用 JDK 动态代理 （被代理类必须实现接口, 动态生成被代理类接口的实现类），因为都是基于服务接口的代理，不用 CGLib 动态代理
 * 每一个动态代理类的调用处理程序都必须实现InvocationHandler接口，并且每个代理类的实例都关联到了实现该接口的动态代理类调用处理程序中。
 * 当我们通过动态代理对象调用一个方法时候，这个方法的调用就会被转发到实现InvocationHandler接口类的invoke方法来调用
 *
 * @author Qhbee
 */
@Slf4j
public class ServiceProxy<IF> implements InvocationHandler {
    private final RpcClient rpcClient;
    private final Class<IF> serviceInterface;
    private final String serviceGroup;
    private final String serviceVersion;

    public ServiceProxy(RpcClient rpcClient, Class<IF> serviceInterface) {
        this(rpcClient, serviceInterface, null, null);
    }

    public ServiceProxy(RpcClient rpcClient, Class<IF> serviceInterface, String serviceGroup, String serviceVersion) {
        this.rpcClient = rpcClient;
        this.serviceInterface = serviceInterface;
        this.serviceGroup = StrUtil.isBlank(serviceVersion) ? StrUtil.EMPTY : serviceGroup;
        this.serviceVersion = StrUtil.isBlank(serviceVersion) ? StrUtil.EMPTY : serviceVersion;
    }

    public IF createProxy() {
        return createProxy(serviceInterface);
    }

    /**
     * 创建代理对象
     *
     * @param clazz 接口类
     * @param <I>   接口类型
     * @return 代理对象
     */
    @SuppressWarnings("unchecked")
    private <I> I createProxy(Class<I> clazz) {
        // Proxy 类提供了很多方法来创建一个代理对象，最常用的是newProxyInstance方法。
        return (I) Proxy.newProxyInstance(
                // loader：一个classloader对象，定义了由哪个classloader对象对生成的代理类进行加载。
                clazz.getClassLoader(),
                // interfaces：一个interface对象数组，声明了代理类实现了这些接口，代理对象就可以调用接口中声明的所有方法。
                new Class[]{clazz},
                // h：一个InvocationHandler对象，是当动态代理对象调用方法的时候会关联的InvocationHandler对象，最终由其调用。
                this
        );
    }

    /**
     * 处理动态代理对象的方法调用，
     * 当你调用 proxy.method(args) 时，JVM 会拦截这个调用，并将控制权转发到 ServiceProxy 中的 invoke 方法。
     *
     * @param proxy 当前被调用的代理对象（代理类代理的真实代理对象）
     * @param method 要调用某个对象真实的方法的Method对象，包含了方法的元数据（如方法名、参数类型等）。
     * @param args 指代理对象方法传递的具体参数
     * @return 从代理实例的方法调用中返回的值。
     * 如果接口方法声明的返回类型为基本类型，则此方法返回的值必须是相应基本包装类的实例；否则，它必须是可分配给声明返回类型的类型。
     * 如果此方法返回的值为 null 而接口方法的返回类型为基本类型，则在代理实例上调用该方法时将抛出 NullPointerException。
     * 如果此方法返回的值与上述接口方法声明的返回类型不兼容，则在代理实例上调用该方法时将抛出 ClassCastException。
     * @throws Throwable 从代理实例的方法调用中抛出的异常，可能会抛出任何类型的异常。
     * 目前不会抛出未检查的异常，其实可以删除 throws Throwable
     * 该异常的类型必须能够赋值给接口方法的 throws 子句中声明的任何异常类型，
     * 或者能够赋值给未检查的异常类型 java.lang.RuntimeException 或 java.lang.Error。
     * 如果此方法抛出的已检查异常不能赋值给接口方法的 throws 子句中声明的任何异常类型，
     * 则在代理实例的方法调用中将抛出一个包含此方法抛出的异常的 UndeclaredThrowableException。
     */
    @Override
    @SuppressWarnings("RedundantThrows")
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        try {
            return doInvokeWithAsync(method, args);
        } catch (Exception e) {
            // 暂时不希望终止 main 线程
            log.error("RPC出现未知严重异常：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 处理异步逻辑，如果方法有@Async注解则异步执行
     * <pre>
     * 支持以下返回类型：
     * - Future<T> 及其子类：直接异步执行
     * - void：自动包装为Future <Void> 并异步执行
     * </pre>
     */
    private Object doInvokeWithAsync(Method method, Object[] args) throws Exception {
        Async async = method.getAnnotation(Async.class);
        if (async == null) {
            return doInvokeWithBreaker(method, args);
        }

        // 检查返回类型
        Class<?> returnType = method.getReturnType();
        if (returnType == void.class) {
            // void方法，给出建议但不抛异常
            log.warn("方法 [{}] 返回 void 类型，建议改为 Future<Void> 以获得更好的异步体验", method.getName());
        } else if (!Future.class.isAssignableFrom(returnType)) {
            // isAssignableFrom：是 类级别的比较，用于判断两个类的继承 / 实现关系。
            // instanceof：是 对象级别的比较，用于判断对象是否是某个类的实例。
            throw new IllegalStateException("加了 @Async 的方法必须返回 Future 类型，当前返回类型: " + returnType.getSimpleName() + "。建议改为 Future 类型");
        }

        // 获取线程池
        String executorName = async.executor();
        if (StrUtil.isBlank(executorName)) {
            executorName = "default";
        }
        
        ExecutorService executor;
        switch (async.poolType()) {
            case CPU_INTENSIVE:
                executor = ThreadPoolUtil.getOrCreateCpuIntensiveThreadPool(executorName);
                break;
            case IO_INTENSIVE:
            default:
                executor = ThreadPoolUtil.getOrCreateIoIntensiveThreadPool(executorName);
                break;
        }

        log.debug("方法 [{}] 异步执行，线程池: {} (类型: {})", method.getName(), executorName, async.poolType());

        // 异步执行（包含熔断和重试逻辑）
        return executor.submit(() -> {
            try {
                if (returnType == void.class) {
                    // void 方法，会被自动包装为 Future<Void>
                    try {
                        doInvokeWithBreaker(method, args);
                    } catch (Exception e) {
                        // 获取@Async参数里的异常处理器，并处理异常
                        getAsyncUncaughtExceptionHandler(async).handleException(method, args, e);
                    }
                    // Future<Void> 的预期值
                    return null;
                } else {
                    // 返回 Future 类型的方法，需要特殊处理
                    // 先同步执行获取 Future 对象，然后在异步线程中等待结果
                    Object futureResult = doInvokeWithBreaker(method, args);
                    
                    // 如果返回的是 Future ，需要等待其完成并返回结果
                    if (futureResult instanceof Future) {
                        Future<?> future = (Future<?>) futureResult;
                        // 等待 Future 完成并返回结果
                        return future.get();
                    } else {
                        // 如果不是 Future ，直接返回（这种情况理论上不应该发生）
                        log.warn("方法 [{}] 声明返回 Future 但实际返回: {}", method.getName(), futureResult.getClass().getSimpleName());
                        return futureResult;
                    }
                }
            } catch (Exception e) {
                log.error("异步执行方法 [{}] 失败", method.getName(), e);
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * 获取void异步方法的未捕获异常处理器
     */
    private AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler(Async async) {
        Class<? extends AsyncUncaughtExceptionHandler> handlerClass = async.exceptionHandler();
        if (handlerClass == AsyncUncaughtExceptionHandler.class) {
            return AsyncUncaughtExceptionHandler.DEFAULT;
        }
        try {
            return handlerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            log.warn("创建AsyncUncaughtExceptionHandler失败，使用默认处理器: {}", handlerClass.getName(), e);
            return AsyncUncaughtExceptionHandler.DEFAULT;
        }
    }

    /**
     * 处理熔断逻辑，如果方法有@Breaker注解则进行熔断保护
     */
    private Object doInvokeWithBreaker(Method method, Object[] args) throws Exception {
        Breaker breaker = method.getAnnotation(Breaker.class);
        if (breaker == null) {
            return doInvokeWithRetry(method, args, null);
        }

        CircuitBreaker circuitBreaker = CircuitBreakerManager.get(method, breaker);

        // 检查是否允许请求
        if (!circuitBreaker.isAllowed()) {
            log.warn("方法 [{}] 熔断中，拒绝请求", method.getName());
            throw new RpcException("服务熔断中，请稍后重试");
        }

        try {
            // 执行实际请求（包含重试逻辑），传入熔断器（计入重试内部的失败）
            Object result = doInvokeWithRetry(method, args, circuitBreaker);
            // 记录成功
            circuitBreaker.success();
            log.debug("熔断器记录方法 [{}] 执行成功", method.getName());
            return result;
        } catch (Exception e) {
            // 注意：这里不需要再调用 circuitBreaker.fail()，因为重试过程中已经记录了
            log.warn("方法 [{}] 执行失败，异常：{}", method.getName(), e.getMessage());
            throw e;
        }
    }

    /**
     * 处理重试逻辑，如果方法有@Retry注解则自动重试，否则直接请求
     */
    private Object doInvokeWithRetry(Method method, Object[] args, CircuitBreaker circuitBreaker) throws Exception {
        Retry retry = method.getAnnotation(Retry.class);
        if (retry == null) {
            return doRpcAndGetResult(method, args);
        }

        log.debug("方法 [{}] 有重试逻辑，最大尝试次数：{}", method.getName(), retry.maxAttempts());

        Retryer<Object> retryer = RetryerBuilder.newBuilder()
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        if (attempt.hasException()) {
                            log.warn("方法 [{}] 第 {} 次尝试，异常：{}", method.getName(), attempt.getAttemptNumber(), attempt.getExceptionCause().toString(), attempt.getExceptionCause());
                            // 每次尝试失败都记录到熔断器
                            if (circuitBreaker != null) {
                                circuitBreaker.fail();
                                log.debug("熔断器记录方法 [{}] 执行失败", method.getName());
                            }
                        } else {
                            log.warn("方法 [{}] 第 {} 次尝试，无异常", method.getName(), attempt.getAttemptNumber());
                        }
                    }
                })
                .withStopStrategy(StopStrategies.stopAfterAttempt(retry.maxAttempts()))
                .withWaitStrategy(WaitStrategies.fixedWait(retry.delay(), TimeUnit.MILLISECONDS))
                .retryIfExceptionOfType(retry.value())
                .build();

        try {
            return retryer.call(() -> doRpcAndGetResult(method, args));
        } catch (Exception e) {
            log.warn("方法 [{}] 重试失败，达到最大重试次数，最终异常：{}", method.getName(), e.getMessage());
            throw e;
        }
    }

    /**
     * 发送请求并处理响应，返回结果数据
     */
    @SneakyThrows
    private Object doRpcAndGetResult(Method method, Object[] args) {
        RpcReq rpcReq = buildRpcReq(method, args);
        Future<RpcResp<?>> rpcRespFuture = rpcClient.callRpc(rpcReq);
        RpcResp<?> rpcResp = rpcRespFuture.get();
        checkRpcResp(rpcReq, rpcResp);
        return rpcResp.getData();
    }

    /**
     * 构建 RpcReq
     */
    private RpcReq buildRpcReq(Method method, Object[] args) {
        return RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName(method.getDeclaringClass().getCanonicalName())
                .methodName(method.getName())
                .params(args)
                .paramTypes(method.getParameterTypes())
                .group(serviceGroup)
                .version(serviceVersion)
                .build();
    }

    /**
     * 检查 RpcResp
     */
    private void checkRpcResp(RpcReq rpcReq, RpcResp<?> rpcResp) {
        if (Objects.isNull(rpcResp)) {
            throw new RpcException("rpcResp为空");
        }

        if (!Objects.equals(rpcReq.getReqId(), rpcResp.getReqId())) {
            throw new RpcException("请求和响应的id不一致");
        }

        if (RpcRespStatus.isFailed(rpcResp.getCode())) {
            throw new RpcException("响应值为失败: " + rpcResp.getMsg());
        }
    }
}

