package org.marshive.server;

import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.transmission.RpcServer;
import org.marshive.rpc.transmission.socket.SocketRpcServer;
import org.marshive.server.service.UserServiceImpl;

/**
 * @author Qhbee
 */
public class ServerApp {

    public static void main(String[] args) {
        System.out.println("服务端启动");

        // 在单独的线程中启动RPC服务
        Thread rpcServerThread = new Thread(() -> {
            // 创建RPC服务器
            RpcServer rpcServer = new SocketRpcServer(8888);
            // 向注册中心发布自己可以提供的RPC服务
            RpcServiceConfig config = new RpcServiceConfig(new UserServiceImpl());
            rpcServer.publishService(config);
            // 启动RPC服务器
            rpcServer.start();
        }, "RPC-Server-Thread");

        // 设置为守护线程，这样当主线程退出时，RPC服务器线程也会退出
        rpcServerThread.setDaemon(true);
        rpcServerThread.start();

        // 服务端除了 RPC 服务，还可能有其他服务，比如 HTTP 请求
        boolean flag = true;
        while (flag) {
            try {
                System.out.println("服务端运行中...");
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                flag = false;
                System.out.println("服务端退出");
            }
        }
    }
}
