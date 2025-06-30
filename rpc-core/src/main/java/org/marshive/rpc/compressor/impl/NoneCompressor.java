package org.marshive.rpc.compressor.impl;

import org.marshive.rpc.compressor.Compressor;

/**
 * @author Qhbee
 */
public class NoneCompressor implements Compressor {
    @Override
    public byte[] compress(byte[] data) {
        return data;
    }

    @Override
    public byte[] decompress(byte[] data) {
        return data;
    }
}
