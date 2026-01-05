package com.minitomcat;

import com.minitomcat.connector.BioEndpoint;
import com.minitomcat.connector.StaticResourceHandler;

/**
 * 简单测试启动类
 */
public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("     Mini Tomcat 测试启动...          ");
        System.out.println("========================================");

        try {
            // 创建静态资源处理器
            StaticResourceHandler handler = new StaticResourceHandler("webapps");

            // 创建 BIO 端点
            BioEndpoint endpoint = new BioEndpoint(8080, handler);

            System.out.println("端口: 8080");
            System.out.println("静态资源目录: webapps");
            System.out.println("========================================");
            System.out.println("服务器启动成功！");
            System.out.println("访问 http://localhost:8080");
            System.out.println("按 Ctrl+C 停止服务器");
            System.out.println("========================================");

            // 启动服务器
            endpoint.start();

        } catch (Exception e) {
            System.err.println("启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
