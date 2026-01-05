package com.minitomcat.session;

import java.util.Enumeration;

/**
 * HTTP Session 接口
 * 用于跨多个请求存储用户信息
 *
 * 知识点：
 * 1. Session 会话跟踪机制
 * 2. Session ID 唯一标识
 * 3. Session 属性存储
 * 4. Session 生命周期管理
 * 5. Session 超时机制
 *
 * 面试要点：
 * - Session vs Cookie 的区别
 * - Session 如何实现会话跟踪 (JSESSIONID Cookie)
 * - Session 过期时间设置
 * - Session 存储方式 (内存、Redis、数据库)
 * - 分布式 Session 解决方案
 *
 * @author Mini Tomcat
 */
public interface HttpSession {

    /**
     * 获取 Session ID
     * 知识点：Session ID 通常是 UUID 或随机字符串
     *
     * @return Session 唯一标识符
     */
    String getId();

    /**
     * 获取 Session 创建时间
     *
     * @return 创建时间戳（毫秒）
     */
    long getCreationTime();

    /**
     * 获取最后访问时间
     * 知识点：用于判断 Session 是否过期
     *
     * @return 最后访问时间戳（毫秒）
     */
    long getLastAccessedTime();

    /**
     * 设置 Session 最大不活动时间（秒）
     * 知识点：超过此时间未访问，Session 将被销毁
     *
     * @param interval 最大不活动时间（秒），负数表示永不过期
     */
    void setMaxInactiveInterval(int interval);

    /**
     * 获取 Session 最大不活动时间（秒）
     *
     * @return 最大不活动时间（秒）
     */
    int getMaxInactiveInterval();

    /**
     * 获取 Session 属性
     * 知识点：Session 通过 key-value 存储数据
     *
     * @param name 属性名称
     * @return 属性值，不存在返回 null
     */
    Object getAttribute(String name);

    /**
     * 设置 Session 属性
     *
     * @param name 属性名称
     * @param value 属性值
     */
    void setAttribute(String name, Object value);

    /**
     * 移除 Session 属性
     *
     * @param name 属性名称
     */
    void removeAttribute(String name);

    /**
     * 获取所有属性名称
     *
     * @return 属性名称枚举
     */
    Enumeration<String> getAttributeNames();

    /**
     * 使 Session 失效
     * 知识点：主动销毁 Session，清空所有数据
     */
    void invalidate();

    /**
     * 判断 Session 是否为新创建
     *
     * @return true 表示新创建，false 表示已存在
     */
    boolean isNew();

    /**
     * 判断 Session 是否有效
     * 知识点：Session 可能因超时或主动 invalidate 而失效
     *
     * @return true 表示有效，false 表示已失效
     */
    boolean isValid();
}
