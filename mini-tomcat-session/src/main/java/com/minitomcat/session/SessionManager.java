package com.minitomcat.session;

import com.minitomcat.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Session 管理器
 * 负责 Session 的创建、获取、删除和过期清理
 *
 * 知识点：
 * 1. 单例模式（饿汉式）
 * 2. ConcurrentHashMap 存储 Session（线程安全）
 * 3. ScheduledExecutorService 定时任务
 * 4. Session 过期自动清理
 *
 * 面试要点：
 * - 单例模式的实现方式（饿汉式 vs 懒汉式）
 * - 为什么使用 ConcurrentHashMap
 * - ScheduledExecutorService vs Timer 的区别
 * - Session 清理策略
 *
 * @author Mini Tomcat
 */
public class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);

    /**
     * 单例实例
     * 知识点：饿汉式单例，类加载时即创建实例
     */
    private static final SessionManager INSTANCE = new SessionManager();

    /**
     * Session 存储
     * Key: Session ID
     * Value: HttpSession 对象
     * 知识点：ConcurrentHashMap 保证线程安全
     */
    private final Map<String, HttpSessionImpl> sessions = new ConcurrentHashMap<>();

    /**
     * 定时任务调度器
     * 知识点：用于定时清理过期 Session
     */
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    /**
     * Session 过期检查间隔（秒）
     * 默认每 60 秒检查一次
     */
    private static final int CLEANUP_INTERVAL = 60;

    /**
     * 私有构造函数（单例模式）
     * 启动定时清理任务
     */
    private SessionManager() {
        startCleanupTask();
        logger.info("SessionManager 初始化完成，启动定时清理任务（间隔: {} 秒）", CLEANUP_INTERVAL);
    }

    /**
     * 获取单例实例
     *
     * @return SessionManager 实例
     */
    public static SessionManager getInstance() {
        return INSTANCE;
    }

    /**
     * 创建新 Session
     * 知识点：生成 UUID 作为 Session ID
     *
     * @return 新的 HttpSession
     */
    public HttpSession createSession() {
        HttpSessionImpl session = new HttpSessionImpl();
        sessions.put(session.getId(), session);
        logger.debug("创建新 Session: {}", session.getId());
        return session;
    }

    /**
     * 根据 Session ID 获取 Session
     * 知识点：自动更新最后访问时间
     *
     * @param sessionId Session ID
     * @return HttpSession，不存在或已过期返回 null
     */
    public HttpSession getSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }

        HttpSessionImpl session = sessions.get(sessionId);
        if (session == null) {
            logger.debug("Session 不存在: {}", sessionId);
            return null;
        }

        // 检查是否过期
        if (session.isExpired()) {
            logger.debug("Session 已过期: {}", sessionId);
            removeSession(sessionId);
            return null;
        }

        // 更新最后访问时间
        session.access();
        return session;
    }

    /**
     * 根据 Session ID 获取 Session，如果不存在则创建
     * 知识点：getSession(true) 的实现逻辑
     *
     * @param sessionId Session ID
     * @param create 如果不存在是否创建
     * @return HttpSession
     */
    public HttpSession getSession(String sessionId, boolean create) {
        HttpSession session = getSession(sessionId);
        if (session == null && create) {
            return createSession();
        }
        return session;
    }

    /**
     * 移除 Session
     *
     * @param sessionId Session ID
     */
    public void removeSession(String sessionId) {
        HttpSessionImpl session = sessions.remove(sessionId);
        if (session != null) {
            session.invalidate();
            logger.debug("移除 Session: {}", sessionId);
        }
    }

    /**
     * 获取当前 Session 数量
     *
     * @return Session 数量
     */
    public int getSessionCount() {
        return sessions.size();
    }

    /**
     * 启动定时清理任务
     * 知识点：ScheduledExecutorService 定时任务
     * 面试要点：
     * - scheduleAtFixedRate 固定速率执行
     * - 初始延迟后每隔固定时间执行一次
     */
    private void startCleanupTask() {
        scheduler.scheduleAtFixedRate(
                this::cleanupExpiredSessions,
                CLEANUP_INTERVAL,  // 初始延迟
                CLEANUP_INTERVAL,  // 执行间隔
                TimeUnit.SECONDS
        );
    }

    /**
     * 清理过期 Session
     * 知识点：
     * 1. 遍历所有 Session
     * 2. 检查是否过期
     * 3. 移除过期 Session
     *
     * 面试要点：
     * - ConcurrentHashMap 遍历时的线程安全性
     * - 为什么可以在遍历时删除元素
     */
    private void cleanupExpiredSessions() {
        int expiredCount = 0;
        logger.debug("开始清理过期 Session，当前 Session 数量: {}", sessions.size());

        for (Map.Entry<String, HttpSessionImpl> entry : sessions.entrySet()) {
            HttpSessionImpl session = entry.getValue();
            if (session.isExpired()) {
                sessions.remove(entry.getKey());
                session.invalidate();
                expiredCount++;
                logger.debug("清理过期 Session: {}", entry.getKey());
            }
        }

        if (expiredCount > 0) {
            logger.info("清理完成，移除 {} 个过期 Session，剩余 {} 个", expiredCount, sessions.size());
        }
    }

    /**
     * 关闭 SessionManager
     * 知识点：优雅关闭，清理所有资源
     */
    public void shutdown() {
        logger.info("开始关闭 SessionManager...");

        // 停止定时任务
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // 清空所有 Session
        sessions.clear();
        logger.info("SessionManager 已关闭");
    }
}
