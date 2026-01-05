package com.minitomcat.container;

import com.minitomcat.connector.ServletContextImpl;
import com.minitomcat.servlet.ServletContext;
import com.minitomcat.servlet.ServletException;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servlet 容器
 * 负责管理 Servlet 和 URL 映射
 *
 * 知识点：
 * 1. 容器模式
 * 2. URL 路由映射
 * 3. Servlet 生命周期管理
 * 4. 线程安全的容器设计
 *
 * 面试要点：
 * - 使用 ConcurrentHashMap 保证线程安全
 * - URL 映射支持精确匹配和通配符匹配
 * - Servlet 是单例的，容器负责管理其生命周期
 *
 * @author Mini Tomcat
 */
public class ServletContainer {

    private static final Logger logger = LoggerFactory.getLogger(ServletContainer.class);

    /**
     * ServletContext 上下文
     */
    private final ServletContext servletContext;

    /**
     * Servlet 映射表
     * Key: Servlet 名称
     * Value: ServletWrapper
     * 知识点：ConcurrentHashMap 线程安全
     */
    private final Map<String, ServletWrapper> servlets;

    /**
     * URL 映射表
     * Key: URL 模式（如 /hello、/user/*）
     * Value: Servlet 名称
     */
    private final Map<String, String> urlMappings;

    /**
     * 构造函数
     *
     * @param contextPath 上下文路径
     * @param basePath 应用根目录
     */
    public ServletContainer(String contextPath, String basePath) {
        this.servletContext = new ServletContextImpl(contextPath, basePath);
        this.servlets = new ConcurrentHashMap<>();
        this.urlMappings = new HashMap<>();
        logger.info("创建 Servlet 容器: contextPath={}, basePath={}", contextPath, basePath);
    }

    /**
     * 注册 Servlet
     *
     * @param servletName Servlet 名称
     * @param servletClass Servlet 类名
     * @param urlPattern URL 模式
     */
    public void registerServlet(String servletName, String servletClass, String urlPattern) {
        // 创建 ServletWrapper
        ServletWrapper wrapper = new ServletWrapper(servletName, servletClass, servletContext);
        servlets.put(servletName, wrapper);

        // 注册 URL 映射
        urlMappings.put(urlPattern, servletName);

        logger.info("注册 Servlet: {} -> {} ({})", urlPattern, servletName, servletClass);
    }

    /**
     * 处理请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    public void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String uri = request.getRequestURI();

        // 查找匹配的 Servlet
        String servletName = findServletName(uri);

        if (servletName == null) {
            // 未找到匹配的 Servlet
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "No servlet found for URI: " + uri);
            return;
        }

        // 获取 ServletWrapper
        ServletWrapper wrapper = servlets.get(servletName);
        if (wrapper == null) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Servlet not found: " + servletName);
            return;
        }

        // 调用 Servlet 处理请求
        wrapper.service(request, response);
    }

    /**
     * 查找匹配的 Servlet 名称
     * 知识点：URL 匹配算法
     *
     * 匹配规则：
     * 1. 精确匹配：/hello
     * 2. 路径匹配：/user/*
     * 3. 扩展名匹配：*.jsp
     * 4. 默认匹配：/
     *
     * @param uri 请求 URI
     * @return Servlet 名称，未找到返回 null
     */
    private String findServletName(String uri) {
        // 1. 精确匹配
        if (urlMappings.containsKey(uri)) {
            return urlMappings.get(uri);
        }

        // 2. 路径匹配（最长匹配）
        String longestMatch = null;
        String longestPattern = null;

        for (Map.Entry<String, String> entry : urlMappings.entrySet()) {
            String pattern = entry.getKey();

            // 路径匹配：/user/*
            if (pattern.endsWith("/*")) {
                String prefix = pattern.substring(0, pattern.length() - 2);
                if (uri.startsWith(prefix)) {
                    if (longestPattern == null || prefix.length() > longestPattern.length()) {
                        longestMatch = entry.getValue();
                        longestPattern = prefix;
                    }
                }
            }

            // 扩展名匹配：*.jsp
            if (pattern.startsWith("*.")) {
                String extension = pattern.substring(1);
                if (uri.endsWith(extension)) {
                    return entry.getValue();
                }
            }
        }

        if (longestMatch != null) {
            return longestMatch;
        }

        // 3. 默认匹配
        return urlMappings.get("/");
    }

    /**
     * 销毁容器
     * 知识点：资源释放，生命周期管理
     */
    public void destroy() {
        logger.info("销毁 Servlet 容器");
        for (ServletWrapper wrapper : servlets.values()) {
            wrapper.destroy();
        }
        servlets.clear();
        urlMappings.clear();
    }

    /**
     * 获取 ServletContext
     *
     * @return ServletContext 对象
     */
    public ServletContext getServletContext() {
        return servletContext;
    }
}
