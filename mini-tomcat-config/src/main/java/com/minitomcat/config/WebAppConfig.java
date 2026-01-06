package com.minitomcat.config;

import java.util.ArrayList;
import java.util.List;

/**
 * Web 应用配置
 * 对应 web.xml 的完整配置信息
 *
 * 知识点：
 * 1. web.xml 是 Java Web 应用的部署描述符
 * 2. 配置组件的加载顺序：Listener → Filter → Servlet
 * 3. 配置信息的组织和管理
 *
 * 面试要点：
 * - web.xml 的作用和结构
 * - Servlet 3.0+ 注解可以替代 web.xml
 * - 配置优先级：注解 < web.xml < 编程式
 *
 * @author Mini Tomcat
 */
public class WebAppConfig {

    /**
     * 应用名称
     */
    private String displayName;

    /**
     * 欢迎页面列表
     * 知识点：按顺序查找，找到第一个存在的文件
     */
    private List<String> welcomeFiles = new ArrayList<>();

    /**
     * Listener 配置列表
     * 知识点：Listener 最先初始化
     */
    private List<ListenerDef> listeners = new ArrayList<>();

    /**
     * Filter 配置列表
     * 知识点：Filter 的执行顺序由配置顺序决定
     */
    private List<FilterDef> filters = new ArrayList<>();

    /**
     * Servlet 配置列表
     */
    private List<ServletDef> servlets = new ArrayList<>();

    /**
     * Session 超时时间（分钟）
     * 知识点：默认 30 分钟
     */
    private int sessionTimeout = 30;

    public WebAppConfig() {
        // 默认欢迎页面
        welcomeFiles.add("index.html");
        welcomeFiles.add("index.htm");
        welcomeFiles.add("index.jsp");
    }

    // Getters and Setters

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<String> getWelcomeFiles() {
        return welcomeFiles;
    }

    public void setWelcomeFiles(List<String> welcomeFiles) {
        this.welcomeFiles = welcomeFiles;
    }

    public void addWelcomeFile(String welcomeFile) {
        this.welcomeFiles.add(welcomeFile);
    }

    public List<ListenerDef> getListeners() {
        return listeners;
    }

    public void setListeners(List<ListenerDef> listeners) {
        this.listeners = listeners;
    }

    public void addListener(ListenerDef listener) {
        this.listeners.add(listener);
    }

    public List<FilterDef> getFilters() {
        return filters;
    }

    public void setFilters(List<FilterDef> filters) {
        this.filters = filters;
    }

    public void addFilter(FilterDef filter) {
        this.filters.add(filter);
    }

    public List<ServletDef> getServlets() {
        return servlets;
    }

    public void setServlets(List<ServletDef> servlets) {
        this.servlets = servlets;
    }

    public void addServlet(ServletDef servlet) {
        this.servlets.add(servlet);
    }

    public int getSessionTimeout() {
        return sessionTimeout;
    }

    public void setSessionTimeout(int sessionTimeout) {
        this.sessionTimeout = sessionTimeout;
    }

    @Override
    public String toString() {
        return "WebAppConfig{" +
                "displayName='" + displayName + '\'' +
                ", welcomeFiles=" + welcomeFiles +
                ", listeners=" + listeners.size() +
                ", filters=" + filters.size() +
                ", servlets=" + servlets.size() +
                ", sessionTimeout=" + sessionTimeout +
                '}';
    }
}
