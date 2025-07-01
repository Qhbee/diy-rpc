package org.marshive.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author Qhbee
 **/
@Getter
@ToString
@AllArgsConstructor
public enum CompressionType {
    CUSTOM((byte) 0, "custom"),
    NONE((byte) 1, "none"),
    GZIP((byte) 2, "gzip"),
    ;

    private final byte code;
    private final String name;

    public static CompressionType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElse(CUSTOM);
    }

    public static CompressionType from(String name) {
        return Arrays.stream(values())
                .filter(o -> Objects.equals(o.name, name))
                .findFirst()
                .orElse(CUSTOM);
    }
}