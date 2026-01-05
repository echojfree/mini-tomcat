package com.minitomcat.servlet.http;

/**
 * Cookie 类
 * 表示 HTTP Cookie
 *
 * 知识点：
 * 1. Cookie 属性
 * 2. Cookie 生命周期
 * 3. Cookie 域和路径
 *
 * @author Mini Tomcat
 */
public class Cookie {

    /**
     * Cookie 名称
     */
    private String name;

    /**
     * Cookie 值
     */
    private String value;

    /**
     * 过期时间（秒）
     * -1 表示浏览器关闭时删除
     */
    private int maxAge = -1;

    /**
     * 域
     */
    private String domain;

    /**
     * 路径
     */
    private String path = "/";

    /**
     * 是否只能通过 HTTPS 传输
     */
    private boolean secure = false;

    /**
     * 是否只能通过 HTTP 访问（不能通过 JavaScript 访问）
     */
    private boolean httpOnly = false;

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

    // ==================== Getter and Setter ====================

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(int maxAge) {
        this.maxAge = maxAge;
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

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    public boolean isHttpOnly() {
        return httpOnly;
    }

    public void setHttpOnly(boolean httpOnly) {
        this.httpOnly = httpOnly;
    }

    @Override
    public String toString() {
        return "Cookie{" +
                "name='" + name + '\'' +
                ", value='" + value + '\'' +
                ", maxAge=" + maxAge +
                ", path='" + path + '\'' +
                '}';
    }
}
