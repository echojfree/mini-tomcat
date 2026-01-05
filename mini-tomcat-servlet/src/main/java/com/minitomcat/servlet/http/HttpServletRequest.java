package com.minitomcat.servlet.http;

import com.minitomcat.servlet.ServletRequest;

/**
 * HttpServletRequest 接口
 * 扩展 ServletRequest，提供 HTTP 特定的方法
 *
 * 知识点：
 * 1. 接口继承
 * 2. HTTP 协议特性
 * 3. Session 管理
 * 4. Cookie 处理
 *
 * @author Mini Tomcat
 */
public interface HttpServletRequest extends ServletRequest {

    /**
     * 获取请求方法
     *
     * @return 请求方法（GET、POST 等）
     */
    String getMethod();

    /**
     * 获取请求 URI
     *
     * @return 请求 URI
     */
    String getRequestURI();

    /**
     * 获取查询字符串
     *
     * @return 查询字符串
     */
    String getQueryString();

    /**
     * 获取请求头
     *
     * @param name 头名称
     * @return 头值
     */
    String getHeader(String name);

    /**
     * 获取 Session
     *
     * @return Session 对象
     */
    HttpSession getSession();

    /**
     * 获取 Session
     *
     * @param create 如果不存在是否创建
     * @return Session 对象
     */
    HttpSession getSession(boolean create);

    /**
     * 获取 Cookies
     *
     * @return Cookie 数组
     */
    Cookie[] getCookies();
}
