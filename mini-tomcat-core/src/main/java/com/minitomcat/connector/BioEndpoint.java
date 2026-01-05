package com.minitomcat.connector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * BIO 端点（Blocking I/O Endpoint）
 * 使用阻塞式 I/O 模型 + 线程池处理 HTTP 连接
 *
 * 知识点：
 * 1. ServerSocket 网络编程基础
 * 2. BIO（阻塞式 I/O）模型
 * 3. 线程池模型（复用线程，避免频繁创建销毁）
 * 4. 生命周期管理（start、stop）
 * 5. 线程安全（volatile）
 * 6. 优雅关闭（线程池 graceful shutdown）
 *
 * BIO + 线程池模型特点：
 * - 使用线程池复用线程，减少创建销毁开销
 * - 控制最大并发数，避免资源耗尽
 * - 适合中等并发场景（1000+ QPS）
 * - 相比"一连接一线程"模型，资源利用率更高
 *
 * 面试要点：
 * - 线程池 vs 直接创建线程：复用、可控、性能优化
 * - ThreadPoolExecutor 七大参数的作用
 * - 拒绝策略的应用场景
 *
 * @author Mini Tomcat
 */
public class BioEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(BioEndpoint.class);

    /**
     * 监听端口
     */
    private final int port;

    /**
     * 请求处理器
     */
    private final RequestHandler requestHandler;

    /**
     * ServerSocket 对象
     */
    private ServerSocket serverSocket;

    /**
     * 线程池
     * 知识点：使用线程池复用线程，避免频繁创建销毁
     */
    private ThreadPoolExecutor executor;

    /**
     * 运行状态标志
     * 知识点：volatile 保证多线程可见性
     */
    private volatile boolean running = false;

    /**
     * 构造函数
     *
     * @param port 监听端口
     * @param requestHandler 请求处理器
     */
    public BioEndpoint(int port, RequestHandler requestHandler) {
        this.port = port;
        this.requestHandler = requestHandler;
    }

    /**
     * 启动服务器
     *
     * @throws IOException I/O 异常
     */
    public void start() throws IOException {
        // 1. 创建线程池
        // 知识点：线程池初始化，使用工厂方法创建
        executor = ThreadPoolFactory.createHttpProcessorPool();
        logger.info("线程池已创建: {}", ThreadPoolFactory.getPoolStatus(executor));

        // 2. 创建 ServerSocket 并绑定端口
        // 知识点：ServerSocket 构造函数会自动 bind 和 listen
        serverSocket = new ServerSocket(port);
        running = true;

        logger.info("========================================");
        logger.info("Mini Tomcat 启动成功，监听端口: {}", port);
        logger.info("模式: BIO + 线程池");
        logger.info("========================================");

        // 3. 主循环：接受客户端连接
        while (running) {
            try {
                // 阻塞等待客户端连接
                // 知识点：accept() 方法是阻塞的，直到有客户端连接
                Socket clientSocket = serverSocket.accept();

                logger.debug("接受新连接: {}:{}",
                        clientSocket.getInetAddress().getHostAddress(),
                        clientSocket.getPort());

                // 提交任务到线程池
                // 知识点：使用线程池而非直接创建线程
                // 面试要点：
                // - 线程复用，减少创建销毁开销
                // - 控制并发数，避免资源耗尽
                // - 队列缓冲，削峰填谷
                // - 拒绝策略，过载保护
                executor.execute(new HttpProcessor(clientSocket, requestHandler));

                // 定期打印线程池状态（每 100 个请求）
                if (executor.getCompletedTaskCount() % 100 == 0 && executor.getCompletedTaskCount() > 0) {
                    logger.info(ThreadPoolFactory.getPoolStatus(executor));
                }

            } catch (IOException e) {
                if (running) {
                    logger.error("接受连接时发生异常", e);
                }
            }
        }
    }

    /**
     * 停止服务器
     * 知识点：优雅关闭，先停止接受新连接，再关闭线程池
     */
    public void stop() {
        logger.info("开始停止 Mini Tomcat...");

        // 1. 停止接受新连接
        running = false;

        // 2. 关闭 ServerSocket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                logger.info("ServerSocket 已关闭");
            } catch (IOException e) {
                logger.error("关闭 ServerSocket 时发生异常", e);
            }
        }

        // 3. 优雅关闭线程池
        // 知识点：先等待已提交任务执行完成，超时则强制关闭
        if (executor != null) {
            logger.info("正在关闭线程池...");
            logger.info("关闭前状态: {}", ThreadPoolFactory.getPoolStatus(executor));
            ThreadPoolFactory.gracefulShutdown(executor, 30);
        }

        logger.info("Mini Tomcat 已完全停止");
    }

    /**
     * 判断服务器是否在运行
     *
     * @return true 表示运行中
     */
    public boolean isRunning() {
        return running;
    }
}
