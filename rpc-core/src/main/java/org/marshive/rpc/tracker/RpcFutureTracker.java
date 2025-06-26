package org.marshive.rpc.tracker;

import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.exception.RpcException;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 客户端 RPC Future 结果追踪器，追踪请求的完成情况
 * 本质是一个 Map，暂存请求 ID 和包含暂未完成的响应结果 Future
 *
 * @author Qhbee
 **/
public class RpcFutureTracker {
    private final Map<String, CompletableFuture<RpcResp<?>>> RPC_FUTURE_MAP = new ConcurrentHashMap<>();

    public void put(String reqId, CompletableFuture<RpcResp<?>> respFuture) {
        RPC_FUTURE_MAP.put(reqId, respFuture);
    }

    public void complete(RpcResp<?> resp) {
        CompletableFuture<RpcResp<?>> respFuture = RPC_FUTURE_MAP.remove(resp.getReqId());

        if (Objects.isNull(respFuture)) {
            throw new RpcException("未完成的请求异常，该 RpcFuture 不存在");
        }
        respFuture.complete(resp);
    }
}
