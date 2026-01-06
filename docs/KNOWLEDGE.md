# Mini Tomcat 面试知识点总结

## 1. 网络编程基础

### Socket 编程
**核心类**: ServerSocket, Socket
**应用场景**: BIO 模式网络通信
**代码位置**: `BioEndpoint.java:50-60`

**面试题**:
- Q: ServerSocket 的工作原理?
- A: 绑定端口监听,accept()阻塞等待连接,每个连接创建新Socket

- Q: Socket 参数调优有哪些?
- A: SO_TIMEOUT, SO_REUSEADDR, SO_KEEPALIVE, TCP_NODELAY

### HTTP 协议
**请求格式**: 
```
GET /path HTTP/1.1
Host: localhost:8080
```

**响应格式**:
```
HTTP/1.1 200 OK
Content-Type: text/html
Content-Length: 123
```

**代码位置**: `HttpProcessor.java`, `Request.java`, `Response.java`

## 2. I/O 模型

### BIO (Blocking I/O)
**特点**:
- 每连接一线程
- 阻塞等待数据
- 实现简单
- 适合连接数少的场景

**代码**: `BioEndpoint.java`

### NIO (Non-blocking I/O)
**核心组件**:
- **Selector**: 多路复用器,监听多个Channel
- **Channel**: 双向数据通道
- **Buffer**: 缓冲区,数据容器

**优势**:
- 单线程管理多连接
- 非阻塞I/O操作
- 适合高并发场景

**代码**: `NioEndpoint.java`

**面试题**:
- Q: Selector 工作原理?
- A: register注册Channel和事件,select()阻塞等待就绪事件,遍历SelectionKey处理

- Q: NIO vs BIO 性能对比?
- A: NIO在高并发(>1000连接)时性能优势明显,BIO在低并发时实现简单

## 3. 多线程与并发

### 线程池 ThreadPoolExecutor
**七大参数**:
```java
corePoolSize        // 核心线程数
maximumPoolSize     // 最大线程数  
keepAliveTime       // 空闲线程存活时间
unit                // 时间单位
workQueue           // 任务队列
threadFactory       // 线程工厂
handler             // 拒绝策略
```

**执行流程**:
1. 线程数 < corePoolSize: 创建核心线程
2. 核心线程满: 任务进队列
3. 队列满 && 线程数 < maximumPoolSize: 创建非核心线程
4. 线程数 = maximumPoolSize && 队列满: 执行拒绝策略

**代码**: `ThreadPool.java`

**面试题**:
- Q: 如何设置线程池参数?
- A: CPU密集型: N+1, I/O密集型: 2N (N=CPU核心数)

### 并发集合
**ConcurrentHashMap**: Session存储
**CopyOnWriteArrayList**: Listener列表

## 4. Servlet 规范

### Servlet 生命周期
```
init() → service() → destroy()
```

**代码**: `Servlet.java`, `ServletWrapper.java`

### Servlet 线程安全
**问题**: Servlet是单例,多线程并发调用service()
**解决**:
- 避免实例变量
- 使用ThreadLocal
- 同步控制

## 5. Filter 与 Listener

### Filter 责任链
**执行顺序**:
```
Request → Filter1 → Filter2 → Servlet → Filter2 → Filter1 → Response
```

**代码**: `FilterChainImpl.java`

### Listener 观察者模式
**监听器类型**:
- ServletContextListener: 应用生命周期
- SessionListener: Session生命周期  
- RequestListener: 请求生命周期

**代码**: `ListenerManager.java`

## 6. Session 管理

### Session 实现
**存储**: ConcurrentHashMap<String, Session>
**ID生成**: UUID
**传输**: JSESSIONID Cookie

**代码**: `SessionManager.java`, `StandardSession.java`

**面试题**:
- Q: 分布式Session方案?
- A: 1.Session复制 2.Session粘性 3.Session集中存储(Redis)

## 7. 类加载机制

### 双亲委派模型
```
Bootstrap ClassLoader (rt.jar)
    ↓
Extension ClassLoader (ext目录)
    ↓  
Application ClassLoader (classpath)
    ↓
WebappClassLoader (自定义)
```

