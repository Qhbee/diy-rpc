package org.marshive.rpc.spi;

import lombok.extern.slf4j.Slf4j;

/**
 * SpiExample: ExtensionLoader 使用示例
 * 展示如何定义扩展接口、实现、配置和动态加载。
 *
 * @author Qhbee
 */
@Slf4j
public class SpiExample {
    /**
     * 步骤1：定义扩展接口
     */
    public interface MessageFormatter {
        String format(String message);
        String getType();
    }

    /**
     * 步骤2：实现A - JSON格式
     */
    public static class JsonFormatter implements MessageFormatter {
        @Override
        public String format(String message) {
            return "{\"message\": \"" + message + "\", \"type\": \"json\"}";
        }
        @Override
        public String getType() { return "json"; }
    }

    /**
     * 步骤2：实现B - XML格式
     */
    public static class XmlFormatter implements MessageFormatter {
        @Override
        public String format(String message) {
            return "<message type=\"xml\">" + message + "</message>";
        }
        @Override
        public String getType() { return "xml"; }
    }

    /**
     * 步骤2：实现C - 文本格式
     */
    public static class TextFormatter implements MessageFormatter {
        @Override
        public String format(String message) {
            return "TEXT: " + message;
        }
        @Override
        public String getType() { return "text"; }
    }

    public static void main(String[] args) {
        demonstrateExtensionLoader();
        demonstrateCaching();
    }

    /**
     * 演示 ExtensionLoader 工作流程
     */
    public static void demonstrateExtensionLoader() {
        log.info("\n=== ExtensionLoader 机制演示 ===");
        // 配置文件应为 META-INF/diy-rpc/org.marshive.rpc.spi.ExtensionLoaderExample$MessageFormatter
        // 内容示例：
        // json=org.marshive.rpc.spi.ExtensionLoaderExample$JsonFormatter
        // xml=org.marshive.rpc.spi.ExtensionLoaderExample$XmlFormatter
        // text=org.marshive.rpc.spi.ExtensionLoaderExample$TextFormatter

        ExtensionLoader<MessageFormatter> loader = ExtensionLoaderManager.getLoader(MessageFormatter.class);
        log.info("可用的格式化器: {}", loader.getAvailableExtensionNames());
        String testMessage = "Hello, Extension!";
        try {
            MessageFormatter jsonFormatter = loader.getInstance("json");
            log.info("JSON格式化结果: {}", jsonFormatter.format(testMessage));
            MessageFormatter xmlFormatter = loader.getInstance("xml");
            log.info("XML格式化结果: {}", xmlFormatter.format(testMessage));
            MessageFormatter textFormatter = loader.getInstance("text");
            log.info("文本格式化结果: {}", textFormatter.format(testMessage));
        } catch (Exception e) {
            log.error("加载扩展失败，请确保配置文件存在", e);
        }
    }

    /**
     * 演示 ExtensionLoader 缓存
     */
    public static void demonstrateCaching() {
        log.info("\n=== ExtensionLoader 缓存演示 ===");
        ExtensionLoader<MessageFormatter> loader = ExtensionLoaderManager.getLoader(MessageFormatter.class);
        MessageFormatter formatter1 = loader.getInstance("json");
        log.info("第一次获取的实例: {}", formatter1);
        MessageFormatter formatter2 = loader.getInstance("json");
        log.info("第二次获取的实例: {}", formatter2);
        log.info("是否为同一实例: {}", formatter1 == formatter2);
        loader.clearCache();
        MessageFormatter formatter3 = loader.getInstance("json");
        log.info("清除缓存后获取的实例: {}", formatter3);
        log.info("是否为同一实例: {}", formatter1 == formatter3);
    }
} 