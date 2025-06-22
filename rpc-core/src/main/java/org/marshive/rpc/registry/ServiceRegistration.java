package org.marshive.rpc.registry;

import java.net.InetSocketAddress;

/**
 * 服务注册器（服务端）
 * <p>
 * 注意：区分 Registry 和 Registration。
 * <p>
 * Registry: 注册中心，注册表，登记簿存放处，存储注册信息的 “容器”；
 * <p>
 * Registration: 注册行为，注册的动作、过程，对应动词 register 。
 *
 * @author Qhbee
 **/
public interface ServiceRegistration {
    /**
     * 服务端-服务注册
     * @param rpcServiceName 服务端注册的 RPC 服务名
     * @param socketAddress 服务端套接字地址（Socket Address） 或 端点（Endpoint）：IP 地址 + 端口号。
     *                InetSocketAddress 内含（hostname+ip+port）
     */
    void registerService(String rpcServiceName, InetSocketAddress socketAddress);

    /**
     * 服务端-服务注销
     * <p>
     * 注销自己提供的全部服务
     * </p>
     */
    void deregisterAllServices();
}
