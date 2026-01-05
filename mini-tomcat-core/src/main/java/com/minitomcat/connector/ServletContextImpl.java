package com.minitomcat.connector;

import com.minitomcat.servlet.ServletContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ServletContext 实现类
 * Web 应用的全局上下文
 *
 * 知识点：
 * 1. 单例模式（每个 Web 应用一个实例）
 * 2. ConcurrentHashMap（线程安全的 Map）
 * 3. 应用级别数据共享
 *
 * 面试要点：
 * - ServletContext 是应用级别的，所有 Servlet 共享
 * - 使用 ConcurrentHashMap 保证线程安全
 * - 可用于 Servlet 间数据共享
 *
 * @author Mini Tomcat
 */
public class ServletContextImpl implements ServletContext {

    private static final Logger logger = LoggerFactory.getLogger(ServletContextImpl.class);

    /**
     * 上下文路径
     */
    private final String contextPath;

    /**
     * 应用根目录
     */
    private final String basePath;

    /**
     * 应用属性
     * 知识点：ConcurrentHashMap 保证线程安全
     */
    private final Map<String, Object> attributes;

    /**
     * 构造函数
     *
     * @param contextPath 上下文路径
     * @param basePath 应用根目录
     */
    public ServletContextImpl(String contextPath, String basePath) {
        this.contextPath = contextPath;
        this.basePath = basePath;
        this.attributes = new ConcurrentHashMap<>();
    }

    @Override
    public String getContextPath() {
        return contextPath;
    }

    @Override
    public String getServerInfo() {
        return "Mini-Tomcat/1.0 (Java/1.8)";
    }

    @Override
    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        return Collections.enumeration(attributes.keySet());
    }

    @Override
    public void setAttribute(String name, Object value) {
        if (value == null) {
            removeAttribute(name);
        } else {
            attributes.put(name, value);
        }
    }

    @Override
    public void removeAttribute(String name) {
        attributes.remove(name);
    }

    @Override
    public void log(String message) {
        logger.info("[ServletContext] {}", message);
    }

    @Override
    public void log(String message, Throwable throwable) {
        logger.error("[ServletContext] " + message, throwable);
    }

    @Override
    public String getRealPath(String path) {
        if (path == null) {
            return null;
        }

        // 移除开头的斜杠
        if (path.startsWith("/")) {
            path = path.substring(1);
        }

        File file = new File(basePath, path);
        return file.getAbsolutePath();
    }

    /**
     * 获取应用根目录
     *
     * @return 应用根目录
     */
    public String getBasePath() {
        return basePath;
    }
}
