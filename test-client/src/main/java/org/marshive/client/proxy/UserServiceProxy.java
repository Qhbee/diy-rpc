package org.marshive.client.proxy;

import cn.hutool.core.util.IdUtil;
import org.marshive.api.User;
import org.marshive.api.UserService;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.transmission.RpcClient;

/**
 * @author Qhbee
 */
public class UserServiceProxy implements UserService {

    private final RpcClient rpcClient;

    public UserServiceProxy(RpcClient rpcClient) {
        this.rpcClient = rpcClient;
    }

    @Override
    public User getUser(Long id) {

        RpcReq req = RpcReq.builder()
                .reqId(IdUtil.fastSimpleUUID())
                .interfaceName("org.marshive.api.UserService")
                .methodName("getUser")
                .params(new Object[]{id})
                .paramTypes(new Class[]{Long.class})
                .build();

        // 远程调用
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (User) rpcResp.getData();
    }
}
