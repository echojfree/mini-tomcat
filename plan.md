# Mini Tomcat 实现计划

## 📋 项目概述

**目标**：手写一个简化版 Tomcat，覆盖 Java 后端面试核心知识点，通过实践掌握而非死记硬背八股文。

**技术栈**：
- 语言：Java 8+
- 构建工具：Maven
- 日志：SLF4J + Logback
- XML 解析：JAXP (DOM)
- 测试：JUnit 5

---

## 🎯 核心知识点覆盖矩阵

| 知识领域 | 涉及技术点 | 对应模块 |
|---------|-----------|---------|
| **网络编程** | ServerSocket、Socket、HTTP 协议 | Connector |
| **I/O 模型** | BIO、NIO (Selector/Channel/Buffer) | I/O 处理层 |
| **多线程** | ThreadPoolExecutor、线程安全、并发控制 | 线程池管理 |
| **并发集合** | ConcurrentHashMap、CopyOnWriteArrayList | Session/Context |
| **反射机制** | Class.forName、Method.invoke、动态代理 | Servlet 容器 |
| **类加载** | 自定义 ClassLoader、双亲委派、热部署 | WebappClassLoader |
| **设计模式** | 单例、工厂、责任链、观察者、模板方法 | 贯穿全项目 |
| **集合框架** | HashMap、ArrayList、LinkedList | 请求参数、Filter 链 |
| **JVM 调优** | 内存模型、GC 策略、对象池 | 性能优化模块 |
| **XML 解析** | DOM、SAX | web.xml 配置解析 |
| **注解处理** | 自定义注解、运行时注解扫描 | Servlet 3.0 注解 |

---

## 🏗️ 系统架构设计

### 整体架构（分层设计）

```
┌─────────────────────────────────────────────┐
│         Bootstrap (启动引导层)                │
├─────────────────────────────────────────────┤
│         Server (服务器管理层)                 │
├─────────────────────────────────────────────┤
│         Connector (连接器层)                  │
│  ┌──────────────┬──────────────────────┐   │
│  │ Endpoint     │  Processor           │   │
│  │ (Socket监听) │  (协议处理)           │   │
│  └──────────────┴──────────────────────┘   │
├─────────────────────────────────────────────┤
│         Container (容器层)                    │
│  ┌──────────────────────────────────────┐  │
│  │  Engine → Host → Context → Wrapper   │  │
│  └──────────────────────────────────────┘  │
├─────────────────────────────────────────────┤
│         Pipeline (管道层 - 责任链)            │
│  ┌──────────────────────────────────────┐  │
│  │  Valve1 → Valve2 → ... → BaseValve   │  │
│  └──────────────────────────────────────┘  │
├─────────────────────────────────────────────┤
│         Servlet Container (Servlet 容器)     │
│  ┌────────────┬──────────┬─────────────┐  │
│  │ Filter 链  │ Servlet  │ Listener    │  │
│  └────────────┴──────────┴─────────────┘  │
├─────────────────────────────────────────────┤
│         Session Manager (会话管理)           │
└─────────────────────────────────────────────┘
```

---

## 📦 模块划分

### 1. **mini-tomcat-core** (核心模块)

#### 1.1 启动引导模块 (Bootstrap)
- **功能**：JVM 启动入口，初始化类加载器
- **知识点**：类加载机制、双亲委派模型
- **核心类**：
  - `Bootstrap.java` - 主启动类
  - `ClassLoaderFactory.java` - 类加载器工厂

#### 1.2 服务器模块 (Server)
- **功能**：服务器生命周期管理
- **知识点**：单例模式、生命周期管理
- **核心类**：
  - `Server.java` - 服务器主类
  - `Service.java` - 服务组件
  - `Lifecycle.java` - 生命周期接口

