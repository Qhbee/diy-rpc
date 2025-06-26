package org.marshive.rpc.transmission.netty.server;

import cn.hutool.core.collection.CollUtil;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.config.RpcServiceConfig;
import org.marshive.rpc.constant.RpcConstant;
import org.marshive.rpc.factory.SingletonFactory;
import org.marshive.rpc.provider.ServiceProvider;
import org.marshive.rpc.provider.impl.SimpleServiceProvider;
import org.marshive.rpc.transmission.RpcServer;
import org.marshive.rpc.transmission.netty.coder.NettyRpcDecoder;
import org.marshive.rpc.transmission.netty.coder.NettyRpcEncoder;

import java.util.List;

/**
 * @author Qhbee
 **/
@Slf4j
public class NettyRpcServer implements RpcServer {
    private final int port;

    private final ServiceProvider serviceProvider;

    // 注意不能删除，默认无参构造，供单例工厂通过反射使用
    public NettyRpcServer() {
        this(RpcConstant.DEFAULT_SERVER_PORT);
    }

    public NettyRpcServer(int port) {
        this.port = port;
        this.serviceProvider = SingletonFactory.getInstance(SimpleServiceProvider.class);
    }

    @Override
    public void start() {
        EventLoopGroup bossGroup = new NioEventLoopGroup();
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            // 服务端 bootstrap 可以作为局部变量，目前只在start方法中使用一次，使用完就可以被垃圾回收
            // TODO 如果后续添加更多功能，比如重启、动态调整配置、获取状态信息等，可以考虑设置为全局变量
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .handler(new LoggingHandler(LogLevel.INFO))
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel channel) throws Exception {
                            channel.pipeline().addLast(new NettyRpcDecoder());
                            channel.pipeline().addLast(new NettyRpcEncoder());
                            channel.pipeline().addLast(new NettyRpcServerHandler(serviceProvider));
                        }
                    });

            ChannelFuture channelFuture = bootstrap.bind(port).sync();
            log.info("rpc服务已启动, 端口: {}", port);
            channelFuture.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            log.error("rpc服务端异常", e);
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    @Override
    public void publishService(RpcServiceConfig config) {
        List<String> rpcServiceNames = config.rpcServiceNames();

        if (CollUtil.isEmpty(rpcServiceNames)) {
            throw new RuntimeException("该服务没有实现接口");
        }

        log.debug("发布服务: {}", rpcServiceNames);

        rpcServiceNames.forEach(rpcServiceName -> {
            // 本地缓存服务
            serviceProvider.cacheService(rpcServiceName, config.getService());
        });
    }
}
