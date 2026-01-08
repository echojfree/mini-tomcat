package com.minitomcat.connector;

import com.minitomcat.util.http.HttpRequest;
import com.minitomcat.util.http.HttpRequestParser;
import com.minitomcat.util.http.HttpResponse;
import com.minitomcat.util.http.HttpResponseBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

/**
 * HTTP 请求处理器
 * 负责处理单个 HTTP 请求：解析请求 → 处理业务 → 构建响应
 *
 * 知识点：
 * 1. Socket 通信基础
 * 2. I/O 流操作
 * 3. HTTP 协议处理流程
 * 4. 异常处理
 * 5. 日志记录（SLF4J）
 * 6. 接口设计（RequestHandler）
 *
 * @author Mini Tomcat
 */
public class HttpProcessor implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(HttpProcessor.class);

    /**
     * 客户端 Socket 连接
     */
    private final Socket socket;

    /**
     * 请求处理器（策略模式，将具体处理逻辑委托给外部实现）
     */
    private final RequestHandler requestHandler;

    /**
     * 构造函数
     *
     * @param socket 客户端 Socket
     * @param requestHandler 请求处理器
     */
    public HttpProcessor(Socket socket, RequestHandler requestHandler) {
        this.socket = socket;
        this.requestHandler = requestHandler;
    }

    /**
     * 运行方法（实现 Runnable 接口，支持多线程）
     * 知识点：多线程编程，Runnable 接口
     */
    @Override
    public void run() {
        InputStream inputStream = null;
        OutputStream outputStream = null;

        try {
            // 1. 获取输入输出流
            inputStream = socket.getInputStream();
            outputStream = socket.getOutputStream();

            // 2. 解析 HTTP 请求
            logger.debug("开始解析 HTTP 请求...");
            HttpRequest request = HttpRequestParser.parse(inputStream);
            logger.info("收到请求: {} {}", request.getMethod(), request.getUri());
// 2.1 设置远程地址信息（从 Socket 获取）            // 知识点：Socket.getInetAddress() 获取远程客户端地址            request.setRemoteAddr(socket.getInetAddress().getHostAddress());            request.setRemoteHost(socket.getInetAddress().getHostName());

            // 3. 创建响应对象并设置输出流
            // 知识点：将输出流保存到响应对象中，供 Servlet 使用
            HttpResponse response = new HttpResponse();
            response.setOutputStream(outputStream);

            // 4. 调用请求处理器处理业务逻辑
            requestHandler.handle(request, response);

            // 5. 构建并发送 HTTP 响应
            logger.debug("发送响应: {} {}", response.getStatusCode(), response.getStatusMessage());
            HttpResponseBuilder.build(response, outputStream);

        } catch (IOException e) {
            logger.error("处理 HTTP 请求时发生 I/O 异常", e);
            // 尝试发送 500 错误响应
            try {
                if (outputStream != null) {
                    HttpResponseBuilder.sendError(500, "Internal Server Error: " + e.getMessage(), outputStream);
                }
            } catch (IOException ex) {
                logger.error("发送错误响应失败", ex);
            }
        } catch (Exception e) {
            logger.error("处理 HTTP 请求时发生未知异常", e);
            try {
                if (outputStream != null) {
                    HttpResponseBuilder.sendError(500, "Internal Server Error", outputStream);
                }
            } catch (IOException ex) {
                logger.error("发送错误响应失败", ex);
            }
        } finally {
            // 6. 关闭连接
            // 知识点：资源管理，finally 块确保资源释放
            closeQuietly(inputStream);
            closeQuietly(outputStream);
            closeQuietly(socket);
            logger.debug("连接已关闭");
        }
    }

    /**
     * 静默关闭资源（不抛出异常）
     * 知识点：异常处理最佳实践
     *
     * @param closeable 可关闭的资源
     */
    private void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                logger.warn("关闭资源时发生异常", e);
            }
        }
    }
}
