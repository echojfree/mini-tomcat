package com.minitomcat.container;

import com.minitomcat.servlet.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * FilterChain 实现类
 * 实现责任链模式，将请求依次传递给 Filter 链，最后传递给 Servlet
 *
 * 知识点：
 * 1. 责任链模式（Chain of Responsibility Pattern）
 * 2. 递归调用实现链式处理
 * 3. Filter 的正向和反向执行
 * 4. 索引控制链的执行位置
 *
 * 面试要点：
 * - 责任链模式的实现原理
 * - Filter 链的执行流程
 * - 如何实现 Filter 的前置和后置处理
 * - 如何中断 Filter 链
 *
 * 执行流程示例：
 * FilterChainImpl.doFilter()
 *   → Filter1.doFilter() [前置处理]
 *     → FilterChainImpl.doFilter() [currentPosition++]
 *       → Filter2.doFilter() [前置处理]
 *         → FilterChainImpl.doFilter() [currentPosition++]
 *           → Servlet.service() [核心业务]
 *         ← Filter2.doFilter() [后置处理]
 *     ← Filter1.doFilter() [后置处理]
 *
 * @author Mini Tomcat
 */
public class FilterChainImpl implements FilterChain {

    private static final Logger logger = LoggerFactory.getLogger(FilterChainImpl.class);

    /**
     * Filter 列表
     * 知识点：所有要执行的 Filter 按顺序存储
     */
    private final List<Filter> filters;

    /**
     * 目标 Servlet
     * 知识点：Filter 链的最终目标
     */
    private final Servlet servlet;

    /**
     * 当前执行位置
     * 知识点：
     * 1. 用于跟踪当前执行到哪个 Filter
     * 2. 每次调用 doFilter() 时递增
     * 3. 当 position 等于 filters.size() 时，调用 Servlet.service()
     */
    private int currentPosition = 0;

    /**
     * 构造函数
     *
     * @param filters Filter 列表
     * @param servlet 目标 Servlet
     */
    public FilterChainImpl(List<Filter> filters, Servlet servlet) {
        this.filters = filters;
        this.servlet = servlet;
    }

    /**
     * 执行 Filter 链
     * 知识点：
     * 1. 责任链模式的核心实现
     * 2. 通过索引控制执行位置
     * 3. 递归调用实现链式处理
     *
     * 面试要点：
     * - 如何实现 Filter 链的递归调用
     * - currentPosition 的作用
     * - 为什么可以实现前置和后置处理
     *
     * @param request  请求对象
     * @param response 响应对象
     * @throws IOException      I/O 异常
     * @throws ServletException Servlet 异常
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response)
            throws IOException, ServletException {

        // 1. 判断是否还有 Filter 需要执行
        // 知识点：当 position < filters.size() 时，继续执行 Filter
        if (currentPosition < filters.size()) {
            // 获取当前 Filter
            Filter filter = filters.get(currentPosition);

            // 递增位置索引
            // 知识点：
            // 1. 在调用 filter.doFilter() 之前递增
            // 2. 这样 filter 内部调用 chain.doFilter() 时，会执行下一个 Filter
            currentPosition++;

            logger.debug("执行 Filter: {}", filter.getClass().getSimpleName());

            // 调用 Filter 的 doFilter 方法
            // 知识点：
            // 1. filter.doFilter() 内部会调用 chain.doFilter()
            // 2. 这样形成递归调用链
            // 3. filter.doFilter() 调用 chain.doFilter() 之前的代码是前置处理
            // 4. filter.doFilter() 调用 chain.doFilter() 之后的代码是后置处理
            filter.doFilter(request, response, this);

        } else {
            // 2. 所有 Filter 执行完毕，调用 Servlet
            // 知识点：Filter 链的最终目标是执行 Servlet
            logger.debug("所有 Filter 执行完毕，调用 Servlet: {}", servlet.getClass().getSimpleName());
            servlet.service(request, response);
        }
    }

    /**
     * 获取 Filter 数量
     *
     * @return Filter 数量
     */
    public int getFilterCount() {
        return filters.size();
    }

    /**
     * 获取当前执行位置
     *
     * @return 当前位置
     */
    public int getCurrentPosition() {
        return currentPosition;
    }
}
