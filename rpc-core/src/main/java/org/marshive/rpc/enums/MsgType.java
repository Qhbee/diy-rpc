package org.marshive.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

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

    public boolean isHeartbeat() {
        return this == HEARTBEAT_RESP || this == HEARTBEAT_REQ;
    }
}
