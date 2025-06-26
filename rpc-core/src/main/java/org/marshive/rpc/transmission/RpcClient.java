package org.marshive.rpc.transmission;


import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;

import java.util.concurrent.Future;

/**
 * @author Qhbee
 */
public interface RpcClient {
    // TODO: callRpc 命名有点重复，因为 RPC (Remote Procedure Call) 本身全称有 call，可以该叫 executeRpc，或者直接叫 call
    /**
     * 发送 RPC 请求并返回 RPC 响应结果
     * sendRequestAndReceiveResponse
     * @param req 请求
     * @return RpcResp<?> RPC响应
     */
    Future<RpcResp<?>> callRpc(RpcReq req);
}
