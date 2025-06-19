package org.marshive.rpc.transmission.socket.server;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.handler.RpcHandler;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * @author Qhbee
 */
@Slf4j
@AllArgsConstructor
public class SocketRpcTask implements Runnable {
    private final Socket socket;
    private final RpcHandler rpcHandler;

    @Override
    @SneakyThrows
    public void run() {
        // 获取客户端的IP地址和端口号
        String clientIpAddress = socket.getInetAddress().getHostAddress();
        int clientPort = socket.getPort();
        log.info("接收到请求, 客户端IP: {}, 端口: {}", clientIpAddress, clientPort);

        ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
        RpcReq rpcReq = (RpcReq) inputStream.readObject();
        log.debug("rpcReq: {}", rpcReq);

        // 处理rpc，通过反射调用服务端本地方法
        Object data = rpcHandler.invoke(rpcReq);

        ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
        RpcResp<?> rpcResp = RpcResp.success(rpcReq.getReqId(), data);
        log.debug("rpcResp: {}", rpcResp);
        outputStream.writeObject(rpcResp);
        outputStream.flush();
    }
}
