package com.minitomcat.session;

import com.minitomcat.servlet.http.HttpSession;

import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HTTP Session 实现类
 * 线程安全的 Session 实现
 *
 * 知识点：
 * 1. UUID 生成 Session ID
 * 2. ConcurrentHashMap 存储属性（线程安全）
 * 3. volatile 保证可见性
 * 4. Session 生命周期管理
 *
 * 面试要点：
 * - 为什么使用 ConcurrentHashMap 而不是 HashMap
 * - volatile 关键字的作用
 * - Session 如何判断过期
 *
 * @author Mini Tomcat
 */
public class HttpSessionImpl implements HttpSession {

    /**
     * Session ID (唯一标识)
     * 知识点：UUID 保证全局唯一性
     */
    private final String id;

    /**
     * Session 创建时间
     */
    private final long creationTime;

    /**
     * 最后访问时间
     * 知识点：volatile 保证多线程可见性
     */
    private volatile long lastAccessedTime;

    /**
     * 最大不活动时间（秒）
     * 默认 30 分钟
     */
    private volatile int maxInactiveInterval = 30 * 60;

    /**
     * Session 属性存储
     * 知识点：ConcurrentHashMap 线程安全
     */
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    /**
     * Session 是否有效
     * 知识点：volatile 保证可见性，用于标记 Session 是否已失效
     */
    private volatile boolean valid = true;

    /**
     * Session 是否为新创建
     */
    private volatile boolean isNew = true;

    /**
     * 构造函数 - 创建新 Session
     */
    public HttpSessionImpl() {
        this.id = generateSessionId();
        this.creationTime = System.currentTimeMillis();
        this.lastAccessedTime = this.creationTime;
    }

    /**
     * 构造函数 - 从现有 ID 创建 Session
     * 用于 Session 恢复场景
     *
     * @param id Session ID
     */
    public HttpSessionImpl(String id) {
        this.id = id;
        this.creationTime = System.currentTimeMillis();
        this.lastAccessedTime = this.creationTime;
    }

    /**
     * 生成 Session ID
     * 知识点：UUID 随机生成，去掉短横线
     *
     * @return Session ID
     */
    private String generateSessionId() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public long getCreationTime() {
        checkValid();
        return creationTime;
    }

    @Override
    public long getLastAccessedTime() {
        checkValid();
        return lastAccessedTime;
    }

    /**
     * 更新最后访问时间
     * 知识点：每次请求都应该更新此时间，用于判断 Session 是否过期
     */
    public void access() {
        this.lastAccessedTime = System.currentTimeMillis();
        this.isNew = false;
    }

    @Override
    public void setMaxInactiveInterval(int interval) {
        this.maxInactiveInterval = interval;
    }

    @Override
    public int getMaxInactiveInterval() {
        return maxInactiveInterval;
    }

    @Override
    public Object getAttribute(String name) {
        checkValid();
        return attributes.get(name);
    }

    @Override
    public void setAttribute(String name, Object value) {
        checkValid();
        if (name == null) {
            throw new IllegalArgumentException("Attribute name cannot be null");
        }
        if (value == null) {
            removeAttribute(name);
        } else {
            attributes.put(name, value);
        }
    }

    @Override
    public void removeAttribute(String name) {
        checkValid();
        attributes.remove(name);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        checkValid();
        return Collections.enumeration(attributes.keySet());
    }

    @Override
    public void invalidate() {
        checkValid();
        valid = false;
        attributes.clear();
    }

    @Override
    public boolean isNew() {
        checkValid();
        return isNew;
    }

    @Override
    public boolean isValid() {
        return valid;
    }

    /**
     * 判断 Session 是否过期
     * 知识点：当前时间 - 最后访问时间 > 最大不活动时间
     *
     * @return true 表示过期
     */
    public boolean isExpired() {
        if (!valid) {
            return true;
        }

        if (maxInactiveInterval < 0) {
            // 负数表示永不过期
            return false;
        }

        long currentTime = System.currentTimeMillis();
        long inactiveTime = (currentTime - lastAccessedTime) / 1000;
        return inactiveTime > maxInactiveInterval;
    }

    /**
     * 检查 Session 是否有效
     * 知识点：调用 Session 方法前先检查有效性
     *
     * @throws IllegalStateException Session 已失效
     */
    private void checkValid() {
        if (!valid) {
            throw new IllegalStateException("Session has been invalidated");
        }
    }

    @Override
    public String toString() {
        return "HttpSession{" +
                "id='" + id + '\'' +
                ", creationTime=" + creationTime +
                ", lastAccessedTime=" + lastAccessedTime +
                ", maxInactiveInterval=" + maxInactiveInterval +
                ", valid=" + valid +
                ", isNew=" + isNew +
                ", attributes=" + attributes.size() +
                '}';
    }
}
