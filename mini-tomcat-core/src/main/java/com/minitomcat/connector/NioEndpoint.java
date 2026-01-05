package com.minitomcat.connector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * NIO 端点（Non-blocking I/O Endpoint）
 * 使用非阻塞式 I/O 模型 + Selector 多路复用处理 HTTP 连接
 *
 * 知识点：
 * 1. Selector 多路复用器
 * 2. ServerSocketChannel 非阻塞模式
 * 3. SocketChannel 读写操作
 * 4. SelectionKey 事件注册
 * 5. ByteBuffer 缓冲区管理
 * 6. NIO 事件驱动模型
 *
 * NIO 模型特点：
 * - 单线程处理多个连接（Selector 多路复用）
 * - 非阻塞 I/O，提高资源利用率
 * - 适合高并发场景（万级连接）
 * - 实现复杂度比 BIO 高
 *
 * 面试要点：
 * - BIO vs NIO vs AIO
 * - Selector 工作原理
 * - SelectionKey 的四种事件类型
 * - ByteBuffer 的 flip/clear/compact
 *
 * @author Mini Tomcat
 */
public class NioEndpoint {

    private static final Logger logger = LoggerFactory.getLogger(NioEndpoint.class);

    /**
     * 监听端口
     */
    private final int port;

    /**
     * 请求处理器
     */
    private final RequestHandler requestHandler;

    /**
     * Selector 多路复用器
     * 知识点：一个 Selector 可以监听多个 Channel 的事件
     */
    private Selector selector;

    /**
     * ServerSocketChannel 服务端通道
     * 知识点：NIO 中用于监听客户端连接的通道
     */
    private ServerSocketChannel serverSocketChannel;

    /**
     * 线程池
     * 知识点：虽然 Selector 是单线程，但业务处理仍需要线程池
     */
    private ThreadPoolExecutor executor;

    /**
     * 运行状态标志
     * 知识点：volatile 保证多线程可见性
     */
    private volatile boolean running = false;

    /**
     * 读缓冲区大小（8KB）
     * 知识点：ByteBuffer 的容量，根据实际场景调整
     */
    private static final int BUFFER_SIZE = 8192;

    /**
     * 构造函数
     *
     * @param port 监听端口
     * @param requestHandler 请求处理器
     */
    public NioEndpoint(int port, RequestHandler requestHandler) {
        this.port = port;
        this.requestHandler = requestHandler;
    }

    /**
     * 启动服务器
     *
     * @throws IOException I/O 异常
     */
    public void start() throws IOException {
        // 1. 创建线程池（用于业务处理）
        executor = ThreadPoolFactory.createHttpProcessorPool();
        logger.info("线程池已创建: {}", ThreadPoolFactory.getPoolStatus(executor));

        // 2. 创建 Selector 多路复用器
        // 知识点：Selector.open() 创建选择器
        selector = Selector.open();

        // 3. 创建 ServerSocketChannel
        // 知识点：ServerSocketChannel.open() 创建服务端通道
        serverSocketChannel = ServerSocketChannel.open();

        // 4. 设置为非阻塞模式
        // 知识点：NIO 核心 - 非阻塞模式
        // 面试要点：阻塞模式 vs 非阻塞模式的区别
        serverSocketChannel.configureBlocking(false);

        // 5. 绑定端口
        // 知识点：bind() 绑定地址和端口
        serverSocketChannel.socket().bind(new InetSocketAddress(port));

        // 6. 注册到 Selector，监听 ACCEPT 事件
        // 知识点：SelectionKey.OP_ACCEPT 表示接受连接事件
        // 面试要点：SelectionKey 的四种事件：ACCEPT、CONNECT、READ、WRITE
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

        running = true;

        logger.info("========================================");
        logger.info("Mini Tomcat 启动成功，监听端口: {}", port);
        logger.info("模式: NIO + Selector 多路复用");
        logger.info("========================================");

        // 7. 事件循环（Event Loop）
        // 知识点：NIO 的事件驱动模型
        while (running) {
            try {
                // select() 阻塞等待事件发生
                // 知识点：select() 返回就绪的 Channel 数量
                // 面试要点：select() vs selectNow() vs select(timeout)
                int readyChannels = selector.select(1000); // 1秒超时

                if (readyChannels == 0) {
                    continue;
                }

                // 获取就绪的 SelectionKey 集合
                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> keyIterator = selectedKeys.iterator();

                while (keyIterator.hasNext()) {
                    SelectionKey key = keyIterator.next();

                    // 处理事件
                    try {
                        handleKey(key);
                    } catch (Exception e) {
                        logger.error("处理事件时发生异常", e);
                        // 关闭出现问题的 Channel
                        if (key.channel() != null) {
                            key.channel().close();
                        }
                        key.cancel();
                    }

                    // 移除已处理的 Key
                    // 知识点：必须手动移除，否则会重复处理
                    keyIterator.remove();
                }

            } catch (IOException e) {
                if (running) {
                    logger.error("事件循环发生异常", e);
                }
            }
        }
    }

