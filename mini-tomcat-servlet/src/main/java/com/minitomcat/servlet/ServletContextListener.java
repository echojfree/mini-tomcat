package com.minitomcat.servlet;

import java.util.EventListener;

/**
 * ServletContextListener 接口
 * 用于监听 ServletContext 的创建和销毁事件
 *
 * 知识点：
 * 1. 观察者模式（Observer Pattern）
 * 2. 事件驱动编程
 * 3. 应用生命周期管理
 *
 * 面试要点：
 * - Listener 的作用和应用场景
 * - ServletContext 的生命周期
 * - 如何在应用启动时执行初始化代码
 * - Listener 的执行顺序
 *
 * 典型应用场景：
 * 1. 应用启动时加载配置文件
 * 2. 初始化数据库连接池
 * 3. 启动定时任务
 * 4. 加载缓存数据
 * 5. 注册全局资源
 *
 * @author Mini Tomcat
 */
public interface ServletContextListener extends EventListener {

    /**
     * ServletContext 初始化时调用
     * 知识点：在所有 Servlet 和 Filter 初始化之前调用
     *
     * 面试要点：
     * - 何时触发此方法
     * - 典型使用场景（资源初始化）
     * - 执行顺序（Listener → Filter → Servlet）
     *
     * @param sce ServletContext 事件对象
     */
    void contextInitialized(ServletContextEvent sce);

    /**
     * ServletContext 销毁时调用
     * 知识点：在所有 Servlet 和 Filter 销毁之后调用
     *
     * 面试要点：
     * - 何时触发此方法
     * - 典型使用场景（资源清理）
     * - 执行顺序（Servlet → Filter → Listener）
     *
     * @param sce ServletContext 事件对象
     */
    void contextDestroyed(ServletContextEvent sce);
}
