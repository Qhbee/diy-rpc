package org.marshive.rpc.transmission.netty.server;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.enums.CompressionType;
import org.marshive.rpc.enums.MsgType;
import org.marshive.rpc.enums.SerializationType;
import org.marshive.rpc.enums.VersionType;
import org.marshive.rpc.handler.RpcHandler;
import org.marshive.rpc.provider.ServiceProvider;

/**
 * @author qhbee
 **/
@Slf4j
public class NettyRpcServerHandler extends SimpleChannelInboundHandler<RpcMsg> {
    private final RpcHandler rpcHandler;

    public NettyRpcServerHandler(ServiceProvider serviceProvider) {
        this.rpcHandler = new RpcHandler(serviceProvider);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMsg rpcMsg) throws Exception {
        log.info("接收到客户端请求: {}", rpcMsg);

        RpcReq rpcReq = (RpcReq) rpcMsg.getData();
        log.debug("rpcReq: {}", rpcReq);
        // 处理rpc，通过反射调用服务端本地方法
        RpcResp<?> rpcResp = handleRpc(rpcReq);
        log.debug("rpcResp: {}", rpcResp);

        RpcMsg msg = RpcMsg.builder()
                .version(VersionType.VERSION_1)
                .serializationType(SerializationType.KRYO)
                .compressionType(CompressionType.GZIP)
                .msgType(MsgType.RPC_RESP)
                .data(rpcResp)
                .build();

        ctx.channel()
            .writeAndFlush(msg)
            .addListener(ChannelFutureListener.CLOSE);
    }

    private RpcResp<?> handleRpc(RpcReq rpcReq) {
        try {
            Object data = rpcHandler.invoke(rpcReq);
            return RpcResp.success(rpcReq.getReqId(), data);
        } catch (Exception e) {
            log.info("调用失败, ", e);

            return RpcResp.fail(rpcReq.getReqId(), e.getMessage());
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("服务端异常", cause);
        ctx.close();
    }
}
