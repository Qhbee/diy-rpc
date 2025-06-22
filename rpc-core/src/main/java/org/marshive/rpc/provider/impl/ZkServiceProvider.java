package org.marshive.rpc.provider.impl;

import cn.hutool.core.collection.CollUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.provider.ServiceProvider;
import org.marshive.rpc.registry.ServiceRegistration;
import org.marshive.rpc.registry.impl.ZkServiceRegistration;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于 ZooKeeper 的服务端本地服务提供者
 * 本质是一个 Map + 注册器，
 * Map 缓存服务名和服务实现类，
 * 注册器向 ZooKeeper 注册服务。
 *
 * @author Qhbee
 **/
@Slf4j
public class ZkServiceProvider implements ServiceProvider {
    // RPC 服务名（接口名+组名+版本号） -> 具体服务实现类
    private final Map<String, Object> SERVICE_CACHE = new HashMap<>();
    // 服务注册
    private final ServiceRegistration serviceRegistration = SingletonFactory.getInstance(ZkServiceRegistration.class);

    @Override
    public void publishService(RpcServiceConfig config) {
        List<String> rpcServiceNames = config.rpcServiceNames();

        if (CollUtil.isEmpty(rpcServiceNames)) {
            throw new RuntimeException("该服务没有实现接口");
        }

        log.debug("发布服务: {}", rpcServiceNames);

        rpcServiceNames.forEach(rpcServiceName -> cacheAndRegisterService(rpcServiceName, config.getService()));
    }

    @SneakyThrows
    private void cacheAndRegisterService(String rpcServiceName, Object service) {
        // 先本地缓存服务
        SERVICE_CACHE.put(rpcServiceName, service);

        // 再向 ZooKeeper 注册服务
        // 拿到服务端机器的套接字地址
        // TODO: 后续可能要改进，选择哪个内网 IP 呢？
        String host = InetAddress.getLocalHost().getHostAddress();
        // TODO: 启动时传入的端口，一台机器也可能启动多个服务，所以端口号应该从命令行参数、配置文件等中获取
        int port = RpcConstant.DEFAULT_SERVER_PORT;
        InetSocketAddress serviceSocketAddress = new InetSocketAddress(host, port);
        // 向 ZooKeeper 注册服务
        serviceRegistration.registerService(rpcServiceName, serviceSocketAddress);
    }

    @Override
    public Object getService(String rpcServiceName) {
        if (!SERVICE_CACHE.containsKey(rpcServiceName)) {
            throw new IllegalArgumentException("找不到对应服务: " + rpcServiceName);
        }

        return SERVICE_CACHE.get(rpcServiceName);
    }
}