**打破双亲委派**: Tomcat的WebappClassLoader优先加载WEB-INF/classes

**代码**: `WebappClassLoader.java`

**面试题**:
- Q: 为什么要双亲委派?
- A: 1.避免重复加载 2.保证核心类安全

## 8. 容器架构

### 四级容器
```
Engine (引擎层) - 顶层容器
  └── Host (主机层) - 虚拟主机
       └── Context (应用层) - Web应用
            └── Wrapper (包装层) - Servlet实例
```

**设计模式**:
- 组合模式: 容器层次结构
- 模板方法: Lifecycle管理
- 责任链: Pipeline/Valve

**代码**: `Engine.java`, `Host.java`, `Context.java`, `Wrapper.java`

### Lifecycle 生命周期
**状态转换**:
```
NEW → INITIALIZING → INITIALIZED → STARTING → STARTED
                                              ↓
        DESTROYED ← DESTROYING ← STOPPED ← STOPPING
```

**代码**: `Lifecycle.java`, `ContainerBase.java`

### Pipeline/Valve
**作用**: 灵活的请求处理链
**特点**: 动态添加/删除处理单元

**代码**: `Pipeline.java`, `Valve.java`

## 9. 配置解析

### XML解析 (DOM)
**解析**: DocumentBuilder
**遍历**: NodeList, Element
**代码**: `WebXmlParser.java`

**面试题**:
- Q: DOM vs SAX?
- A: DOM加载全文档到内存,SAX流式解析,DOM适合小文件,SAX适合大文件

### 注解扫描
**注解**: @WebServlet, @WebFilter, @WebListener
**扫描**: 反射遍历Class
**代码**: `AnnotationScanner.java`

## 10. 设计模式

| 设计模式 | 应用场景 | 代码位置 |
|---------|---------|---------|
| 单例模式 | ServletContainer | ServletContainer.java |
| 工厂模式 | Servlet创建 | ServletWrapper.java |
| 责任链模式 | Filter链, Pipeline | FilterChainImpl.java |
| 观察者模式 | Listener机制 | ListenerManager.java |
| 模板方法模式 | Lifecycle管理 | ContainerBase.java |
| 组合模式 | 容器层次结构 | Container.java |
| 策略模式 | BIO/NIO切换 | Bootstrap.java |

## 面试高频问题

### 1. Tomcat整体架构?
**答**: 分层架构
- Connector层: 处理网络连接 (BIO/NIO)
- Container层: 处理业务逻辑 (Engine/Host/Context/Wrapper)
- Lifecycle: 统一生命周期管理

### 2. Tomcat如何处理一个HTTP请求?
**答**: 
1. Connector接收连接,解析HTTP协议
2. Engine根据hostname路由到Host
3. Host根据contextPath路由到Context  
4. Context根据URL pattern路由到Wrapper
5. Wrapper调用Servlet处理请求

### 3. Tomcat如何实现热部署?
**答**:
1. 自定义WebappClassLoader
2. 监听文件变化
3. 创建新ClassLoader重新加载类
4. 替换旧ClassLoader

### 4. Tomcat性能优化?
**答**:
1. 线程池参数调优
2. NIO替代BIO
3. 启用HTTP长连接
4. 静态资源缓存
5. Session持久化和集群

### 5. Servlet线程安全问题?
**答**:
- Servlet是单例,多线程共享
- 避免使用实例变量
- 使用局部变量或ThreadLocal
- 同步访问共享资源

## 项目亮点总结

1. **完整实现**: 覆盖Tomcat核心功能,不是玩具项目
2. **设计模式**: 实战应用8+设计模式
3. **高性能**: BIO/NIO双模式,线程池优化
4. **可扩展**: Pipeline/Valve灵活架构
5. **生产级**: Lifecycle生命周期管理,异常处理完善

## 学习建议

1. **理解原理**: 不要死记硬背,理解为什么这样设计
2. **对比真实Tomcat**: 查看Tomcat源码,对比异同
3. **动手实践**: 修改代码,运行调试,加深理解
4. **画图总结**: 画架构图、流程图、时序图
5. **面试准备**: 准备好项目介绍,突出技术亮点
