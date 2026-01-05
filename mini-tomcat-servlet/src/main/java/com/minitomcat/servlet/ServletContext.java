package com.minitomcat.servlet;

import java.util.Enumeration;

/**
 * ServletContext 接口
 * Web 应用的全局上下文，所有 Servlet 共享
 *
 * 知识点：
 * 1. 单例模式（每个 Web 应用一个 ServletContext）
 * 2. 全局数据共享
 * 3. 应用级别属性管理
 *
 * ServletContext 作用：
 * - 获取 Web 应用信息
 * - 全局属性存储（application scope）
 * - 获取资源路径
 * - 日志记录
 *
 * 面试要点：
 * - ServletContext 是应用级别的，所有 Servlet 共享
 * - 可以用来实现 Servlet 间的数据共享
 * - 线程不安全，需要同步处理
 *
 * @author Mini Tomcat
 */
public interface ServletContext {

    /**
     * 获取上下文路径
     *
     * @return 上下文路径（如 /myapp）
     */
    String getContextPath();

    /**
     * 获取 Servlet 容器名称和版本
     *
     * @return 服务器信息
     */
    String getServerInfo();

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
     * 记录日志
     *
     * @param message 日志消息
     */
    void log(String message);

    /**
     * 记录日志（带异常）
     *
     * @param message 日志消息
     * @param throwable 异常
     */
    void log(String message, Throwable throwable);

    /**
     * 获取真实路径
     *
     * @param path 相对路径
     * @return 真实路径
     */
    String getRealPath(String path);
}
