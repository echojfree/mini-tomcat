package com.minitomcat.util.http;

import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * HTTP 响应对象
 * 封装 HTTP 响应的所有信息：状态行、响应头、响应体
 *
 * 知识点：
 * 1. HTTP 响应结构
 * 2. 状态码含义（200、404、500 等）
 * 3. 响应头设置（Content-Type、Content-Length 等）
 *
 * @author Mini Tomcat
 */
public class HttpResponse {

    /**
     * HTTP 协议版本
     */
    private String protocol = "HTTP/1.1";

    /**
     * 响应状态码（200、404、500 等）
     */
    private int statusCode = 200;

    /**
     * 响应状态描述（OK、Not Found、Internal Server Error 等）
     */
    private String statusMessage = "OK";

    /**
     * 响应头集合
     */
    private Map<String, String> headers;

    /**
     * 响应体内容（字节数组）
     */
    private byte[] body;

    /**
     * 输出流（用于 Servlet 输出）
     * 知识点：在响应对象中保存输出流引用，方便 Servlet 写入数据
     */
    private OutputStream outputStream;

    /**
     * 构造函数
     */
    public HttpResponse() {
        this.headers = new HashMap<>();
        // 设置默认响应头
        setHeader("Server", "Mini-Tomcat/1.0");
        setHeader("Connection", "close");
    }

    // ==================== Getter and Setter ====================

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
        // 根据状态码设置描述
        this.statusMessage = getStatusMessageByCode(statusCode);
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public byte[] getBody() {
        return body;
    }

    public void setBody(byte[] body) {
        this.body = body;
        // 自动设置 Content-Length
        if (body != null) {
            setHeader("Content-Length", String.valueOf(body.length));
        }
    }

    /**
     * 设置响应体（字符串形式）
     * @param body 响应体字符串
     */
    public void setBody(String body) {
        if (body != null) {
            setBody(body.getBytes());
        }
    }

    /**
     * 设置响应头
     * @param name 头名称
     * @param value 头值
     */
    public void setHeader(String name, String value) {
        this.headers.put(name, value);
    }

    /**
     * 获取响应头
     * @param name 头名称
     * @return 头值
     */
    public String getHeader(String name) {
        return this.headers.get(name);
    }

    public OutputStream getOutputStream() {
        return outputStream;
    }

    public void setOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    /**
     * 根据状态码获取状态描述
     * 知识点：HTTP 状态码含义
     *
     * @param statusCode 状态码
     * @return 状态描述
     */
    private String getStatusMessageByCode(int statusCode) {
        switch (statusCode) {
            // 2xx 成功
            case 200:
                return "OK";
            case 201:
                return "Created";
            case 204:
                return "No Content";

            // 3xx 重定向
            case 301:
                return "Moved Permanently";
            case 302:
                return "Found";
            case 304:
                return "Not Modified";

            // 4xx 客户端错误
            case 400:
                return "Bad Request";
            case 403:
                return "Forbidden";
            case 404:
                return "Not Found";

            // 5xx 服务器错误
            case 500:
                return "Internal Server Error";
            case 502:
                return "Bad Gateway";
            case 503:
                return "Service Unavailable";

            default:
                return "Unknown";
        }
    }
}
