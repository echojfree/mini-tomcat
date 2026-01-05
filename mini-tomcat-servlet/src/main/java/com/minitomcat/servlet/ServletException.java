package com.minitomcat.servlet;

/**
 * Servlet 异常
 * Servlet 初始化或处理请求时抛出的异常
 *
 * 知识点：
 * 1. 自定义异常
 * 2. 异常继承体系
 * 3. 异常构造函数
 *
 * @author Mini Tomcat
 */
public class ServletException extends Exception {

    /**
     * 无参构造函数
     */
    public ServletException() {
        super();
    }

    /**
     * 带消息的构造函数
     *
     * @param message 异常消息
     */
    public ServletException(String message) {
        super(message);
    }

    /**
     * 带消息和原因的构造函数
     *
     * @param message 异常消息
     * @param cause 原因
     */
    public ServletException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 带原因的构造函数
     *
     * @param cause 原因
     */
    public ServletException(Throwable cause) {
        super(cause);
    }
}
