package com.minitomcat.servlet;

import java.util.Enumeration;

/**
 * FilterConfig 接口
 * 过滤器配置对象，用于向 Filter 传递初始化参数
 *
 * 知识点：
 * 1. Filter 配置参数的获取
 * 2. ServletContext 的作用
 * 3. Filter 初始化参数的来源（web.xml 或注解）
 *
 * 面试要点：
 * - FilterConfig 的作用
 * - 如何获取 Filter 的初始化参数
 * - FilterConfig 和 ServletConfig 的区别
 *
 * @author Mini Tomcat
 */
public interface FilterConfig {

    /**
     * 获取 Filter 名称
     * 知识点：Filter 名称在 web.xml 或注解中配置
     *
     * @return Filter 名称
     */
    String getFilterName();

    /**
     * 获取 ServletContext
     * 知识点：通过 ServletContext 可以访问应用级别的资源和属性
     *
     * @return ServletContext 对象
     */
    ServletContext getServletContext();

    /**
     * 获取指定名称的初始化参数
     * 知识点：初始化参数用于配置 Filter 的行为
     *
     * @param name 参数名
     * @return 参数值，不存在返回 null
     */
    String getInitParameter(String name);

    /**
     * 获取所有初始化参数的名称
     * 知识点：用于遍历所有初始化参数
     *
     * @return 参数名称的枚举
     */
    Enumeration<String> getInitParameterNames();
}
