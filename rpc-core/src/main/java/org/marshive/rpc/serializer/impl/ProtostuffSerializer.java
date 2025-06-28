package org.marshive.rpc.serializer.impl;

import io.protostuff.LinkedBuffer;
import io.protostuff.ProtobufIOUtil;
import io.protostuff.Schema;
import io.protostuff.runtime.RuntimeSchema;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.serializer.Serializer;

/**
 * @author Qhbee
 **/
@Slf4j
public class ProtostuffSerializer implements Serializer {
    private static final LinkedBuffer BUFFER = LinkedBuffer.allocate(LinkedBuffer.DEFAULT_BUFFER_SIZE);

    @Override
    public byte[] serialize(Object obj) {
        Class<?> clazz = obj.getClass();

        @SuppressWarnings("unchecked")
        Schema<Object> schema = (Schema<Object>) RuntimeSchema.getSchema(clazz);

        try {
            return ProtobufIOUtil.toByteArray(obj, schema, BUFFER);
        } catch (Exception e) {
            log.error("Protostuff序列化失败", e);
            throw new RuntimeException("Protostuff序列化失败", e);
        } finally {
            BUFFER.clear();
        }
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        try {
            Schema<T> schema = RuntimeSchema.getSchema(clazz);

            T t = schema.newMessage();
            ProtobufIOUtil.mergeFrom(bytes, t, schema);

            return t;
        } catch (Exception e) {
            log.error("Protostuff反序列化失败", e);
            throw new RuntimeException("Protostuff反序列化失败", e);
        }
    }
}
