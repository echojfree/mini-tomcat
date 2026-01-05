package com.minitomcat.servlet;

import java.io.IOException;

/**
 * Servlet 接口
 * 定义所有 Servlet 必须实现的方法
 *
 * 知识点：
 * 1. 接口设计（面向接口编程）
 * 2. Servlet 规范理解
 * 3. 生命周期方法
 *
 * Servlet 生命周期：
 * 1. init() - 初始化（服务器启动或首次访问时调用一次）
 * 2. service() - 处理请求（每次请求都会调用）
 * 3. destroy() - 销毁（服务器关闭时调用一次）
 *
 * 面试要点：
 * - Servlet 是单例的，多个请求共享同一个 Servlet 实例
 * - init() 方法只调用一次，用于初始化资源
 * - service() 方法处理每个请求，需要保证线程安全
 * - destroy() 方法用于释放资源
 *
 * @author Mini Tomcat
 */
public interface Servlet {

    /**
     * 初始化方法
     * 在 Servlet 实例创建后调用一次
     * 用于加载配置、初始化资源等
     *
     * @param config Servlet 配置对象
     * @throws ServletException Servlet 异常
     */
    void init(ServletConfig config) throws ServletException;

    /**
     * 获取 Servlet 配置
     *
     * @return ServletConfig 对象
     */
    ServletConfig getServletConfig();

    /**
     * 处理请求
     * 每次请求都会调用此方法
     * 需要保证线程安全
     *
     * @param request 请求对象
     * @param response 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    void service(ServletRequest request, ServletResponse response)
            throws ServletException, IOException;

    /**
     * 获取 Servlet 信息
     *
     * @return Servlet 信息字符串
     */
    String getServletInfo();

    /**
     * 销毁方法
     * 在 Servlet 被销毁前调用一次
     * 用于释放资源、关闭连接等
     */
    void destroy();
}
