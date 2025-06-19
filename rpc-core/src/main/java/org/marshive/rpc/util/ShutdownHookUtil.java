package org.marshive.rpc.util;

import lombok.extern.slf4j.Slf4j;

/**
 * JVM 关闭钩子，在 JVM 正常关闭时执行，主要用于清理资源
 *
 * @author Qhbee
 */
@Slf4j
public class ShutdownHookUtil {
    public static void clearAll() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("系统结束运行, 清理资源");
            ThreadPoolUtil.shutdownAll();
        }));
    }
}
