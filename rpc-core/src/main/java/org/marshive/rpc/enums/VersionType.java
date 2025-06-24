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
public enum VersionType {
    VERSION_1((byte) 1, "版本1"),
    ;

    private final byte code;
    private final String description;
}
