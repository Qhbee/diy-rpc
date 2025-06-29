package org.marshive.rpc.spi;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 扩展加载器（ExtensionLoader），统一管理所有可插拔实现（包括框架内置和用户自定义）。
 * 一个扩展接口对应一个扩展加载器。
 * <p>
 * 通过 SPI 机制，从 META-INF/diy-rpc/ 目录下加载扩展配置文件，格式为：extName=fully.qualified.ClassName。
 * 支持线程安全的懒加载和缓存。
 * <p>
 * 推荐用法：ExtensionLoaderManager.getLoader(接口.class).getInstance("名字")
 * <pre>
 *     ExtensionLoader<Interface> loader = ExtensionLoaderManager.getLoader(Interface.class);
 *     Interface interface = loader.getExtension("extName");
 * </pre>
 *
 * @param <IF> 扩展接口类型
 * @author Qhbee
 */
@Slf4j
public class ExtensionLoader<IF> {
    private static final String CONFIG_BASE_PATH = "META-INF/diy-rpc/";

    // 扩展接口类型
    private final Class<IF> extInterfaceType;
    // 扩展实现类缓存（名称->类）
    private final Map<String, Class<IF>> extImplClassCache = new ConcurrentHashMap<>();
    // 扩展实例缓存（名称->实例）
    private final Map<String, LazyHolder<IF>> extInstanceCache = new ConcurrentHashMap<>();

    // 该扩展配置文件路径
    private final String configFilePath;

    /* 类加载器 (ClassLoader) 在 Java 中有两个核心作用：
    1. 加载类字节码：将.class 文件加载到 JVM 中
    2. 定位资源文件：查找并加载 classpath 中的资源文件（例如 META-INF/pig-rpc/com.example.Service），
       因为配置文件通常位于类路径中（如 src/main/resources 目录）*/
    private final ClassLoader classLoader = ExtensionLoader.class.getClassLoader();


    /**
     * 构造函数，受保护，建议通过 ExtensionLoaderManager 获取实例
     * <pre>
     * 不用public，而是 protected 访问
     * 作为框架，不希望使用者直接 new ，而是希望通过 ExtensionLoaderManager 来获取
     * 但可以自己自定义扩展加载器，如：
     *     A. 扩展加载策略
     *        比如：想支持“按优先级”、“按条件”等特殊加载策略，而不是简单的 name -> class。
     *     B. 监控/埋点
     *        需要在加载、实例化、缓存等环节插入自定义监控、日志、事件通知等。
     *     C. 多环境/多ClassLoader隔离
     *        比如插件隔离、热部署、不同业务线隔离等，需要自定义 ClassLoader 逻辑。
     *     D. 支持自定义配置源
     *        比如从数据库、远程配置中心、网络等动态加载扩展实现，而不是只支持本地文件。
     *     E. 测试/Mock
     *        单元测试时希望 mock Loader 行为，或注入特殊实现
     * </pre>
     *
     * @param extInterfaceType 扩展接口类型
     */
    protected ExtensionLoader(Class<IF> extInterfaceType) {
        this.extInterfaceType = extInterfaceType;
        this.configFilePath = CONFIG_BASE_PATH + extInterfaceType.getName();
    }

    /**
     * 根据名称获取扩展实例（对象），懒加载，线程安全，单例。
     * 缓存有就 get ，没有就 create
     * 
     * @param extName 扩展名称（全类名）
     * @return 扩展实例
     * @throws IllegalArgumentException 如果扩展名称为空
     * @throws RuntimeException 如果扩展加载或实例化失败
     */
    public IF getInstance(String extName) {
        if (StrUtil.isBlank(extName)) {
            throw new IllegalArgumentException("扩展名称不能为空");
        }

        LazyHolder<IF> holder = extInstanceCache.computeIfAbsent(extName, name -> new LazyHolder<>());

        return holder.getOrCompute(() -> {
            try {
                return createInstance(extName);
            } catch (Exception e) {
                log.error("获取扩展实例失败: {}", extName, e);
                throw new RuntimeException("获取扩展实例失败: " + extName, e);
            }
        });
    }

    /**
     * 创建扩展实例（对象），反射实例化实现类。
     * 
     * @param extName 扩展名称（全类名）
     * @return 扩展实例
     */
    private IF createInstance(String extName) {
        // 确保配置已加载
        if (CollUtil.isEmpty(extImplClassCache)) {
            loadImplClasses();
        }

        // 获取扩展实现类
        Class<IF> extImplClass = extImplClassCache.get(extName);
        if (extImplClass == null) {
            throw new RuntimeException("未找到扩展实现: " + extName);
        }

        try {
            // 比直接 newInstance() 创建实例更安全
            IF instance = extImplClass.getDeclaredConstructor().newInstance();
            log.debug("成功创建扩展实例: {} -> {}", extName, extImplClass.getSimpleName());
            return instance;
        } catch (Exception e) {
            log.error("创建扩展实例失败: {}", extName, e);
            throw new RuntimeException("创建扩展实例失败: " + extName, e);
        }
    }

