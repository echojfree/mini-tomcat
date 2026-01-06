package com.minitomcat.servlet;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;

/**
 * ServletResponse 接口
 * 封装响应信息
 *
 * 知识点：
 * 1. 响应封装
 * 2. 输出流管理
 * 3. 响应头设置
 *
 * @author Mini Tomcat
 */
public interface ServletResponse {

    /**
     * 获取字符编码
     *
     * @return 字符编码
     */
    String getCharacterEncoding();

    /**
     * 设置字符编码
     *
     * @param encoding 字符编码
     */
    void setCharacterEncoding(String encoding);

    /**
     * 获取内容类型
     *
     * @return 内容类型
     */
    String getContentType();

    /**
     * 设置内容类型
     *
     * @param type 内容类型
     */
    void setContentType(String type);

    /**
     * 设置内容长度
     *
     * @param length 内容长度
     */
    void setContentLength(int length);

    /**
     * 获取输出流
     *
     * @return 输出流
     * @throws IOException I/O 异常
     */
    OutputStream getOutputStream() throws IOException;

    /**
     * 获取 PrintWriter
     *
     * @return PrintWriter
     * @throws IOException I/O 异常
     */
    PrintWriter getWriter() throws IOException;

    /**
     * 设置缓冲区大小
     *
     * @param size 缓冲区大小
     */
    void setBufferSize(int size);

    /**
     * 获取缓冲区大小
     *
     * @return 缓冲区大小
     */
    int getBufferSize();

    /**
     * 刷新缓冲区
     *
     * @throws IOException I/O 异常
     */
    void flushBuffer() throws IOException;

    /**
     * 重置响应
     */
    void reset();

    /**
     * 判断响应是否已提交
     *
     * @return true 表示已提交
     */
    boolean isCommitted();

    /**
     * 发送错误响应
     *
     * @param statusCode 错误状态码
     * @param message 错误信息
     * @throws IOException I/O 异常
     */
    void sendError(int statusCode, String message) throws IOException;
}
