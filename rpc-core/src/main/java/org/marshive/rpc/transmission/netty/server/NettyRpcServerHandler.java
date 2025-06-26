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

/**
 * @author qhbee
 **/
@Slf4j
public class NettyRpcServerHandler extends SimpleChannelInboundHandler<RpcMsg> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMsg rpcMsg) throws Exception {
        log.info("接收到客户端请求: {}", rpcMsg);

        RpcReq rpcReq = (RpcReq) rpcMsg.getData();
        //  假装调用了rpcReq中的接口实现类的方法
        String data = "test-data";
        RpcResp<String> rpcResp = RpcResp.success(rpcReq.getReqId(), data);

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

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("服务端异常", cause);
        ctx.close();
    }
}
