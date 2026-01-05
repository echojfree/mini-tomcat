package com.minitomcat.util.http;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

/**
 * HTTP 响应构建器
 * 负责将 HttpResponse 对象转换为 HTTP 协议格式并写入输出流
 *
 * 知识点：
 * 1. HTTP 响应协议格式
 * 2. I/O 流操作（OutputStream）
 * 3. 字符串拼接（StringBuilder）
 * 4. 字节流写入
 *
 * @author Mini Tomcat
 */
public class HttpResponseBuilder {

    /**
     * 构建并发送 HTTP 响应
     *
     * @param response HttpResponse 对象
     * @param outputStream Socket 输出流
     * @throws IOException I/O 异常
     */
    public static void build(HttpResponse response, OutputStream outputStream) throws IOException {
        // 1. 构建状态行
        // 格式：HTTP/1.1 200 OK
        StringBuilder responseBuilder = new StringBuilder();
        responseBuilder.append(response.getProtocol())
                .append(" ")
                .append(response.getStatusCode())
                .append(" ")
                .append(response.getStatusMessage())
                .append("\r\n");

        // 2. 构建响应头
        // 格式：Header-Name: Header-Value\r\n
        for (Map.Entry<String, String> entry : response.getHeaders().entrySet()) {
            responseBuilder.append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("\r\n");
        }

        // 3. 空行分隔响应头和响应体
        // 知识点：HTTP 协议规定响应头和响应体之间必须有一个空行
        responseBuilder.append("\r\n");

        // 4. 写入状态行和响应头
        outputStream.write(responseBuilder.toString().getBytes("UTF-8"));

        // 5. 写入响应体
        if (response.getBody() != null) {
            outputStream.write(response.getBody());
        }

        // 6. 刷新输出流，确保数据发送
        // 知识点：缓冲流需要手动 flush
        outputStream.flush();
    }

    /**
     * 构建 HTTP 响应字节数组（用于 NIO）
     * 知识点：将响应转换为 byte[]，供 ByteBuffer 使用
     *
     * @param response HttpResponse 对象
     * @return 响应字节数组
     * @throws IOException I/O 异常
     */
    public static byte[] buildBytes(HttpResponse response) throws IOException {
        // 1. 构建状态行
        StringBuilder responseBuilder = new StringBuilder();
        responseBuilder.append(response.getProtocol())
                .append(" ")
                .append(response.getStatusCode())
                .append(" ")
                .append(response.getStatusMessage())
                .append("\r\n");

        // 2. 构建响应头
        for (Map.Entry<String, String> entry : response.getHeaders().entrySet()) {
            responseBuilder.append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("\r\n");
        }

        // 3. 空行分隔响应头和响应体
        responseBuilder.append("\r\n");

        // 4. 合并状态行+响应头+响应体
        byte[] header = responseBuilder.toString().getBytes("UTF-8");
        byte[] body = response.getBody();

        if (body == null) {
            return header;
        }

        // 5. 合并 header 和 body
        byte[] result = new byte[header.length + body.length];
        System.arraycopy(header, 0, result, 0, header.length);
        System.arraycopy(body, 0, result, header.length, body.length);

        return result;
    }

    /**
     * 发送错误响应
     *
     * @param statusCode 错误状态码
     * @param message 错误消息
     * @param outputStream 输出流
     * @throws IOException I/O 异常
     */
    public static void sendError(int statusCode, String message, OutputStream outputStream) throws IOException {
        HttpResponse response = new HttpResponse();
        response.setStatusCode(statusCode);
        response.setHeader("Content-Type", "text/html; charset=UTF-8");

        // 构建简单的 HTML 错误页面
        String html = "<html><head><title>Error " + statusCode + "</title></head>" +
                "<body><h1>Error " + statusCode + "</h1><p>" + message + "</p>" +
                "<hr><i>Mini-Tomcat/1.0</i></body></html>";
        response.setBody(html);

        build(response, outputStream);
    }
}
