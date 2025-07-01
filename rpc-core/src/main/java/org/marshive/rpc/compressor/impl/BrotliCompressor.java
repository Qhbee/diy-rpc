package org.marshive.rpc.compressor.impl;

import com.aayushatharva.brotli4j.Brotli4jLoader;
import com.aayushatharva.brotli4j.decoder.BrotliInputStream;
import com.aayushatharva.brotli4j.encoder.BrotliOutputStream;
import com.aayushatharva.brotli4j.encoder.Encoder;
import org.marshive.rpc.compressor.Compressor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * @author Qhbee
 */
public class BrotliCompressor implements Compressor {
    // 0-11, 4是平衡性能和压缩率的默认值
    private static final int DEFAULT_QUALITY = 4;

    static {
        Brotli4jLoader.ensureAvailability();
    }

    @Override
    public byte[] compress(byte[] data) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (BrotliOutputStream bos = new BrotliOutputStream(baos,
                new Encoder.Parameters().setQuality(DEFAULT_QUALITY))) {
            bos.write(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return baos.toByteArray();
    }

    @Override
    public byte[] decompress(byte[] data) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             BrotliInputStream bis = new BrotliInputStream(bais)) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = bis.read(buffer)) > 0) {
                baos.write(buffer, 0, len);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return baos.toByteArray();
    }
}