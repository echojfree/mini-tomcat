package com.minitomcat.connector;

import com.minitomcat.servlet.ServletConfig;
import com.minitomcat.servlet.ServletContext;

import java.util.*;

/**
 * ServletConfig 实现类
 * 封装 Servlet 配置信息
 *
 * 知识点：
 * 1. 配置数据管理
 * 2. Enumeration 迭代器
 * 3. 不可变 Map
 *
 * @author Mini Tomcat
 */
public class ServletConfigImpl implements ServletConfig {

    /**
     * Servlet 名称
     */
    private final String servletName;

    /**
     * ServletContext 引用
     */
    private final ServletContext servletContext;

    /**
     * 初始化参数
     * 知识点：使用 Map 存储配置参数
     */
    private final Map<String, String> initParameters;

    /**
     * 构造函数
     *
     * @param servletName Servlet 名称
     * @param servletContext ServletContext 对象
     */
    public ServletConfigImpl(String servletName, ServletContext servletContext) {
        this.servletName = servletName;
        this.servletContext = servletContext;
        this.initParameters = new HashMap<>();
    }

    /**
     * 构造函数（带初始化参数）
     *
     * @param servletName Servlet 名称
     * @param servletContext ServletContext 对象
     * @param initParameters 初始化参数
     */
    public ServletConfigImpl(String servletName, ServletContext servletContext,
                             Map<String, String> initParameters) {
        this.servletName = servletName;
        this.servletContext = servletContext;
        this.initParameters = new HashMap<>(initParameters);
    }

    @Override
    public String getServletName() {
        return servletName;
    }

    @Override
    public ServletContext getServletContext() {
        return servletContext;
    }

    @Override
    public String getInitParameter(String name) {
        return initParameters.get(name);
    }

    @Override
    public Enumeration<String> getInitParameterNames() {
        return Collections.enumeration(initParameters.keySet());
    }

    /**
     * 添加初始化参数
     *
     * @param name 参数名
     * @param value 参数值
     */
    public void addInitParameter(String name, String value) {
        initParameters.put(name, value);
    }
}
