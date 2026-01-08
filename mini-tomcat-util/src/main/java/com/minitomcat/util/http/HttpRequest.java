package com.minitomcat.util.http;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP 请求对象
 * 封装 HTTP 请求的所有信息：请求行、请求头、请求体
 *
 * 知识点：
 * 1. HTTP 协议结构理解
 * 2. 面向对象封装
 * 3. 集合框架使用（HashMap）
 *
 * @author Mini Tomcat
 */
public class HttpRequest {

    /**
     * HTTP 请求方法（GET、POST、PUT、DELETE 等）
     */
    private String method;

    /**
     * 请求 URI（如 /index.html）
     */
    private String uri;

    /**
     * HTTP 协议版本（如 HTTP/1.1）
     */
    private String protocol;

    /**
     * 请求头集合（Key-Value 对）
     * 知识点：使用 HashMap 存储键值对，O(1) 查询效率
     */
    private Map<String, String> headers;

    /**
     * 请求参数集合（Query String 或 POST 表单数据）
     */
    private Map<String, String> parameters;

    /**
     * 请求体内容
     */
    private String body;

    /**
     * 远程客户端 IP 地址
     * 知识点：Socket.getRemoteSocketAddress()
     */
    private String remoteAddr;

    /**
     * 远程客户端主机名
     */
    private String remoteHost;

    /**
     * 构造函数
     */
    public HttpRequest() {
        this.headers = new HashMap<>();
        this.parameters = new HashMap<>();
    }

    // ==================== Getter and Setter ====================

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getRemoteAddr() {
        return remoteAddr;
    }

    public void setRemoteAddr(String remoteAddr) {
        this.remoteAddr = remoteAddr;
    }

    public String getRemoteHost() {
        return remoteHost;
    }

    public void setRemoteHost(String remoteHost) {
        this.remoteHost = remoteHost;
    }

    /**
     * 添加请求头
     * @param name 头名称
     * @param value 头值
     */
    public void addHeader(String name, String value) {
        this.headers.put(name, value);
    }

    /**
     * 获取请求头
     * @param name 头名称
     * @return 头值
     */
    public String getHeader(String name) {
        return this.headers.get(name);
    }

    /**
     * 添加请求参数
     * @param name 参数名
     * @param value 参数值
     */
    public void addParameter(String name, String value) {
        this.parameters.put(name, value);
    }

    /**
     * 获取请求参数
     * @param name 参数名
     * @return 参数值
     */
    public String getParameter(String name) {
        return this.parameters.get(name);
    }

    @Override
    public String toString() {
        return "HttpRequest{" +
                "method='" + method + '\'' +
                ", uri='" + uri + '\'' +
                ", protocol='" + protocol + '\'' +
                ", headers=" + headers +
                ", parameters=" + parameters +
                ", body='" + body + '\'' +
                ", remoteAddr='" + remoteAddr + '\'' +
                ", remoteHost='" + remoteHost + '\'' +
                '}';
    }
}
