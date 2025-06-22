package org.marshive.rpc.registry;

import java.net.InetSocketAddress;

/**
 * 服务发现器（客户端）
 * <p>
 * ServiceDiscovery 也在 registry 包下，不代表“发现”从属于“注册”，而是相反互补的概念。
 * <p>
 * 实际上，ServiceDiscovery 和 ServiceRegistration 其实是一对相对的类，
 * 两者都在 registry 包下，是因为 registry 既是（服务）注册中心，但同时也是（服务）发现中心
 * @author Qhbee
 */
public interface ServiceDiscovery {
    /**
     * 客户端-服务发现（并在第一次查找时启动服务监听）
     * @param rpcServiceName 客户端请求的 RPC 服务名
     * @return 服务端套接字地址（Socket Address） 或 端点（Endpoint）：IP 地址 + 端口号。
     *         InetSocketAddress 内含（hostname+ip+port）
     */
    InetSocketAddress lookUpService(String rpcServiceName);
}
