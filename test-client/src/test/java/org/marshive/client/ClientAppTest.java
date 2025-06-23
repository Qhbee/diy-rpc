package org.marshive.client;

import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.transmission.RpcClient;
import org.marshive.rpc.transmission.netty.client.NettyRpcClient;
import org.marshive.rpc.transmission.socket.client.SocketRpcClient;

/**
 * Unit test for ClientApp.
 */
public class ClientAppTest {

    public static void main(String[] args) {
        // testSocketRpcClient();
        testNettyRpcClient();
    }

    public static void testSocketRpcClient() {
        // rpc 客户端自动去找服务端地址
        RpcClient rpcClient = new SocketRpcClient();
        RpcReq rpcReq = RpcReq.builder()
                .reqId("2333")
                .interfaceName("org.marshive.api.TestService")
                .methodName("testSocketRpc")
                .params(new Object[]{1L, "Hello"})
                .paramTypes(new Class[]{Long.class, String.class})
                .build();

        RpcResp<?> rpcResp = rpcClient.callRpc(rpcReq);
        System.out.println(rpcResp.getData());
    }

    public static void testNettyRpcClient() {
        RpcClient rpcClient = new NettyRpcClient();
        RpcReq rpcReq = RpcReq.builder()
                .reqId("2333")
                .interfaceName("org.marshive.api.TestService")
                .methodName("testNettyRpc")
                .params(new Object[]{1L, "Hello"})
                .paramTypes(new Class[]{Long.class, String.class})
                .build();

        RpcResp<?> rpcResp = rpcClient.callRpc(rpcReq);
        System.out.println(rpcResp.getData());
    }
}
