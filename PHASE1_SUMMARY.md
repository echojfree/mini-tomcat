# Mini Tomcat - 第一阶段完成总结

## 🎉 恭喜！第一阶段开发完成

**时间**: 2026-01-05
**标签**: v1.0-phase1
**提交**: 22f1387

---

## ✅ 完成功能

### 1. 核心功能
- ✅ **BIO Socket 服务器**: 使用 `ServerSocket` 实现基础 HTTP 服务器
- ✅ **HTTP 协议解析**: 完整解析请求行、请求头、请求体、查询参数
- ✅ **HTTP 响应构建**: 构建标准 HTTP 响应（状态行、响应头、响应体）
- ✅ **静态资源处理**: 支持 HTML、CSS、JS、图片等静态文件访问
- ✅ **MIME 类型识别**: 自动识别文件类型并设置 Content-Type
- ✅ **路径安全检查**: 防止路径穿越攻击（Path Traversal）

### 2. 项目结构
```
mini-tomcat/
├── mini-tomcat-core/          # 核心模块
│   ├── Bootstrap.java         # 启动类
│   ├── BioEndpoint.java       # BIO 端点
│   ├── HttpProcessor.java     # HTTP 处理器
│   ├── RequestHandler.java    # 请求处理器接口
│   └── StaticResourceHandler.java  # 静态资源处理器
├── mini-tomcat-util/          # 工具模块
│   ├── HttpRequest.java       # HTTP 请求对象
│   ├── HttpRequestParser.java # HTTP 请求解析器
│   ├── HttpResponse.java      # HTTP 响应对象
│   ├── HttpResponseBuilder.java # HTTP 响应构建器
│   └── MimeTypeMapper.java    # MIME 类型映射
└── webapps/                   # 静态资源目录
    ├── index.html             # 欢迎页面
    ├── style.css              # 样式表
    └── script.js              # JavaScript
```

---

## 📚 涉及的 Java 知识点

### 1. **网络编程**
- `ServerSocket` 和 `Socket` 的使用
- TCP 三次握手理解
- `accept()` 阻塞方法
- 输入输出流获取

**面试要点**:
- Q: 如何创建一个简单的 HTTP 服务器？
- A: 使用 ServerSocket 监听端口，accept() 接受连接，从 Socket 获取输入输出流，解析 HTTP 请求并构建响应。

### 2. **HTTP 协议**
- HTTP 请求格式：请求行、请求头、空行、请求体
- HTTP 响应格式：状态行、响应头、空行、响应体
- HTTP 方法：GET、POST 等
- HTTP 状态码：200、404、500 等
- Content-Type 和 Content-Length 头

**面试要点**:
- Q: HTTP 请求和响应的结构是什么？
- A: 请求包含请求行（方法 URI 协议版本）、请求头、空行、请求体。响应包含状态行（协议版本 状态码 状态描述）、响应头、空行、响应体。

### 3. **I/O 流操作**
- `InputStream` 和 `OutputStream`
- `BufferedReader` 缓冲流
- `InputStreamReader` 字符流转换
- 装饰器模式应用
- 字节流与字符流转换

**面试要点**:
- Q: BufferedReader 有什么作用？
- A: 提供缓冲功能，减少物理 I/O 次数，提高读取效率。装饰器模式的典型应用。

### 4. **多线程**
- 为每个连接创建新线程
- `Runnable` 接口实现
- `Thread` 类使用
- 线程命名和管理

**面试要点**:
- Q: BIO 模型的缺点是什么？
- A: 每个连接占用一个线程，高并发时线程数量过多，资源消耗大，上下文切换频繁，性能下降。

### 5. **异常处理**
- try-catch-finally 结构
- 资源管理（关闭流和 Socket）
- 异常捕获和日志记录
- `AutoCloseable` 接口

**面试要点**:
- Q: 如何确保资源被正确释放？
- A: 使用 try-with-resources 或 finally 块关闭资源，避免资源泄露。

### 6. **设计模式**
- **策略模式**: `RequestHandler` 接口，不同处理器实现不同策略
- **装饰器模式**: `BufferedReader` 装饰 `InputStreamReader`
- **外观模式**: 简化复杂的 HTTP 处理流程

**面试要点**:
- Q: 项目中用到了哪些设计模式？
- A: 策略模式（请求处理器），装饰器模式（I/O 流），外观模式（简化 HTTP 处理）。

### 7. **日志框架**
- SLF4J API 使用
- Logback 配置
- 日志级别：DEBUG、INFO、WARN、ERROR
- 日志输出格式

**面试要点**:
- Q: 为什么使用 SLF4J 而不是直接用 Logback？
- A: SLF4J 是日志门面，提供统一的 API，可以灵活切换底层实现（Logback、Log4j 等），符合依赖倒置原则。

