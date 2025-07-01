package org.marshive.rpc.compressor.impl;

import net.jpountz.lz4.LZ4Compressor;
import net.jpountz.lz4.LZ4Factory;
import net.jpountz.lz4.LZ4FastDecompressor;
import org.marshive.rpc.compressor.Compressor;

/**
 * @author Qhbee
 */
public class Lz4Compressor implements Compressor {
    private final LZ4Factory factory = LZ4Factory.fastestInstance();
    private final LZ4Compressor compressor = factory.fastCompressor();
    private final LZ4FastDecompressor decompressor = factory.fastDecompressor();

    @Override
    public byte[] compress(byte[] data) {
        int maxCompressedSize = compressor.maxCompressedLength(data.length);
        byte[] compressed = new byte[maxCompressedSize + 4];
        // 写入原始长度（大端序）
        compressed[0] = (byte) (data.length >> 24);
        compressed[1] = (byte) (data.length >> 16);
        compressed[2] = (byte) (data.length >> 8);
        compressed[3] = (byte) (data.length);
        int compressedLength = compressor.compress(data, 0, data.length, compressed, 4);
        // 返回实际长度的数组
        byte[] result = new byte[compressedLength + 4];
        System.arraycopy(compressed, 0, result, 0, compressedLength + 4);
        return result;
    }

    @Override
    public byte[] decompress(byte[] data) {
        int originalLength = ((data[0] & 0xFF) << 24) |
                ((data[1] & 0xFF) << 16) |
                ((data[2] & 0xFF) << 8) |
                (data[3] & 0xFF);
        byte[] decompressed = new byte[originalLength];
        decompressor.decompress(data, 4, decompressed, 0, originalLength);
        return decompressed;
    }
}