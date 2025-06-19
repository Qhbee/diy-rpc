package org.marshive.rpc.provider;


import org.marshive.rpc.config.RpcServiceConfig;

/**
 * 服务提供者，只在服务端使用。
 * 管理服务端本地服务对象（如发布、缓存、获取）
 *
 * @author Qhbee
 **/
public interface ServiceProvider {
    void publishService(RpcServiceConfig config);

    // 不需要 subscribe 方法，只在服务端使用，不负责向客户端主动推送

    Object getService(String rpcServiceName);
}
