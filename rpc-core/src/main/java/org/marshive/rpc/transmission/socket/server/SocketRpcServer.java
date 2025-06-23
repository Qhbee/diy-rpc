package org.marshive.rpc.transmission.socket.server;

import cn.hutool.core.collection.CollUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.handler.RpcHandler;
import org.marshive.rpc.provider.ServiceProvider;
import org.marshive.rpc.provider.impl.SimpleServiceProvider;
import org.marshive.rpc.registry.ServiceRegistration;
import org.marshive.rpc.registry.impl.ZkServiceRegistration;
import org.marshive.rpc.transmission.RpcServer;
import org.marshive.rpc.util.ShutdownHookUtil;
import org.marshive.rpc.util.ThreadPoolUtil;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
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
    // 服务注册
    private final ServiceRegistration serviceRegistration;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public SocketRpcServer() {
        this(RpcConstant.DEFAULT_SERVER_PORT);
    }

    public SocketRpcServer(int port) {
        this(port, SingletonFactory.getInstance(ZkServiceRegistration.class));
    }

    public SocketRpcServer(int port, ServiceRegistration serviceRegistration) {
        this.port = port;
        this.serviceProvider = SingletonFactory.getInstance(SimpleServiceProvider.class);
        this.rpcHandler = new RpcHandler(serviceProvider);
        this.executor = ThreadPoolUtil.createIoIntensiveThreadPool("socket-rpc-server-");
        this.serviceRegistration = serviceRegistration;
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
        List<String> rpcServiceNames = config.rpcServiceNames();

        if (CollUtil.isEmpty(rpcServiceNames)) {
            throw new RuntimeException("该服务没有实现接口");
        }

        log.debug("发布服务: {}", rpcServiceNames);

        rpcServiceNames.forEach(rpcServiceName -> {
            // 先本地缓存服务
            serviceProvider.cacheService(rpcServiceName, config.getService());
            // 再向 注册中心 注册服务
            registerService(rpcServiceName);
        });
    }

    @SneakyThrows
    private void registerService(String rpcServiceName) {
        // 拿到服务端机器的套接字地址
        // TODO: 后续可能要改进，选择哪个内网 IP 呢？
        String host = InetAddress.getLocalHost().getHostAddress();
        // TODO: 启动时传入的端口，一台机器也可能启动多个服务，所以端口号应该从命令行参数、配置文件等中获取
        int port = RpcConstant.DEFAULT_SERVER_PORT;
        InetSocketAddress serviceSocketAddress = new InetSocketAddress(host, port);
        // 向 注册中心 注册服务
        serviceRegistration.registerService(rpcServiceName, serviceSocketAddress);
    }
}
