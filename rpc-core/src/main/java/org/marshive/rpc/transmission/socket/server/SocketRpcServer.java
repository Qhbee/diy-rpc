package org.marshive.rpc.transmission.socket.server;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.handler.RpcHandler;
import org.marshive.rpc.provider.ServiceProvider;
import org.marshive.rpc.provider.impl.ZkServiceProvider;
import org.marshive.rpc.transmission.RpcServer;
import org.marshive.rpc.util.ShutdownHookUtil;
import org.marshive.rpc.util.ThreadPoolUtil;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

/**
 * @author Qhbee
 **/
@Slf4j
public class SocketRpcServer implements RpcServer {
    private final int port;

    private final RpcHandler rpcHandler;
    private final ServiceProvider serviceProvider;
    private final ExecutorService executor;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public SocketRpcServer() {
        this(RpcConstant.DEFAULT_SERVER_PORT);
    }

    public SocketRpcServer(int port) {
        this(port, SingletonFactory.getInstance(ZkServiceProvider.class));
    }

    public SocketRpcServer(int port, ServiceProvider serviceProvider) {
        this.port = port;
        this.serviceProvider = serviceProvider;
        this.rpcHandler = new RpcHandler(serviceProvider);
        this.executor = ThreadPoolUtil.createIoIntensiveThreadPool("socket-rpc-server-");
    }

    @Override
    public void start() {
        // 注册关闭钩子
        ShutdownHookUtil.clearAll();
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log.info("rpc服务启动, 端口: {}", port);

            Socket socket;
            // 阻塞等待接收请求
            while ((socket = serverSocket.accept()) != null) {
                // execute 相比 submit，可以直接抛出异常
                executor.execute(new SocketRpcTask(socket, rpcHandler));
            }
        } catch (Exception e) {
            log.error("rpc服务端异常", e);
        }
    }

    @Override
    public void publishService(RpcServiceConfig config) {
        serviceProvider.publishService(config);
    }
}
