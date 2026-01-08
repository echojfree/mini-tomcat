package com.minitomcat.connector;

import com.minitomcat.servlet.http.Cookie;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpSession;
import com.minitomcat.session.SessionManager;
import com.minitomcat.util.http.CookieUtils;
import com.minitomcat.util.http.HttpRequest;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * HttpServletRequest 实现类
 * 适配器模式：将 HttpRequest 适配为 HttpServletRequest
 *
 * 知识点：
 * 1. 适配器模式（Adapter Pattern）
 * 2. 接口实现
 * 3. 对象组合
 *
 * @author Mini Tomcat
 */
public class HttpRequestAdapter implements HttpServletRequest {

    /**
     * 原始 HTTP 请求对象
     * 知识点：组合优于继承
     */
    private final HttpRequest httpRequest;

    /**
     * Socket 输入流
     */
    private final InputStream inputStream;

    /**
     * 请求属性（用于 Servlet 间传递数据）
     * 知识点：HashMap 用于存储属性
     */
    private final Map<String, Object> attributes;

    /**
     * 字符编码
     */
    private String characterEncoding = "UTF-8";

    /**
     * 构造函数
     *
     * @param httpRequest HTTP 请求对象
     * @param inputStream Socket 输入流
     */
    public HttpRequestAdapter(HttpRequest httpRequest, InputStream inputStream) {
        this.httpRequest = httpRequest;
        this.inputStream = inputStream;
        this.attributes = new HashMap<>();
    }

    // ==================== HttpServletRequest 方法 ====================

    @Override
    public String getMethod() {
        return httpRequest.getMethod();
    }

    @Override
    public String getRequestURI() {
        return httpRequest.getUri();
    }

    @Override
    public String getQueryString() {
        String uri = httpRequest.getUri();
        int index = uri.indexOf('?');
        return index != -1 ? uri.substring(index + 1) : null;
    }

    @Override
    public String getHeader(String name) {
        return httpRequest.getHeader(name);
    }

    @Override
    public HttpSession getSession() {
        return getSession(true);
    }

    @Override
    public HttpSession getSession(boolean create) {
        /**
         * 知识点：Session 获取流程
         * 1. 从 Cookie 中获取 JSESSIONID
         * 2. 根据 Session ID 从 SessionManager 获取 Session
         * 3. 如果 Session 不存在且 create=true，创建新 Session
         * 4. 如果创建了新 Session，需要通过 Response 设置 Cookie（在 Response 中处理）
         */

        // 1. 从 Cookie 中获取 Session ID
        String sessionId = CookieUtils.getSessionId(getCookies());

        // 2. 根据 Session ID 获取 Session
        SessionManager sessionManager = SessionManager.getInstance();
        HttpSession session = sessionManager.getSession(sessionId, create);

        return session;
    }

    @Override
    public Cookie[] getCookies() {
        /**
         * 知识点：Cookie 解析
         * 1. 从请求头中获取 Cookie 字符串
         * 2. 解析 Cookie 字符串为 Cookie 数组
         */
        String cookieHeader = httpRequest.getHeader("Cookie");
        return CookieUtils.parseCookies(cookieHeader);
    }

    // ==================== ServletRequest 方法 ====================

    @Override
    public String getParameter(String name) {
        return httpRequest.getParameter(name);
    }

    @Override
    public Enumeration<String> getParameterNames() {
        return Collections.enumeration(httpRequest.getParameters().keySet());
    }

    @Override
    public String[] getParameterValues(String name) {
        String value = httpRequest.getParameter(name);
        return value != null ? new String[]{value} : null;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> result = new HashMap<>();
        for (Map.Entry<String, String> entry : httpRequest.getParameters().entrySet()) {
            result.put(entry.getKey(), new String[]{entry.getValue()});
        }
        return result;
    }

    @Override
    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        return Collections.enumeration(attributes.keySet());
    }

    @Override
    public void setAttribute(String name, Object value) {
        if (value == null) {
            removeAttribute(name);
        } else {
            attributes.put(name, value);
        }
    }

    @Override
    public void removeAttribute(String name) {
        attributes.remove(name);
    }

    @Override
    public String getCharacterEncoding() {
        return characterEncoding;
    }

    @Override
    public void setCharacterEncoding(String encoding) {
        this.characterEncoding = encoding;
    }

    @Override
    public int getContentLength() {
        String contentLength = httpRequest.getHeader("Content-Length");
        if (contentLength != null) {
            try {
                return Integer.parseInt(contentLength);
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    @Override
    public String getContentType() {
        return httpRequest.getHeader("Content-Type");
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return inputStream;
    }

    @Override
    public String getProtocol() {
        return httpRequest.getProtocol();
    }

    @Override
    public String getScheme() {
        return "http";
    }

    @Override
    public String getServerName() {
        String host = httpRequest.getHeader("Host");
        if (host != null) {
            int index = host.indexOf(':');
            return index != -1 ? host.substring(0, index) : host;
        }
        return "localhost";
    }

    @Override
    public int getServerPort() {
        String host = httpRequest.getHeader("Host");
        if (host != null) {
            int index = host.indexOf(':');
            if (index != -1) {
                try {
                    return Integer.parseInt(host.substring(index + 1));
                } catch (NumberFormatException e) {
                    // ignore
                }
            }
        }
        return 8080;
    }


    @Override
    public String getRemoteAddr() {
        // 从 HttpRequest 获取远程地址（已在 HttpProcessor 中设置）
        String addr = httpRequest.getRemoteAddr();
        return addr != null ? addr : "127.0.0.1";
    }

    @Override
    public String getRemoteHost() {
        // 从 HttpRequest 获取远程主机名（已在 HttpProcessor 中设置）
        String host = httpRequest.getRemoteHost();
        return host != null ? host : "localhost";
    }
}
