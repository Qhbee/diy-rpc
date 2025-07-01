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
public enum CompressionType {
    NONE((byte) 1, "none"),
    GZIP((byte) 2, "gzip"),
    ;

    private final byte code;
    private final String name;

    public static CompressionType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("RPC 压缩类型 code 异常：" + code));
    }
}