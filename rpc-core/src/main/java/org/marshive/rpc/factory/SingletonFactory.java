package org.marshive.rpc.factory;

import lombok.SneakyThrows;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单例工厂（懒汉式）
 * 传入类，返回单例（无参构造器）
 * 往往在需要默认实现时使用，服务端和客户端都用
 *
 * @author Qhbee
 **/
public class SingletonFactory {
    private static final Map<Class<?>, Object> INSTANCE_CACHE = new ConcurrentHashMap<>();

    private SingletonFactory() {
    }

    @SneakyThrows
    public static <T> T getInstance(Class<T> clazz) {
        if (Objects.isNull(clazz)) {
            throw new IllegalArgumentException("clazz不能为null");
        }

        // 双重检查锁定
        // 第一次检查
        if (INSTANCE_CACHE.containsKey(clazz)) {
            return clazz.cast(INSTANCE_CACHE.get(clazz));
        }
        // 锁定
        synchronized (SingletonFactory.class) {
            // 第二次检查
            if (INSTANCE_CACHE.containsKey(clazz)) {
                return clazz.cast(INSTANCE_CACHE.get(clazz));
            }
            // 调用的是目标类的无参公共构造器
            T t = clazz.getConstructor().newInstance();
            INSTANCE_CACHE.put(clazz, t);

            return t;
        }
    }
}
