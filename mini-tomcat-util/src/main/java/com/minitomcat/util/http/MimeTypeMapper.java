package com.minitomcat.util.http;

import java.util.HashMap;
import java.util.Map;

/**
 * MIME 类型映射器
 * 根据文件扩展名返回对应的 MIME 类型
 *
 * 知识点：
 * 1. MIME 类型（Multipurpose Internet Mail Extensions）
 * 2. Content-Type 响应头的作用
 * 3. 静态初始化块
 * 4. HashMap 应用
 *
 * @author Mini Tomcat
 */
public class MimeTypeMapper {

    /**
     * MIME 类型映射表
     * 知识点：使用静态 Map 存储扩展名到 MIME 类型的映射
     */
    private static final Map<String, String> MIME_TYPES = new HashMap<>();

    /**
     * 静态初始化块
     * 知识点：类加载时执行一次，用于初始化静态变量
     */
    static {
        // 文本类型
        MIME_TYPES.put("html", "text/html");
        MIME_TYPES.put("htm", "text/html");
        MIME_TYPES.put("txt", "text/plain");
        MIME_TYPES.put("css", "text/css");
        MIME_TYPES.put("js", "application/javascript");
        MIME_TYPES.put("json", "application/json");
        MIME_TYPES.put("xml", "application/xml");

        // 图片类型
        MIME_TYPES.put("jpg", "image/jpeg");
        MIME_TYPES.put("jpeg", "image/jpeg");
        MIME_TYPES.put("png", "image/png");
        MIME_TYPES.put("gif", "image/gif");
        MIME_TYPES.put("bmp", "image/bmp");
        MIME_TYPES.put("ico", "image/x-icon");
        MIME_TYPES.put("svg", "image/svg+xml");

        // 字体类型
        MIME_TYPES.put("woff", "font/woff");
        MIME_TYPES.put("woff2", "font/woff2");
        MIME_TYPES.put("ttf", "font/ttf");
        MIME_TYPES.put("otf", "font/otf");

        // 压缩文件
        MIME_TYPES.put("zip", "application/zip");
        MIME_TYPES.put("gz", "application/gzip");
        MIME_TYPES.put("tar", "application/x-tar");

        // 其他类型
        MIME_TYPES.put("pdf", "application/pdf");
        MIME_TYPES.put("doc", "application/msword");
        MIME_TYPES.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        MIME_TYPES.put("xls", "application/vnd.ms-excel");
        MIME_TYPES.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    /**
     * 根据文件名获取 MIME 类型
     *
     * @param fileName 文件名
     * @return MIME 类型，默认返回 application/octet-stream
     */
    public static String getMimeType(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "application/octet-stream";
        }

        // 获取文件扩展名
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex != -1 && lastDotIndex < fileName.length() - 1) {
            String extension = fileName.substring(lastDotIndex + 1).toLowerCase();
            String mimeType = MIME_TYPES.get(extension);
            if (mimeType != null) {
                return mimeType;
            }
        }

        // 默认返回二进制流类型
        return "application/octet-stream";
    }

    /**
     * 判断是否为文本类型
     *
     * @param mimeType MIME 类型
     * @return true 表示文本类型
     */
    public static boolean isTextType(String mimeType) {
        return mimeType != null && (
                mimeType.startsWith("text/") ||
                        mimeType.contains("javascript") ||
                        mimeType.contains("json") ||
                        mimeType.contains("xml")
        );
    }
}
