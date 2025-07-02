package org.marshive.rpc.async;

import java.lang.reflect.Method;

/**
 * 异步void方法未捕获异常处理器，仿Spring风格
 *
 * @author Qhbee
 */
@FunctionalInterface
public interface AsyncUncaughtExceptionHandler {
    void handleException(Method method, Object[] args, Throwable exception);

    AsyncUncaughtExceptionHandler DEFAULT = (method, args, exception) -> {
        System.err.printf("[AsyncUncaughtExceptionHandler] 异步方法[%s]执行异常: %s%n", method.getName(), exception.getMessage());
        exception.printStackTrace();
    };
} 