    /**
     * 加载该扩展的所有实现类：读取配置文件，解析并缓存实现类。
     * 
     * @throws RuntimeException 如果配置文件不存在或格式错误
     */
    private void loadImplClasses() {
        try {
            // 找到所有配置文件
            Enumeration<URL> configFilesUrls = findConfigFiles();

            // 遍历所有配置文件，一个文件一个URL，读取文件并加载扩展
            while (configFilesUrls.hasMoreElements()) {
                URL configFileUrl = configFilesUrls.nextElement();
                readConfigFileAndCacheImplClass(configFileUrl);
            }

            log.info("成功加载 {} 个扩展", extImplClassCache.size());
        } catch (IOException e) {
            log.error("加载扩展配置文件失败: {}", configFilePath, e);
            throw new RuntimeException("加载扩展配置文件失败: " + configFilePath, e);
        }
    }

    private Enumeration<URL> findConfigFiles() throws IOException {
        // 配置文件地址：META-INF/diy-rpc/扩展接口全类名
        String configPath = CONFIG_BASE_PATH + extInterfaceType.getName();

        // classLoader.getResources 是在 classpath 里找所有叫这个名字（META-INF/diy-rpc/xxx）的文件。
        /* 指定了全类名但还不唯一的原因：
        1. 多模块/多依赖：你的项目依赖了多个 jar，每个 jar 都可以包含自己的 META-INF/diy-rpc/xxx 文件。
        2. 主程序和依赖都能提供扩展：比如你写了一个扩展，第三方库也写了一个扩展，最终都会被 classLoader 找到。
        3. SPI 机制的设计：Java SPI 就是允许“多个实现并存”，每个实现都可以在自己的 jar 包里提供一个配置文件。*/
        Enumeration<URL> configFileUrls = classLoader.getResources(configPath);

        // Enumeration 是 Java 早期的迭代器接口，用于遍历集合中的元素。
        // 之后被 Iterator 取代，但在旧 API 和系统组件（如类加载器、Properties 文件）中仍被使用。
        if (!configFileUrls.hasMoreElements()) {
            log.warn("未找到扩展配置文件: {}", configPath);
            return Collections.emptyEnumeration();
        }

        return configFileUrls;
    }

    /**
     * 从URL读取扩展配置文件，解析并缓存实现类。
     * 
     * @param configFileUrl 某个配置文件的 URL
     * @throws IOException 如果读取失败
     */
    private void readConfigFileAndCacheImplClass(URL configFileUrl) throws IOException {
        log.debug("从 URL 读取配置文件: {}", configFileUrl);
        // 一行一行读文件
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(configFileUrl.openStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    Pair<String, Class<IF>> extConfig = parseConfigLine(line);
                    if (extConfig != null) {
                        // 缓存扩展实现类
                        extImplClassCache.put(extConfig.getKey(), extConfig.getValue());
                        log.debug("加载扩展: {} -> {}", extConfig.getKey(), extConfig.getValue().getSimpleName());
                    }
                } catch (Exception e) {
                    log.warn("解析配置文件第 {} 行失败: {}", lineNumber, line, e);
                }
            }
        }
    }

    /**
     * 解析配置文件中的一行
     * <p>
     * eg: extName=fully.qualified.ClassName
     * </p>
     * 
     * @param line 配置行
     * @return 扩展配置对（名->类），如果解析失败返回null
     * @throws ClassNotFoundException 如果类不存在
     */
    private Pair<String, Class<IF>> parseConfigLine(String line) throws ClassNotFoundException {
        line = line.trim();

        // 跳过空行和注释行
        if (StrUtil.isBlank(line) || line.startsWith("#")) {
            return null;
        }

        String[] parts = line.split("=", 2);
        if (parts.length != 2) {
            log.warn("配置文件格式错误: {}", line);
            return null;
        }

        // 扩展名 key
        String extName = parts[0].trim();
        // 全类名 value
        String className = parts[1].trim();

        if (StrUtil.isBlank(extName) || StrUtil.isBlank(className)) {
            log.warn("扩展名称或全类名为空: {}", line);
            return null;
        }

        // 加载 value 对应的类，并检查是否实现目标接口
        Class<?> clazz = classLoader.loadClass(className);
        if (!extInterfaceType.isAssignableFrom(clazz)) {
            log.warn("类 {} 未实现接口 {}", className, extInterfaceType.getName());
            return null;
        }
        @SuppressWarnings("unchecked")
        Class<IF> typedClass = (Class<IF>) clazz;
        return new Pair<>(extName, typedClass);
    }

    /**
     * 获取所有可用扩展名称。
     * @return 扩展名称集合
     */
    public Set<String> getAvailableExtensionNames() {
        if (CollUtil.isEmpty(extImplClassCache)) {
            loadImplClasses();
        }
        return extImplClassCache.keySet();
    }

    /**
     * 清除所有缓存（实现类和实例）。
     */
    public void clearCache() {
        extImplClassCache.clear();
        extInstanceCache.clear();
        log.debug("已清除扩展加载器缓存");
    }
}
