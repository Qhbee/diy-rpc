package org.marshive.rpc.compressor.impl;

import cn.hutool.core.util.ZipUtil;
import org.marshive.rpc.compressor.Compressor;

import java.util.Objects;

/**
 * @author Qhbee
 **/
public class GzipCompressor implements Compressor {
    @Override
    public byte[] compress(byte[] data) {
        if (Objects.isNull(data) || data.length == 0) {
            return data;
        }

        return ZipUtil.gzip(data);
    }

    @Override
    public byte[] decompress(byte[] data) {
        if (Objects.isNull(data) || data.length == 0) {
            return data;
        }

        return ZipUtil.unGzip(data);
    }
}
