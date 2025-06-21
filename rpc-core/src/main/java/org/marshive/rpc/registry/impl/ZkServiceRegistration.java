package org.marshive.rpc.registry.impl;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.registry.ServiceRegistration;
import org.marshive.rpc.registry.zk.ZkClient;

import java.net.InetSocketAddress;

/**
 * @author Qhbee
 **/
@Slf4j
public class ZkServiceRegistration implements ServiceRegistration {
    private final ZkClient zkClient;

    public ZkServiceRegistration() {
        this(new ZkClient());
    }

    public ZkServiceRegistration(ZkClient zkClient) {
        this.zkClient = zkClient;
    }

    @Override
    public void registerService(String rpcServiceName, InetSocketAddress socketAddress) {
        log.info("服务注册, rpcServiceName: {}, socketAddress: {}", rpcServiceName, socketAddress);

        // 目录 /diy-rpc/xxxServiceImplN/127.0.0.1:8888
        String path = RpcConstant.ZK_RPC_ROOT_PATH
                + StrUtil.SLASH
                + rpcServiceName
                + StrUtil.SLASH
                + socketAddress.getAddress().getHostAddress()
                + StrUtil.COLON
                + socketAddress.getPort();

        zkClient.createPersistentNode(path);
    }
}
