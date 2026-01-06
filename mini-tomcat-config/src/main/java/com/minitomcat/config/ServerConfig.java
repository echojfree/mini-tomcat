package com.minitomcat.config;

/**
 * 服务器配置
 * 对应 server.xml 的配置信息
 *
 * 知识点：
 * 1. server.xml 配置服务器级别参数
 * 2. 连接器配置（端口、协议、线程池等）
 * 3. 服务器性能调优参数
 *
 * 面试要点：
 * - server.xml 的结构：Server → Service → Connector / Engine
 * - BIO、NIO、APR 三种连接器模式
 * - 线程池参数调优
 *
 * @author Mini Tomcat
 */
public class ServerConfig {

    /**
     * 服务器端口
     * 知识点：默认 8080
     */
    private int port = 8080;

    /**
     * I/O 模式
     * 知识点：BIO（阻塞 I/O）、NIO（非阻塞 I/O）、APR（Apache Portable Runtime）
     */
    private String ioMode = "NIO";

    /**
     * 核心线程数
     * 知识点：线程池的核心线程数，始终保持存活
     */
    private int corePoolSize = 10;

    /**
     * 最大线程数
     * 知识点：线程池的最大线程数，根据负载动态调整
     */
    private int maxPoolSize = 200;

    /**
     * 线程空闲时间（秒）
     * 知识点：超过核心线程数的线程在空闲多久后被回收
     */
    private int keepAliveTime = 60;

    /**
     * 任务队列大小
     * 知识点：等待执行的任务队列容量
     */
    private int queueCapacity = 1000;

    /**
     * 最大连接数
     * 知识点：服务器能够同时处理的最大连接数
     */
    private int maxConnections = 10000;

    /**
     * 接受连接超时时间（毫秒）
     */
    private int acceptTimeout = 20000;

    /**
     * 连接超时时间（毫秒）
     */
    private int connectionTimeout = 60000;

    public ServerConfig() {
    }

    // Getters and Setters

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getIoMode() {
        return ioMode;
    }

    public void setIoMode(String ioMode) {
        this.ioMode = ioMode;
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public int getKeepAliveTime() {
        return keepAliveTime;
    }

    public void setKeepAliveTime(int keepAliveTime) {
        this.keepAliveTime = keepAliveTime;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }

    public int getAcceptTimeout() {
        return acceptTimeout;
    }

    public void setAcceptTimeout(int acceptTimeout) {
        this.acceptTimeout = acceptTimeout;
    }

    public int getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(int connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }

    @Override
    public String toString() {
        return "ServerConfig{" +
                "port=" + port +
                ", ioMode='" + ioMode + '\'' +
                ", corePoolSize=" + corePoolSize +
                ", maxPoolSize=" + maxPoolSize +
                ", keepAliveTime=" + keepAliveTime +
                ", queueCapacity=" + queueCapacity +
                ", maxConnections=" + maxConnections +
                ", acceptTimeout=" + acceptTimeout +
                ", connectionTimeout=" + connectionTimeout +
                '}';
    }
}
