package org.marshive.rpc.handler;


import cn.hutool.core.util.StrUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.shaded.com.google.common.util.concurrent.RateLimiter;
import org.marshive.rpc.annotation.RateLimit;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.provider.ServiceProvider;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 处理 RPC，通过反射调用方法，只在服务端使用。
 *
 * @author Qhbee
 */
@Slf4j
public class RpcHandler {
    private final ServiceProvider serviceProvider;
    // 服务名+方法名 -> 限流器
    private final Map<String, RateLimiter> rateLimiterMap = new ConcurrentHashMap<>();

    public RpcHandler(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    @SneakyThrows
    public Object invoke(RpcReq rpcReq) {
        String rpcServiceName = rpcReq.rpcServiceName();
        Object service = serviceProvider.getService(rpcServiceName);
        log.debug("获取到对应服务: {}", service.getClass().getCanonicalName());

        Method method = service.getClass().getMethod(rpcReq.getMethodName(), rpcReq.getParamTypes());
        log.debug("获取到对应方法: {}", method.getName());

        RateLimit limit = method.getAnnotation(RateLimit.class);

        if (Objects.isNull(limit)) {
            return method.invoke(service, rpcReq.getParams());
        }

        String key = rpcServiceName + StrUtil.COLON + method.getName();
        RateLimiter rateLimiter = rateLimiterMap.computeIfAbsent(key, k -> RateLimiter.create(limit.permitsPerSecond()));

        if (!rateLimiter.tryAcquire(limit.timeout(), TimeUnit.MILLISECONDS)) {
            throw new RpcException("系统繁忙, 请稍后重试");
        }

        return method.invoke(service, rpcReq.getParams());
    }
}
