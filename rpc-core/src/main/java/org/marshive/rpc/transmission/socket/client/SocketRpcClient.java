package org.marshive.rpc.transmission.socket.client;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.transmission.RpcClient;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * @author Qhbee
 **/
@Slf4j
public class SocketRpcClient implements RpcClient {
    // 服务器地址端口
    private final String host;
    private final int port;

    public SocketRpcClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public RpcResp<?> callRpc(RpcReq req) {
        try (Socket socket = new Socket(host, port)) {
            log.info("socket连接成功，开始rpc");
            ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
            outputStream.writeObject(req);
            outputStream.flush();

            ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
            Object o = inputStream.readObject();

            return (RpcResp<?>) o;
        } catch (Exception e) {
            log.error("发送rpc请求失败，或者处理rpc响应失败", e);
            throw new RuntimeException(e);
        }
    }
}
