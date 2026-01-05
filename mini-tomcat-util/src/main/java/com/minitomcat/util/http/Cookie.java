package com.minitomcat.util.http;

/**
 * Cookie 类
 * 表示 HTTP Cookie
 *
 * 知识点：
 * 1. Cookie 基本属性（name, value, domain, path, maxAge）
 * 2. Cookie 的作用域
 * 3. Cookie 的生命周期
 *
 * 面试要点：
 * - Cookie vs Session 的区别
 * - Cookie 的存储位置（客户端浏览器）
 * - HttpOnly 属性的作用（防止 XSS 攻击）
 * - Secure 属性的作用（HTTPS 传输）
 * - SameSite 属性的作用（防止 CSRF 攻击）
 *
 * @author Mini Tomcat
 */
public class Cookie {

    /**
     * Cookie 名称
     */
    private final String name;

    /**
     * Cookie 值
     */
    private String value;

    /**
     * Cookie 域名
     * 知识点：指定 Cookie 可以在哪些域名下访问
     */
    private String domain;

    /**
     * Cookie 路径
     * 知识点：指定 Cookie 可以在哪些路径下访问
     */
    private String path = "/";

    /**
     * Cookie 最大存活时间（秒）
     * 知识点：
     * - 正数：持久化 Cookie，浏览器关闭后仍然保留
     * - 负数（默认 -1）：会话 Cookie，浏览器关闭后删除
     * - 0：立即删除 Cookie
     */
    private int maxAge = -1;

    /**
     * 是否仅 HTTP 传输
     * 知识点：HttpOnly Cookie 无法通过 JavaScript 访问，防止 XSS 攻击
     */
    private boolean httpOnly = false;

    /**
     * 是否仅 HTTPS 传输
     * 知识点：Secure Cookie 仅在 HTTPS 连接中传输
     */
    private boolean secure = false;

    /**
     * 构造函数
     *
     * @param name Cookie 名称
     * @param value Cookie 值
     */
    public Cookie(String name, String value) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Cookie name cannot be null or empty");
        }
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(int maxAge) {
        this.maxAge = maxAge;
    }

    public boolean isHttpOnly() {
        return httpOnly;
    }

    public void setHttpOnly(boolean httpOnly) {
        this.httpOnly = httpOnly;
    }

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    @Override
    public String toString() {
        return "Cookie{" +
                "name='" + name + '\'' +
                ", value='" + value + '\'' +
                ", domain='" + domain + '\'' +
                ", path='" + path + '\'' +
                ", maxAge=" + maxAge +
                ", httpOnly=" + httpOnly +
                ", secure=" + secure +
                '}';
    }
}
