package org.marshive.rpc.util;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.registry.ServiceRegistration;
import org.marshive.rpc.registry.impl.ZkServiceRegistration;

/**
 * JVM 关闭钩子，在 JVM 正常关闭时执行，主要用于服务端停止时清理资源
 *
 * @author Qhbee
 */
@Slf4j
public class ShutdownHookUtil {
    public static void clearAll() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("系统结束运行, 清理资源");
            // 注销 ZooKeeper 里的服务
            ServiceRegistration serviceRegistration = SingletonFactory.getInstance(ZkServiceRegistration.class);
            serviceRegistration.deregisterAllServices();
            // 关闭线程池
            ThreadPoolUtil.shutdownAll();
        }));
    }
}