#### 1.3 连接器模块 (Connector)
- **功能**：网络连接处理、HTTP 协议解析
- **知识点**：Socket 编程、NIO、线程池
- **核心类**：
  - `Connector.java` - 连接器主类
  - `Endpoint.java` - 端点抽象（BIO/NIO 实现）
  - `BioEndpoint.java` - BIO 实现
  - `NioEndpoint.java` - NIO 实现（高级特性）
  - `Processor.java` - 协议处理器
  - `HttpProcessor.java` - HTTP 协议处理
  - `ThreadPool.java` - 自定义线程池

#### 1.4 容器模块 (Container)
- **功能**：请求处理容器链
- **知识点**：组合模式、模板方法模式
- **核心类**：
  - `Container.java` - 容器接口
  - `Engine.java` - 引擎容器
  - `Host.java` - 虚拟主机容器
  - `Context.java` - 应用上下文容器
  - `Wrapper.java` - Servlet 包装器

#### 1.5 Pipeline 管道模块
- **功能**：请求处理管道（责任链）
- **知识点**：责任链模式、拦截器模式
- **核心类**：
  - `Pipeline.java` - 管道接口
  - `Valve.java` - 阀门接口
  - `StandardPipeline.java` - 标准管道实现
  - `StandardEngineValve.java` - 引擎阀门
  - `StandardHostValve.java` - 主机阀门
  - `StandardContextValve.java` - 上下文阀门
  - `StandardWrapperValve.java` - 包装器阀门

---

### 2. **mini-tomcat-servlet** (Servlet 容器)

#### 2.1 Servlet API 实现
- **功能**：实现 Servlet 规范核心接口
- **知识点**：接口设计、API 规范
- **核心类**：
  - `Servlet.java` - Servlet 接口
  - `HttpServlet.java` - HTTP Servlet 基类
  - `GenericServlet.java` - 通用 Servlet 基类
  - `ServletConfig.java` - Servlet 配置
  - `ServletContext.java` - Servlet 上下文

#### 2.2 Request/Response 封装
- **功能**：HTTP 请求响应封装
- **知识点**：外观模式、装饰器模式
- **核心类**：
  - `Request.java` - 请求接口
  - `HttpRequest.java` - HTTP 请求实现
  - `Response.java` - 响应接口
  - `HttpResponse.java` - HTTP 响应实现
  - `RequestFacade.java` - 请求外观类
  - `ResponseFacade.java` - 响应外观类

#### 2.3 Filter 过滤器链
- **功能**：请求过滤器链
- **知识点**：责任链模式
- **核心类**：
  - `Filter.java` - 过滤器接口
  - `FilterChain.java` - 过滤器链接口
  - `ApplicationFilterChain.java` - 过滤器链实现
  - `FilterConfig.java` - 过滤器配置

#### 2.4 Listener 监听器
- **功能**：事件监听机制
- **知识点**：观察者模式、事件驱动
- **核心类**：
  - `ServletContextListener.java` - 上下文监听器
  - `HttpSessionListener.java` - 会话监听器
  - `ServletRequestListener.java` - 请求监听器

---

### 3. **mini-tomcat-session** (会话管理)

#### 3.1 Session 管理
- **功能**：HTTP 会话管理
- **知识点**：ConcurrentHashMap、定时任务、过期策略
- **核心类**：
  - `Session.java` - 会话接口
  - `StandardSession.java` - 标准会话实现
  - `SessionManager.java` - 会话管理器
  - `SessionIdGenerator.java` - 会话 ID 生成器
  - `SessionExpirationChecker.java` - 会话过期检查器

#### 3.2 Cookie 处理
- **功能**：Cookie 解析与生成
- **知识点**：HTTP 协议、字符串解析
- **核心类**：
  - `Cookie.java` - Cookie 类
  - `CookieParser.java` - Cookie 解析器

---

### 4. **mini-tomcat-loader** (类加载模块)

