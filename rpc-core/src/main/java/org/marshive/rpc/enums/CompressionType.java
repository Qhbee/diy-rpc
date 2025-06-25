package org.marshive.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.marshive.rpc.compressor.Compressor;
import org.marshive.rpc.compressor.impl.GzipCompressor;

/**
 * @author Qhbee
 **/
@Getter
@ToString
@AllArgsConstructor
public enum CompressionType {
    GZIP((byte) 1, "gzip", GzipCompressor.class),
    ;

    private final byte code;
    private final String description;
    private final Class<? extends Compressor> clazz;
}