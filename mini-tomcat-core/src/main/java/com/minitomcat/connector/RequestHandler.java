package com.minitomcat.connector;

import com.minitomcat.util.http.HttpRequest;
import com.minitomcat.util.http.HttpResponse;

/**
 * 请求处理器接口
 * 定义处理 HTTP 请求的标准方法
 *
 * 知识点：
 * 1. 接口设计（面向接口编程）
 * 2. 策略模式（不同的实现类可以有不同的处理策略）
 * 3. 单一职责原则（SRP）
 *
 * @author Mini Tomcat
 */
public interface RequestHandler {

    /**
     * 处理 HTTP 请求
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 处理异常
     */
    void handle(HttpRequest request, HttpResponse response) throws Exception;
}
