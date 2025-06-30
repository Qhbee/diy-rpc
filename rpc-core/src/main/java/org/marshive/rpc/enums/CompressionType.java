package org.marshive.rpc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.marshive.rpc.compressor.Compressor;
import org.marshive.rpc.compressor.impl.GzipCompressor;
import org.marshive.rpc.compressor.impl.NoneCompressor;

import java.util.Arrays;

/**
 * @author Qhbee
 **/
@Getter
@ToString
@AllArgsConstructor
public enum CompressionType {
    NONE((byte) 1, "none", NoneCompressor.class),
    GZIP((byte) 2, "gzip", GzipCompressor.class),
    ;

    private final byte code;
    private final String description;
    private final Class<? extends Compressor> clazz;

    public static CompressionType from(byte code) {
        return Arrays.stream(values())
                .filter(o -> o.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("RPC 压缩类型 code 异常：" + code));
    }
}