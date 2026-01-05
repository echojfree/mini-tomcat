package com.minitomcat.connector;

import com.minitomcat.servlet.http.Cookie;
import com.minitomcat.servlet.http.HttpServletResponse;
import com.minitomcat.util.http.HttpResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * HttpServletResponse 实现类
 * 适配器模式：将 HttpResponse 适配为 HttpServletResponse
 *
 * 知识点：
 * 1. 适配器模式
 * 2. PrintWriter 包装
 * 3. 字节流与字符流转换
 *
 * @author Mini Tomcat
 */
public class HttpResponseAdapter implements HttpServletResponse {

    /**
     * 原始 HTTP 响应对象
     */
    private final HttpResponse httpResponse;

    /**
     * PrintWriter（用于输出字符）
     */
    private PrintWriter writer;

    /**
     * 字符编码
     */
    private String characterEncoding = "UTF-8";

    /**
     * 是否已提交
     */
    private boolean committed = false;

    /**
     * 构造函数
     *
     * @param httpResponse HTTP 响应对象
     * @param outputStream Socket 输出流（废弃参数，为了兼容保留）
     */
    public HttpResponseAdapter(HttpResponse httpResponse, OutputStream outputStream) {
        this.httpResponse = httpResponse;
    }

    // ==================== HttpServletResponse 方法 ====================

    @Override
    public void setStatus(int sc) {
        httpResponse.setStatusCode(sc);
    }

    @Override
    public void sendError(int sc, String message) throws IOException {
        httpResponse.setStatusCode(sc);
        httpResponse.setHeader("Content-Type", "text/html; charset=UTF-8");

        String html = "<html><head><title>Error " + sc + "</title></head>" +
                "<body><h1>HTTP Error " + sc + "</h1><p>" + message + "</p>" +
                "<hr><i>Mini-Tomcat/1.0</i></body></html>";
        httpResponse.setBody(html);
        committed = true;
    }

    @Override
    public void sendError(int sc) throws IOException {
        sendError(sc, httpResponse.getStatusMessage());
    }

    @Override
    public void sendRedirect(String location) throws IOException {
        httpResponse.setStatusCode(SC_FOUND);
        httpResponse.setHeader("Location", location);
        committed = true;
    }

    @Override
    public void setHeader(String name, String value) {
        httpResponse.setHeader(name, value);
    }

    @Override
    public void addHeader(String name, String value) {
        // 简化实现，直接设置（不支持多值）
        httpResponse.setHeader(name, value);
    }

    @Override
    public void addCookie(Cookie cookie) {
        // TODO: 第五阶段实现 Cookie
        StringBuilder sb = new StringBuilder();
        sb.append(cookie.getName()).append("=").append(cookie.getValue());

        if (cookie.getMaxAge() >= 0) {
            sb.append("; Max-Age=").append(cookie.getMaxAge());
        }

        if (cookie.getPath() != null) {
            sb.append("; Path=").append(cookie.getPath());
        }

        if (cookie.getDomain() != null) {
            sb.append("; Domain=").append(cookie.getDomain());
        }

        if (cookie.isSecure()) {
            sb.append("; Secure");
        }

        if (cookie.isHttpOnly()) {
            sb.append("; HttpOnly");
        }

        addHeader("Set-Cookie", sb.toString());
    }

    // ==================== ServletResponse 方法 ====================

    @Override
    public String getCharacterEncoding() {
        return characterEncoding;
    }

    @Override
    public void setCharacterEncoding(String encoding) {
        this.characterEncoding = encoding;
    }

    @Override
    public String getContentType() {
        return httpResponse.getHeader("Content-Type");
    }

    @Override
    public void setContentType(String type) {
        httpResponse.setHeader("Content-Type", type);
    }

    @Override
    public void setContentLength(int length) {
        httpResponse.setHeader("Content-Length", String.valueOf(length));
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        if (writer != null) {
            throw new IllegalStateException("getWriter() has already been called");
        }
        return httpResponse.getOutputStream();
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (writer == null) {
            // Java 8 兼容写法：使用 OutputStreamWriter 包装 OutputStream
            // 知识点：PrintWriter(OutputStream, boolean, Charset) 构造函数在 Java 10 才引入
            // 从 httpResponse 获取输出流
            OutputStream out = httpResponse.getOutputStream();
            if (out == null) {
                throw new IllegalStateException("OutputStream is not available");
            }
            writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), false);
        }
        return writer;
    }

    @Override
    public void setBufferSize(int size) {
        // 简化实现，暂不支持缓冲区设置
    }

    @Override
    public int getBufferSize() {
        return 8192; // 默认 8KB
    }

    @Override
    public void flushBuffer() throws IOException {
        if (writer != null) {
            writer.flush();
        }
        OutputStream out = httpResponse.getOutputStream();
        if (out != null) {
            out.flush();
        }
        committed = true;
    }

    @Override
    public void reset() {
        if (committed) {
            throw new IllegalStateException("Response has already been committed");
        }
        httpResponse.getHeaders().clear();
        httpResponse.setStatusCode(200);
    }

    @Override
    public boolean isCommitted() {
        return committed;
    }

    /**
     * 获取底层 HttpResponse 对象
     *
     * @return HttpResponse 对象
     */
    public HttpResponse getHttpResponse() {
        return httpResponse;
    }
}
