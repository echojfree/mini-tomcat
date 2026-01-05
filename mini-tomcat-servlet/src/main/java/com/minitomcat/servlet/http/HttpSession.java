package com.minitomcat.servlet.http;

import java.util.Enumeration;

/**
 * HttpSession 接口
 * 表示用户会话
 *
 * 知识点：
 * 1. Session 管理
 * 2. 会话属性存储
 * 3. 会话超时
 *
 * @author Mini Tomcat
 */
public interface HttpSession {

    /**
     * 获取 Session ID
     *
     * @return Session ID
     */
    String getId();

    /**
     * 获取创建时间
     *
     * @return 创建时间戳（毫秒）
     */
    long getCreationTime();

    /**
     * 获取最后访问时间
     *
     * @return 最后访问时间戳（毫秒）
     */
    long getLastAccessedTime();

    /**
     * 设置最大不活动时间间隔（秒）
     *
     * @param interval 时间间隔（秒）
     */
    void setMaxInactiveInterval(int interval);

    /**
     * 获取最大不活动时间间隔
     *
     * @return 时间间隔（秒）
     */
    int getMaxInactiveInterval();

    /**
     * 获取属性
     *
     * @param name 属性名
     * @return 属性值
     */
    Object getAttribute(String name);

    /**
     * 获取所有属性名称
     *
     * @return 属性名称枚举
     */
    Enumeration<String> getAttributeNames();

    /**
     * 设置属性
     *
     * @param name 属性名
     * @param value 属性值
     */
    void setAttribute(String name, Object value);

    /**
     * 移除属性
     *
     * @param name 属性名
     */
    void removeAttribute(String name);

    /**
     * 使 Session 无效
     */
    void invalidate();

    /**
     * 判断 Session 是否为新创建
     *
     * @return true 表示新创建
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
