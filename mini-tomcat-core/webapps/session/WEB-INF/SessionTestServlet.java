package session;

import com.minitomcat.servlet.Servlet;
import com.minitomcat.servlet.ServletConfig;
import com.minitomcat.servlet.ServletException;
import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import com.minitomcat.servlet.http.HttpServletRequest;
import com.minitomcat.servlet.http.HttpServletResponse;
import com.minitomcat.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Session 测试 Servlet
 * 功能：
 * 1. 测试 Session 创建
 * 2. 测试 Session 属性存取
 * 3. 测试 Session ID 和 Cookie
 * 4. 测试 Session 生命周期
 *
 * 知识点：
 * - HttpSession 的使用
 * - Session 属性的存取
 * - Session ID 的获取
 * - JSESSIONID Cookie 的自动设置
 *
 * @author Mini Tomcat
 */
public class SessionTestServlet implements Servlet {

    private ServletConfig config;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.config = config;
        System.out.println("SessionTestServlet 初始化");
    }

    @Override
    public void service(ServletRequest request, ServletResponse response)
            throws ServletException, IOException {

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
        out.println("    <title>Session 测试</title>");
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
        out.println("    <h1>Session 测试页面</h1>");

        // 1. 获取 Session（如果不存在则创建）
        HttpSession session = httpRequest.getSession(true);

        // 2. 显示 Session 信息
        out.println("    <div class='info'>");
        out.println("        <h2>Session 信息</h2>");
        out.println("        <table>");
        out.println("            <tr><th>属性</th><th>值</th></tr>");
        out.println("            <tr><td>Session ID</td><td>" + session.getId() + "</td></tr>");
        out.println("            <tr><td>是否新创建</td><td>" + session.isNew() + "</td></tr>");
        out.println("            <tr><td>创建时间</td><td>" + new java.util.Date(session.getCreationTime()) + "</td></tr>");
        out.println("            <tr><td>最后访问时间</td><td>" + new java.util.Date(session.getLastAccessedTime()) + "</td></tr>");
        out.println("            <tr><td>最大不活动时间</td><td>" + session.getMaxInactiveInterval() + " 秒</td></tr>");
        out.println("        </table>");
        out.println("    </div>");

        // 3. 访问计数器（测试 Session 属性存取）
        Integer visitCount = (Integer) session.getAttribute("visitCount");
        if (visitCount == null) {
            visitCount = 1;
        } else {
            visitCount++;
        }
        session.setAttribute("visitCount", visitCount);

        out.println("    <div class='success'>");
        out.println("        <h2>访问计数</h2>");
        out.println("        <p>您是第 <strong>" + visitCount + "</strong> 次访问此页面（基于 Session）</p>");
        out.println("    </div>");

        // 4. 用户名测试（测试不同类型的属性）
        String action = httpRequest.getParameter("action");
        if ("setName".equals(action)) {
            String userName = httpRequest.getParameter("userName");
            if (userName != null && !userName.trim().isEmpty()) {
                session.setAttribute("userName", userName);
                out.println("    <div class='success'>");
                out.println("        <p>用户名已设置为: <strong>" + userName + "</strong></p>");
                out.println("    </div>");
            }
        } else if ("clearName".equals(action)) {
            session.removeAttribute("userName");
            out.println("    <div class='success'>");
            out.println("        <p>用户名已清除</p>");
            out.println("    </div>");
        } else if ("invalidate".equals(action)) {
            session.invalidate();
            out.println("    <div class='success'>");
            out.println("        <p>Session 已失效，刷新页面将创建新 Session</p>");
            out.println("    </div>");
            out.println("</body>");
            out.println("</html>");
            out.flush();
            return;
        }

        // 显示当前用户名
        String userName = (String) session.getAttribute("userName");
        out.println("    <div class='info'>");
        out.println("        <h2>用户信息</h2>");
        if (userName != null) {
            out.println("        <p>当前用户: <strong>" + userName + "</strong></p>");
        } else {
            out.println("        <p>未设置用户名</p>");
        }
        out.println("    </div>");

        // 5. 操作表单
        out.println("    <div class='info'>");
        out.println("        <h2>操作</h2>");
        out.println("        <form method='GET' action='/session'>");
        out.println("            <input type='hidden' name='action' value='setName'>");
        out.println("            <label>设置用户名: </label>");
        out.println("            <input type='text' name='userName' placeholder='请输入用户名'>");
        out.println("            <button type='submit'>设置</button>");
        out.println("        </form>");
        out.println("        <br>");
        out.println("        <form method='GET' action='/session'>");
        out.println("            <input type='hidden' name='action' value='clearName'>");
        out.println("            <button type='submit'>清除用户名</button>");
        out.println("        </form>");
        out.println("        <br>");
        out.println("        <form method='GET' action='/session'>");
        out.println("            <input type='hidden' name='action' value='invalidate'>");
        out.println("            <button type='submit' style='color: red;'>使 Session 失效</button>");
        out.println("        </form>");
        out.println("        <br>");
        out.println("        <a href='/session'><button>刷新页面</button></a>");
        out.println("    </div>");

        // 6. Cookie 信息（调试用）
        out.println("    <div class='info'>");
        out.println("        <h2>Cookie 信息</h2>");
        com.minitomcat.servlet.http.Cookie[] cookies = httpRequest.getCookies();
        if (cookies != null && cookies.length > 0) {
            out.println("        <table>");
            out.println("            <tr><th>Cookie 名称</th><th>Cookie 值</th></tr>");
            for (com.minitomcat.servlet.http.Cookie cookie : cookies) {
                out.println("            <tr><td>" + cookie.getName() + "</td><td>" + cookie.getValue() + "</td></tr>");
            }
            out.println("        </table>");
        } else {
            out.println("        <p>没有 Cookie</p>");
        }
        out.println("    </div>");

        out.println("</body>");
        out.println("</html>");

        out.flush();
    }

    @Override
    public ServletConfig getServletConfig() {
        return config;
    }

    @Override
    public String getServletInfo() {
        return "Session Test Servlet";
    }

    @Override
    public void destroy() {
        System.out.println("SessionTestServlet 销毁");
    }
}