#### 4.1 自定义类加载器
- **功能**：Web 应用类隔离、热部署
- **知识点**：ClassLoader、双亲委派、类隔离
- **核心类**：
  - `WebappClassLoader.java` - Web 应用类加载器
  - `SharedClassLoader.java` - 共享类加载器
  - `CommonClassLoader.java` - 公共类加载器

#### 4.2 热部署实现
- **功能**：监控文件变化，自动重新加载
- **知识点**：WatchService、类重载
- **核心类**：
  - `ReloadMonitor.java` - 重载监控器
  - `ReloadStrategy.java` - 重载策略

---

### 5. **mini-tomcat-config** (配置解析)

#### 5.1 XML 配置解析
- **功能**：解析 server.xml 和 web.xml
- **知识点**：DOM/SAX 解析、XML 规范
- **核心类**：
  - `ServerXmlParser.java` - server.xml 解析器
  - `WebXmlParser.java` - web.xml 解析器
  - `ConfigurationBuilder.java` - 配置构建器

#### 5.2 注解配置支持
- **功能**：支持 @WebServlet、@WebFilter 等注解
- **知识点**：注解处理、反射扫描
- **核心类**：
  - `AnnotationScanner.java` - 注解扫描器
  - `WebServlet.java` - 自定义注解
  - `WebFilter.java` - 自定义注解

---

### 6. **mini-tomcat-util** (工具模块)

#### 6.1 HTTP 工具
- **功能**：HTTP 协议相关工具
- **核心类**：
  - `HttpParser.java` - HTTP 请求解析
  - `HttpResponseBuilder.java` - HTTP 响应构建
  - `MimeTypeMapper.java` - MIME 类型映射
  - `UrlEncoder.java` - URL 编码工具

#### 6.2 I/O 工具
- **功能**：流处理、文件操作
- **核心类**：
  - `IOUtils.java` - I/O 工具类
  - `FileUtils.java` - 文件工具类
  - `ResourceLoader.java` - 资源加载器

#### 6.3 并发工具
- **功能**：线程安全工具
- **核心类**：
  - `ThreadPoolFactory.java` - 线程池工厂
  - `ConcurrentCache.java` - 并发缓存

---

## 🚀 分阶段实现步骤

### **第一阶段：基础 HTTP 服务器 (Week 1-2)**

#### 目标
实现基本的 HTTP 请求响应功能

#### 任务清单
1. **项目初始化**
   - 创建 Maven 多模块项目
   - 配置 pom.xml 依赖
   - 搭建基础包结构

2. **BIO Socket 服务器**
   - 实现 ServerSocket 监听
   - 处理客户端连接
   - 读取 HTTP 请求字节流
   - 返回简单 HTTP 响应

3. **HTTP 协议解析**
   - 解析请求行（方法、URI、协议版本）
   - 解析请求头（Header）
   - 解析请求体（Body）
   - 封装 Request 对象

4. **HTTP 响应构建**
   - 构建响应状态行
   - 设置响应头
   - 写入响应体
   - 封装 Response 对象

5. **静态资源处理**
   - 读取 HTML/CSS/JS/图片文件
   - MIME 类型识别
   - 返回静态文件内容

#### 验证目标
- 浏览器访问 http://localhost:8080/index.html 能正确返回页面
- 支持 GET 请求静态资源

---

### **第二阶段：Servlet 容器 (Week 3-4)**

#### 目标
实现 Servlet 规范核心功能

#### 任务清单
1. **Servlet API 实现**
   - 定义 Servlet 接口
   - 实现 GenericServlet 抽象类
   - 实现 HttpServlet 基类（doGet/doPost）
   - 定义 ServletConfig、ServletContext

2. **Servlet 生命周期管理**
   - Servlet 初始化（init）
   - 请求处理（service）
   - 销毁（destroy）
   - 单例模式管理

3. **动态 Servlet 调用**
   - 使用反射加载 Servlet 类
   - 根据 URL 映射调用对应 Servlet
   - 传递 Request/Response 对象

