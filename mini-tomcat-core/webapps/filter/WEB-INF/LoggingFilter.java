package filter;

import com.minitomcat.servlet.*;

import java.io.IOException;

/**
 * 日志 Filter 示例
 * 功能：记录请求的 URI 和执行时间
 *
 * 知识点：
 * 1. Filter 的前置处理和后置处理
 * 2. 请求执行时间的统计
 * 3. FilterChain 的传递
 *
 * 面试要点：
 * - chain.doFilter() 前后的代码分别对应前置和后置处理
 * - Filter 可以统计请求执行时间
 * - Filter 的典型应用：日志、性能监控
 *
 * @author Mini Tomcat
 */
public class LoggingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("LoggingFilter 初始化");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // 前置处理：记录请求开始时间
        long startTime = System.currentTimeMillis();

        // 获取请求 URI（假设是 HttpServletRequest）
        String uri = "Unknown";
        if (request instanceof com.minitomcat.servlet.http.HttpServletRequest) {
            com.minitomcat.servlet.http.HttpServletRequest httpRequest =
                    (com.minitomcat.servlet.http.HttpServletRequest) request;
            uri = httpRequest.getRequestURI();
        }

        System.out.println("==================== LoggingFilter 前置处理 ====================");
        System.out.println("请求 URI: " + uri);
        System.out.println("请求开始时间: " + new java.util.Date(startTime));

        // 调用下一个 Filter 或 Servlet
        // 知识点：chain.doFilter() 将请求传递给下一个处理器
        chain.doFilter(request, response);

        // 后置处理：记录请求结束时间和执行时长
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("==================== LoggingFilter 后置处理 ====================");
        System.out.println("请求结束时间: " + new java.util.Date(endTime));
        System.out.println("请求执行时长: " + duration + " ms");
        System.out.println("================================================================");
    }

    @Override
    public void destroy() {
        System.out.println("LoggingFilter 销毁");
    }
}
