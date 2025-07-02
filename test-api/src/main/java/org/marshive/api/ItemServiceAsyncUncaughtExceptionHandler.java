package org.marshive.api;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.async.AsyncUncaughtExceptionHandler;

import java.lang.reflect.Method;

/**
 * 商品服务未捕获异常处理器，自定义异步 void 方法的异常处理逻辑
 * 
 * @author Qhbee
 */
@Slf4j
public class ItemServiceAsyncUncaughtExceptionHandler implements AsyncUncaughtExceptionHandler {
    
    @Override
    public void handleException(Method method, Object[] args, Throwable exception) {
        String methodName = method.getName();

        // 根据方法名进行不同的异常处理
        if ("notifyStockShortage".equals(methodName)) {
            log.error("异步提醒库存不足出现异常: {}", exception.getMessage());
        } else if ("reportItemIssue".equals(methodName)) {
            log.error("异步举报商品问题出现异常: {}", exception.getMessage());
        }
    }
} 
