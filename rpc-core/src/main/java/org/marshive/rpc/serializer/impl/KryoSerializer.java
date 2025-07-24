package org.marshive.rpc.serializer.impl;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.dto.RpcReq;
import org.marshive.rpc.dto.RpcResp;
import org.marshive.rpc.serializer.Serializer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.CompletableFuture;

/**
 * Kryo类型注册机制说明：
 * 1. String、Integer、Long、Object等基础类型是"强内置"注册，类型ID为负数，无需手动注册，序列化时永远不会写全类名。
 * 2. 原生数组类型（如int[]、byte[]、Object[]等）、集合类（如ArrayList、HashMap、HashSet）Kryo有内置序列化器，但类型ID不是强内置，
 *    如果不手动注册，序列化时会写一次全类名，后续用引用ID。手动注册后会分配短ID，体积明显变小。
 * 3. 建议：所有原生数组、集合类、POJO、DTO、包装类都手动注册，基础类型不用注册。
 * 4. 注册顺序决定类型ID，分布式环境建议手动指定ID，保证兼容性。
 * 5. 如需极致性能，建议在启动时注册所有自定义类型。
 * 6. 【注意】Class.class 和 Class[].class 注册对体积无影响，无需注册。因为Kryo序列化Class对象时总是写类名字符串，注册与否都不会用短ID，详见ClassSerializer实现。
 * 
 * @author Qhbee
 */
@Slf4j
public class KryoSerializer implements Serializer {
    private static final ThreadLocal<Kryo> KRYO_THREAD_LOCAL = ThreadLocal.withInitial(() -> {
        Kryo kryo = new Kryo();
        register(kryo);
        return kryo;
    });

    private static void register(Kryo kryo) {
        // 默认情况下，Kryo 会为每个注册的类型分配一个自增的ID（从0开始），也可以手动指定ID
        kryo.register(RpcReq.class);
        kryo.register(RpcResp.class);
        // 无需注册，见上文注释
        // kryo.register(Class.class);
        // 注册常用原生数组类型
        kryo.register(int[].class);
        kryo.register(long[].class);
        kryo.register(byte[].class);
        kryo.register(char[].class);
        kryo.register(float[].class);
        kryo.register(double[].class);
        kryo.register(boolean[].class);
        kryo.register(Object[].class);
        // 无需注册，见上文注释
        // kryo.register(Class[].class);
        // 注册常用集合类
        kryo.register(ArrayList.class);
        kryo.register(HashMap.class);
        kryo.register(HashSet.class);
        // 注册CompletableFuture的自定义序列化器
        kryo.register(CompletableFuture.class, new com.esotericsoftware.kryo.Serializer<CompletableFuture<?>>() {
            @Override
            public void write(Kryo kryo, Output output, CompletableFuture<?> object) {
                try {
                    Object value = object.get(); // 只支持已完成的Future
                    kryo.writeClassAndObject(output, value);
                } catch (Exception e) {
                    throw new RuntimeException("序列化CompletableFuture失败", e);
                }
            }
            @Override
            public CompletableFuture<?> read(Kryo kryo, Input input, Class<CompletableFuture<?>> type) {
                Object value = kryo.readClassAndObject(input);
                return CompletableFuture.completedFuture(value);
            }
        });
    }

    @Override
    public byte[] serialize(Object obj) {
        Kryo kryo = KRYO_THREAD_LOCAL.get();
        try (ByteArrayOutputStream oos = new ByteArrayOutputStream();
             Output output = new Output(oos)) {

            kryo.writeObject(output, obj);
            output.flush();

            return oos.toByteArray();
        } catch (Exception e) {
            log.error("kryo序列化失败", e);
            throw new RuntimeException(e);
        } finally {
            // 防止对象图污染
            kryo.reset();
        }
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        Kryo kryo = KRYO_THREAD_LOCAL.get();
        try (ByteArrayInputStream is = new ByteArrayInputStream(bytes);
             Input input = new Input(is)) {

            return kryo.readObject(input, clazz);
        } catch (Exception e) {
            log.error("kryo反序列化失败", e);
            throw new RuntimeException(e);
        } finally {
            // 防止对象图污染
            kryo.reset();
        }
    }
}
