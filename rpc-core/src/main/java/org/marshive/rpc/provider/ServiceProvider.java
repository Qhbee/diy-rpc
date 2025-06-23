package org.marshive.rpc.provider;

/**
 * 服务提供者，只在服务端使用。
 * 管理服务端本地服务实现类对象（如缓存、获取）
 *
 * @author Qhbee
 **/
public interface ServiceProvider {
    void cacheService(String rpcServiceName, Object serviceImpl);

    Object getService(String rpcServiceName);
}
