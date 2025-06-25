package org.marshive.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.marshive.rpc.serializer.Serializer;
import org.marshive.rpc.serializer.impl.KryoSerializer;

import java.util.Arrays;

/**
 * @author Qhbee
 **/
@Getter
@ToString
@AllArgsConstructor
public enum SerializationType {
    KRYO((byte) 1, "kryo", KryoSerializer.class),
    ;

    private final byte code;
    private final String description;
    private final Class<? extends Serializer> clazz;

    public static SerializationType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("RPC 序列化类型 code 异常：" + code));
    }
}
