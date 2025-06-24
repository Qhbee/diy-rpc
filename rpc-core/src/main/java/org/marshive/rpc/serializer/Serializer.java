package org.marshive.rpc.serializer;

/**
 * @author Qhbee
 **/
public interface Serializer {
    byte[] serialize(Object obj);

    <T> T deserialize(byte[] bytes, Class<T> clazz);
}
