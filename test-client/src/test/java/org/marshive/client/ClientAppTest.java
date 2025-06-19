package org.marshive.client;

import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.transmission.RpcClient;
import org.marshive.rpc.transmission.socket.client.SocketRpcClient;

/**
 * Unit test for ClientApp.
 */
public class ClientAppTest {

    public static void main(String[] args) {
        testSocketRpcClient();
    }

    public static void testSocketRpcClient() {
        RpcClient rpcClient = new SocketRpcClient("127.0.0.1", 8888);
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
}
