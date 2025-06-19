package org.marshive.rpc.transmission.socket.server;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.handler.RpcHandler;
import org.marshive.rpc.provider.ServiceProvider;
import org.marshive.rpc.provider.impl.SimpleServiceProvider;
import org.marshive.rpc.transmission.RpcServer;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * @author Qhbee
 **/
@Slf4j
public class SocketRpcServer implements RpcServer {
    private final int port;

    private final RpcHandler rpcHandler;
    private final ServiceProvider serviceProvider;

    public SocketRpcServer(int port) {
        this(port, new SimpleServiceProvider());
    }

    public SocketRpcServer(int port, ServiceProvider serviceProvider) {
        this.port = port;
        this.serviceProvider = serviceProvider;
        this.rpcHandler = new RpcHandler(serviceProvider);
    }

    @Override
    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log.info("rpc服务启动, 端口: {}", port);

            Socket socket;
            // 阻塞等待接收请求
            while ((socket = serverSocket.accept()) != null) {
                // 获取客户端的IP地址和端口号
                String clientIpAddress = socket.getInetAddress().getHostAddress();
                int clientPort = socket.getPort();
                log.info("接收到请求, 客户端IP: {}, 端口: {}", clientIpAddress, clientPort);

                ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
                RpcReq rpcReq = (RpcReq) inputStream.readObject();
                System.out.println(rpcReq);

                // 处理rpc，通过反射调用服务端本地方法
                Object data = rpcHandler.invoke(rpcReq);

                ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
                RpcResp<?> rpcResp = RpcResp.success(rpcReq.getReqId(), data);
                outputStream.writeObject(rpcResp);
                outputStream.flush();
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
