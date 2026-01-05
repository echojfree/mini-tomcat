package com.minitomcat.connector;

import com.minitomcat.container.ServletContainer;
import com.minitomcat.servlet.ServletException;
import com.minitomcat.servlet.http.Cookie;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpServletResponse;
import com.minitomcat.servlet.http.HttpSession;
import com.minitomcat.util.http.CookieUtils;
import com.minitomcat.util.http.HttpRequest;
import com.minitomcat.util.http.HttpResponse;
import com.minitomcat.util.http.HttpResponseBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Servlet 请求处理器
 * 处理 Servlet 请求，桥接 HTTP 层和 Servlet 容器
 *
 * 知识点：
 * 1. 适配器模式（连接 HTTP 和 Servlet）
 * 2. 桥接模式
 * 3. 异常处理
 *
 * @author Mini Tomcat
 */
public class ServletRequestHandler implements RequestHandler {

    private static final Logger logger = LoggerFactory.getLogger(ServletRequestHandler.class);

    /**
     * Servlet 容器
     */
    private final ServletContainer servletContainer;

    /**
     * 静态资源处理器（作为后备）
     */
    private final StaticResourceHandler staticResourceHandler;

    /**
     * 构造函数
     *
     * @param servletContainer Servlet 容器
     * @param staticResourceHandler 静态资源处理器
     */
    public ServletRequestHandler(ServletContainer servletContainer,
                                  StaticResourceHandler staticResourceHandler) {
        this.servletContainer = servletContainer;
        this.staticResourceHandler = staticResourceHandler;
    }

    @Override
    public void handle(HttpRequest request, HttpResponse response) throws Exception {
        // 判断是否为 Servlet 请求
        // 简单判断：如果 URI 不是文件扩展名，则认为是 Servlet 请求
        String uri = request.getUri();

        boolean isServletRequest = isServletRequest(uri);

        if (isServletRequest) {
            handleServletRequest(request, response);
        } else {
            // 处理静态资源
            staticResourceHandler.handle(request, response);
        }
    }

    /**
     * 处理 Servlet 请求
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     */
    private void handleServletRequest(HttpRequest request, HttpResponse response) {
        InputStream inputStream = null;
        OutputStream outputStream = response.getOutputStream();

        try {
            // 注意：这里需要从 Socket 获取流，简化实现，暂时传 null
            // 在实际使用时，需要从 HttpProcessor 传递流对象

            // 如果 OutputStream 为 null (NIO 模式)，创建 ByteArrayOutputStream
            // 知识点：NIO 模式下需要先收集响应数据，再一次性写入 Channel
            java.io.ByteArrayOutputStream byteArrayOutputStream = null;
            if (outputStream == null) {
                byteArrayOutputStream = new java.io.ByteArrayOutputStream();
                outputStream = byteArrayOutputStream;
                // 设置到 response，以便后续获取
                response.setOutputStream(outputStream);
            }

            // 创建 Servlet 请求和响应适配器
            HttpServletRequest servletRequest = new HttpRequestAdapter(request, inputStream);
            HttpServletResponse servletResponse = new HttpResponseAdapter(response, outputStream);

            // 调用 Servlet 容器处理请求
            servletContainer.service(servletRequest, servletResponse);

            /**
             * 知识点：Session Cookie 自动设置
             * 1. 获取当前请求的 Session（如果有）
             * 2. 如果 Session 是新创建的，自动添加 JSESSIONID Cookie
             * 3. Cookie 通过 Set-Cookie 响应头发送给客户端
             */
            HttpSession session = servletRequest.getSession(false);
            if (session != null && session.isNew()) {
                // Session 是新创建的，添加 JSESSIONID Cookie
                Cookie sessionCookie = CookieUtils.createSessionCookie(session.getId());
                servletResponse.addCookie(sessionCookie);
                logger.debug("添加新 Session Cookie: {}", session.getId());
            }

            // 如果使用了 ByteArrayOutputStream，将数据设置到响应
            // 知识点：Servlet 通过 PrintWriter 写入的数据需要转换为 byte[]
            if (byteArrayOutputStream != null) {
                byteArrayOutputStream.flush();
                byte[] data = byteArrayOutputStream.toByteArray();
                if (data.length > 0) {
                    // 如果 Servlet 写入了数据，设置响应体
                    response.setBody(data);
                }
            }

        } catch (ServletException e) {
            logger.error("Servlet 处理异常", e);
            response.setStatusCode(500);
            response.setHeader("Content-Type", "text/html; charset=UTF-8");
            response.setBody("<html><body><h1>500 Internal Server Error</h1><p>" +
                    e.getMessage() + "</p></body></html>");
        } catch (IOException e) {
            logger.error("I/O 异常", e);
            response.setStatusCode(500);
            response.setBody("<html><body><h1>500 Internal Server Error</h1></body></html>");
        } catch (Exception e) {
            logger.error("未知异常", e);
            response.setStatusCode(500);
            response.setBody("<html><body><h1>500 Internal Server Error</h1></body></html>");
        }
    }

    /**
     * 判断是否为 Servlet 请求
     *
     * @param uri 请求 URI
     * @return true 表示 Servlet 请求
     */
    private boolean isServletRequest(String uri) {
        // 简单判断：如果有文件扩展名（.html、.css、.js 等），则认为是静态资源
        // 否则认为是 Servlet 请求

        if (uri.equals("/") || uri.isEmpty()) {
            return false; // 根路径返回静态首页
        }

        // 获取文件扩展名
        int lastDot = uri.lastIndexOf('.');
        int lastSlash = uri.lastIndexOf('/');

        // 如果有扩展名且在最后一个斜杠之后
        if (lastDot > lastSlash && lastDot > 0) {
            String extension = uri.substring(lastDot + 1).toLowerCase();
            // 常见静态资源扩展名
            return !("html".equals(extension) || "htm".equals(extension) ||
                    "css".equals(extension) || "js".equals(extension) ||
                    "jpg".equals(extension) || "jpeg".equals(extension) ||
                    "png".equals(extension) || "gif".equals(extension) ||
                    "ico".equals(extension) || "svg".equals(extension));
        }

        // 没有扩展名，认为是 Servlet 请求
        return true;
    }
}