4. **Request/Response 增强**
   - 实现 getParameter 方法
   - 实现 getAttribute/setAttribute
   - 实现 getHeader/setHeader
   - 实现请求转发（forward）

#### 验证目标
- 编写测试 Servlet 能被正确调用
- 支持表单提交（POST 请求）

---

### **第三阶段：多线程与线程池 (Week 5)**

#### 目标
提升并发处理能力

#### 任务清单
1. **自定义线程池实现**
   - 核心线程池设计
   - 任务队列（BlockingQueue）
   - 拒绝策略
   - 线程工厂

2. **使用 JDK ThreadPoolExecutor**
   - 配置核心参数
   - 监控线程池状态
   - 优雅关闭

3. **线程安全改造**
   - Servlet 容器线程安全
   - 共享资源加锁
   - 使用 ConcurrentHashMap

4. **性能测试**
   - JMeter 压力测试
   - 对比单线程 vs 多线程性能

#### 验证目标
- 支持 1000+ 并发请求
- CPU 利用率合理

---

### **第四阶段：Filter 与 Listener (Week 6)**

#### 目标
实现过滤器链和监听器机制

#### 任务清单
1. **Filter 接口定义**
   - Filter 生命周期
   - FilterConfig 配置
   - FilterChain 责任链

2. **Filter 链实现**
   - 构建 Filter 链表
   - 按顺序执行 Filter
   - 支持 doFilter 链式调用

3. **Listener 机制**
   - ServletContextListener
   - HttpSessionListener
   - ServletRequestListener
   - 事件触发机制

4. **编写测试 Filter**
   - 编码过滤器
   - 日志过滤器
   - 权限验证过滤器

#### 验证目标
- Filter 链按配置顺序执行
- Listener 能监听生命周期事件

---

### **第五阶段：Session 管理 (Week 7)**

#### 目标
实现会话跟踪功能

#### 任务清单
1. **Session 接口设计**
   - Session ID 生成（UUID）
   - Session 数据存储（ConcurrentHashMap）
   - Session 过期时间

2. **Cookie 处理**
   - 解析 Cookie 请求头
   - 生成 Set-Cookie 响应头
   - JSESSIONID 管理

3. **Session 过期检查**
   - 后台定时任务
   - ScheduledExecutorService
   - 清理过期 Session

4. **Session 持久化（可选）**
   - 序列化到文件
   - Redis 存储

#### 验证目标
- 多次请求能保持 Session
- Session 过期后自动失效

---

### **第六阶段：类加载与热部署 (Week 8)**

#### 目标
实现自定义类加载器和热部署

#### 任务清单
1. **自定义 WebappClassLoader**
   - 打破双亲委派
   - 实现类隔离
   - 加载 WEB-INF/classes 和 lib

2. **热部署实现**
   - 监控 class 文件变化
   - 重新创建 ClassLoader
   - 重新加载 Servlet

3. **类加载顺序优化**
   - 先加载 Web 应用类
   - 再委派父加载器

#### 验证目标
- 修改 Servlet 代码后自动重新加载
- 不同 Web 应用类互不影响

---

### **第七阶段：配置解析 (Week 9)**

#### 目标
支持 XML 和注解配置

#### 任务清单
1. **web.xml 解析**
   - DOM 解析 XML
   - 解析 servlet 配置
   - 解析 filter 配置
   - 解析 listener 配置
   - 解析 session-timeout

2. **server.xml 解析**
   - 解析 Connector 配置
   - 解析 Host/Context 配置

3. **注解配置支持**
   - 定义 @WebServlet 注解
   - 扫描 classpath
   - 解析注解参数

#### 验证目标
- 通过 web.xml 配置 Servlet
- 通过 @WebServlet 注解注册 Servlet

---

### **第八阶段：NIO 支持（高级特性）(Week 10)**

#### 目标
实现 NIO 非阻塞 I/O

#### 任务清单
1. **NIO Endpoint 实现**
   - Selector 多路复用
   - Channel 通道管理
   - ByteBuffer 缓冲区

