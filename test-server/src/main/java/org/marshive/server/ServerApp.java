package org.marshive.server;

import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.transmission.RpcServer;
import org.marshive.rpc.transmission.socket.server.SocketRpcServer;
import org.marshive.server.service.*;

/**
 * @author Qhbee
 */
public class ServerApp {

    public static void main(String[] args) {
        System.out.println("服务端启动");

        // 解析端口参数
        int port = parsePortFromArgs(args);
        System.out.println("rpc 服务将使用端口: " + port);

        // 在单独的线程中启动RPC服务
        Thread rpcServerThread = new Thread(() -> {
            // 创建RPC服务器，使用解析的端口
            RpcServer rpcServer = new SocketRpcServer(port);
            // 向注册中心发布自己可以提供的RPC服务
            RpcServiceConfig config = new RpcServiceConfig(new UserServiceImpl());
            rpcServer.publishService(config);
            rpcServer.publishService(new RpcServiceConfig(new VipUserServiceImpl1(), "vip", "1.0.0"));
            rpcServer.publishService(new RpcServiceConfig(new VipUserServiceImpl2(), "vip", "2.0.0"));
            rpcServer.publishService(new RpcServiceConfig(new AdminUserServiceImpl1(), "admin", "1.0.0"));
            rpcServer.publishService(new RpcServiceConfig(new AdminUserServiceImpl2(), "admin", "2.0.0"));
            // 新增发布 ItemServiceImpl 服务
            rpcServer.publishService(new RpcServiceConfig(new ItemServiceImpl()));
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

    /**
     * 从命令行参数解析端口号
     * @param args 命令行参数
     * @return 端口号，如果参数无效则返回默认端口
     */
    private static int parsePortFromArgs(String[] args) {
        if (args == null || args.length == 0) {
            System.out.println("未提供端口参数，使用默认端口: " + RpcConstant.DEFAULT_SERVER_PORT);
            return RpcConstant.DEFAULT_SERVER_PORT;
        }

        try {
            int port = Integer.parseInt(args[0]);
            if (port <= 0 || port > 65535) {
                System.out.println("端口号无效: " + port + "，使用默认端口: " + RpcConstant.DEFAULT_SERVER_PORT);
                return RpcConstant.DEFAULT_SERVER_PORT;
            }
            return port;
        } catch (NumberFormatException e) {
            System.out.println("端口参数格式错误: " + args[0] + "，使用默认端口: " + RpcConstant.DEFAULT_SERVER_PORT);
            return RpcConstant.DEFAULT_SERVER_PORT;
        }
    }
}
