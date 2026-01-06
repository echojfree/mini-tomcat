package com.minitomcat.container;

import com.minitomcat.connector.ServletConfigImpl;
import com.minitomcat.servlet.Servlet;
import com.minitomcat.servlet.ServletConfig;
import com.minitomcat.servlet.ServletContext;
import com.minitomcat.servlet.ServletException;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * ServletWrapper 类
 * 封装 Servlet 实例，管理其生命周期
 *
 * 知识点：
 * 1. 单例模式（Servlet 是单例的）
 * 2. 延迟初始化（Lazy Initialization）
 * 3. 反射机制（动态加载 Servlet 类）
 * 4. 生命周期管理（init、service、destroy）
 * 5. 线程安全
 *
 * 面试要点：
 * - Servlet 是单例的，多个请求共享同一个实例
 * - init() 方法只调用一次，需要同步
 * - service() 方法需要保证线程安全
 * - destroy() 方法在服务器关闭时调用
 *
 * @author Mini Tomcat
 */
public class ServletWrapper {

    private static final Logger logger = LoggerFactory.getLogger(ServletWrapper.class);

    /**
     * Servlet 名称
     */
    private final String servletName;

    /**
     * Servlet 类名
     */
    private final String servletClass;

    /**
     * Servlet 实例
     * 知识点：volatile 保证可见性
     */
    private volatile Servlet servlet;

    /**
     * ServletConfig 配置
     */
    private ServletConfig servletConfig;

    /**
     * ServletContext 上下文
     */
    private final ServletContext servletContext;

    /**
     * 是否已初始化
     */
    private volatile boolean initialized = false;

    /**
     * 初始化锁
     * 知识点：双重检查锁定（Double-Check Locking）
     */
    private final Object initLock = new Object();

    /**
     * 构造函数
     *
     * @param servletName Servlet 名称
     * @param servletClass Servlet 类名
     * @param servletContext ServletContext 对象
     */
    public ServletWrapper(String servletName, String servletClass, ServletContext servletContext) {
        this.servletName = servletName;
        this.servletClass = servletClass;
        this.servletContext = servletContext;
    }

    /**
     * 初始化 Servlet
     * 知识点：延迟初始化 + 双重检查锁定
     *
     * @throws ServletException Servlet 异常
     */
    private void initServlet() throws ServletException {
        // 第一次检查（无锁）
        if (initialized) {
            return;
        }

        // 加锁
        synchronized (initLock) {
            // 第二次检查（有锁）
            // 知识点：防止多线程重复初始化
            if (initialized) {
                return;
            }

            try {
                logger.info("初始化 Servlet: {}", servletName);

                // 使用反射加载 Servlet 类
                // 知识点：反射机制（Class.forName、newInstance）
                Class<?> clazz = Class.forName(servletClass);
                servlet = (Servlet) clazz.newInstance();

                // 创建 ServletConfig
                servletConfig = new ServletConfigImpl(servletName, servletContext);

                // 调用 init() 方法
                servlet.init(servletConfig);

                initialized = true;
                logger.info("Servlet 初始化成功: {}", servletName);

            } catch (ClassNotFoundException e) {
                throw new ServletException("Servlet 类未找到: " + servletClass, e);
            } catch (InstantiationException e) {
                throw new ServletException("无法实例化 Servlet: " + servletClass, e);
            } catch (IllegalAccessException e) {
                throw new ServletException("无法访问 Servlet 构造函数: " + servletClass, e);
            } catch (ClassCastException e) {
                throw new ServletException("类不是 Servlet: " + servletClass, e);
            }
        }
    }

    /**
     * 处理请求
     * 知识点：线程安全的服务方法
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    public void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 确保 Servlet 已初始化
        if (!initialized) {
            initServlet();
        }

        // 调用 Servlet 的 service() 方法
        // 知识点：service() 方法是线程安全的，多个线程可能同时调用
        logger.debug("处理请求: {} -> {}", request.getRequestURI(), servletName);
        servlet.service(request, response);
    }

    /**
     * 销毁 Servlet
     * 知识点：资源释放
     */
    public void destroy() {
        if (initialized && servlet != null) {
            logger.info("销毁 Servlet: {}", servletName);
            servlet.destroy();
            servlet = null;
            initialized = false;
        }
    }

    // ==================== Getter ====================

    public String getServletName() {
        return servletName;
    }

    public String getServletClass() {
        return servletClass;
    }

    public boolean isInitialized() {
        return initialized;
    }

    /**
     * 获取 Servlet 实例
     * 知识点：用于 FilterChain 直接调用 Servlet
     *
     * @return Servlet 实例
     * @throws ServletException 如果 Servlet 未初始化
     */
    public Servlet getServlet() throws ServletException {
        // 确保 Servlet 已初始化
        if (!initialized) {
            initServlet();
        }
        return servlet;
    }
}
