package com.minitomcat.connector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

/**
 * 线程池工厂
 * 负责创建和管理线程池
 *
 * 知识点：
 * 1. ThreadPoolExecutor 七大参数
 * 2. 线程池工作原理
 * 3. 拒绝策略
 * 4. 线程工厂
 * 5. 优雅关闭
 *
 * 面试要点：
 * - 核心线程数 vs 最大线程数
 * - 任务队列选择（有界 vs 无界）
 * - 拒绝策略的应用场景
 * - keepAliveTime 的作用
 *
 * @author Mini Tomcat
 */
public class ThreadPoolFactory {

    private static final Logger logger = LoggerFactory.getLogger(ThreadPoolFactory.class);

    /**
     * 默认核心线程数
     * 知识点：通常设置为 CPU 核数的 2 倍（I/O 密集型）
     */
    private static final int DEFAULT_CORE_POOL_SIZE = Runtime.getRuntime().availableProcessors() * 2;

    /**
     * 默认最大线程数
     */
    private static final int DEFAULT_MAX_POOL_SIZE = DEFAULT_CORE_POOL_SIZE * 2;

    /**
     * 默认空闲线程存活时间（秒）
     */
    private static final long DEFAULT_KEEP_ALIVE_TIME = 60L;

    /**
     * 默认任务队列容量
     * 知识点：有界队列可以防止 OOM
     */
    private static final int DEFAULT_QUEUE_CAPACITY = 1000;

    /**
     * 创建 HTTP 请求处理线程池
     * 知识点：ThreadPoolExecutor 七大参数详解
     *
     * @return 线程池对象
     */
    public static ThreadPoolExecutor createHttpProcessorPool() {
        return createHttpProcessorPool(
                DEFAULT_CORE_POOL_SIZE,
                DEFAULT_MAX_POOL_SIZE,
                DEFAULT_KEEP_ALIVE_TIME,
                DEFAULT_QUEUE_CAPACITY
        );
    }

    /**
     * 创建自定义配置的 HTTP 请求处理线程池
     *
     * @param corePoolSize 核心线程数
     * @param maxPoolSize 最大线程数
     * @param keepAliveTime 空闲线程存活时间（秒）
     * @param queueCapacity 队列容量
     * @return 线程池对象
     */
    public static ThreadPoolExecutor createHttpProcessorPool(
            int corePoolSize,
            int maxPoolSize,
            long keepAliveTime,
            int queueCapacity) {

        logger.info("创建 HTTP 处理线程池:");
        logger.info("  核心线程数: {}", corePoolSize);
        logger.info("  最大线程数: {}", maxPoolSize);
        logger.info("  空闲存活时间: {}秒", keepAliveTime);
        logger.info("  队列容量: {}", queueCapacity);

        /**
         * ThreadPoolExecutor 七大参数：
         * 1. corePoolSize：核心线程数，始终保留的线程数
         * 2. maximumPoolSize：最大线程数，线程池允许创建的最大线程数
         * 3. keepAliveTime：空闲线程存活时间
         * 4. unit：时间单位
         * 5. workQueue：任务队列（BlockingQueue）
         * 6. threadFactory：线程工厂，用于创建线程
         * 7. handler：拒绝策略，队列满时的处理方式
         *
         * 工作流程：
         * 1. 提交任务 < corePoolSize：创建新线程执行
         * 2. corePoolSize <= 提交任务 < queue capacity：任务进入队列
         * 3. queue full && 线程数 < maxPoolSize：创建新线程执行
         * 4. 线程数 = maxPoolSize && queue full：执行拒绝策略
         */
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                // 知识点：使用有界队列防止 OOM
                new LinkedBlockingQueue<>(queueCapacity),
                // 自定义线程工厂
                new HttpProcessorThreadFactory(),
                // CallerRunsPolicy：由调用线程执行任务（降级策略）
                // 知识点：其他策略包括 AbortPolicy、DiscardPolicy、DiscardOldestPolicy
                new ThreadPoolExecutor.CallerRunsPolicy()
        );

        // 允许核心线程超时（优化资源使用）
        executor.allowCoreThreadTimeOut(false);

        return executor;
    }

    /**
     * 优雅关闭线程池
     * 知识点：shutdown vs shutdownNow
     *
     * @param executor 线程池
     * @param timeoutSeconds 等待超时时间（秒）
     */
    public static void gracefulShutdown(ThreadPoolExecutor executor, long timeoutSeconds) {
        if (executor == null || executor.isShutdown()) {
            return;
        }

        logger.info("开始关闭线程池...");

        // shutdown(): 不再接受新任务，但会执行完队列中的任务
        // shutdownNow(): 立即停止，返回未执行的任务列表
        executor.shutdown();

        try {
            // 等待任务执行完成
            if (!executor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                logger.warn("线程池未能在 {} 秒内完成任务，强制关闭", timeoutSeconds);
                executor.shutdownNow();

                // 再次等待
                if (!executor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                    logger.error("线程池无法正常关闭");
                }
            }
            logger.info("线程池已成功关闭");
        } catch (InterruptedException e) {
            logger.error("等待线程池关闭时被中断", e);
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 获取线程池状态信息
     *
     * @param executor 线程池
     * @return 状态信息字符串
     */
    public static String getPoolStatus(ThreadPoolExecutor executor) {
        return String.format(
                "线程池状态 [活跃线程: %d, 核心线程: %d, 最大线程: %d, 池大小: %d, 队列大小: %d/%d, 已完成任务: %d]",
                executor.getActiveCount(),
                executor.getCorePoolSize(),
                executor.getMaximumPoolSize(),
                executor.getPoolSize(),
                executor.getQueue().size(),
                executor.getQueue().size() + executor.getQueue().remainingCapacity(),
                executor.getCompletedTaskCount()
        );
    }

    /**
     * 自定义线程工厂
     * 知识点：为线程设置有意义的名称，便于调试和监控
     */
    private static class HttpProcessorThreadFactory implements ThreadFactory {
        private final ThreadGroup group;
        private final java.util.concurrent.atomic.AtomicInteger threadNumber = new java.util.concurrent.atomic.AtomicInteger(1);
        private final String namePrefix;

        HttpProcessorThreadFactory() {
            SecurityManager s = System.getSecurityManager();
            group = (s != null) ? s.getThreadGroup() : Thread.currentThread().getThreadGroup();
            namePrefix = "http-processor-";
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(group, r, namePrefix + threadNumber.getAndIncrement(), 0);
            // 设置为非守护线程
            if (t.isDaemon()) {
                t.setDaemon(false);
            }
            // 设置优先级
            if (t.getPriority() != Thread.NORM_PRIORITY) {
                t.setPriority(Thread.NORM_PRIORITY);
            }
            return t;
        }
    }
}
