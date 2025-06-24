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
public enum CompressionType {
    GZIP((byte) 1, "gzip"),
    ;

    private final byte code;
    private final String description;
}