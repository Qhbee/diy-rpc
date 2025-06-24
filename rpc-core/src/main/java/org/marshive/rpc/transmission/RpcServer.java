package org.marshive.rpc.transmission;

import org.marshive.rpc.config.RpcServiceConfig;

/**
 * @author Qhbee
 **/
public interface RpcServer {
    /**
     * 启动 RPC 服务，然后 listenRpc
     * 接收 RPC 请求并发送 RPC 响应结果
     * receiveRequestAndSendResponse
     */
    void start();

    /**
     * 向 RPC 服务中的注册中心 ServiceProvider 发布服务
     */
    void publishService(RpcServiceConfig config);

    // 不需要 subscribe 方法，订阅是客户端自己的事件，服务端不需要主动推送给客户端

    // TODO: 后续可以考虑增加 stop、restart、status 等方法
}
