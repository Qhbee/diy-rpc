package org.marshive.rpc.transmission.netty.server;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.enums.CompressionType;
import org.marshive.rpc.enums.MsgType;
import org.marshive.rpc.enums.SerializationType;
import org.marshive.rpc.enums.VersionType;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.handler.RpcHandler;
import org.marshive.rpc.util.ConfigUtil;

/**
 * @author qhbee
 **/
@Slf4j
public class NettyRpcServerHandler extends SimpleChannelInboundHandler<RpcMsg> {
    private final RpcHandler rpcHandler;

    public NettyRpcServerHandler(RpcHandler rpcHandler) {
        this.rpcHandler = rpcHandler;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMsg rpcMsg) throws Exception {
        log.info("收到客户端消息: {}", rpcMsg);
        log.debug("客户端消息类型：{}", rpcMsg.getMsgType().getDescription());

        MsgType msgType;
        Object data;
        switch (rpcMsg.getMsgType()) {
            case HEARTBEAT_REQ:
                msgType = MsgType.HEARTBEAT_RESP;
                data = null;
                break;
            case RPC_REQ:
                msgType = MsgType.RPC_RESP;
                RpcReq rpcReq = (RpcReq) rpcMsg.getData();
                log.debug("rpcReq: {}", rpcReq);
                // 处理rpc，通过反射调用服务端本地方法
                RpcResp<?> rpcResp = handleRpc(rpcReq);
                log.debug("rpcResp: {}", rpcResp);
                data = rpcResp;
                break;
            default:
                throw new RpcException("服务端不支持接收的消息类型: " + rpcMsg.getMsgType());
        }

        String serializationName = ConfigUtil.getRpcConfig().getSerialization();
        String compressionName = ConfigUtil.getRpcConfig().getCompression();

        RpcMsg msg = RpcMsg.builder()
                .version(VersionType.VERSION_1)
                .serializationType(SerializationType.from(serializationName))
                .compressionType(CompressionType.from(compressionName))
                .msgType(msgType)
                .data(data)
                .build();

        ctx.channel()
            .writeAndFlush(msg)
            .addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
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
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        log.info("服务端触发了事件");

        // 超过指定时间内没有进行读操作，触发“读空闲”事件
        boolean needCloseChannel = isReaderIdle(evt);
        if (!needCloseChannel) {
            super.userEventTriggered(ctx, evt);
            log.debug("该事件无需处理");
            return;
        }

        log.debug("处理读空闲，服务端长时间没有收到客户端的心跳，将关闭 channel, 套接字地址: {}", ctx.channel().remoteAddress());
        ctx.channel().close();
    }

    private boolean isReaderIdle(Object evt) {
        // 判断是否是因为服务端端超过指定时间内没有进行读操作而触发的“读空闲”事件
        if (!(evt instanceof IdleStateEvent)) {
            return false;
        }
        IdleStateEvent event = (IdleStateEvent) evt;
        return event.state() == IdleState.READER_IDLE;
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("服务端异常", cause);
        ctx.close();
    }
}
