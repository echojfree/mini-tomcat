package com.minitomcat.servlet;

import java.io.IOException;

/**
 * Filter 接口
 * 过滤器用于对请求和响应进行预处理和后处理
 *
 * 知识点：
 * 1. 责任链模式（Chain of Responsibility Pattern）
 * 2. Filter 生命周期：init → doFilter → destroy
 * 3. FilterChain 的作用
 *
 * 面试要点：
 * - Filter 和 Servlet 的区别
 * - Filter 的执行顺序
 * - FilterChain.doFilter() 的作用
 * - Filter 的典型应用场景（编码、日志、权限、性能监控）
 *
 * @author Mini Tomcat
 */
public interface Filter {

    /**
     * 初始化方法
     * 容器启动时调用，只调用一次
     *
     * 知识点：类似 Servlet 的 init 方法，用于资源初始化
     *
     * @param filterConfig 过滤器配置对象
     * @throws ServletException 初始化异常
     */
    void init(FilterConfig filterConfig) throws ServletException;

    /**
     * 过滤方法
     * 每次请求都会调用
     *
     * 知识点：
     * 1. 责任链模式的核心方法
     * 2. 调用 chain.doFilter() 将请求传递给下一个 Filter 或 Servlet
     * 3. 不调用 chain.doFilter() 可以中断请求
     *
     * 面试要点：
     * - doFilter 方法的执行流程
     * - 如何在 Filter 中修改请求和响应
     * - 如何实现请求拦截
     *
     * @param request  请求对象
     * @param response 响应对象
     * @param chain    过滤器链
     * @throws IOException      I/O 异常
     * @throws ServletException Servlet 异常
     */
    void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException;

    /**
     * 销毁方法
     * 容器关闭时调用，只调用一次
     *
     * 知识点：用于资源释放和清理工作
     */
    void destroy();
}