### 8. **安全编程**
- 路径穿越攻击防御
- `File.getCanonicalPath()` 使用
- 路径合法性检查
- 文件大小限制（防止 OOM）

**面试要点**:
- Q: 如何防止路径穿越攻击？
- A: 使用 `getCanonicalPath()` 获取规范路径，检查文件路径是否在 webRoot 目录下，拒绝包含 `..` 的非法路径。

---

## 🚀 如何运行

### 方式一：Maven 运行（推荐）
```bash
# 编译项目
mvn clean install -DskipTests

# 运行服务器
cd mini-tomcat-core
mvn exec:java -Dexec.mainClass="com.minitomcat.Bootstrap"
```

### 方式二：直接运行（需要配置 classpath）
```bash
# 编译
mvn clean package -DskipTests

# 运行（Windows）
java -cp "mini-tomcat-core\target\*;mini-tomcat-util\target\*" com.minitomcat.Bootstrap

# 运行（Linux/Mac）
java -cp "mini-tomcat-core/target/*:mini-tomcat-util/target/*" com.minitomcat.Bootstrap
```

### 访问测试
浏览器访问：http://localhost:8080

---

## 🧪 测试验证

### 1. 静态资源访问
- ✅ 访问 http://localhost:8080/ 查看欢迎页面
- ✅ 访问 http://localhost:8080/index.html
- ✅ CSS 样式正常加载
- ✅ JavaScript 正常执行

### 2. 查询参数解析
- ✅ 访问 http://localhost:8080/test.html?name=张三&age=25
- ✅ 在浏览器控制台查看参数解析结果

### 3. 错误处理
- ✅ 访问不存在的文件，返回 404 页面
- ✅ 访问非法路径（如 `/../etc/passwd`），返回 404

---

## 📊 性能特点

| 指标 | 说明 |
|------|------|
| **并发模型** | BIO（每连接一线程） |
| **适用场景** | 连接数 < 1000 |
| **优点** | 实现简单，易于理解 |
| **缺点** | 高并发时线程开销大 |

---

## 🎯 下一阶段计划

### 第二阶段：Servlet 容器（Week 3-4）
- [ ] 实现 Servlet 接口
- [ ] 实现 GenericServlet 和 HttpServlet
- [ ] Servlet 生命周期管理
- [ ] 动态 Servlet 调用（反射）
- [ ] Request/Response 增强

**知识点**:
- 反射机制
- 单例模式
- 接口设计
- 生命周期管理

---

## 💡 面试话术准备

### 项目介绍
"我手写了一个简化版的 Tomcat，目前完成了第一阶段：基础 HTTP 服务器。使用 BIO 模型实现了 Socket 监听、HTTP 协议解析、静态资源处理等功能。项目采用 Maven 多模块管理，核心模块包括连接器、请求处理器和工具类。"

### 技术亮点
1. **完整的 HTTP 协议解析**: 手写解析器，处理请求行、请求头、请求体、查询参数
2. **安全防护**: 实现路径穿越攻击防御，文件大小限制
3. **MIME 类型识别**: 静态资源根据扩展名自动设置 Content-Type
4. **设计模式**: 策略模式（RequestHandler）、装饰器模式（BufferedReader）
5. **详细注释**: 每个类和方法都有中文注释，便于理解和面试讲解

### 遇到的问题
**Q: 开发过程中遇到的最大挑战是什么？**
A: HTTP 协议解析时需要处理很多边界情况，比如请求体的长度读取、Content-Length 解析、URL 解码等。通过仔细阅读 HTTP RFC 规范和调试，最终实现了完整的解析逻辑。

---

## 📖 参考资料
- [HTTP/1.1 RFC 2616](https://www.ietf.org/rfc/rfc2616.txt)
- [How Tomcat Works（中文版）](https://book.douban.com/subject/1943128/)
- [Java Socket 编程指南](https://docs.oracle.com/javase/tutorial/networking/sockets/)

---

## ✨ 总结

第一阶段成功实现了一个可以运行的 HTTP 服务器，虽然功能简单，但涵盖了 Socket 编程、HTTP 协议、I/O 流、多线程等核心知识点。

**学到的知识**:
1. ServerSocket 网络编程实战
2. HTTP 协议深入理解
3. I/O 流操作和装饰器模式
4. 多线程基础和 BIO 模型
5. 异常处理和资源管理
6. 安全编程实践

**下一步目标**: 实现 Servlet 容器，引入反射机制动态加载和调用 Servlet！

---

**作者**: Mini Tomcat Team
**日期**: 2026-01-05
**版本**: v1.0-phase1
