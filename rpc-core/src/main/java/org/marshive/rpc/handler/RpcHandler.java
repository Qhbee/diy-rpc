package org.marshive.rpc.handler;


import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.provider.ServiceProvider;

import java.lang.reflect.Method;

/**
 * 处理 RPC，通过反射调用方法，只在服务端使用。
 *
 * @author Qhbee
 */
@Slf4j
public class RpcHandler {

    private final ServiceProvider serviceProvider;

    public RpcHandler(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    @SneakyThrows
    public Object invoke(RpcReq rpcReq) {
        String rpcServiceName = rpcReq.rpcServiceName();
        Object service = serviceProvider.getService(rpcServiceName);
        log.debug("获取到对应服务: {}", service.getClass().getCanonicalName());

        Method method = service.getClass().getMethod(rpcReq.getMethodName(), rpcReq.getParamTypes());
        log.debug("获取到对应方法: {}", method.getName());

        return method.invoke(service, rpcReq.getParams());
    }
}
