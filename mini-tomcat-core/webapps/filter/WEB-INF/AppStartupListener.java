package filter;

import com.minitomcat.servlet.ServletContext;
import com.minitomcat.servlet.ServletContextEvent;
import com.minitomcat.servlet.ServletContextListener;

/**
 * 应用启动 Listener 示例
 * 功能：在应用启动和关闭时执行初始化和清理工作
 *
 * 知识点：
 * 1. ServletContextListener 的使用
 * 2. 应用生命周期管理
 * 3. 全局资源的初始化和清理
 *
 * 面试要点：
 * - Listener 在 Filter 和 Servlet 之前初始化
 * - 典型应用：数据库连接池初始化、定时任务启动、缓存加载
 * - contextInitialized 在应用启动时调用
 * - contextDestroyed 在应用关闭时调用
 *
 * @author Mini Tomcat
 */
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        System.out.println("============================================================");
        System.out.println("应用启动 Listener：contextInitialized");
        System.out.println("应用上下文路径: " + context.getContextPath());
        System.out.println("应用根目录: " + context.getRealPath("/"));
        System.out.println("============================================================");

        // 模拟初始化工作
        // 1. 加载配置文件
        System.out.println("加载配置文件...");

        // 2. 初始化数据库连接池
        System.out.println("初始化数据库连接池...");

        // 3. 启动定时任务
        System.out.println("启动定时任务...");

        // 4. 加载缓存数据
        System.out.println("加载缓存数据...");

        // 5. 将全局资源存储到 ServletContext
        context.setAttribute("appStartTime", System.currentTimeMillis());
        context.setAttribute("appName", "Filter 测试应用");

        System.out.println("应用初始化完成！");
        System.out.println("============================================================");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        System.out.println("============================================================");
        System.out.println("应用关闭 Listener：contextDestroyed");
        System.out.println("============================================================");

        // 模拟清理工作
        // 1. 关闭数据库连接池
        System.out.println("关闭数据库连接池...");

        // 2. 停止定时任务
        System.out.println("停止定时任务...");

        // 3. 清理缓存
        System.out.println("清理缓存...");

        // 4. 计算应用运行时间
        Long startTime = (Long) context.getAttribute("appStartTime");
        if (startTime != null) {
            long runTime = System.currentTimeMillis() - startTime;
            System.out.println("应用运行时间: " + (runTime / 1000) + " 秒");
        }

        System.out.println("应用清理完成！");
        System.out.println("============================================================");
    }
}
