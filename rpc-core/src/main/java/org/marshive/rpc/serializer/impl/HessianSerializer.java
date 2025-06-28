package org.marshive.rpc.serializer.impl;

import com.caucho.hessian.io.HessianInput;
import com.caucho.hessian.io.HessianOutput;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.serializer.Serializer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * @author Qhbee
 **/
@Slf4j
public class HessianSerializer implements Serializer {
    @Override
    public byte[] serialize(Object obj) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            HessianOutput hessianOutput = new HessianOutput(os);
            try {
                hessianOutput.writeObject(obj);
                return os.toByteArray();
            } finally {
                hessianOutput.close();
            }
        } catch (Exception e) {
            log.error("Hessian序列化失败", e);
            throw new RuntimeException("Hessian序列化失败", e);
        }
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        try (ByteArrayInputStream is = new ByteArrayInputStream(bytes)) {
            HessianInput input = new HessianInput(is);
            try {
                Object o = input.readObject();
                return clazz.cast(o);
            } finally {
                input.close();
            }
        } catch (Exception e) {
            log.error("Hessian反序列化失败", e);
            throw new RuntimeException("Hessian反序列化失败", e);
        }
    }
}
