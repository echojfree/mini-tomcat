package com.minitomcat.servlet.http;

import com.minitomcat.servlet.GenericServlet;
import com.minitomcat.servlet.ServletException;
import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

import java.io.IOException;

/**
 * HttpServlet 抽象类
 * 扩展 GenericServlet，专门处理 HTTP 请求
 *
 * 知识点：
 * 1. HTTP 方法分派
 * 2. 模板方法模式
 * 3. 方法覆盖
 *
 * HttpServlet 核心功能：
 * - 根据 HTTP 方法（GET、POST 等）分派请求
 * - 提供 doGet、doPost 等方法供子类覆盖
 * - 简化 HTTP Servlet 开发
 *
 * 面试要点：
 * - HttpServlet 实现了 service() 方法，根据 HTTP 方法调用相应的 doXxx() 方法
 * - 子类通常只需要覆盖 doGet() 和/或 doPost() 方法
 * - doXxx() 方法默认返回 405 Method Not Allowed 错误
 *
 * @author Mini Tomcat
 */
public abstract class HttpServlet extends GenericServlet {

    /**
     * service() 方法
     * 将 ServletRequest 和 ServletResponse 转换为 HTTP 特定的类型
     * 然后调用重载的 service() 方法
     *
     * @param request 请求对象
     * @param response 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    @Override
    public void service(ServletRequest request, ServletResponse response)
            throws ServletException, IOException {

        // 类型转换
        // 知识点：向下转型（Downcasting）
        if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;

            // 调用 HTTP 特定的 service() 方法
            service(httpRequest, httpResponse);
        } else {
            throw new ServletException("Non-HTTP request or response");
        }
    }

    /**
     * HTTP 特定的 service() 方法
     * 根据 HTTP 方法分派请求到相应的 doXxx() 方法
     *
     * 知识点：
     * - 方法分派（Method Dispatch）
     * - 策略模式（根据请求方法选择处理策略）
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String method = request.getMethod();

        // 根据 HTTP 方法分派
        if ("GET".equals(method)) {
            doGet(request, response);
        } else if ("POST".equals(method)) {
            doPost(request, response);
        } else if ("PUT".equals(method)) {
            doPut(request, response);
        } else if ("DELETE".equals(method)) {
            doDelete(request, response);
        } else if ("HEAD".equals(method)) {
            doHead(request, response);
        } else if ("OPTIONS".equals(method)) {
            doOptions(request, response);
        } else if ("TRACE".equals(method)) {
            doTrace(request, response);
        } else {
            // 不支持的方法
            String message = "HTTP method " + method + " is not supported by this URL";
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, message);
        }
    }

    /**
     * 处理 GET 请求
     * 子类应该覆盖此方法
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String message = "HTTP GET method is not supported";
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, message);
    }

    /**
     * 处理 POST 请求
     * 子类应该覆盖此方法
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String message = "HTTP POST method is not supported";
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, message);
    }

    /**
     * 处理 PUT 请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String message = "HTTP PUT method is not supported";
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, message);
    }

    /**
     * 处理 DELETE 请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String message = "HTTP DELETE method is not supported";
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, message);
    }

    /**
     * 处理 HEAD 请求
     * 默认实现：调用 doGet() 但不返回响应体
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doHead(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // HEAD 请求只返回响应头，不返回响应体
        // 默认调用 doGet()，但响应体会被忽略
        doGet(request, response);
    }

    /**
     * 处理 OPTIONS 请求
     * 返回服务器支持的 HTTP 方法
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 返回支持的 HTTP 方法
        response.setHeader("Allow", "GET, POST, PUT, DELETE, HEAD, OPTIONS, TRACE");
        response.setStatus(HttpServletResponse.SC_OK);
    }

    /**
     * 处理 TRACE 请求
     * 将请求回显给客户端
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    protected void doTrace(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String message = "HTTP TRACE method is not supported";
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, message);
    }

    /**
     * 获取最后修改时间
     * 用于支持条件 GET 请求（If-Modified-Since）
     *
     * @param request HTTP 请求对象
     * @return 最后修改时间戳（毫秒），-1 表示未知
     */
    protected long getLastModified(HttpServletRequest request) {
        return -1;
    }
}
