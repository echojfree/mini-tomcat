package com.minitomcat.servlet;

import java.util.Enumeration;

/**
 * ServletConfig 接口
 * 封装 Servlet 的配置信息
 *
 * 知识点：
 * 1. 配置模式
 * 2. 初始化参数管理
 * 3. Enumeration 迭代器
 *
 * ServletConfig 作用：
 * - 获取 Servlet 名称
 * - 获取 ServletContext
 * - 获取初始化参数
 *
 * @author Mini Tomcat
 */
public interface ServletConfig {

    /**
     * 获取 Servlet 名称
     *
     * @return Servlet 名称
     */
    String getServletName();

    /**
     * 获取 ServletContext
     *
     * @return ServletContext 对象
     */
    ServletContext getServletContext();

    /**
     * 获取初始化参数值
     *
     * @param name 参数名
     * @return 参数值，如果不存在返回 null
     */
    String getInitParameter(String name);

    /**
     * 获取所有初始化参数名称
     *
     * @return 参数名称枚举
     */
    Enumeration<String> getInitParameterNames();
}
