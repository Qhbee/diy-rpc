package org.marshive.rpc.spi;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Qhbee
 */
public class ExtensionLoaderManager {
    // 全局扩展加载器缓存，避免重复创建
    private static final Map<Class<?>, ExtensionLoader<?>> LOADER_CACHE = new ConcurrentHashMap<>();

    /**
     * 获取指定扩展接口的 ExtensionLoader
     *
     * @param extInterfaceType 扩展接口类
     * @param <IF> 扩展接口类型
     * @return ExtensionLoader 实例
     * @throws IllegalArgumentException 如果参数为 null 或不是接口
     */
    @SuppressWarnings("unchecked")
    public static <IF> ExtensionLoader<IF> getLoader(Class<IF> extInterfaceType) {
        if (Objects.isNull(extInterfaceType)) {
            throw new IllegalArgumentException("扩展接口类不能为null");
        }

        if (!extInterfaceType.isInterface()) {
            throw new IllegalArgumentException("扩展接口类必须是接口类型: " + extInterfaceType.getName());
        }

        // 类型安全由调用方保证
        return (ExtensionLoader<IF>) LOADER_CACHE.computeIfAbsent(extInterfaceType, ExtensionLoader::new);
    }
}
