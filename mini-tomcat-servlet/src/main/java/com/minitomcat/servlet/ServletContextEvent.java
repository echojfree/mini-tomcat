package com.minitomcat.servlet;

import java.util.EventObject;

/**
 * ServletContextEvent 类
 * ServletContext 事件对象，用于在 Listener 中传递 ServletContext
 *
 * 知识点：
 * 1. 事件对象封装事件源
 * 2. 观察者模式中的事件对象
 * 3. ServletContext 的获取
 *
 * 面试要点：
 * - 事件对象的作用
 * - 如何从事件对象获取 ServletContext
 *
 * @author Mini Tomcat
 */
public class ServletContextEvent extends EventObject {

    /**
     * 构造函数
     *
     * @param source 事件源（ServletContext）
     */
    public ServletContextEvent(ServletContext source) {
        super(source);
    }

    /**
     * 获取 ServletContext
     * 知识点：通过事件对象获取应用上下文
     *
     * @return ServletContext 对象
     */
    public ServletContext getServletContext() {
        return (ServletContext) super.getSource();
    }
}
