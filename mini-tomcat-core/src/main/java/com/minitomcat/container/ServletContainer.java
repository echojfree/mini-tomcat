package com.minitomcat.container;

import com.minitomcat.connector.ServletContextImpl;
import com.minitomcat.servlet.*;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servlet 容器
 * 负责管理 Servlet、Filter、Listener 和 URL 映射
 *
 * 知识点：
 * 1. 容器模式
 * 2. URL 路由映射
 * 3. Servlet 生命周期管理
 * 4. Filter 责任链模式
 * 5. Listener 观察者模式
 * 6. 线程安全的容器设计
 *
 * 面试要点：
 * - 使用 ConcurrentHashMap 保证线程安全
 * - URL 映射支持精确匹配和通配符匹配
 * - Servlet 是单例的，容器负责管理其生命周期
 * - Filter 链的执行顺序
 * - Listener 的初始化时机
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
     * Filter 映射表
     * Key: Filter 名称
     * Value: Filter 实例
     * 知识点：Filter 也是单例的，由容器管理
     */
    private final Map<String, Filter> filters;

    /**
     * Filter URL 映射表
     * Key: URL 模式
     * Value: Filter 名称列表（有序）
     * 知识点：Filter 的执行顺序由注册顺序决定
     */
    private final Map<String, List<String>> filterUrlMappings;

    /**
     * Listener 列表
     * 知识点：Listener 按注册顺序执行
     */
    private final List<ServletContextListener> listeners;

    /**
     * 容器是否已初始化
     */
    private volatile boolean initialized = false;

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
        this.filters = new ConcurrentHashMap<>();
        this.filterUrlMappings = new HashMap<>();
        this.listeners = new ArrayList<>();
        logger.info("创建 Servlet 容器: contextPath={}, basePath={}", contextPath, basePath);
    }

    /**
     * 初始化容器
     * 知识点：
     * 1. 初始化 Listener（触发 contextInitialized 事件）
     * 2. 初始化 Filter
     * 3. 初始化 Servlet
     *
     * 面试要点：初始化顺序 Listener → Filter → Servlet
     */
    public void init() {
        if (initialized) {
            return;
        }

        logger.info("初始化 Servlet 容器");

        // 1. 触发 ServletContext 初始化事件
        // 知识点：Listener 最先初始化
        ServletContextEvent event = new ServletContextEvent(servletContext);
        for (ServletContextListener listener : listeners) {
            try {
                listener.contextInitialized(event);
                logger.info("Listener 初始化完成: {}", listener.getClass().getSimpleName());
            } catch (Exception e) {
                logger.error("Listener 初始化失败: " + listener.getClass().getSimpleName(), e);
            }
        }

        initialized = true;
        logger.info("Servlet 容器初始化完成");
    }

    /**
     * 注册 Filter
     * 知识点：Filter 的注册和初始化
     *
     * @param filterName  Filter 名称
     * @param filterClass Filter 类名
     * @param urlPatterns URL 模式列表
     */
    public void registerFilter(String filterName, String filterClass, String... urlPatterns) {
        try {
            // 1. 加载 Filter 类
            Class<?> clazz = Class.forName(filterClass);
            Filter filter = (Filter) clazz.newInstance();

            // 2. 创建 FilterConfig
            FilterConfig filterConfig = new FilterConfigImpl(filterName, servletContext);

            // 3. 初始化 Filter
            // 知识点：Filter 在注册时立即初始化
            filter.init(filterConfig);

            // 4. 保存 Filter 实例
            filters.put(filterName, filter);

            // 5. 注册 URL 映射
            // 知识点：一个 Filter 可以映射到多个 URL
            for (String urlPattern : urlPatterns) {
                List<String> filterNames = filterUrlMappings.computeIfAbsent(
                        urlPattern, k -> new ArrayList<>());
                filterNames.add(filterName);
            }

            logger.info("注册 Filter: {} -> {} ({})", String.join(", ", urlPatterns),
                    filterName, filterClass);

        } catch (Exception e) {
            logger.error("注册 Filter 失败: " + filterClass, e);
        }
    }

    /**
     * 注册 Listener
     * 知识点：Listener 的注册
     *
     * @param listenerClass Listener 类名
     */
    public void registerListener(String listenerClass) {
        try {
            // 1. 加载 Listener 类
            Class<?> clazz = Class.forName(listenerClass);
            Object listener = clazz.newInstance();

            // 2. 判断 Listener 类型并添加到列表
            // 知识点：支持多种 Listener 类型
            if (listener instanceof ServletContextListener) {
                listeners.add((ServletContextListener) listener);
                logger.info("注册 ServletContextListener: {}", listenerClass);
            }

        } catch (Exception e) {
            logger.error("注册 Listener 失败: " + listenerClass, e);
        }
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
     * 知识点：
     * 1. 查找匹配的 Filter 列表
     * 2. 创建 FilterChain
     * 3. 执行 Filter 链 → Servlet
     *
     * 面试要点：
     * - Filter 链的构建和执行流程
     * - Filter 的执行顺序
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    public void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String uri = request.getRequestURI();

        // 1. 查找匹配的 Servlet
        String servletName = findServletName(uri);

        if (servletName == null) {
            // 未找到匹配的 Servlet
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "No servlet found for URI: " + uri);
            return;
        }

        // 2. 获取 ServletWrapper
        ServletWrapper wrapper = servlets.get(servletName);
        if (wrapper == null) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Servlet not found: " + servletName);
            return;
        }

        // 3. 查找匹配的 Filter 列表
        // 知识点：一个请求可以匹配多个 Filter
        List<Filter> matchedFilters = findMatchedFilters(uri);

        // 4. 创建 FilterChain 并执行
        // 知识点：
        // - 如果有 Filter，通过 FilterChain 执行
        // - 如果没有 Filter，直接调用 Servlet
        if (matchedFilters.isEmpty()) {
            // 没有 Filter，直接调用 Servlet
            wrapper.service(request, response);
        } else {
            // 有 Filter，创建 FilterChain
            // 知识点：FilterChain 将 Filter 列表和 Servlet 包装在一起
            FilterChain chain = new FilterChainImpl(matchedFilters, wrapper.getServlet());

            // 执行 Filter 链
            // 知识点：chain.doFilter() 会依次执行所有 Filter，最后调用 Servlet
            chain.doFilter(request, response);
        }
    }

    /**
     * 查找匹配的 Filter 列表
     * 知识点：
     * 1. Filter 匹配规则与 Servlet 类似
     * 2. 一个请求可以匹配多个 Filter
     * 3. Filter 的执行顺序由注册顺序决定
     *
     * @param uri 请求 URI
     * @return 匹配的 Filter 列表（有序）
     */
    private List<Filter> findMatchedFilters(String uri) {
        List<Filter> matchedFilters = new ArrayList<>();

        // 遍历所有 Filter URL 映射
        for (Map.Entry<String, List<String>> entry : filterUrlMappings.entrySet()) {
            String pattern = entry.getKey();

            // 判断 URI 是否匹配该模式
            if (matchesPattern(uri, pattern)) {
                // 匹配成功，添加所有映射到该模式的 Filter
                for (String filterName : entry.getValue()) {
                    Filter filter = filters.get(filterName);
                    if (filter != null) {
                        matchedFilters.add(filter);
                    }
                }
            }
        }

        return matchedFilters;
    }

    /**
     * 判断 URI 是否匹配模式
     * 知识点：支持精确匹配、路径匹配、扩展名匹配、默认匹配
     *
     * @param uri     请求 URI
     * @param pattern URL 模式
     * @return true 表示匹配
     */
    private boolean matchesPattern(String uri, String pattern) {
        // 1. 精确匹配
        if (uri.equals(pattern)) {
            return true;
        }

        // 2. 路径匹配：/user/*
        if (pattern.endsWith("/*")) {
            String prefix = pattern.substring(0, pattern.length() - 2);
            return uri.startsWith(prefix);
        }

        // 3. 扩展名匹配：*.jsp
        if (pattern.startsWith("*.")) {
            String extension = pattern.substring(1);
            return uri.endsWith(extension);
        }

        // 4. 默认匹配：/*
        return pattern.equals("/*");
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
     * 知识点：
     * 1. 销毁 Servlet
     * 2. 销毁 Filter
     * 3. 触发 Listener 销毁事件
     *
     * 面试要点：销毁顺序 Servlet → Filter → Listener（与初始化相反）
     */
    public void destroy() {
        logger.info("销毁 Servlet 容器");

        // 1. 销毁所有 Servlet
        for (ServletWrapper wrapper : servlets.values()) {
            wrapper.destroy();
        }
        servlets.clear();
        urlMappings.clear();

        // 2. 销毁所有 Filter
        // 知识点：Filter 也需要调用 destroy 方法释放资源
        for (Map.Entry<String, Filter> entry : filters.entrySet()) {
            try {
                Filter filter = entry.getValue();
                filter.destroy();
                logger.info("Filter 销毁完成: {}", entry.getKey());
            } catch (Exception e) {
                logger.error("Filter 销毁失败: " + entry.getKey(), e);
            }
        }
        filters.clear();
        filterUrlMappings.clear();

        // 3. 触发 ServletContext 销毁事件
        // 知识点：Listener 最后销毁（与初始化顺序相反）
        ServletContextEvent event = new ServletContextEvent(servletContext);
        for (ServletContextListener listener : listeners) {
            try {
                listener.contextDestroyed(event);
                logger.info("Listener 销毁完成: {}", listener.getClass().getSimpleName());
            } catch (Exception e) {
                logger.error("Listener 销毁失败: " + listener.getClass().getSimpleName(), e);
            }
        }
        listeners.clear();

        initialized = false;
        logger.info("Servlet 容器销毁完成");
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
