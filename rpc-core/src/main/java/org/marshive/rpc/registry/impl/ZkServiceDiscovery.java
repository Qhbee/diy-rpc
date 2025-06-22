package org.marshive.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.loadbalancer.LoadBalancer;
import org.marshive.rpc.loadbalancer.impl.RandomLoadBalancer;
import org.marshive.rpc.registry.ServiceDiscovery;
import org.marshive.rpc.registry.zk.ServiceDiscoveryZkClient;
import org.marshive.rpc.util.IpPortUtil;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * @author Qhbee
 */
@Slf4j
public class ZkServiceDiscovery implements ServiceDiscovery {
    private final ServiceDiscoveryZkClient zkClient;
    private final LoadBalancer loadBalancer;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public ZkServiceDiscovery() {
        this(SingletonFactory.getInstance(ServiceDiscoveryZkClient.class));
    }

    public ZkServiceDiscovery(ServiceDiscoveryZkClient zkClient) {
        this(zkClient, SingletonFactory.getInstance(RandomLoadBalancer.class));
    }

    public ZkServiceDiscovery(ServiceDiscoveryZkClient zkClient, LoadBalancer loadBalancer) {
        this.zkClient = zkClient;
        this.loadBalancer = loadBalancer;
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
        String endpoint = loadBalancer.select(children);
        log.info("服务发现，选择服务地址，rpcServiceName: {}, endpoint: {}", rpcServiceName, endpoint);

        return IpPortUtil.toInetSocketAddress(endpoint);
    }
}
