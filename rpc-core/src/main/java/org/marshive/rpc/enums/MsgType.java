package org.marshive.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.Arrays;

/**
 * @author Qhbee
 **/
@Getter
@ToString
@AllArgsConstructor
public enum MsgType {
    RPC_REQ((byte) 1, "rpc请求"),
    RPC_RESP((byte) 2, "rpc响应"),
    HEARTBEAT_REQ((byte) 3, "心跳请求"),
    HEARTBEAT_RESP((byte) 4, "心跳响应"),
    ;

    private final byte code;
    private final String description;

    public static MsgType from(byte code) {
        return Arrays.stream(values())
                .filter(msgType -> msgType.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("RPC 消息类型 code 异常：" + code));
    }

    public boolean isHeartbeat() {
        return this == HEARTBEAT_RESP || this == HEARTBEAT_REQ;
    }

    public boolean isReq() {
        return this == RPC_REQ || this == HEARTBEAT_REQ;
    }

    public boolean isResp() {
        return this == RPC_RESP || this == HEARTBEAT_RESP;
    }
}
