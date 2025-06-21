package org.marshive.rpc.util;

import cn.hutool.core.util.StrUtil;

import java.net.InetSocketAddress;
import java.util.Objects;

/**
 * InetSocketAddress 对象和 ip:port 格式字符串的相互转换
 *
 * @author Qhbee
 **/
public class IpPortUtil {
    // InetSocketAddress -> ip:port
    public static String toIpPort(InetSocketAddress socketAddress) {
        if (Objects.isNull(socketAddress)) {
            throw new IllegalArgumentException("socketAddress 不能为空");
        }

        return socketAddress.getAddress().getHostAddress() + StrUtil.COLON + socketAddress.getPort();
    }

    // ip:port -> InetSocketAddress
    public static InetSocketAddress toInetSocketAddress(String endpoint) {
        if (StrUtil.isBlank(endpoint)) {
            throw new IllegalArgumentException("Endpoint 不能为空");
        }

        String[] split = endpoint.split(StrUtil.COLON);
        if (split.length != 2) {
            throw new IllegalArgumentException("Endpoint 格式异常, endpoint: " + endpoint);
        }

        return new InetSocketAddress(split[0], Integer.parseInt(split[1]));
    }
}
