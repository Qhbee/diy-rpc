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
public enum VersionType {
    VERSION_1((byte) 1, "版本1"),
    ;

    private final byte code;
    private final String description;

    public static VersionType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("RPC 协议版本号 code 异常：" + code));
    }
}
