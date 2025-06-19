package org.marshive.rpc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.marshive.rpc.enums.RpcRespStatus;

import java.io.Serializable;

/**
 * @author Qhbee
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RpcResp<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reqId;
    private Integer code;
    private String msg;
    private T data;

    private static <T> RpcResp<T> respWithoutData(String reqId, RpcRespStatus status) {
        RpcResp<T> resp = new RpcResp<T>();
        resp.setReqId(reqId);
        resp.setCode(status.getCode());
        resp.setMsg(status.getMsg());

        return resp;
    }

    public static <T> RpcResp<T> success(String reqId) {
        return respWithoutData(reqId, RpcRespStatus.SUCCESS);
    }

    public static <T> RpcResp<T> success(String reqId, T data) {
        RpcResp<T> resp = success(reqId);
        resp.setData(data);

        return resp;
    }

    public static <T> RpcResp<T> fail(String reqId) {
        return respWithoutData(reqId, RpcRespStatus.FAIL);
    }

    public static <T> RpcResp<T> fail(String reqId, String msg) {
        RpcResp<T> resp = fail(reqId);
        resp.setMsg(msg);

        return resp;
    }
}
