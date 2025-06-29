package org.marshive.rpc.spi;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * 线程安全的懒加载容器。
 * <p>
 * 用于延迟初始化和缓存对象实例，典型用法如 ExtensionLoader 的扩展实例缓存。
 * 支持 get、set、getOrCompute（懒加载）和 reset 操作。
 * <p>
 * 线程安全，适合并发场景。
 *
 * @param <T> 存储的对象类型
 * @author Qhbee
 */
@Slf4j
public class LazyHolder<T> {
    /** 当前值 */
    private volatile T value;
    /** 是否已初始化 */
    @Getter
    private volatile boolean initialized = false;

    /**
     * 获取当前值（未初始化时返回null）。
     *
     * @return 当前值
     */
    public T get() {
        return value;
    }

    /**
     * 设置值。
     *
     * @param value 要设置的值
     */
    public void set(T value) {
        this.value = value;
        this.initialized = true;
    }

    /**
     * 获取或计算值（线程安全，懒加载）。
     * 若未初始化，则通过 supplier 计算并设置。
     * 
     * @param supplier 计算函数
     * @return 已有或新计算的值
     */
    public T getOrCompute(Supplier<T> supplier) {
        if (!initialized) {
            synchronized (this) {
                if (!initialized) {
                    try {
                        T computedValue = supplier.get();
                        set(computedValue);
                        log.debug("LazyHolder 计算得到类型: {}", computedValue != null ? computedValue.getClass().getSimpleName() : "null");
                    } catch (Exception e) {
                        log.error("LazyHolder 计算值失败", e);
                        throw new RuntimeException("懒加载计算失败", e);
                    }
                }
            }
        }
        return value;
    }

    /**
     * 重置容器状态，清除已存储的值。
     */
    public void reset() {
        synchronized (this) {
            this.value = null;
            this.initialized = false;
        }
    }
}
