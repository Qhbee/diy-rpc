package org.marshive.rpc.transmission.netty.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.AttributeKey;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.transmission.RpcClient;

/**
 * @author Qhbee
 **/
@Slf4j
public class NettyRpcClient implements RpcClient {
    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;

    // 服务器地址端口
    private final String host;
    private final int port;
    // 服务端 bootstrap 作为全局变量比较合适，后续RPC时建立新连接、分配连接有用
    private final Bootstrap bootstrap;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public NettyRpcClient() {
        this("127.0.0.1", RpcConstant.DEFAULT_SERVER_PORT);
    }

    public NettyRpcClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.bootstrap = createBootstrap();
    }

    private Bootstrap createBootstrap() {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(new NioEventLoopGroup())
                .channel(NioSocketChannel.class)
                .handler(new LoggingHandler(LogLevel.INFO))
                // 设置连接超时时间（毫秒），超过此时间未连接成功则抛出异常
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, DEFAULT_CONNECT_TIMEOUT)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel channel) throws Exception {
                        channel.pipeline().addLast(new StringDecoder());
                        channel.pipeline().addLast(new StringEncoder());
                        channel.pipeline().addLast(new NettyRpcClientHandler());
                    }
                });
        return bootstrap;
    }

    @Override
    @SneakyThrows
    public RpcResp<?> callRpc(RpcReq req) {
        ChannelFuture channelFuture = bootstrap.connect(host, port).sync();

        log.info("netty连接成功，开始rpc");

        Channel channel = channelFuture.channel();
        String interfaceName = req.getInterfaceName();
        channel.writeAndFlush(interfaceName).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);

        // 阻塞等待, 直到 channel 被关闭
        channel.closeFuture().sync();

        // 获取服务端响应的数据
        AttributeKey<String> key = AttributeKey.valueOf(RpcConstant.NETTY_RPC_KEY);
        String data = channel.attr(key).get();

        return RpcResp.success(req.getReqId(), data);
    }
}
