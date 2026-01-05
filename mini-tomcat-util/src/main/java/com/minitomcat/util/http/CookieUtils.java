package com.minitomcat.util.http;

import com.minitomcat.servlet.http.Cookie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cookie 工具类
 * 负责 Cookie 的解析和生成
 *
 * 知识点：
 * 1. Cookie 请求头格式：Cookie: name1=value1; name2=value2
 * 2. Set-Cookie 响应头格式：Set-Cookie: name=value; Path=/; MaxAge=3600
 * 3. Cookie 属性：Domain, Path, MaxAge, HttpOnly, Secure
 *
 * 面试要点：
 * - Cookie 的请求头和响应头格式
 * - Cookie 的编码问题
 * - Cookie 的安全属性
 *
 * @author Mini Tomcat
 */
public class CookieUtils {

    /**
     * Session ID Cookie 名称
     * 知识点：Tomcat 使用 JSESSIONID 作为 Session ID Cookie 的名称
     */
    public static final String SESSION_COOKIE_NAME = "JSESSIONID";

    /**
     * 解析 Cookie 请求头
     * 知识点：Cookie 请求头格式 "name1=value1; name2=value2; name3=value3"
     *
     * @param cookieHeader Cookie 请求头
     * @return Cookie 数组
     */
    public static Cookie[] parseCookies(String cookieHeader) {
        if (cookieHeader == null || cookieHeader.isEmpty()) {
            return new Cookie[0];
        }

        List<Cookie> cookies = new ArrayList<>();

        // 按分号分割多个 Cookie
        String[] parts = cookieHeader.split(";");

        for (String part : parts) {
            part = part.trim();
            if (part.isEmpty()) {
                continue;
            }

            // 分割 name=value
            int equalsIndex = part.indexOf('=');
            if (equalsIndex > 0) {
                String name = part.substring(0, equalsIndex).trim();
                String value = part.substring(equalsIndex + 1).trim();
                cookies.add(new Cookie(name, value));
            }
        }

        return cookies.toArray(new Cookie[0]);
    }

    /**
     * 将 Cookie 数组转换为 Map
     * 方便快速查找 Cookie
     *
     * @param cookies Cookie 数组
     * @return Cookie Map (name -> Cookie)
     */
    public static Map<String, Cookie> cookieArrayToMap(Cookie[] cookies) {
        Map<String, Cookie> cookieMap = new HashMap<>();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                cookieMap.put(cookie.getName(), cookie);
            }
        }
        return cookieMap;
    }

    /**
     * 从 Cookie 数组中获取指定名称的 Cookie
     *
     * @param cookies Cookie 数组
     * @param name Cookie 名称
     * @return Cookie 对象，不存在返回 null
     */
    public static Cookie getCookie(Cookie[] cookies, String name) {
        if (cookies == null || name == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie;
            }
        }

        return null;
    }

    /**
     * 生成 Set-Cookie 响应头
     * 知识点：Set-Cookie 响应头格式
     * 格式：Set-Cookie: name=value; Path=/; Domain=example.com; MaxAge=3600; HttpOnly; Secure
     *
     * @param cookie Cookie 对象
     * @return Set-Cookie 响应头字符串
     */
    public static String generateSetCookieHeader(Cookie cookie) {
        StringBuilder sb = new StringBuilder();

        // 1. name=value
        sb.append(cookie.getName()).append("=").append(cookie.getValue());

        // 2. Path
        if (cookie.getPath() != null) {
            sb.append("; Path=").append(cookie.getPath());
        }

        // 3. Domain
        if (cookie.getDomain() != null) {
            sb.append("; Domain=").append(cookie.getDomain());
        }

        // 4. MaxAge
        // 知识点：
        // - 正数：持久化 Cookie，指定存活时间（秒）
        // - 负数：会话 Cookie，浏览器关闭后删除
        // - 0：立即删除 Cookie
        if (cookie.getMaxAge() >= 0) {
            sb.append("; Max-Age=").append(cookie.getMaxAge());
        }

        // 5. HttpOnly
        // 知识点：HttpOnly 属性防止 JavaScript 访问 Cookie
        if (cookie.isHttpOnly()) {
            sb.append("; HttpOnly");
        }

        // 6. Secure
        // 知识点：Secure 属性要求 Cookie 仅在 HTTPS 连接中传输
        if (cookie.isSecure()) {
            sb.append("; Secure");
        }

        return sb.toString();
    }

    /**
     * 创建 Session Cookie
     * 知识点：JSESSIONID Cookie 用于跟踪 Session
     *
     * @param sessionId Session ID
     * @return JSESSIONID Cookie
     */
    public static Cookie createSessionCookie(String sessionId) {
        Cookie cookie = new Cookie(SESSION_COOKIE_NAME, sessionId);
        cookie.setPath("/");
        cookie.setHttpOnly(true);  // 防止 JavaScript 访问
        // MaxAge 为 -1 表示会话 Cookie，浏览器关闭后删除
        cookie.setMaxAge(-1);
        return cookie;
    }

    /**
     * 从 Cookie 数组中获取 Session ID
     *
     * @param cookies Cookie 数组
     * @return Session ID，不存在返回 null
     */
    public static String getSessionId(Cookie[] cookies) {
        Cookie sessionCookie = getCookie(cookies, SESSION_COOKIE_NAME);
        return sessionCookie != null ? sessionCookie.getValue() : null;
    }
}
