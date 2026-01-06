package filter;

import com.minitomcat.servlet.*;
import com.minitomcat.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Filter 测试 Servlet
 * 功能：显示 Filter 链的执行情况
 *
 * @author Mini Tomcat
 */
public class FilterTestServlet implements Servlet {

    private ServletConfig config;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.config = config;
        System.out.println("FilterTestServlet 初始化");
    }

    @Override
    public void service(ServletRequest request, ServletResponse response)
            throws ServletException, IOException {

        System.out.println("==================== FilterTestServlet 执行 ====================");

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 设置响应类型
        httpResponse.setContentType("text/html; charset=UTF-8");
        PrintWriter out = httpResponse.getWriter();

        // 构建 HTML 响应
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <title>Filter 测试</title>");
        out.println("    <style>");
        out.println("        body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println("        .info { background-color: #e7f3fe; border-left: 6px solid #2196F3; padding: 12px; margin: 10px 0; }");
        out.println("        .success { background-color: #d4edda; border-left: 6px solid #28a745; padding: 12px; margin: 10px 0; }");
        out.println("        table { border-collapse: collapse; width: 100%; margin: 10px 0; }");
        out.println("        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        out.println("        th { background-color: #4CAF50; color: white; }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <h1>Filter 测试页面</h1>");

        // 显示请求信息
        out.println("    <div class='info'>");
        out.println("        <h2>请求信息</h2>");
        out.println("        <table>");
        out.println("            <tr><th>属性</th><th>值</th></tr>");
        out.println("            <tr><td>请求 URI</td><td>" + httpRequest.getRequestURI() + "</td></tr>");
        out.println("            <tr><td>请求方法</td><td>" + httpRequest.getMethod() + "</td></tr>");
        out.println("            <tr><td>协议</td><td>" + httpRequest.getProtocol() + "</td></tr>");
        out.println("            <tr><td>字符编码</td><td>" + request.getCharacterEncoding() + "</td></tr>");
        out.println("        </table>");
        out.println("    </div>");

        // 显示 ServletContext 属性
        ServletContext context = config.getServletContext();
        out.println("    <div class='success'>");
        out.println("        <h2>应用信息（由 Listener 初始化）</h2>");
        out.println("        <p>应用名称: <strong>" + context.getAttribute("appName") + "</strong></p>");

        Long startTime = (Long) context.getAttribute("appStartTime");
        if (startTime != null) {
            long runTime = System.currentTimeMillis() - startTime;
            out.println("        <p>应用已运行: <strong>" + (runTime / 1000) + " 秒</strong></p>");
        }
        out.println("    </div>");

        // 显示 Filter 链说明
        out.println("    <div class='info'>");
        out.println("        <h2>Filter 链执行流程</h2>");
        out.println("        <p>请查看控制台输出，你会看到 Filter 的执行顺序：</p>");
        out.println("        <ol>");
        out.println("            <li>EncodingFilter 前置处理</li>");
        out.println("            <li>LoggingFilter 前置处理</li>");
        out.println("            <li>FilterTestServlet 执行（当前）</li>");
        out.println("            <li>LoggingFilter 后置处理</li>");
        out.println("            <li>EncodingFilter 后置处理</li>");
        out.println("        </ol>");
        out.println("        <p>这展示了 Filter 责任链模式的典型执行流程。</p>");
        out.println("    </div>");

        out.println("</body>");
        out.println("</html>");

        out.flush();

        System.out.println("FilterTestServlet 执行完成");
    }

    @Override
    public ServletConfig getServletConfig() {
        return config;
    }

    @Override
    public String getServletInfo() {
        return "Filter Test Servlet";
    }

    @Override
    public void destroy() {
        System.out.println("FilterTestServlet 销毁");
    }
}
