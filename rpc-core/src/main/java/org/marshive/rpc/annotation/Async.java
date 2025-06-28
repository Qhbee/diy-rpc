package org.marshive.rpc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 异步执行注解，用于RPC方法级别配置
 *
 * <pre>
 * 使用说明：
 * 1. 被注解的方法推荐返回Future类型（如Future<T>、CompletableFuture<T>、Future<Void>等）
 * 2. 也支持void方法，会自动包装为Future<Void>
 * 3. 方法会在指定的线程池中异步执行
 * 4. 支持与@Retry、@Breaker注解组合使用
 *
 * 示例：
 *
 * &#064;Async(executor = "user-pool")
 * Future<User> getUserAsync(Long id);
 *
 * &#064;Async
 * Future<Void> updateUserAsync(User user);
 *
 * &#064;Async
 * void simpleUpdateAsync(User user); // 自动包装为Future<Void>
 * </pre>
 * 
 * @author Qhbee
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Async {
    /**
     * 线程池名称，默认使用"default"线程池
     */
    String executor() default "default";

    /**
     * 线程池类型，默认使用IO密集型线程池
     */
    ThreadPoolType poolType() default ThreadPoolType.IO_INTENSIVE;

    /**
     * 线程池类型枚举
     */
    enum ThreadPoolType {
        /** CPU密集型线程池 */
        CPU_INTENSIVE,
        /** IO密集型线程池 */
        IO_INTENSIVE,
    }
}