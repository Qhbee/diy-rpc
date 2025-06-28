package org.marshive.rpc.breaker;

import cn.hutool.core.util.StrUtil;
import org.marshive.rpc.annotation.Breaker;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 熔断器管理器
 * 本质是一个 Map，缓存接口名和对于熔断器。
 *
 * @author Qhbee
 */
public class CircuitBreakerManager {
    // 服务名+方法名 -> 熔断器
    private static final Map<String, CircuitBreaker> BREAKER_MAP = new ConcurrentHashMap<>();

    public static CircuitBreaker get(Method method, Breaker breaker) {
        // 构建熔断器key：接口名+方法名
        String breakerKey = method.getDeclaringClass().getCanonicalName() + StrUtil.COLON + method.getName();

        return BREAKER_MAP.computeIfAbsent(breakerKey, k -> new CircuitBreaker(
                breaker.failThreshold(),
                breaker.successThreshold(),
                breaker.windowTime()
        ));
    }
}
