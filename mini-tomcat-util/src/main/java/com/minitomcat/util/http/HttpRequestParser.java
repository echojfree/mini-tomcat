package com.minitomcat.util.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/**
 * HTTP 请求解析器
 * 负责将输入流解析为 HttpRequest 对象
 *
 * 知识点：
 * 1. I/O 流操作（InputStream、BufferedReader）
 * 2. HTTP 协议解析（请求行、请求头、请求体）
 * 3. 字符串处理（split、trim、indexOf）
 * 4. URL 编码解码
 * 5. 异常处理
 *
 * @author Mini Tomcat
 */
public class HttpRequestParser {

    /**
     * 解析 HTTP 请求
     *
     * @param inputStream Socket 输入流
     * @return HttpRequest 对象
     * @throws IOException I/O 异常
     */
    public static HttpRequest parse(InputStream inputStream) throws IOException {
        HttpRequest request = new HttpRequest();

        // 使用 BufferedReader 包装输入流，提高读取效率
        // 知识点：装饰器模式，BufferedReader 装饰 InputStreamReader
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));

        // 1. 解析请求行（Request Line）
        // 格式：GET /index.html HTTP/1.1
        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IOException("Invalid HTTP request: empty request line");
        }
        parseRequestLine(requestLine, request);

        // 2. 解析请求头（Request Headers）
        // 格式：Host: localhost:8080
        parseHeaders(reader, request);

        // 3. 解析请求体（Request Body）
        // 只有 POST、PUT 等方法才有请求体
        if ("POST".equalsIgnoreCase(request.getMethod()) ||
            "PUT".equalsIgnoreCase(request.getMethod())) {
            parseBody(reader, request);
        }

        return request;
    }

    /**
     * 解析请求行
     * 格式：METHOD URI PROTOCOL
     * 示例：GET /index.html?name=test HTTP/1.1
     *
     * @param requestLine 请求行字符串
     * @param request HttpRequest 对象
     */
    private static void parseRequestLine(String requestLine, HttpRequest request) {
        // 按空格分割请求行
        // 知识点：字符串分割，正则表达式
        String[] parts = requestLine.split("\\s+");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid request line: " + requestLine);
        }

        // 设置请求方法
        request.setMethod(parts[0]);

        // 解析 URI 和查询参数
        String uriWithParams = parts[1];
        int queryIndex = uriWithParams.indexOf('?');
        if (queryIndex != -1) {
            // 有查询参数
            String uri = uriWithParams.substring(0, queryIndex);
            String queryString = uriWithParams.substring(queryIndex + 1);
            request.setUri(uri);
            parseQueryString(queryString, request);
        } else {
            // 无查询参数
            request.setUri(uriWithParams);
        }

        // 设置协议版本
        request.setProtocol(parts[2]);
    }

    /**
     * 解析查询字符串（Query String）
     * 格式：name=value&age=18&city=beijing
     *
     * @param queryString 查询字符串
     * @param request HttpRequest 对象
     */
    private static void parseQueryString(String queryString, HttpRequest request) {
        if (queryString == null || queryString.isEmpty()) {
            return;
        }

        // 按 & 分割参数
        String[] params = queryString.split("&");
        for (String param : params) {
            int eqIndex = param.indexOf('=');
            if (eqIndex != -1) {
                String name = param.substring(0, eqIndex);
                String value = param.substring(eqIndex + 1);

                // URL 解码
                // 知识点：URL 编码规范，%20 代表空格等
                try {
                    name = URLDecoder.decode(name, "UTF-8");
                    value = URLDecoder.decode(value, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    // UTF-8 是标准编码，不会出现此异常
                    e.printStackTrace();
                }

                request.addParameter(name, value);
            }
        }
    }

    /**
     * 解析请求头
     * 格式：Header-Name: Header-Value
     * 示例：
     *   Host: localhost:8080
     *   User-Agent: Mozilla/5.0
     *   Content-Length: 25
     *
     * @param reader BufferedReader
     * @param request HttpRequest 对象
     * @throws IOException I/O 异常
     */
    private static void parseHeaders(BufferedReader reader, HttpRequest request) throws IOException {
        String line;

        // 读取所有请求头，直到空行（\r\n）
        // 知识点：HTTP 协议规定请求头和请求体之间有一个空行
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            int colonIndex = line.indexOf(':');
            if (colonIndex != -1) {
                String headerName = line.substring(0, colonIndex).trim();
                String headerValue = line.substring(colonIndex + 1).trim();
                request.addHeader(headerName, headerValue);
            }
        }
    }

    /**
     * 解析请求体
     * 根据 Content-Length 读取指定长度的字节
     *
     * @param reader BufferedReader
     * @param request HttpRequest 对象
     * @throws IOException I/O 异常
     */
    private static void parseBody(BufferedReader reader, HttpRequest request) throws IOException {
        // 获取 Content-Length 头
        String contentLengthStr = request.getHeader("Content-Length");
        if (contentLengthStr == null || contentLengthStr.isEmpty()) {
            return;
        }

        try {
            int contentLength = Integer.parseInt(contentLengthStr);
            if (contentLength > 0) {
                // 读取指定长度的字符
                char[] bodyChars = new char[contentLength];
                int readCount = reader.read(bodyChars, 0, contentLength);

                if (readCount > 0) {
                    String body = new String(bodyChars, 0, readCount);
                    request.setBody(body);

                    // 如果是表单提交（application/x-www-form-urlencoded），解析参数
                    String contentType = request.getHeader("Content-Type");
                    if (contentType != null && contentType.contains("application/x-www-form-urlencoded")) {
                        parseQueryString(body, request);
                    }
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("Invalid Content-Length: " + contentLengthStr);
        }
    }
}
