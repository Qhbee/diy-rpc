package org.marshive.server;

import org.marshive.rpc.transmission.RpcServer;
import org.marshive.rpc.transmission.netty.server.NettyRpcServer;
import org.marshive.rpc.transmission.socket.server.SocketRpcServer;

/**
 * Unit test for ServerApp.
 */
public class ServerAppTest {

    public static void main(String[] args) {
        // testSocketRpcServer();
        testNettyRpcServer();
    }

    public static void testSocketRpcServer() {
        RpcServer rpcServer = new SocketRpcServer(8888);
        rpcServer.start();
    }

    public static void testNettyRpcServer() {
        RpcServer rpcServer = new NettyRpcServer(8888);
        rpcServer.start();
    }
}
