package com.minitomcat;

import com.minitomcat.connector.BioEndpoint;
import com.minitomcat.connector.ServletRequestHandler;
import com.minitomcat.connector.StaticResourceHandler;
import com.minitomcat.container.ServletContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Mini Tomcat 启动类
 * 程序入口，负责初始化和启动服务器
 *
 * 知识点：
 * 1. JVM 启动入口（main 方法）
 * 2. 优雅关闭（Shutdown Hook）
 * 3. 系统属性获取
 * 4. 异常处理
 *
 * @author Mini Tomcat
 */
public class Bootstrap {

    private static final Logger logger = LoggerFactory.getLogger(Bootstrap.class);

    /**
     * 默认端口
     */
    private static final int DEFAULT_PORT = 8080;

    /**
     * 默认静态资源目录
     */
    private static final String DEFAULT_WEB_ROOT = "webapps";

    /**
     * 主方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("     Mini Tomcat 正在启动...          ");
        logger.info("========================================");

        try {
            // 1. 获取配置参数
            int port = getPort(args);
            String webRoot = getWebRoot(args);

            // 2. 创建静态资源目录（如果不存在）
            createWebRootIfNeeded(webRoot);

            // 3. 创建 Servlet 容器
            // 知识点：Servlet 容器管理 Servlet 生命周期和 URL 映射
            ServletContainer servletContainer = new ServletContainer("", webRoot);

            // 4. 注册 Servlet
            // 知识点：注册 Servlet 到容器，配置 URL 映射
            servletContainer.registerServlet(
                    "helloServlet",
                    "com.minitomcat.examples.HelloServlet",
                    "/hello"
            );
            logger.info("注册 Servlet: /hello -> HelloServlet");

            // 5. 创建静态资源处理器
            StaticResourceHandler staticHandler = new StaticResourceHandler(webRoot);

            // 6. 创建 Servlet 请求处理器（组合静态资源处理器）
            // 知识点：责任链模式，先尝试 Servlet，失败则使用静态资源处理器
            ServletRequestHandler servletHandler = new ServletRequestHandler(
                    servletContainer,
                    staticHandler
            );

            // 7. 创建 BIO 端点
            BioEndpoint endpoint = new BioEndpoint(port, servletHandler);

            // 8. 注册关闭钩子（优雅关闭）
            // 知识点：Shutdown Hook，JVM 关闭时执行清理操作
            registerShutdownHook(endpoint, servletContainer);

            // 9. 启动服务器
            logger.info("========================================");
            logger.info("启动参数:");
            logger.info("  端口: {}", port);
            logger.info("  静态资源目录: {}", new File(webRoot).getAbsolutePath());
            logger.info("  Servlet 容器: 已启用");
            logger.info("========================================");
            logger.info("访问示例:");
            logger.info("  http://localhost:{}/hello", port);
            logger.info("  http://localhost:{}/hello?name=YourName", port);
            logger.info("========================================");

            endpoint.start();

        } catch (Exception e) {
            logger.error("启动 Mini Tomcat 失败", e);
            System.exit(1);
        }
    }

    /**
     * 获取端口号
     * 优先级：命令行参数 > 系统属性 > 默认值
     *
     * @param args 命令行参数
     * @return 端口号
     */
    private static int getPort(String[] args) {
        // 从命令行参数获取
        if (args.length > 0) {
            try {
                return Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                logger.warn("无效的端口参数: {}, 使用默认端口", args[0]);
            }
        }

        // 从系统属性获取
        // 知识点：System.getProperty() 获取 JVM 系统属性
        String portStr = System.getProperty("mini.tomcat.port");
        if (portStr != null) {
            try {
                return Integer.parseInt(portStr);
            } catch (NumberFormatException e) {
                logger.warn("无效的系统属性 mini.tomcat.port: {}", portStr);
            }
        }

        // 使用默认端口
        return DEFAULT_PORT;
    }

    /**
     * 获取静态资源根目录
     *
     * @param args 命令行参数
     * @return 静态资源根目录
     */
    private static String getWebRoot(String[] args) {
        // 从命令行参数获取
        if (args.length > 1) {
            return args[1];
        }

        // 从系统属性获取
        String webRoot = System.getProperty("mini.tomcat.webroot");
        if (webRoot != null) {
            return webRoot;
        }

        // 使用默认目录
        return DEFAULT_WEB_ROOT;
    }

    /**
     * 创建静态资源目录（如果不存在）
     *
     * @param webRoot 静态资源根目录
     */
    private static void createWebRootIfNeeded(String webRoot) {
        File webRootDir = new File(webRoot);
        if (!webRootDir.exists()) {
            if (webRootDir.mkdirs()) {
                logger.info("创建静态资源目录: {}", webRootDir.getAbsolutePath());
            } else {
                logger.warn("创建静态资源目录失败: {}", webRootDir.getAbsolutePath());
            }
        }
    }

    /**
     * 注册 JVM 关闭钩子
     * 知识点：Runtime.addShutdownHook() 在 JVM 关闭时执行清理操作
     * 应用场景：关闭数据库连接、释放资源、保存状态等
     *
     * @param endpoint BIO 端点
     * @param servletContainer Servlet 容器
     */
    private static void registerShutdownHook(BioEndpoint endpoint, ServletContainer servletContainer) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("收到关闭信号，正在停止 Mini Tomcat...");
            endpoint.stop();
            servletContainer.destroy();
        }, "shutdown-hook"));
    }
}
