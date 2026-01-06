package filter;

import com.minitomcat.servlet.*;

import java.io.IOException;

/**
 * 编码 Filter 示例
 * 功能：设置请求和响应的字符编码为 UTF-8
 *
 * 知识点：
 * 1. Filter 的前置处理
 * 2. 编码问题的解决
 * 3. Filter 的典型应用场景
 *
 * 面试要点：
 * - Filter 可以统一设置字符编码
 * - 编码设置应该在读取参数之前
 * - 这是 Filter 最常见的应用场景之一
 *
 * @author Mini Tomcat
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 从配置中读取编码设置（如果有）
        String configEncoding = filterConfig.getInitParameter("encoding");
        if (configEncoding != null && !configEncoding.isEmpty()) {
            this.encoding = configEncoding;
        }

        System.out.println("EncodingFilter 初始化，编码: " + encoding);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        System.out.println("==================== EncodingFilter 前置处理 ====================");
        System.out.println("设置请求编码: " + encoding);
        System.out.println("设置响应编码: " + encoding);

        // 前置处理：设置编码
        // 知识点：必须在读取请求参数之前设置编码
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);
        response.setContentType("text/html; charset=" + encoding);

        // 调用下一个 Filter 或 Servlet
        chain.doFilter(request, response);

        // 这个 Filter 不需要后置处理
        System.out.println("==================== EncodingFilter 后置处理 ====================");
        System.out.println("编码设置完成");
    }

    @Override
    public void destroy() {
        System.out.println("EncodingFilter 销毁");
    }
}
