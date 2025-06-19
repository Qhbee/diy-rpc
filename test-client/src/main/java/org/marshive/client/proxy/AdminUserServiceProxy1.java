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
public class AdminUserServiceProxy1 implements UserService {
    private final RpcClient rpcClient;

    public AdminUserServiceProxy1(RpcClient rpcClient) {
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
                .group("admin")
                .version("1.0.0")
                .build();
        RpcResp<?> rpcResp = rpcClient.callRpc(req);
        return (User) rpcResp.getData();
    }
} 