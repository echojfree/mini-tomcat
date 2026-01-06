package com.minitomcat.config;

import java.util.HashMap;
import java.util.Map;

/**
 * Servlet 定义
 * 用于描述 Servlet 的配置信息
 *
 * 知识点：
 * 1. Servlet 配置的组成：name, class, url-pattern, init-params
 * 2. 配置来源：web.xml 或 @WebServlet 注解
 * 3. 初始化参数的存储和使用
 *
 * 面试要点：
 * - Servlet 配置的三种方式：web.xml、注解、编程式
 * - init-param 的作用和获取方式
 * - url-pattern 的匹配规则
 *
 * @author Mini Tomcat
 */
public class ServletDef {

    /**
     * Servlet 名称
     */
    private String servletName;

    /**
     * Servlet 类名（全限定名）
     */
    private String servletClass;

    /**
     * URL 映射模式列表
     * 知识点：一个 Servlet 可以映射多个 URL 模式
     */
    private String[] urlPatterns;

    /**
     * 初始化参数
     * 知识点：使用 Map 存储 name-value 对
     */
    private Map<String, String> initParams = new HashMap<>();

    /**
     * 加载顺序（load-on-startup）
     * 知识点：
     * - < 0：首次访问时加载
     * - >= 0：启动时加载，数值越小优先级越高
     */
    private int loadOnStartup = -1;

    public ServletDef() {
    }

    public ServletDef(String servletName, String servletClass, String... urlPatterns) {
        this.servletName = servletName;
        this.servletClass = servletClass;
        this.urlPatterns = urlPatterns;
    }

    // Getters and Setters

    public String getServletName() {
        return servletName;
    }

    public void setServletName(String servletName) {
        this.servletName = servletName;
    }

    public String getServletClass() {
        return servletClass;
    }

    public void setServletClass(String servletClass) {
        this.servletClass = servletClass;
    }

    public String[] getUrlPatterns() {
        return urlPatterns;
    }

    public void setUrlPatterns(String[] urlPatterns) {
        this.urlPatterns = urlPatterns;
    }

    public Map<String, String> getInitParams() {
        return initParams;
    }

    public void setInitParams(Map<String, String> initParams) {
        this.initParams = initParams;
    }

    public void addInitParam(String name, String value) {
        this.initParams.put(name, value);
    }

    public int getLoadOnStartup() {
        return loadOnStartup;
    }

    public void setLoadOnStartup(int loadOnStartup) {
        this.loadOnStartup = loadOnStartup;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ServletDef{");
        sb.append("servletName='").append(servletName).append('\'');
        sb.append(", servletClass='").append(servletClass).append('\'');
        sb.append(", urlPatterns=").append(java.util.Arrays.toString(urlPatterns));
        sb.append(", loadOnStartup=").append(loadOnStartup);
        sb.append('}');
        return sb.toString();
    }
}
