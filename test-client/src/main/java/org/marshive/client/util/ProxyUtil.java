package org.marshive.client.util;

import org.marshive.rpc.proxy.ServiceProxy;
import org.marshive.rpc.transmission.RpcClient;
import org.marshive.rpc.transmission.socket.client.SocketRpcClient;

/**
 * 客户端本地的代理工具
 *
 * @author Qhbee
 */
public class ProxyUtil {
    private static final RpcClient RPC_CLIENT = new SocketRpcClient("127.0.0.1", 8888);

    public static <T> T getProxy(Class<T> interfaceClazz) {
        ServiceProxy<T> tServiceProxy = new ServiceProxy<>(RPC_CLIENT, interfaceClazz);
        return tServiceProxy.createProxy();
    }

    public static <T> T getProxy(Class<T> interfaceClazz, String serviceGroup, String serviceVersion) {
        ServiceProxy<T> tServiceProxy = new ServiceProxy<>(RPC_CLIENT, interfaceClazz, serviceGroup, serviceVersion);
        return tServiceProxy.createProxy();
    }
}
