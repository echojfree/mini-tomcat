package com.minitomcat.connector;

import com.minitomcat.util.http.HttpRequest;
import com.minitomcat.util.http.HttpRequestParser;
import com.minitomcat.util.http.HttpResponse;
import com.minitomcat.util.http.HttpResponseBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;

/**
 * NIO HTTP 请求处理器
 * 负责处理单个 NIO HTTP 请求：解析请求 → 处理业务 → 构建响应
 *
 * 知识点：
 * 1. ByteBuffer 缓冲区操作
 * 2. SocketChannel 读写
 * 3. Selector 事件重新注册
 * 4. NIO 非阻塞写操作
 * 5. ByteBuffer 的 flip/clear 操作
 *
 * 面试要点：
 * - ByteBuffer 的三个关键指针：position、limit、capacity
 * - flip() 操作：将 Buffer 从写模式切换到读模式
 * - clear() 操作：清空 Buffer，准备下次写入
 * - compact() 操作：压缩 Buffer，保留未读数据
 *
 * @author Mini Tomcat
 */
public class NioProcessor implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(NioProcessor.class);

    /**
     * 客户端 SocketChannel
     */
    private final SocketChannel clientChannel;

    /**
     * 读取的数据缓冲区
     */
    private final ByteBuffer buffer;

    /**
     * 请求处理器
     */
    private final RequestHandler requestHandler;

    /**
     * Selector（用于重新注册事件）
     */
    private final Selector selector;

    /**
     * 构造函数
     *
     * @param clientChannel 客户端 SocketChannel
     * @param buffer 包含请求数据的 ByteBuffer
     * @param requestHandler 请求处理器
     * @param selector Selector
     */
    public NioProcessor(SocketChannel clientChannel, ByteBuffer buffer,
                        RequestHandler requestHandler, Selector selector) {
        this.clientChannel = clientChannel;
        this.buffer = buffer;
        this.requestHandler = requestHandler;
        this.selector = selector;
    }

    /**
     * 运行方法（实现 Runnable 接口，支持多线程）
     */
    @Override
    public void run() {
        try {
            // 1. 切换 Buffer 到读模式
            // 知识点：flip() 将 position 置为 0，limit 置为之前的 position
            // 面试要点：写模式 → 读模式的转换
            buffer.flip();

            // 2. 将 ByteBuffer 转换为 byte 数组
            byte[] requestBytes = new byte[buffer.remaining()];
            buffer.get(requestBytes);

            // 3. 解析 HTTP 请求
            // 知识点：将 byte[] 包装成 InputStream 供解析器使用
            logger.debug("开始解析 HTTP 请求...");
            ByteArrayInputStream inputStream = new ByteArrayInputStream(requestBytes);
            HttpRequest request = HttpRequestParser.parse(inputStream);
            logger.info("收到请求: {} {}", request.getMethod(), request.getUri());

            // 4. 创建响应对象
            HttpResponse response = new HttpResponse();

            // 5. 调用请求处理器处理业务逻辑
            requestHandler.handle(request, response);

            // 6. 构建响应数据
            logger.debug("发送响应: {} {}", response.getStatusCode(), response.getStatusMessage());
            byte[] responseBytes = HttpResponseBuilder.buildBytes(response);

            // 7. 写入响应到客户端
            // 知识点：NIO 的写操作
            writeResponse(responseBytes);

        } catch (IOException e) {
            logger.error("处理 NIO HTTP 请求时发生 I/O 异常", e);
        } catch (Exception e) {
            logger.error("处理 NIO HTTP 请求时发生未知异常", e);
        } finally {
            // 8. 关闭连接
            closeQuietly(clientChannel);
            logger.debug("连接已关闭");
        }
    }

    /**
     * 写入响应数据到客户端
     * 知识点：NIO 写操作，可能需要多次写入
     *
     * @param responseBytes 响应字节数组
     * @throws IOException I/O 异常
     */
    private void writeResponse(byte[] responseBytes) throws IOException {
        // 1. 创建写缓冲区
        ByteBuffer writeBuffer = ByteBuffer.wrap(responseBytes);

        // 2. 循环写入，直到全部写完
        // 知识点：NIO 的 write() 不保证一次写完所有数据
        // 面试要点：非阻塞写可能返回 0（缓冲区满）
        while (writeBuffer.hasRemaining()) {
            int written = clientChannel.write(writeBuffer);

            if (written == 0) {
                // 写缓冲区满，等待一小段时间
                // 注意：生产环境应该注册 WRITE 事件，等待可写
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * 静默关闭资源（不抛出异常）
     *
     * @param closeable 可关闭的资源
     */
    private void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                logger.warn("关闭资源时发生异常", e);
            }
        }
    }
}
