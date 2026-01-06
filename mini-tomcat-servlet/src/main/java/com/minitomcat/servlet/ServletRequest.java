package com.minitomcat.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Map;

/**
 * ServletRequest 接口
 * 封装客户端请求信息
 *
 * 知识点：
 * 1. 请求封装
 * 2. 参数处理
 * 3. 属性管理
 *
 * @author Mini Tomcat
 */
public interface ServletRequest {

    /**
     * 获取请求参数
     *
     * @param name 参数名
     * @return 参数值
     */
    String getParameter(String name);

    /**
     * 获取所有参数名称
     *
     * @return 参数名称枚举
     */
    Enumeration<String> getParameterNames();

    /**
     * 获取参数值数组（一个参数多个值）
     *
     * @param name 参数名
     * @return 参数值数组
     */
    String[] getParameterValues(String name);

    /**
     * 获取所有参数
     *
     * @return 参数 Map
     */
    Map<String, String[]> getParameterMap();

    /**
     * 获取请求属性
     *
     * @param name 属性名
     * @return 属性值
     */
    Object getAttribute(String name);

    /**
     * 获取所有属性名称
     *
     * @return 属性名称枚举
     */
    Enumeration<String> getAttributeNames();

    /**
     * 设置属性
     *
     * @param name 属性名
     * @param value 属性值
     */
    void setAttribute(String name, Object value);

    /**
     * 移除属性
     *
     * @param name 属性名
     */
    void removeAttribute(String name);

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
     * 获取内容长度
     *
     * @return 内容长度
     */
    int getContentLength();

    /**
     * 获取内容类型
     *
     * @return 内容类型
     */
    String getContentType();

    /**
     * 获取输入流
     *
     * @return 输入流
     * @throws IOException I/O 异常
     */
    InputStream getInputStream() throws IOException;

    /**
     * 获取协议
     *
     * @return 协议（如 HTTP/1.1）
     */
    String getProtocol();

    /**
     * 获取请求方案
     *
     * @return 方案（http 或 https）
     */
    String getScheme();

    /**
     * 获取服务器名称
     *
     * @return 服务器名称
     */
    String getServerName();

    /**
     * 获取服务器端口
     *
     * @return 服务器端口
     */
    int getServerPort();

    /**
     * 获取客户端 IP 地址
     *
     * @return IP 地址
     */
    String getRemoteAddr();

    /**
     * 获取客户端主机名
     *
     * @return 主机名
     */
    String getRemoteHost();

    /**
     * 获取请求 URI
     *
     * @return 请求 URI（如 /myapp/servlet）
     */
    String getRequestURI();
}
