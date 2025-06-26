package org.marshive.rpc.transmission.netty.client;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.tracker.RpcFutureTracker;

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
        log.debug("收到服务端响应: {}", rpcMsg);

        RpcResp<?> rpcResp = (RpcResp<?>) rpcMsg.getData();

        // 设置异步操作的结果，并标记该 Future 为已完成状态。
        rpcFutureTracker.complete(rpcResp);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("客户端发生异常", cause);
        ctx.close();
    }
}
