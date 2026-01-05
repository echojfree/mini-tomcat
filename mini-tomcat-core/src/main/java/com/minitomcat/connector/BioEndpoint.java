package com.minitomcat.connector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * BIO 端点（Blocking I/O Endpoint）
 * 使用阻塞式 I/O 模型处理 HTTP 连接
 *
 * 知识点：
 * 1. ServerSocket 网络编程基础
 * 2. BIO（阻塞式 I/O）模型
 * 3. 线程模型（每个连接一个线程）
 * 4. 生命周期管理（start、stop）
 * 5. 线程安全（volatile）
 *
 * BIO 模型特点：
 * - 每个连接占用一个线程
 * - 适合连接数较少的场景
 * - 实现简单，容易理解
 * - 高并发时线程开销大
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
        // 创建 ServerSocket 并绑定端口
        // 知识点：ServerSocket 构造函数会自动 bind 和 listen
        serverSocket = new ServerSocket(port);
        running = true;

        logger.info("Mini Tomcat 启动成功，监听端口: {}", port);
        logger.info("BIO 模式：每个连接使用独立线程处理");

        // 主循环：接受客户端连接
        while (running) {
            try {
                // 阻塞等待客户端连接
                // 知识点：accept() 方法是阻塞的，直到有客户端连接
                Socket clientSocket = serverSocket.accept();

                logger.debug("接受新连接: {}:{}",
                        clientSocket.getInetAddress().getHostAddress(),
                        clientSocket.getPort());

                // 为每个连接创建新线程处理
                // 知识点：BIO 模型 - 每个连接一个线程
                // 面试要点：这种方式在高并发场景下会创建大量线程，资源消耗大
                Thread thread = new Thread(new HttpProcessor(clientSocket, requestHandler));
                thread.setName("http-processor-" + clientSocket.getPort());
                thread.start();

            } catch (IOException e) {
                if (running) {
                    logger.error("接受连接时发生异常", e);
                }
            }
        }
    }

    /**
     * 停止服务器
     */
    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                logger.info("Mini Tomcat 已停止");
            } catch (IOException e) {
                logger.error("关闭 ServerSocket 时发生异常", e);
            }
        }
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
