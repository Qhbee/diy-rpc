package org.marshive.rpc.transmission.netty.client;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.enums.CompressionType;
import org.marshive.rpc.enums.MsgType;
import org.marshive.rpc.enums.SerializationType;
import org.marshive.rpc.enums.VersionType;
import org.marshive.rpc.exception.RpcException;
import org.marshive.rpc.tracker.RpcFutureTracker;
import org.marshive.rpc.util.ConfigUtil;

/**
 * @author Qhbee
 **/
@Slf4j
public class NettyRpcClientHandler extends SimpleChannelInboundHandler<RpcMsg> {
    private final RpcFutureTracker rpcFutureTracker;

    public NettyRpcClientHandler(RpcFutureTracker rpcFutureTracker) {
        this.rpcFutureTracker = rpcFutureTracker;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMsg rpcMsg) throws Exception {
        log.info("收到服务端消息: {}", rpcMsg);
        log.debug("服务端消息类型：{}", rpcMsg.getMsgType().getDescription());

        switch (rpcMsg.getMsgType()) {
            case HEARTBEAT_RESP:
                break;
            case RPC_RESP:
                RpcResp<?> rpcResp = (RpcResp<?>) rpcMsg.getData();
                // 设置异步操作的结果，并标记该 Future 为已完成状态。
                rpcFutureTracker.complete(rpcResp);
                break;
            default:
                throw new RpcException("客户端不支持接收的消息类型: " + rpcMsg.getMsgType());
        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        log.info("客户端触发了事件");

        // 超过指定时间内没有进行读操作，触发“读空闲”事件
        boolean needSendHeartbeat = isWriterIdle(evt) ;
        if (!needSendHeartbeat) {
            super.userEventTriggered(ctx, evt);
            log.debug("该事件无需处理");
            return;
        }

        String serializationName = ConfigUtil.getRpcConfig().getSerialization();
        String compressionName = ConfigUtil.getRpcConfig().getCompression();

        RpcMsg rpcMsg = RpcMsg.builder()
                .version(VersionType.VERSION_1)
                .serializationType(SerializationType.from(serializationName))
                .compressionType(CompressionType.from(compressionName))
                .msgType(MsgType.HEARTBEAT_REQ)
                .data(null)
                .build();

        log.debug("处理写空闲，客户端超时未发送 RPC 请求，将发送心跳请求：{}", rpcMsg);
        ctx.writeAndFlush(rpcMsg)
                .addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
    }

    private boolean isWriterIdle(Object evt) {
        // 判断是否是因为客户端超过指定时间内没有进行写操作而触发的“写空闲”事件
        if (!(evt instanceof IdleStateEvent)) {
            return false;
        }
        IdleStateEvent event = (IdleStateEvent) evt;
        return event.state() == IdleState.WRITER_IDLE;
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("客户端发生异常", cause);
        ctx.close();
    }
}
