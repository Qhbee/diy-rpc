package org.marshive.rpc.transmission.socket.client;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.registry.ServiceDiscovery;
import org.marshive.rpc.registry.impl.ZkServiceDiscovery;
import org.marshive.rpc.transmission.RpcClient;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

/**
 * @author Qhbee
 **/
@Slf4j
public class SocketRpcClient implements RpcClient {
    // 服务发现器（去自动找到服务器地址端口）
    private final ServiceDiscovery serviceDiscovery;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public SocketRpcClient() {
        this(SingletonFactory.getInstance(ZkServiceDiscovery.class));
    }

    public SocketRpcClient(ServiceDiscovery serviceDiscovery) {
        this.serviceDiscovery = serviceDiscovery;
    }

    @Override
    public Future<RpcResp<?>> callRpc(RpcReq req) {
        // 服务发现，查找服务的 ip 和 port
        InetSocketAddress socketAddress = serviceDiscovery.lookUpService(req.rpcServiceName());
        // 可以直接 new Socket(socketAddress.getAddress(), socketAddress.getPort()
        // 使用 public Socket(InetAddress address, int port) 构造
        String host = socketAddress.getAddress().getHostAddress();
        int port = socketAddress.getPort();
        // 使用 public Socket(String host, int port) 构造
        try (Socket socket = new Socket(host, port)) {
            // TODO: 可以设置连接超时（避免无限等待）
            // socket.connect(new InetSocketAddress(host, port), CONNECTION_TIMEOUT);
            log.info("socket连接成功，开始rpc");
            ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
            outputStream.writeObject(req);
            outputStream.flush();

            ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
            Object o = inputStream.readObject();

            return CompletableFuture.completedFuture((RpcResp<?>) o);
        } catch (Exception e) {
            // TODO: 可以对各种网络异常、序列化反序列化异常有更细致的错误处理
            log.error("发送rpc请求失败，或者处理rpc响应失败", e);
            throw new RpcException(e);
        }
    }
}
