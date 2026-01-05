package com.minitomcat.examples;

import com.minitomcat.servlet.ServletException;
import com.minitomcat.servlet.http.HttpServlet;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

/**
 * Hello Servlet 示例
 * 演示 Servlet 基本用法
 *
 * 知识点：
 * 1. 继承 HttpServlet
 * 2. 覆盖 doGet() 方法
 * 3. 使用 PrintWriter 输出 HTML
 * 4. 获取请求参数
 *
 * @author Mini Tomcat
 */
public class HelloServlet extends HttpServlet {

    /**
     * 初始化方法
     * 演示 Servlet 生命周期
     *
     * @throws ServletException Servlet 异常
     */
    @Override
    public void init() throws ServletException {
        System.out.println("[HelloServlet] 初始化: " + new Date());
        log("HelloServlet 初始化成功");
    }

    /**
     * 处理 GET 请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 获取请求参数
        String name = request.getParameter("name");
        if (name == null || name.isEmpty()) {
            name = "World";
        }

        // 设置响应类型
        response.setContentType("text/html; charset=UTF-8");

        // 获取 PrintWriter
        PrintWriter out = response.getWriter();

        // 输出 HTML
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("  <meta charset='UTF-8'>");
        out.println("  <title>Hello Servlet</title>");
        out.println("  <style>");
        out.println("    body { font-family: Arial; padding: 40px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }");
        out.println("    .container { background: white; color: #333; padding: 30px; border-radius: 10px; max-width: 600px; margin: 0 auto; }");
        out.println("    h1 { color: #667eea; }");
        out.println("    .info { background: #f0f0f0; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        out.println("  </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("  <div class='container'>");
        out.println("    <h1>🎉 Hello, " + name + "!</h1>");
        out.println("    <div class='info'>");
        out.println("      <h2>Servlet 信息</h2>");
        out.println("      <p><strong>Servlet 名称:</strong> " + getServletName() + "</p>");
        out.println("      <p><strong>Servlet 类:</strong> " + this.getClass().getName() + "</p>");
        out.println("      <p><strong>请求方法:</strong> " + request.getMethod() + "</p>");
        out.println("      <p><strong>请求 URI:</strong> " + request.getRequestURI() + "</p>");
        out.println("      <p><strong>当前时间:</strong> " + new Date() + "</p>");
        out.println("    </div>");
        out.println("    <div class='info'>");
        out.println("      <h2>✅ Servlet 功能验证</h2>");
        out.println("      <ul>");
        out.println("        <li>✓ Servlet 生命周期管理（init、service、destroy）</li>");
        out.println("        <li>✓ HTTP 方法分派（doGet、doPost）</li>");
        out.println("        <li>✓ 请求参数解析</li>");
        out.println("        <li>✓ 响应内容输出</li>");
        out.println("        <li>✓ 基于反射的动态加载</li>");
        out.println("      </ul>");
        out.println("    </div>");
        out.println("    <p><a href='/hello?name=MiniTomcat' style='color: #667eea;'>测试参数传递</a></p>");
        out.println("    <p><a href='/' style='color: #667eea;'>返回首页</a></p>");
        out.println("  </div>");
        out.println("</body>");
        out.println("</html>");

        out.flush();

        log("处理 GET 请求: " + request.getRequestURI());
    }

    /**
     * 处理 POST 请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException I/O 异常
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // POST 请求也使用 doGet() 处理
        doGet(request, response);
    }

    /**
     * 销毁方法
     */
    @Override
    public void destroy() {
        System.out.println("[HelloServlet] 销毁: " + new Date());
        log("HelloServlet 销毁");
    }
}
