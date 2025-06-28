package org.marshive.rpc.util;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.*;

/**
 * 线程池工具类，提供线程池的创建和管理功能
 * 
 * 特性：
 * 1. 线程池缓存：相同名称的线程池只会创建一次
 * 2. 自动配置：根据CPU核心数自动配置线程池大小
 * 3. 拒绝策略：支持自定义拒绝策略
 * 4. 优雅关闭：提供统一的关闭方法
 * 
 * @author Qhbee
 */
@Slf4j
public final class ThreadPoolUtil {
    private static final Map<String, ExecutorService> THREAD_POOL_CACHE = new ConcurrentHashMap<>();
    private static final int CPU_NUM = Runtime.getRuntime().availableProcessors();
    private static final int CPU_INTENSIVE_NUM = CPU_NUM + 1;
    private static final int IO_INTENSIVE_NUM = CPU_NUM * 2;
    private static final int DEFAULT_KEEP_ALIVE_TIME = 60;
    private static final int DEFAULT_QUEUE_SIZE = 128;

    // 为了向后兼容，保留原有的方法名
    @Deprecated
    public static ExecutorService createCpuIntensiveThreadPool(String poolName) {
        return getOrCreateCpuIntensiveThreadPool(poolName);
    }

    /**
     * 获取或创建CPU密集型线程池
     */
    public static ExecutorService getOrCreateCpuIntensiveThreadPool(String poolName) {
        return getOrCreateThreadPool(CPU_INTENSIVE_NUM, poolName);
    }

    @Deprecated
    public static ExecutorService createIoIntensiveThreadPool(String poolName) {
        return getOrCreateIoIntensiveThreadPool(poolName);
    }

    /**
     * 获取或创建IO密集型线程池
     */
    public static ExecutorService getOrCreateIoIntensiveThreadPool(String poolName) {
        return getOrCreateThreadPool(IO_INTENSIVE_NUM, poolName);
    }

    @Deprecated
    public static ExecutorService createThreadPool(
            int corePoolSize,
            String poolName
    ) {
        return getOrCreateThreadPool(corePoolSize, poolName);
    }

    /**
     * 获取或创建线程池（使用默认配置）
     */
    public static ExecutorService getOrCreateThreadPool(
            int corePoolSize,
            String poolName
    ) {
        return getOrCreateThreadPool(corePoolSize, corePoolSize, poolName);
    }

    /**
     * 获取或创建线程池（指定核心线程数和最大线程数）
     */
    public static ExecutorService getOrCreateThreadPool(
            int corePoolSize,
            int maxPoolSize,
            String poolName
    ) {
        return getOrCreateThreadPool(corePoolSize, maxPoolSize, DEFAULT_KEEP_ALIVE_TIME, DEFAULT_QUEUE_SIZE, poolName);
    }


    /**
     * 获取或创建线程池（完整配置）
     */
    public static ExecutorService getOrCreateThreadPool(
            int corePoolSize,
            int maxPoolSize,
            long keepAliveTime,
            int queueSize,
            String poolName
    ) {
        return getOrCreateThreadPool(corePoolSize, maxPoolSize, keepAliveTime, queueSize, poolName, false);
    }

    /**
     * 获取或创建线程池（完整配置，包含守护线程选项）
     */
    public static ExecutorService getOrCreateThreadPool(
            int corePoolSize,
            int maxPoolSize,
            long keepAliveTime,
            int queueSize,
            String poolName,
            boolean isDaemon
    ) {
        return getOrCreateThreadPool(corePoolSize, maxPoolSize, keepAliveTime, queueSize, poolName, isDaemon, new ThreadPoolExecutor.CallerRunsPolicy());
    }

    /**
     * 获取或创建线程池（完整配置，包含拒绝策略）
     */
    public static ExecutorService getOrCreateThreadPool(
            int corePoolSize,
            int maxPoolSize,
            long keepAliveTime,
            int queueSize,
            String poolName,
            boolean isDaemon,
            RejectedExecutionHandler rejectedExecutionHandler
    ) {
        return THREAD_POOL_CACHE.computeIfAbsent(poolName, k -> {
            ExecutorService executorService = new ThreadPoolExecutor(
                    corePoolSize,
                maxPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueSize),
                createThreadFactory(poolName, isDaemon),
                rejectedExecutionHandler
            );

            log.debug("创建线程池: {} (核心线程数: {}, 最大线程数: {}, 队列大小: {})",
                poolName, corePoolSize, maxPoolSize, queueSize);

            return executorService;
        });
    }

    /**
     * 获取已存在的线程池，如果不存在则返回null
     */
    public static ExecutorService getThreadPool(String poolName) {
        return THREAD_POOL_CACHE.get(poolName);
    }

    /**
     * 创建线程工厂
     */
    public static ThreadFactory createThreadFactory(String poolName) {
        return createThreadFactory(poolName, false);
    }

    /**
     * 创建线程工厂（指定是否为守护线程）
     */
    public static ThreadFactory createThreadFactory(String poolName, boolean isDaemon) {
        ThreadFactoryBuilder threadFactoryBuilder = ThreadFactoryBuilder.create()
            .setDaemon(isDaemon);

        if (StrUtil.isBlank(poolName)) {
            return threadFactoryBuilder.build();
        }

        return threadFactoryBuilder.setNamePrefix(poolName)
            .build();
    }

    /**
     * 关闭所有线程池
     */
    public static void shutdownAll() {
        THREAD_POOL_CACHE.entrySet().parallelStream()
            .forEach(entry -> {
                String poolName = entry.getKey();
                ExecutorService executorService = entry.getValue();

                executorService.shutdown();
                log.info("线程池 [{}] 开始停止...", poolName);

                try {
                    if (executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                        log.info("线程池 [{}] 已停止", poolName);
                    } else {
                        log.info("线程池 [{}] 10s内未停止，强制停止", poolName);
                        executorService.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    log.error("线程池 [{}] 停止异常", poolName);
                    executorService.shutdownNow();
                }
            });
    }
}
