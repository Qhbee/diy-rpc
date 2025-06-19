package org.marshive.server;

import org.marshive.rpc.transmission.socket.server.SocketRpcServer;
import org.marshive.rpc.transmission.RpcServer;

/**
 * Unit test for ServerApp.
 */
public class ServerAppTest {

    public static void main(String[] args) {
        testSocketRpcServer();
    }

    public static void testSocketRpcServer() {
        RpcServer rpcServer = new SocketRpcServer(8888);
        rpcServer.start();
    }
}
