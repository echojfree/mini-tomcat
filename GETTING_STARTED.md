# Mini Tomcat 入门指南

本文档提供详细的 Mini Tomcat 集成和使用指南，帮助你在自己的项目中快速上手。

## 目录

- [快速开始](#快速开始)
- [集成方式](#集成方式)
- [开发自定义 Servlet](#开发自定义-servlet)
- [Filter 和 Listener 使用](#filter-和-listener-使用)
- [配置选项](#配置选项)
- [常见问题](#常见问题)

---

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/yourusername/mini-tomcat.git
cd mini-tomcat
```

### 2. 编译项目

```bash
mvn clean compile
```

### 3. 启动服务器

**BIO 模式（默认）:**
```bash
java -cp "mini-tomcat-servlet/target/classes;mini-tomcat-core/target/classes" com.minitomcat.BootstrapServer
```

**NIO 模式:**
```bash
java -cp "mini-tomcat-servlet/target/classes;mini-tomcat-core/target/classes" com.minitomcat.BootstrapServer nio 8090
```

### 4. 测试访问

浏览器访问：
- Servlet 示例: `http://localhost:8080/hello?name=World`
- 静态资源: `http://localhost:8080/test.html`

---

## 集成方式

### 方式一：作为 Maven 依赖（推荐）

#### 1. 安装到本地 Maven 仓库

```bash
cd mini-tomcat
mvn clean install
```

#### 2. 在你的项目中添加依赖

```xml
<dependencies>
    <!-- Mini Tomcat Servlet API -->
    <dependency>
        <groupId>com.minitomcat</groupId>
        <artifactId>mini-tomcat-servlet</artifactId>
        <version>1.0-SNAPSHOT</version>
    </dependency>

    <!-- Mini Tomcat Core（嵌入式使用） -->
    <dependency>
        <groupId>com.minitomcat</groupId>
        <artifactId>mini-tomcat-core</artifactId>
        <version>1.0-SNAPSHOT</version>
    </dependency>
</dependencies>
```

### 方式二：嵌入式服务器使用

在你的应用程序中嵌入 Mini Tomcat：

```java
package com.example.myapp;

import com.minitomcat.server.NIOServer;
import com.minitomcat.servlet.Servlet;
import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

public class EmbeddedServerExample {

    public static void main(String[] args) throws Exception {
        // 1. 创建 NIO 服务器
        NIOServer server = new NIOServer(8080);

        // 2. 注册自定义 Servlet
        server.addServlet("/api/users", new UserServlet());
        server.addServlet("/api/orders", new OrderServlet());

        // 3. 启动服务器
        System.out.println("嵌入式服务器启动在端口 8080...");
        server.start();

        // 4. 添加优雅关闭钩子
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("正在关闭服务器...");
            server.shutdown();
        }));
    }
}

// 自定义 Servlet 示例
class UserServlet implements Servlet {

    @Override
    public void init() {
        System.out.println("UserServlet 初始化");
    }

    @Override
    public void service(ServletRequest request, ServletResponse response) throws Exception {
        String method = request.getParameter("method");

        if ("list".equals(method)) {
            response.setContentType("application/json");
            response.getWriter().write("{\"users\": [\"Alice\", \"Bob\", \"Charlie\"]}");
        } else if ("get".equals(method)) {
            String id = request.getParameter("id");
            response.setContentType("application/json");
            response.getWriter().write("{\"id\": \"" + id + "\", \"name\": \"User" + id + "\"}");
        } else {
            response.sendError(400, "不支持的方法: " + method);
        }
    }

    @Override
    public void destroy() {
        System.out.println("UserServlet 销毁");
    }
}
```

---

## 开发自定义 Servlet

### 步骤 1: 实现 Servlet 接口

```java
package com.example.servlet;

import com.minitomcat.servlet.Servlet;
import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

/**
 * 计算器 Servlet 示例
 */
public class CalculatorServlet implements Servlet {

    @Override
    public void init() {
        System.out.println("CalculatorServlet 初始化完成");
    }

    @Override
    public void service(ServletRequest request, ServletResponse response) throws Exception {
        // 1. 获取请求参数
        String operation = request.getParameter("op");
        String num1Str = request.getParameter("num1");
        String num2Str = request.getParameter("num2");

        // 2. 参数验证
        if (operation == null || num1Str == null || num2Str == null) {
            response.sendError(400, "缺少必需参数: op, num1, num2");
            return;
        }

        try {
            // 3. 业务逻辑处理
            double num1 = Double.parseDouble(num1Str);
            double num2 = Double.parseDouble(num2Str);
            double result;

            switch (operation) {
                case "add":
                    result = num1 + num2;
                    break;
                case "subtract":
                    result = num1 - num2;
                    break;
                case "multiply":
                    result = num1 * num2;
                    break;
                case "divide":
                    if (num2 == 0) {
                        response.sendError(400, "除数不能为 0");
                        return;
                    }
                    result = num1 / num2;
                    break;
                default:
                    response.sendError(400, "不支持的操作: " + operation);
                    return;
            }

            // 4. 构造响应
            response.setContentType("application/json");
            response.getWriter().write(String.format(
                "{\"operation\": \"%s\", \"num1\": %.2f, \"num2\": %.2f, \"result\": %.2f}",
                operation, num1, num2, result
            ));

        } catch (NumberFormatException e) {
            response.sendError(400, "数字格式错误: " + e.getMessage());
        }
    }

    @Override
    public void destroy() {
        System.out.println("CalculatorServlet 销毁");
    }
}
```

### 步骤 2: 注册 Servlet

在 `BootstrapServer.java` 中注册：

```java
// 注册计算器 Servlet
servletMap.put("/calculator", new CalculatorServlet());
```

### 步骤 3: 测试 Servlet

```bash
# 加法
curl "http://localhost:8080/calculator?op=add&num1=10&num2=5"

# 减法
curl "http://localhost:8080/calculator?op=subtract&num1=10&num2=5"

# 乘法
curl "http://localhost:8080/calculator?op=multiply&num1=10&num2=5"

# 除法
curl "http://localhost:8080/calculator?op=divide&num1=10&num2=2"
```

---

## Filter 和 Listener 使用

### Filter 示例：日志过滤器

```java
package com.example.filter;

import com.minitomcat.filter.Filter;
import com.minitomcat.filter.FilterChain;
import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

/**
 * 日志过滤器 - 记录所有请求
 */
public class LoggingFilter implements Filter {

    @Override
    public void init() {
        System.out.println("LoggingFilter 初始化");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws Exception {
        // 前置处理：记录请求开始
        long startTime = System.currentTimeMillis();
        String uri = request.getRequestURI();
        System.out.println("[REQUEST] 开始处理: " + uri);

        try {
            // 调用下一个过滤器或 Servlet
            chain.doFilter(request, response);

            // 后置处理：记录请求完成
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("[REQUEST] 处理完成: " + uri + " (耗时: " + duration + "ms)");

        } catch (Exception e) {
            // 异常处理：记录错误
            System.err.println("[REQUEST] 处理失败: " + uri + " - " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void destroy() {
        System.out.println("LoggingFilter 销毁");
    }
}
```

### Filter 示例：认证过滤器

```java
package com.example.filter;

import com.minitomcat.filter.Filter;
import com.minitomcat.filter.FilterChain;
import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

/**
 * 认证过滤器 - 验证访问权限
 */
public class AuthenticationFilter implements Filter {

    private static final String AUTH_TOKEN = "secret-token-123";

    @Override
    public void init() {
        System.out.println("AuthenticationFilter 初始化");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws Exception {
        // 获取认证令牌
        String token = request.getParameter("token");

        // 验证令牌
        if (AUTH_TOKEN.equals(token)) {
            // 认证通过，继续执行
            chain.doFilter(request, response);
        } else {
            // 认证失败，返回 401 错误
            response.sendError(401, "认证失败: 无效的令牌");
        }
    }

    @Override
    public void destroy() {
        System.out.println("AuthenticationFilter 销毁");
    }
}
```

### Listener 示例：会话监听器

```java
package com.example.listener;

import com.minitomcat.listener.SessionListener;
import com.minitomcat.session.Session;

/**
 * 会话监听器 - 监控会话生命周期
 */
public class SessionStatisticsListener implements SessionListener {

    private int activeSessions = 0;
    private int totalCreated = 0;

    @Override
    public void sessionCreated(Session session) {
        activeSessions++;
        totalCreated++;
        System.out.println("[SESSION] 创建: " + session.getId() +
                          " (活跃: " + activeSessions + ", 总计: " + totalCreated + ")");
    }

    @Override
    public void sessionDestroyed(Session session) {
        activeSessions--;
        System.out.println("[SESSION] 销毁: " + session.getId() +
                          " (活跃: " + activeSessions + ")");
    }

    public int getActiveSessions() {
        return activeSessions;
    }

    public int getTotalCreated() {
        return totalCreated;
    }
}
```

### 注册 Filter 和 Listener

```java
// 在 BootstrapServer 中注册
FilterChain chain = new FilterChainImpl();
chain.addFilter(new LoggingFilter());
chain.addFilter(new AuthenticationFilter());

SessionManager sessionManager = new SessionManager();
sessionManager.addListener(new SessionStatisticsListener());
```

---

## 配置选项

### 命令行参数

```bash
# 格式
java -cp <classpath> com.minitomcat.BootstrapServer [mode] [port]

# 示例
java -cp "mini-tomcat-servlet/target/classes;mini-tomcat-core/target/classes" \
     com.minitomcat.BootstrapServer nio 8090
```

**参数说明:**
- `mode`: 服务器模式
  - `bio`: BIO 阻塞 I/O 模式（默认）
  - `nio`: NIO 非阻塞 I/O 模式（推荐）
- `port`: 端口号（默认 8080）

### 系统属性配置

```bash
# 设置线程池大小
java -Dthread.pool.size=50 -cp <classpath> com.minitomcat.BootstrapServer

# 设置会话超时时间（秒）
java -Dsession.timeout=1800 -cp <classpath> com.minitomcat.BootstrapServer

# 设置静态资源目录
java -Dwebapp.dir=/path/to/webapps -cp <classpath> com.minitomcat.BootstrapServer

# 组合使用
java -Dthread.pool.size=50 \
     -Dsession.timeout=1800 \
     -Dwebapp.dir=./webapps \
     -cp "mini-tomcat-servlet/target/classes;mini-tomcat-core/target/classes" \
     com.minitomcat.BootstrapServer nio 8090
```

### 编程式配置（嵌入式使用）

```java
// 创建自定义配置的服务器
NIOServer server = new NIOServer(8080);

// 配置线程池
server.setThreadPoolSize(100);
server.setCorePoolSize(20);
server.setMaxPoolSize(100);

// 配置会话管理
server.setSessionTimeout(1800); // 30 分钟

// 配置静态资源
server.setWebappDir("./webapps");

// 配置容器层次结构
StandardEngine engine = new StandardEngine();
engine.setName("Mini-Tomcat");

StandardHost host = new StandardHost();
host.setName("localhost");
engine.addChild(host);

StandardContext context = new StandardContext();
context.setPath("/myapp");
context.setDocBase("./webapps/myapp");
host.addChild(context);

server.setEngine(engine);

// 启动服务器
server.start();
```

---

## 常见问题

### Q1: 端口被占用怎么办？

**问题:** 启动时报错 `java.net.BindException: Address already in use`

**解决方案:**
```bash
# Windows - 查找占用端口的进程
netstat -ano | findstr :8080
taskkill /PID <进程ID> /F

# Linux/Mac - 查找并终止进程
lsof -i :8080
kill -9 <进程ID>

# 或者使用其他端口
java -cp <classpath> com.minitomcat.BootstrapServer nio 9090
```

### Q2: 静态资源无法访问？

**问题:** 访问 HTML/CSS/JS 文件返回 404

**解决方案:**
1. 检查文件位置：确保文件在 `mini-tomcat-core/webapps/` 目录下
2. 检查文件权限：确保文件可读
3. 检查 URL 路径：使用正确的相对路径（如 `/test.html`）

```bash
# 正确的文件结构
mini-tomcat-core/
└── webapps/
    ├── test.html      # 访问 http://localhost:8080/test.html
    ├── css/
    │   └── style.css  # 访问 http://localhost:8080/css/style.css
    └── js/
        └── app.js     # 访问 http://localhost:8080/js/app.js
```

### Q3: Servlet 返回中文乱码？

**问题:** 响应中的中文显示为乱码或问号

**解决方案:**
```java
@Override
public void service(ServletRequest request, ServletResponse response) throws Exception {
    // 设置响应编码和内容类型
    response.setCharacterEncoding("UTF-8");
    response.setContentType("text/html; charset=UTF-8");

    response.getWriter().write("你好，世界！");
}
```

### Q4: 如何调试 Servlet？

**方法 1: 添加日志输出**
```java
@Override
public void service(ServletRequest request, ServletResponse response) throws Exception {
    System.out.println("收到请求: " + request.getRequestURI());
    System.out.println("参数: " + request.getParameter("name"));

    // 业务逻辑...

    System.out.println("响应完成");
}
```

**方法 2: 使用 IDE 断点调试**
1. 在 IntelliJ IDEA 中打开项目
2. 在 Servlet 的 `service()` 方法中设置断点
3. 以 Debug 模式运行 `BootstrapServer`
4. 发送请求触发断点

### Q5: Session 不生效？

**问题:** 无法获取或存储 Session 数据

**解决方案:**
```java
// 1. 确保启用了 Session 管理器
SessionManager sessionManager = new SessionManager();

// 2. 在 Servlet 中正确使用 Session
@Override
public void service(ServletRequest request, ServletResponse response) throws Exception {
    Session session = request.getSession(true); // true 表示不存在则创建

    // 存储数据
    session.setAttribute("user", "Alice");

    // 读取数据
    String user = (String) session.getAttribute("user");

    response.getWriter().write("当前用户: " + user);
}

// 3. 客户端需要支持 Cookie（浏览器自动支持）
```

### Q6: 如何实现文件上传？

**示例代码:**
```java
public class FileUploadServlet implements Servlet {

    @Override
    public void service(ServletRequest request, ServletResponse response) throws Exception {
        // 1. 检查是否为 multipart/form-data 请求
        String contentType = request.getContentType();
        if (contentType == null || !contentType.startsWith("multipart/form-data")) {
            response.sendError(400, "请求必须是 multipart/form-data 格式");
            return;
        }

        // 2. 解析请求体（简化示例，实际需要完整的 multipart 解析）
        InputStream input = request.getInputStream();
        String filename = request.getParameter("filename");

        // 3. 保存文件
        String uploadDir = "./uploads/";
        new File(uploadDir).mkdirs();

        try (FileOutputStream output = new FileOutputStream(uploadDir + filename)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        }

        // 4. 返回结果
        response.setContentType("application/json");
        response.getWriter().write("{\"status\": \"success\", \"filename\": \"" + filename + "\"}");
    }
}
```

### Q7: 如何优化性能？

**优化建议:**

1. **使用 NIO 模式**
   ```bash
   java -cp <classpath> com.minitomcat.BootstrapServer nio 8080
   ```

2. **调整线程池大小**
   ```bash
   java -Dthread.pool.size=100 -cp <classpath> com.minitomcat.BootstrapServer
   ```

3. **启用响应缓存（自定义实现）**
   ```java
   // 在 Servlet 中实现缓存逻辑
   private static final Map<String, String> cache = new ConcurrentHashMap<>();

   @Override
   public void service(ServletRequest request, ServletResponse response) throws Exception {
       String key = request.getRequestURI();

       String cached = cache.get(key);
       if (cached != null) {
           response.getWriter().write(cached);
           return;
       }

       // 生成响应...
       String result = generateResponse();
       cache.put(key, result);

       response.getWriter().write(result);
   }
   ```

4. **使用连接池（数据库访问）**
   ```java
   // 使用 HikariCP 等连接池
   HikariConfig config = new HikariConfig();
   config.setJdbcUrl("jdbc:mysql://localhost:3306/mydb");
   config.setUsername("user");
   config.setPassword("password");
   config.setMaximumPoolSize(20);

   HikariDataSource dataSource = new HikariDataSource(config);
   ```

---

## 进阶主题

### 自定义 ClassLoader

```java
// 为每个 Web 应用创建独立的 ClassLoader
WebappClassLoader classLoader = new WebappClassLoader(
    new URL[]{new URL("file:///path/to/WEB-INF/classes/")},
    Thread.currentThread().getContextClassLoader()
);

// 加载应用特定的类
Class<?> servletClass = classLoader.loadClass("com.example.MyServlet");
Servlet servlet = (Servlet) servletClass.newInstance();
```

### 实现 RESTful API

```java
public class RestfulServlet implements Servlet {

    @Override
    public void service(ServletRequest request, ServletResponse response) throws Exception {
        String uri = request.getRequestURI();
        String method = request.getMethod(); // 需要扩展 ServletRequest 接口

        // 路由分发
        if (uri.startsWith("/api/users")) {
            handleUsers(method, request, response);
        } else if (uri.startsWith("/api/orders")) {
            handleOrders(method, request, response);
        } else {
            response.sendError(404, "资源未找到");
        }
    }

    private void handleUsers(String method, ServletRequest request, ServletResponse response)
            throws Exception {
        response.setContentType("application/json");

        switch (method) {
            case "GET":
                response.getWriter().write("{\"users\": [...]}");
                break;
            case "POST":
                response.getWriter().write("{\"status\": \"created\"}");
                break;
            case "PUT":
                response.getWriter().write("{\"status\": \"updated\"}");
                break;
            case "DELETE":
                response.getWriter().write("{\"status\": \"deleted\"}");
                break;
            default:
                response.sendError(405, "方法不支持");
        }
    }
}
```

---

## 学习路径建议

1. **入门阶段（1-2 天）**
   - 阅读 README.md 了解项目结构
   - 运行示例代码，测试基本功能
   - 开发简单的 HelloWorld Servlet

2. **进阶阶段（3-5 天）**
   - 深入理解 Servlet 生命周期
   - 实现 Filter 和 Listener
   - 学习 Session 管理机制
   - 开发一个简单的 CRUD 应用

3. **高级阶段（1-2 周）**
   - 研究容器架构（Engine/Host/Context/Wrapper）
   - 理解 Pipeline/Valve 设计模式
   - 学习 NIO 和 BIO 的区别
   - 阅读源码，分析设计思想

4. **面试准备（1 周）**
   - 学习 docs/KNOWLEDGE.md 中的知识点
   - 总结项目中的设计模式应用
   - 准备技术难点的讲解
   - 模拟面试问答

---

## 联系与反馈

- **问题反馈**: 在 GitHub Issues 中提交
- **功能建议**: 在 GitHub Discussions 中讨论
- **贡献代码**: 提交 Pull Request

---

## 许可证

本项目采用 MIT 许可证，详见 LICENSE 文件。

---

**祝你学习愉快！如有问题，欢迎随时交流。** 🚀