2. **NIO Processor**
   - 非阻塞读取
   - 非阻塞写入
   - 事件驱动模型

3. **性能对比测试**
   - BIO vs NIO 压测对比
   - 高并发场景验证

#### 验证目标
- NIO 模式下支持 10000+ 并发连接

---

### **第九阶段：容器架构完善 (Week 11)**

#### 目标
实现 Engine → Host → Context → Wrapper 容器链

#### 任务清单
1. **Container 接口定义**
   - 父子容器关系
   - Pipeline/Valve 集成
   - 生命周期管理

2. **实现四级容器**
   - Engine：管理多个 Host
   - Host：虚拟主机，管理多个 Context
   - Context：Web 应用，管理多个 Wrapper
   - Wrapper：Servlet 包装器

3. **Pipeline/Valve 集成**
   - 每个容器关联一个 Pipeline
   - 请求逐级传递

#### 验证目标
- 请求能正确通过容器链
- 支持多应用部署

---

### **第十阶段：优化与测试 (Week 12)**

#### 目标
性能优化、单元测试、文档完善

#### 任务清单
1. **性能优化**
   - 对象池（减少 GC）
   - 缓存优化
   - 线程池调优
   - I/O 优化

2. **单元测试**
   - JUnit 5 测试用例
   - 覆盖核心模块
   - Mock 测试

3. **文档编写**
   - README.md
   - 架构设计文档
   - API 文档
   - 知识点总结

4. **示例应用**
   - 编写示例 Servlet
   - 部署示例 Web 应用

#### 验证目标
- 单元测试覆盖率 > 70%
- 性能满足预期指标

---

## 🎓 面试知识点实战总结

### 1. 网络编程
**问题**：如何实现一个简单的 HTTP 服务器？
**实战**：`mini-tomcat-core` 中的 `BioEndpoint` 和 `HttpProcessor`

### 2. 多线程与并发
**问题**：如何设计一个线程池？线程安全如何保证？
**实战**：`ThreadPool` 模块，`ConcurrentHashMap` 在 Session 管理中的应用

### 3. I/O 模型
**问题**：BIO 和 NIO 的区别？如何实现 NIO？
**实战**：`BioEndpoint` vs `NioEndpoint` 对比实现

### 4. 反射机制
**问题**：反射的应用场景？如何动态加载类？
**实战**：Servlet 动态加载和调用

### 5. 类加载机制
**问题**：双亲委派模型是什么？如何打破？
**实战**：`WebappClassLoader` 自定义类加载器

### 6. 设计模式
**问题**：常用设计模式有哪些？
**实战**：
- 单例：`ServletContext`
- 工厂：`ClassLoaderFactory`
- 责任链：`FilterChain`、`Pipeline/Valve`
- 观察者：`Listener` 机制
- 模板方法：`HttpServlet`
- 外观：`RequestFacade`/`ResponseFacade`

### 7. 集合框架
**问题**：HashMap 和 ConcurrentHashMap 区别？
**实战**：Request 参数存储 vs Session 并发存储

### 8. JVM 调优
**问题**：如何减少 GC 压力？
**实战**：对象池复用、缓存优化

### 9. XML 解析
**问题**：DOM 和 SAX 的区别？
**实战**：`WebXmlParser` 配置解析

### 10. 注解处理
**问题**：如何自定义注解并处理？
**实战**：`@WebServlet` 注解扫描

---

## 📊 项目结构示例

