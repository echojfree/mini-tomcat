package com.minitomcat.connector;

import com.minitomcat.util.http.HttpRequest;
import com.minitomcat.util.http.HttpResponse;
import com.minitomcat.util.http.MimeTypeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * 静态资源处理器
 * 负责处理静态文件请求（HTML、CSS、JS、图片等）
 *
 * 知识点：
 * 1. 文件 I/O 操作
 * 2. 路径安全性检查（防止路径穿越攻击）
 * 3. MIME 类型设置
 * 4. HTTP 状态码（200、404）
 * 5. 字节流读取
 *
 * @author Mini Tomcat
 */
public class StaticResourceHandler implements RequestHandler {

    private static final Logger logger = LoggerFactory.getLogger(StaticResourceHandler.class);

    /**
     * 静态资源根目录
     */
    private final String webRoot;

    /**
     * 默认首页文件名
     */
    private static final String DEFAULT_INDEX = "index.html";

    /**
     * 构造函数
     *
     * @param webRoot 静态资源根目录
     */
    public StaticResourceHandler(String webRoot) {
        this.webRoot = webRoot;
        logger.info("静态资源目录: {}", new File(webRoot).getAbsolutePath());
    }

    /**
     * 处理 HTTP 请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 处理异常
     */
    @Override
    public void handle(HttpRequest request, HttpResponse response) throws Exception {
        String uri = request.getUri();

        // 处理根路径，返回默认首页
        if ("/".equals(uri)) {
            uri = "/" + DEFAULT_INDEX;
        }

        // 构建文件完整路径
        File file = new File(webRoot, uri);

        // 安全检查：防止路径穿越攻击（Path Traversal）
        // 知识点：路径穿越攻击，如 ../../etc/passwd
        if (!isSafePath(file)) {
            logger.warn("检测到不安全的路径访问: {}", uri);
            sendNotFound(response, uri);
            return;
        }

        // 检查文件是否存在
        if (!file.exists() || !file.isFile()) {
            logger.warn("文件不存在: {}", file.getAbsolutePath());
            sendNotFound(response, uri);
            return;
        }

        // 检查文件是否可读
        if (!file.canRead()) {
            logger.warn("文件不可读: {}", file.getAbsolutePath());
            response.setStatusCode(403);
            response.setHeader("Content-Type", "text/html; charset=UTF-8");
            response.setBody("<html><body><h1>403 Forbidden</h1></body></html>");
            return;
        }

        // 读取文件内容
        byte[] fileContent = readFile(file);

        // 设置响应
        response.setStatusCode(200);
        response.setHeader("Content-Type", getMimeType(file.getName()));
        response.setBody(fileContent);

        logger.debug("成功返回文件: {}, 大小: {} bytes", file.getName(), fileContent.length);
    }

    /**
     * 检查路径是否安全（防止路径穿越攻击）
     * 知识点：安全编程实践
     *
     * @param file 文件对象
     * @return true 表示安全
     */
    private boolean isSafePath(File file) {
        try {
            // 获取规范路径（解析 . 和 ..）
            String canonicalPath = file.getCanonicalPath();
            String canonicalRoot = new File(webRoot).getCanonicalPath();

            // 检查文件路径是否在 webRoot 下
            return canonicalPath.startsWith(canonicalRoot);
        } catch (IOException e) {
            logger.error("检查路径安全性时发生异常", e);
            return false;
        }
    }

    /**
     * 读取文件内容
     * 知识点：文件 I/O，字节流操作
     *
     * @param file 文件对象
     * @return 文件字节数组
     * @throws IOException I/O 异常
     */
    private byte[] readFile(File file) throws IOException {
        // 获取文件大小
        long fileSize = file.length();

        // 检查文件大小（防止内存溢出）
        // 知识点：资源限制，防止 OOM
        if (fileSize > 10 * 1024 * 1024) { // 10MB
            throw new IOException("文件过大: " + fileSize + " bytes");
        }

        // 读取文件到字节数组
        byte[] buffer = new byte[(int) fileSize];
        try (InputStream inputStream = new FileInputStream(file)) {
            int bytesRead = inputStream.read(buffer);
            if (bytesRead != fileSize) {
                throw new IOException("读取文件不完整");
            }
        }

        return buffer;
    }

    /**
     * 获取 MIME 类型
     *
     * @param fileName 文件名
     * @return MIME 类型
     */
    private String getMimeType(String fileName) {
        String mimeType = MimeTypeMapper.getMimeType(fileName);
        // 文本类型添加字符集
        if (MimeTypeMapper.isTextType(mimeType)) {
            return mimeType + "; charset=UTF-8";
        }
        return mimeType;
    }

    /**
     * 发送 404 响应
     *
     * @param response 响应对象
     * @param uri 请求 URI
     */
    private void sendNotFound(HttpResponse response, String uri) {
        response.setStatusCode(404);
        response.setHeader("Content-Type", "text/html; charset=UTF-8");
        String html = "<html><head><title>404 Not Found</title></head>" +
                "<body><h1>404 Not Found</h1><p>The requested URL " + uri + " was not found on this server.</p>" +
                "<hr><i>Mini-Tomcat/1.0</i></body></html>";
        response.setBody(html);
    }
}
