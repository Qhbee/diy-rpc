package org.marshive.rpc.compressor.impl;

import org.marshive.rpc.compressor.Compressor;
import org.xerial.snappy.Snappy;

/**
 * @author Qhbee
 */
public class SnappyCompressor implements Compressor {
    @Override

    public byte[] compress(byte[] data) {
        try {
            return Snappy.compress(data);
        } catch (Exception e) {
            e.printStackTrace();
            return data;
        }
    }

    @Override
    public byte[] decompress(byte[] data) {
        try {
            return Snappy.uncompress(data);
        } catch (Exception e) {
            e.printStackTrace();
            return data;
        }
    }
}