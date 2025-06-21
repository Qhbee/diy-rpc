package org.marshive.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.registry.ServiceDiscovery;
import org.marshive.rpc.registry.zk.ZkClient;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * @author Qhbee
 */
@Slf4j
public class ZkServiceDiscovery implements ServiceDiscovery {
    private final ZkClient zkClient;

    public ZkServiceDiscovery() {
        this(new ZkClient());
    }

    public ZkServiceDiscovery(ZkClient zkClient) {
        this.zkClient = zkClient;
    }

    @Override
    public InetSocketAddress lookUpService(String rpcServiceName) {
        String path = RpcConstant.ZK_RPC_ROOT_PATH
            + StrUtil.SLASH
            + rpcServiceName;

        List<String> children = zkClient.getChildrenNode(path);
        // 直接用第一个，TODO: 后续用负载均衡算法
        String endpoint = children.get(0);
        log.info("服务发现, rpcServiceName: {}, endpoint: {}", rpcServiceName, endpoint);

        String[] split = endpoint.split(StrUtil.COLON);

        return new InetSocketAddress(split[0], Integer.parseInt(split[1]));
    }
}
