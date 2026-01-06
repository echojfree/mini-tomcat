package com.minitomcat;

import com.minitomcat.connector.NioEndpoint;
import com.minitomcat.connector.ServletRequestHandler;
import com.minitomcat.connector.StaticResourceHandler;
import com.minitomcat.container.ServletContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Filter 测试启动类
 * 专门用于测试 Filter 和 Listener 功能
 *
 * @author Mini Tomcat
 */
public class FilterBootstrap {

    private static final Logger logger = LoggerFactory.getLogger(FilterBootstrap.class);

    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("  Filter 测试服务器正在启动...        ");
        logger.info("========================================");

        try {
            int port = 8080;
            String webRoot = "webapps";

            // 创建 Servlet 容器
            ServletContainer servletContainer = new ServletContainer("/filter", webRoot + File.separator + "filter");

            // 注册 Listener（最先初始化）
            logger.info("注册 Listener...");
            servletContainer.registerListener("filter.AppStartupListener");

            // 注册 Filter（按顺序）
            logger.info("注册 Filter...");
            servletContainer.registerFilter(
                    "encodingFilter",
                    "filter.EncodingFilter",
                    "/*"  // 匹配所有请求
            );

            servletContainer.registerFilter(
                    "loggingFilter",
                    "filter.LoggingFilter",
                    "/*"  // 匹配所有请求
            );

            // 注册 Servlet
            logger.info("注册 Servlet...");
            servletContainer.registerServlet(
                    "filterTestServlet",
                    "filter.FilterTestServlet",
                    "/test"
            );

            // 初始化容器（触发 Listener 的 contextInitialized 事件）
            logger.info("初始化容器...");
            servletContainer.init();

            // 创建静态资源处理器
            StaticResourceHandler staticHandler = new StaticResourceHandler(webRoot);

            // 创建 Servlet 请求处理器
            ServletRequestHandler servletHandler = new ServletRequestHandler(
                    servletContainer,
                    staticHandler
            );

            // 创建 NIO Endpoint
            NioEndpoint endpoint = new NioEndpoint(port, servletHandler);

            logger.info("========================================");
            logger.info("启动参数:");
            logger.info("  I/O 模式: NIO");
            logger.info("  端口: {}", port);
            logger.info("  上下文路径: /filter");
            logger.info("  测试 URL: http://localhost:{}/filter/test", port);
            logger.info("========================================");

            // 注册优雅关闭钩子
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("关闭服务器...");
                try {
                    endpoint.stop();
                    servletContainer.destroy();
                } catch (Exception e) {
                    logger.error("关闭服务器时出错", e);
                }
                logger.info("服务器已关闭");
            }));

            // 启动服务器
            endpoint.start();

            logger.info("========================================");
            logger.info("   Mini Tomcat 启动成功！            ");
            logger.info("   访问测试页面:                     ");
            logger.info("   http://localhost:{}/filter/test  ", port);
            logger.info("========================================");

        } catch (Exception e) {
            logger.error("启动服务器时出错", e);
            System.exit(1);
        }
    }
}
