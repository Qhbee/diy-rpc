package org.marshive.rpc.transmission;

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
}
