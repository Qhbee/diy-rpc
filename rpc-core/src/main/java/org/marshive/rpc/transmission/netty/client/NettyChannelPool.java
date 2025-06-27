package org.marshive.rpc.transmission.netty.client;

import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Netty 连接池
 * 本质是一个 Map，缓存服务的套接字地址和 channel 方便复用。
 *
 * @author Qhbee
 **/
@Slf4j
public class NettyChannelPool {
    // 服务的套接字地址 -> Channel
    private final Map<String, Channel> pool = new ConcurrentHashMap<>();

    public Channel get(InetSocketAddress socketAddress, Supplier<Channel> supplier) {
        String socketAddressString = socketAddress.toString();

        Channel channel = pool.get(socketAddressString);
        if (channel != null && channel.isActive()) {
            log.debug("从 pool 中复用 channel");
            return channel;
        }

        Channel newChannel = supplier.get();
        log.debug("新建 channel 并放到 pool 中");
        pool.put(socketAddressString, newChannel);
        return newChannel;
    }
}
