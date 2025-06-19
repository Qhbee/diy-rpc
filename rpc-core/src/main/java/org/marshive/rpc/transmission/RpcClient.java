package org.marshive.rpc.transmission;


import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;

/**
 * @author Qhbee
 */
public interface RpcClient {
    /**
     * 发送 RPC 请求并返回 RPC 响应结果
     * sendRequestAndReceiveResponse
     * @param req 请求
     * @return RpcResp<?> RPC响应
     */
    RpcResp<?> callRpc(RpcReq req);
}
