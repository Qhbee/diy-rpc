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
public enum SerializationType {
    CUSTOM((byte) 0, "custom"),
    KRYO((byte) 1, "kryo"),
    HESSIAN((byte) 2, "hessian"),
    PROTOSTUFF((byte) 3, "protostuff"),
    ;

    private final byte code;
    private final String name;

    public static SerializationType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElse(CUSTOM);
    }

    public static SerializationType from(String name) {
        return Arrays.stream(values())
                .filter(o -> Objects.equals(o.name, name))
                .findFirst()
                .orElse(CUSTOM);
    }
}
