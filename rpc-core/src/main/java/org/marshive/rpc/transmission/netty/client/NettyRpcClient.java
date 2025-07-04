package org.marshive.rpc.transmission.netty.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcMsg;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.enums.CompressionType;
import org.marshive.rpc.enums.MsgType;
import org.marshive.rpc.enums.SerializationType;
import org.marshive.rpc.enums.VersionType;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.registry.ServiceDiscovery;
import org.marshive.rpc.registry.impl.ZkServiceDiscovery;
import org.marshive.rpc.tracker.RpcFutureTracker;
import org.marshive.rpc.transmission.RpcClient;
import org.marshive.rpc.transmission.netty.coder.NettyRpcDecoder;
import org.marshive.rpc.transmission.netty.coder.NettyRpcEncoder;
import org.marshive.rpc.util.ConfigUtil;

import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * @author Qhbee
 **/
@Slf4j
public class NettyRpcClient implements RpcClient {
    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;

    // 服务发现器（去自动找到服务器地址端口）
    private final ServiceDiscovery serviceDiscovery;
    private final RpcFutureTracker rpcFutureTracker;
    // 服务端 bootstrap 作为全局变量比较合适，后续RPC时建立新连接、分配连接有用
    private final Bootstrap bootstrap;
    private final NettyChannelPool channelPool;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public NettyRpcClient() {
        this(SingletonFactory.getInstance(ZkServiceDiscovery.class));
    }

    public NettyRpcClient(ServiceDiscovery serviceDiscovery) {
        this.serviceDiscovery = serviceDiscovery;
        this.rpcFutureTracker = SingletonFactory.getInstance(RpcFutureTracker.class);
        this.bootstrap = createBootstrap();
        this.channelPool = SingletonFactory.getInstance(NettyChannelPool.class);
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
                        // 客户端 30 秒不写数据触发“写空闲”事件
                        channel.pipeline().addLast(new IdleStateHandler(0, 30, 0, TimeUnit.SECONDS));
                        channel.pipeline().addLast(new NettyRpcDecoder());
                        channel.pipeline().addLast(new NettyRpcEncoder());
                        channel.pipeline().addLast(new NettyRpcClientHandler(rpcFutureTracker));
                    }
                });
        return bootstrap;
    }

    @Override
    @SneakyThrows
    public Future<RpcResp<?>> callRpc(RpcReq req) {
        CompletableFuture<RpcResp<?>> respFuture = new CompletableFuture<>();
        rpcFutureTracker.put(req.getReqId(), respFuture);

        // 服务发现，查找服务的套接字地址
        InetSocketAddress socketAddress = serviceDiscovery.lookUpService(req.rpcServiceName());
        Channel channel = channelPool.get(socketAddress, () -> connect(socketAddress));

        log.info("netty连接成功，开始rpc");

        String serializationName = ConfigUtil.getRpcConfig().getSerialization();
        String compressionName = ConfigUtil.getRpcConfig().getCompression();

        RpcMsg rpcMsg = RpcMsg.builder()
                .version(VersionType.VERSION_1)
                .serializationType(SerializationType.from(serializationName))
                .compressionType(CompressionType.from(compressionName))
                .msgType(MsgType.RPC_REQ)
                .data(req)
                .build();
        channel.writeAndFlush(rpcMsg)
                .addListener((ChannelFutureListener) listener -> {
                    if (!listener.isSuccess()) {
                        listener.channel().close();
                        respFuture.completeExceptionally(listener.cause());
                    }
                });

        // 直接返回 respFuture，让调用方自行处理
        return respFuture;
    }

    private Channel connect(InetSocketAddress socketAddress) {
        try {
            return bootstrap.connect(socketAddress).sync().channel();
        } catch (InterruptedException e) {
            log.error("netty连接服务端失败", e);
            throw new RuntimeException(e);
        }
    }
}
