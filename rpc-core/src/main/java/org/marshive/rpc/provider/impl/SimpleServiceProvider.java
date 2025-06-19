package org.marshive.rpc.provider.impl;


import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.provider.ServiceProvider;

import java.util.HashMap;
import java.util.List;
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
    public void publishService(RpcServiceConfig config) {
        List<String> rpcServiceNames = config.rpcServiceNames();

        if (CollUtil.isEmpty(rpcServiceNames)) {
            throw new RuntimeException("该服务没有实现接口");
        }

        log.debug("发布服务: {}", rpcServiceNames);

        rpcServiceNames.forEach(rpcServiceName -> SERVICE_CACHE.put(rpcServiceName, config.getService()));
    }

    @Override
    public Object getService(String rpcServiceName) {
        if (!SERVICE_CACHE.containsKey(rpcServiceName)) {
            throw new IllegalArgumentException("找不到对应服务: " + rpcServiceName);
        }

        return SERVICE_CACHE.get(rpcServiceName);
    }
}
