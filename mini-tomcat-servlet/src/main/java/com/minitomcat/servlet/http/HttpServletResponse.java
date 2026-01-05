package com.minitomcat.servlet.http;

import com.minitomcat.servlet.ServletResponse;

import java.io.IOException;

/**
 * HttpServletResponse 接口
 * 扩展 ServletResponse，提供 HTTP 特定的方法
 *
 * 知识点：
 * 1. HTTP 响应状态码
 * 2. 响应头设置
 * 3. Cookie 添加
 * 4. 重定向
 *
 * @author Mini Tomcat
 */
public interface HttpServletResponse extends ServletResponse {

    // HTTP 状态码常量
    int SC_OK = 200;
    int SC_MOVED_PERMANENTLY = 301;
    int SC_FOUND = 302;
    int SC_NOT_MODIFIED = 304;
    int SC_BAD_REQUEST = 400;
    int SC_UNAUTHORIZED = 401;
    int SC_FORBIDDEN = 403;
    int SC_NOT_FOUND = 404;
    int SC_INTERNAL_SERVER_ERROR = 500;
    int SC_SERVICE_UNAVAILABLE = 503;

    /**
     * 设置响应状态码
     *
     * @param sc 状态码
     */
    void setStatus(int sc);

    /**
     * 发送错误响应
     *
     * @param sc 状态码
     * @param message 错误消息
     * @throws IOException I/O 异常
     */
    void sendError(int sc, String message) throws IOException;

    /**
     * 发送错误响应
     *
     * @param sc 状态码
     * @throws IOException I/O 异常
     */
    void sendError(int sc) throws IOException;

    /**
     * 发送重定向
     *
     * @param location 重定向位置
     * @throws IOException I/O 异常
     */
    void sendRedirect(String location) throws IOException;

    /**
     * 设置响应头
     *
     * @param name 头名称
     * @param value 头值
     */
    void setHeader(String name, String value);

    /**
     * 添加响应头
     *
     * @param name 头名称
     * @param value 头值
     */
    void addHeader(String name, String value);

    /**
     * 添加 Cookie
     *
     * @param cookie Cookie 对象
     */
    void addCookie(Cookie cookie);
}
