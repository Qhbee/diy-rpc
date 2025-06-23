package org.marshive.rpc.provider.impl;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.provider.ServiceProvider;

import java.util.HashMap;
import java.util.Map;

/**
 * 基于内存的服务端本地服务提供者
 * 本质是一个 Map，缓存服务名和服务实现类。
 *
 * @author Qhbee
 */
@Slf4j
public class SimpleServiceProvider implements ServiceProvider {
    // RPC 服务名（接口名+组名+版本号） -> 具体服务实现类
    private final Map<String, Object> SERVICE_CACHE = new HashMap<>();

    @Override
    public void cacheService(String rpcServiceName, Object serviceImpl) {
        SERVICE_CACHE.put(rpcServiceName, serviceImpl);
    }

    @Override
    public Object getService(String rpcServiceName) {
        if (!SERVICE_CACHE.containsKey(rpcServiceName)) {
            throw new IllegalArgumentException("找不到对应服务: " + rpcServiceName);
        }

        return SERVICE_CACHE.get(rpcServiceName);
    }
}
