# Mini Tomcat

手写简化版 Tomcat，覆盖 Java 后端面试核心知识点。

## 项目介绍

通过手写 Mini Tomcat 来深入理解：
- 网络编程（Socket、HTTP 协议）
- I/O 模型（BIO、NIO）
- 多线程与并发控制
- 反射机制与类加载
- 设计模式实战
- Servlet 规范实现

## 技术栈

- JDK 8
- Maven
- SLF4J + Logback
- JUnit 5

## 模块结构

```
mini-tomcat/
├── mini-tomcat-core      # 核心模块（启动、连接器、容器）
├── mini-tomcat-servlet   # Servlet 容器
├── mini-tomcat-session   # 会话管理
├── mini-tomcat-loader    # 类加载
├── mini-tomcat-config    # 配置解析
└── mini-tomcat-util      # 工具类
```

## 实现计划

详见 [plan.md](plan.md)

## 快速开始

```bash
# 编译
mvn clean install

# 运行
java -jar mini-tomcat-core/target/mini-tomcat-core-1.0.0-SNAPSHOT.jar

# 访问
http://localhost:8080
```

## 当前进度

- [x] 项目初始化
- [ ] 第一阶段：基础 HTTP 服务器（进行中）
- [ ] 第二阶段：Servlet 容器
- [ ] 第三阶段：多线程与线程池
- [ ] 第四阶段：Filter 与 Listener
- [ ] 第五阶段：Session 管理
- [ ] 第六阶段：类加载与热部署
- [ ] 第七阶段：配置解析
- [ ] 第八阶段：NIO 支持
- [ ] 第九阶段：容器架构完善
- [ ] 第十阶段：优化与测试

## 许可

MIT License
