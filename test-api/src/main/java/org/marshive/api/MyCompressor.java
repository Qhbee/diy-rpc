package org.marshive.api;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.compressor.Compressor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * 使用 Java 内置的 Deflater 和 Inflater 实现（ Zlib 压缩 ）
 *
 * @author Qhbee
 */
@Slf4j
public class MyCompressor implements Compressor {

    @Override
    public byte[] compress(byte[] data) {
        log.info("============== 使用 MyCompressor 压缩 ==============");

        Deflater deflater = new Deflater();
        deflater.setInput(data);
        deflater.finish();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            outputStream.write(buffer, 0, count);
        }
        try {
            outputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        deflater.end();
        return outputStream.toByteArray();
    }

    @Override
    public byte[] decompress(byte[] data) {
        log.info("============== 使用 MyCompressor 解压缩 ==============");

        Inflater inflater = new Inflater();
        inflater.setInput(data);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream(data.length);
        byte[] buffer = new byte[1024];
        try {
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                outputStream.write(buffer, 0, count);
            }
            outputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        inflater.end();
        return outputStream.toByteArray();
    }
}
