package com.minitomcat.config;

/**
 * Listener 定义
 * 用于描述 Listener 的配置信息
 *
 * 知识点：
 * 1. Listener 监听应用生命周期事件
 * 2. 常见 Listener：ServletContextListener、HttpSessionListener 等
 * 3. Listener 的初始化顺序最早（在 Filter 和 Servlet 之前）
 *
 * 面试要点：
 * - Listener 的分类和作用
 * - Listener 的配置方式：web.xml 或 @WebListener 注解
 * - Listener 的执行时机和顺序
 *
 * @author Mini Tomcat
 */
public class ListenerDef {

    /**
     * Listener 类名（全限定名）
     */
    private String listenerClass;

    public ListenerDef() {
    }

    public ListenerDef(String listenerClass) {
        this.listenerClass = listenerClass;
    }

    // Getters and Setters

    public String getListenerClass() {
        return listenerClass;
    }

    public void setListenerClass(String listenerClass) {
        this.listenerClass = listenerClass;
    }

    @Override
    public String toString() {
        return "ListenerDef{" +
                "listenerClass='" + listenerClass + '\'' +
                '}';
    }
}
