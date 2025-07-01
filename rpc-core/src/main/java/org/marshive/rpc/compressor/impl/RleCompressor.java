package org.marshive.rpc.compressor.impl;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.compressor.Compressor;

import java.io.ByteArrayOutputStream;

/**
 * 游程编码（Run-Length Encoding, RLE）：
 * 适合处理包含大量连续重复数据的场景，例如图像、视频或其他具有规律性的数据。
 * 对于高度重复的数据（如纯色图像区域），压缩率极高；
 * 对于没有连续重复的数据（如每个字节都不同的数据），压缩后体积可能反而增大。
 *
 * @author Qhbee
 */
@Slf4j
public class RleCompressor implements Compressor {

    @Override
    public byte[] compress(byte[] data) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int count = 1;
        byte current = data[0];

        for (int i = 1; i < data.length; i++) {
            if (data[i] == current && count < 127) {
                // 相同字节连续出现，增加计数（最大127以适应单字节表示）
                count++;
            } else {
                // 序列中断，输出当前计数和字节
                out.write(count);
                out.write(current);
                // 重置计数器，开始处理新字节
                count = 1;
                current = data[i];
            }
        }

        // 处理最后一个序列
        out.write(count);
        out.write(current);

        return out.toByteArray();
    }

    @Override
    public byte[] decompress(byte[] data) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        for (int i = 0; i < data.length; i += 2) {
            // 转换为无符号整数
            int count = data[i] & 0xFF;
            byte value = data[i + 1];

            // 根据计数重复写入字节
            for (int j = 0; j < count; j++) {
                out.write(value);
            }
        }

        return out.toByteArray();
    }
}