    /**
     * 处理 SelectionKey 事件
     * 知识点：事件分发处理
     *
     * @param key SelectionKey
     * @throws IOException I/O 异常
     */
    private void handleKey(SelectionKey key) throws IOException {
        // 1. 处理 ACCEPT 事件（新连接）
        if (key.isAcceptable()) {
            handleAccept(key);
        }
        // 2. 处理 READ 事件（可读）
        else if (key.isReadable()) {
            handleRead(key);
        }
        // 3. 处理 WRITE 事件（可写）
        // 注意：暂不处理 WRITE 事件，简化实现
    }

    /**
     * 处理 ACCEPT 事件 - 接受新连接
     * 知识点：ServerSocketChannel.accept() 接受客户端连接
     *
     * @param key SelectionKey
     * @throws IOException I/O 异常
     */
    private void handleAccept(SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();

        // 接受连接，返回 SocketChannel
        // 知识点：NIO 中的 accept() 不会阻塞
        SocketChannel clientChannel = serverChannel.accept();

        if (clientChannel == null) {
            return;
        }

        logger.debug("接受新连接: {}", clientChannel.getRemoteAddress());

        // 设置为非阻塞模式
        clientChannel.configureBlocking(false);

        // 注册 READ 事件，监听客户端数据
        // 知识点：attach() 可以附加任意对象，用于传递上下文
        clientChannel.register(selector, SelectionKey.OP_READ);
    }

    /**
     * 处理 READ 事件 - 读取客户端数据
     * 知识点：SocketChannel.read() 读取数据到 ByteBuffer
     *
     * @param key SelectionKey
     * @throws IOException I/O 异常
     */
    private void handleRead(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();

        // 创建读缓冲区
        // 知识点：ByteBuffer.allocate() 分配堆内存
        // 面试要点：堆内存 vs 直接内存（allocateDirect）
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);

        // 读取数据到 Buffer
        // 知识点：read() 返回读取的字节数，-1 表示连接关闭
        int bytesRead = clientChannel.read(buffer);

        if (bytesRead == -1) {
            // 客户端关闭连接
            logger.debug("客户端关闭连接: {}", clientChannel.getRemoteAddress());
            clientChannel.close();
            key.cancel();
            return;
        }

        if (bytesRead == 0) {
            // 没有读取到数据
            return;
        }

        logger.debug("读取到 {} 字节数据", bytesRead);

        // 取消 READ 事件注册，避免重复触发
        // 知识点：业务处理期间不再监听 READ 事件
        key.interestOps(0);

        // 提交到线程池处理
        // 知识点：NIO 模型中，I/O 操作由 Selector 线程处理，业务逻辑由工作线程池处理
        executor.execute(new NioProcessor(clientChannel, buffer, requestHandler, selector));
    }

    /**
     * 停止服务器
     * 知识点：NIO 资源关闭顺序
     */
    public void stop() {
        logger.info("开始停止 Mini Tomcat...");

        // 1. 停止接受新连接
        running = false;

        // 2. 关闭 ServerSocketChannel
        if (serverSocketChannel != null && serverSocketChannel.isOpen()) {
            try {
                serverSocketChannel.close();
                logger.info("ServerSocketChannel 已关闭");
            } catch (IOException e) {
                logger.error("关闭 ServerSocketChannel 时发生异常", e);
            }
        }

        // 3. 关闭 Selector
        // 知识点：关闭 Selector 会自动取消所有注册的 SelectionKey
        if (selector != null && selector.isOpen()) {
            try {
                selector.close();
                logger.info("Selector 已关闭");
            } catch (IOException e) {
                logger.error("关闭 Selector 时发生异常", e);
            }
        }

        // 4. 优雅关闭线程池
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
