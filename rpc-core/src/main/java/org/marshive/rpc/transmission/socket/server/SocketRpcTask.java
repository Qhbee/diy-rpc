package org.marshive.rpc.transmission.socket.server;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.handler.RpcHandler;

import java.io.IOException;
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
    public void run() {
        // TODO: “长连接+多次请求”
        //       目前是每次 rpc 调用都新建一个 tcp 连接，用完就断开，一个连接不能处理多个 rpc 请求。
        //       未来可能需要在 SocketRpcTask 里加循环，持续读写，直到客户端主动断开或协议约定结束。

        ObjectInputStream inputStream = null;
        ObjectOutputStream outputStream = null;
        RpcReq rpcReq = null;
        try {
            // 获取客户端的IP地址和端口号
            String clientIpAddress = socket.getInetAddress().getHostAddress();
            int clientPort = socket.getPort();
            log.info("接收到请求, 客户端IP: {}, 端口: {}", clientIpAddress, clientPort);

            inputStream = new ObjectInputStream(socket.getInputStream());
            rpcReq = (RpcReq) inputStream.readObject();
            log.debug("rpcReq: {}", rpcReq);

            // 处理rpc，通过反射调用服务端本地方法
            Object data = rpcHandler.invoke(rpcReq);

            outputStream = new ObjectOutputStream(socket.getOutputStream());
            RpcResp<?> rpcResp = RpcResp.success(rpcReq.getReqId(), data);
            log.debug("rpcResp: {}", rpcResp);
            outputStream.writeObject(rpcResp);
            outputStream.flush();
        } catch (Exception e) {
            log.error("处理rpc异常", e);
            // 尝试通知客户端异常
            try {
                if (outputStream == null) {
                    outputStream = new ObjectOutputStream(socket.getOutputStream());
                }
                String reqId = (rpcReq != null) ? rpcReq.getReqId() : null;
                RpcResp<?> errorResp = RpcResp.fail(reqId, "服务端异常: " + e.getMessage());
                outputStream.writeObject(errorResp);
                outputStream.flush();
            } catch (IOException ioException) {
                log.error("发送异常响应给客户端失败", ioException);
            }
        } finally {
            // 关闭资源
            try {
                if (inputStream != null) { inputStream.close(); }
            } catch (IOException e) {
                log.error("关闭inputStream失败", e);
            }
            try {
                if (outputStream != null) { outputStream.close(); }
            } catch (IOException e) {
                log.error("关闭outputStream失败", e);
            }
            try {
                if (!socket.isClosed()) { socket.close(); }
            } catch (IOException e) {
                log.error("关闭socket失败", e);
            }
        }
    }
}
