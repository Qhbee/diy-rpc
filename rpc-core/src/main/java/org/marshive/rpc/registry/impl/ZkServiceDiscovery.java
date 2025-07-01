package org.marshive.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.loadbalancer.LoadBalancer;
import org.marshive.rpc.registry.ServiceDiscovery;
import org.marshive.rpc.registry.zk.ServiceDiscoveryZkClient;
import org.marshive.rpc.spi.ExtensionLoaderManager;
import org.marshive.rpc.util.ConfigUtil;
import org.marshive.rpc.util.IpPortUtil;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * @author Qhbee
 */
@Slf4j
public class ZkServiceDiscovery implements ServiceDiscovery {
    private final ServiceDiscoveryZkClient zkClient;
    private LoadBalancer loadBalancer;

    private static LoadBalancer createLoadBalancerFromConfig() {
        String loadBalanceName = ConfigUtil.getRpcConfig().getLoadBalance();
        return ExtensionLoaderManager.getLoader(LoadBalancer.class).getInstance(loadBalanceName);
    }

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public ZkServiceDiscovery() {
        this(SingletonFactory.getInstance(ServiceDiscoveryZkClient.class));
    }

    public ZkServiceDiscovery(ServiceDiscoveryZkClient zkClient) {
        this(zkClient, createLoadBalancerFromConfig());
    }

    public ZkServiceDiscovery(ServiceDiscoveryZkClient zkClient, LoadBalancer loadBalancer) {
        this.zkClient = zkClient;
        this.loadBalancer = loadBalancer;
    }

    // TODO: 后续如果有热更新的需求，可能需要 ConfigWatcher 或 ConfigListener
    public void refreshLoadBalancerFromConfig() {
        String loadBalanceName = ConfigUtil.getRpcConfig().getLoadBalance();
        loadBalancer = ExtensionLoaderManager.getLoader(LoadBalancer.class).getInstance(loadBalanceName);
    }

    @Override
    public InetSocketAddress lookUpService(String rpcServiceName) {
        String path = RpcConstant.ZK_RPC_ROOT_PATH
            + StrUtil.SLASH
            + rpcServiceName;

        List<String> children = zkClient.getChildrenNode(path);
        if (children == null || children.isEmpty()) {
            log.error("rpcReq 里的该服务目前不存在, rpcServiceName: {}", rpcServiceName);
            throw new RpcException("rpcReq 里的该服务目前不存在, rpcServiceName: " + rpcServiceName);
        }
        // 负载均衡算法
        // TODO: 目前无法应用需要参数的负载均衡算法
        String endpoint = loadBalancer.select(children);
        log.info("服务发现，选择服务地址，rpcServiceName: {}, endpoint: {}", rpcServiceName, endpoint);

        return IpPortUtil.toInetSocketAddress(endpoint);
    }
}
