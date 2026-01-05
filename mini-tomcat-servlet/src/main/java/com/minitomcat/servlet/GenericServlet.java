package com.minitomcat.servlet;

import java.io.IOException;
import java.util.Enumeration;

/**
 * GenericServlet 抽象类
 * 实现 Servlet 接口的通用方法，提供默认实现
 *
 * 知识点：
 * 1. 抽象类（Abstract Class）
 * 2. 模板方法模式
 * 3. ServletConfig 代理
 *
 * GenericServlet 作用：
 * - 提供 Servlet 接口的默认实现
 * - 简化 Servlet 开发
 * - 实现 ServletConfig 接口代理
 *
 * 面试要点：
 * - GenericServlet 是协议无关的，不限于 HTTP
 * - service() 方法是抽象的，子类必须实现
 * - 实现了 ServletConfig 接口，可以直接调用 getInitParameter() 等方法
 *
 * @author Mini Tomcat
 */
public abstract class GenericServlet implements Servlet, ServletConfig {

    /**
     * ServletConfig 对象
     * 知识点：组合模式，持有 ServletConfig 引用
     */
    private transient ServletConfig config;

    /**
     * 初始化方法
     * 保存 ServletConfig 并调用无参 init() 方法
     *
     * @param config ServletConfig 对象
     * @throws ServletException Servlet 异常
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        this.config = config;
        // 调用无参 init() 方法，供子类覆盖
        // 知识点：模板方法模式
        this.init();
    }

    /**
     * 无参 init() 方法
     * 子类可以覆盖此方法进行初始化
     * 优点：不需要调用 super.init(config)
     *
     * @throws ServletException Servlet 异常
     */
    public void init() throws ServletException {
        // 默认空实现
    }

    /**
     * 获取 ServletConfig
     *
     * @return ServletConfig 对象
     */
    @Override
    public ServletConfig getServletConfig() {
        return config;
    }

    /**
     * 抽象 service() 方法
     * 子类必须实现此方法来处理请求
     *
     * @param request 请求对象
     * @param response 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    @Override
    public abstract void service(ServletRequest request, ServletResponse response)
            throws ServletException, IOException;

    /**
     * 获取 Servlet 信息
     *
     * @return Servlet 信息
     */
    @Override
    public String getServletInfo() {
        return "GenericServlet";
    }

    /**
     * 销毁方法
     * 默认空实现，子类可以覆盖
     */
    @Override
    public void destroy() {
        // 默认空实现
    }

    // ==================== ServletConfig 方法代理 ====================
    // 知识点：代理模式，将 ServletConfig 方法委托给 config 对象

    /**
     * 获取 Servlet 名称
     *
     * @return Servlet 名称
     */
    @Override
    public String getServletName() {
        return config.getServletName();
    }

    /**
     * 获取 ServletContext
     *
     * @return ServletContext 对象
     */
    @Override
    public ServletContext getServletContext() {
        return config.getServletContext();
    }

    /**
     * 获取初始化参数
     *
     * @param name 参数名
     * @return 参数值
     */
    @Override
    public String getInitParameter(String name) {
        return config.getInitParameter(name);
    }

    /**
     * 获取所有初始化参数名称
     *
     * @return 参数名称枚举
     */
    @Override
    public Enumeration<String> getInitParameterNames() {
        return config.getInitParameterNames();
    }

    /**
     * 记录日志
     *
     * @param message 日志消息
     */
    public void log(String message) {
        getServletContext().log(getServletName() + ": " + message);
    }

    /**
     * 记录日志（带异常）
     *
     * @param message 日志消息
     * @param throwable 异常
     */
    public void log(String message, Throwable throwable) {
        getServletContext().log(getServletName() + ": " + message, throwable);
    }
}
