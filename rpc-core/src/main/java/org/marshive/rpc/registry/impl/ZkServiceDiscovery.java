package org.marshive.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.factory.SingletonFactory;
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

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public ZkServiceDiscovery() {
        this(SingletonFactory.getInstance(ServiceDiscoveryZkClient.class));
    }

    public ZkServiceDiscovery(ServiceDiscoveryZkClient zkClient) {
        this.zkClient = zkClient;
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
        // 直接用第一个，TODO: 后续用负载均衡算法
        String endpoint = children.get(0);
        log.info("服务发现, rpcServiceName: {}, endpoint: {}", rpcServiceName, endpoint);

        return IpPortUtil.toInetSocketAddress(endpoint);
    }
}
