package com.minitomcat.container;

import com.minitomcat.servlet.FilterConfig;
import com.minitomcat.servlet.ServletContext;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * FilterConfig 实现类
 * 用于向 Filter 传递配置参数
 *
 * 知识点：
 * 1. Filter 配置管理
 * 2. 初始化参数的存储和获取
 * 3. ServletContext 的引用传递
 *
 * 面试要点：
 * - FilterConfig 的作用
 * - 初始化参数的来源（web.xml 或注解）
 * - 如何获取和使用初始化参数
 *
 * @author Mini Tomcat
 */
public class FilterConfigImpl implements FilterConfig {

    /**
     * Filter 名称
     */
    private final String filterName;

    /**
     * ServletContext
     */
    private final ServletContext servletContext;

    /**
     * 初始化参数
     * 知识点：使用 Map 存储 name-value 对
     */
    private final Map<String, String> initParameters;

    /**
     * 构造函数
     *
     * @param filterName     Filter 名称
     * @param servletContext ServletContext
     */
    public FilterConfigImpl(String filterName, ServletContext servletContext) {
        this(filterName, servletContext, new HashMap<>());
    }

    /**
     * 构造函数（带初始化参数）
     *
     * @param filterName     Filter 名称
     * @param servletContext ServletContext
     * @param initParameters 初始化参数
     */
    public FilterConfigImpl(String filterName, ServletContext servletContext,
                            Map<String, String> initParameters) {
        this.filterName = filterName;
        this.servletContext = servletContext;
        this.initParameters = new HashMap<>(initParameters);
    }

    @Override
    public String getFilterName() {
        return filterName;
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
     * 知识点：用于动态配置 Filter
     *
     * @param name  参数名
     * @param value 参数值
     */
    public void addInitParameter(String name, String value) {
        initParameters.put(name, value);
    }
}