```
mini-tomcat/
├── pom.xml                          # 父 POM
├── plan.md                          # 本实现计划
├── README.md                        # 项目说明
├── mini-tomcat-core/                # 核心模块
│   ├── src/main/java/
│   │   └── com/minitomcat/
│   │       ├── bootstrap/           # 启动引导
│   │       ├── server/              # 服务器
│   │       ├── connector/           # 连接器
│   │       ├── container/           # 容器
│   │       └── pipeline/            # 管道
│   └── pom.xml
├── mini-tomcat-servlet/             # Servlet 容器
│   ├── src/main/java/
│   │   └── com/minitomcat/servlet/
│   │       ├── api/                 # Servlet API
│   │       ├── http/                # HTTP 封装
│   │       ├── filter/              # Filter 链
│   │       └── listener/            # Listener
│   └── pom.xml
├── mini-tomcat-session/             # 会话管理
│   └── pom.xml
├── mini-tomcat-loader/              # 类加载
│   └── pom.xml
├── mini-tomcat-config/              # 配置解析
│   └── pom.xml
├── mini-tomcat-util/                # 工具类
│   └── pom.xml
└── mini-tomcat-examples/            # 示例应用
    └── pom.xml
```

---

## 🔧 技术选型建议

### 必选技术
- **JDK 8+**：Lambda、Stream API
- **Maven**：依赖管理
- **SLF4J + Logback**：日志
- **JUnit 5**：单元测试

### 可选技术
- **Apache Commons**：工具类增强
- **Netty**：NIO 框架参考（可选）
- **Jackson**：JSON 处理（REST API）
- **Redis**：Session 持久化

---

## 📚 学习资源推荐

### 源码阅读
1. **Tomcat 官方源码**（简化版参考）
2. **Jetty**（更轻量级）

### 书籍
1. 《How Tomcat Works》（中文版：深入剖析 Tomcat）
2. 《Java 并发编程实战》
3. 《深入理解 Java 虚拟机》

### 文档
1. Servlet 3.1 规范
2. HTTP/1.1 RFC 2616

---

## ✅ 验收标准

### 功能性
- [ ] 支持静态资源访问
- [ ] 支持 Servlet 动态调用
- [ ] 支持 Filter 过滤器链
- [ ] 支持 Session 会话管理
- [ ] 支持 web.xml 配置
- [ ] 支持注解配置
- [ ] 支持热部署
- [ ] 支持多线程并发

### 性能指标
- [ ] 1000 并发 QPS > 5000（BIO）
- [ ] 10000 并发连接（NIO）
- [ ] 响应时间 < 100ms（静态资源）

### 代码质量
- [ ] 单元测试覆盖率 > 70%
- [ ] 无严重 Bug
- [ ] 代码符合阿里巴巴 Java 规范

### 文档完善
- [ ] 架构设计文档
- [ ] 知识点总结
- [ ] 使用示例

---

## 🎯 进阶扩展方向

### 1. 高级特性
- AIO (异步 I/O)
- WebSocket 支持
- HTTP/2 协议
- HTTPS (SSL/TLS)

### 2. 分布式
- Session 共享（Redis）
- 集群部署
- 负载均衡

### 3. 性能优化
- Zero-Copy（零拷贝）
- 内存池
- 异步日志

### 4. 监控运维
- JMX 监控
- Metrics 指标
- 健康检查

---

## 📅 时间规划建议

- **总时长**：12 周（3 个月）
- **每周投入**：15-20 小时
- **里程碑**：
  - Week 4：基础 HTTP + Servlet
  - Week 8：完整容器 + 热部署
  - Week 12：优化完成，准备面试

---

## 💡 面试准备建议

### 1. 项目亮点提炼
- 自定义类加载器实现
- NIO 高并发处理
- 责任链模式的多处应用
- 线程池参数调优经验

### 2. 常见面试问题
- "介绍一下你的 Mini Tomcat 项目"
- "如何实现热部署的？"
- "线程池参数如何设置？"
- "如何保证线程安全？"
- "BIO 和 NIO 的区别？"

### 3. 深度问题准备
- Tomcat 类加载器体系
- Servlet 生命周期
- Filter 执行顺序
- Session 共享方案

---

**祝你实现顺利！通过这个项目，你将深刻理解 Java 后端核心技术栈。** 🚀
