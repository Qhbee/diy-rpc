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
public enum SerializationType {
    KRYO((byte) 1, "kryo"),
    ;

    private final byte code;
    private final String description;
}
