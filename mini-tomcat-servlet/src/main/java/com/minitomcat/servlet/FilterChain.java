package com.minitomcat.servlet;

import java.io.IOException;

/**
 * FilterChain 接口
 * 过滤器链，用于将请求传递给下一个 Filter 或最终的 Servlet
 *
 * 知识点：
 * 1. 责任链模式（Chain of Responsibility Pattern）
 * 2. Filter 链的执行顺序
 * 3. doFilter 方法的递归调用
 *
 * 面试要点：
 * - FilterChain 的作用
 * - Filter 链的执行流程（正向、反向）
 * - 如何实现 Filter 链
 * - Filter 的执行顺序由什么决定
 *
 * @author Mini Tomcat
 */
public interface FilterChain {

    /**
     * 执行过滤器链
     * 将请求传递给下一个 Filter 或 Servlet
     *
     * 知识点：
     * 1. 责任链模式的核心方法
     * 2. 递归调用实现链式处理
     * 3. 当所有 Filter 执行完后，最终调用 Servlet.service()
     *
     * 面试要点：
     * - doFilter 的执行流程
     * - Filter 的正向执行和反向执行
     * - 如何实现请求拦截
     *
     * 示例执行流程：
     * Filter1.doFilter() 前置处理
     *   → chain.doFilter()
     *     → Filter2.doFilter() 前置处理
     *       → chain.doFilter()
     *         → Servlet.service()
     *       ← Filter2.doFilter() 后置处理
     *   ← Filter1.doFilter() 后置处理
     *
     * @param request  请求对象
     * @param response 响应对象
     * @throws IOException      I/O 异常
     * @throws ServletException Servlet 异常
     */
    void doFilter(ServletRequest request, ServletResponse response)
            throws IOException, ServletException;
}
