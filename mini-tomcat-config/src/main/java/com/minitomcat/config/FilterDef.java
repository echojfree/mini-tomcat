package com.minitomcat.config;

import java.util.HashMap;
import java.util.Map;

/**
 * Filter 定义
 * 用于描述 Filter 的配置信息
 *
 * 知识点：
 * 1. Filter 配置的组成：name, class, url-pattern, init-params
 * 2. Filter 的执行顺序由配置顺序决定
 * 3. Filter 可以匹配多个 URL 模式
 *
 * 面试要点：
 * - Filter 的配置方式：web.xml 或 @WebFilter 注解
 * - Filter 链的执行顺序
 * - url-pattern 的匹配规则（精确匹配、路径匹配、扩展名匹配）
 *
 * @author Mini Tomcat
 */
public class FilterDef {

    /**
     * Filter 名称
     */
    private String filterName;

    /**
     * Filter 类名（全限定名）
     */
    private String filterClass;

    /**
     * URL 映射模式列表
     */
    private String[] urlPatterns;

    /**
     * 初始化参数
     */
    private Map<String, String> initParams = new HashMap<>();

    public FilterDef() {
    }

    public FilterDef(String filterName, String filterClass, String... urlPatterns) {
        this.filterName = filterName;
        this.filterClass = filterClass;
        this.urlPatterns = urlPatterns;
    }

    // Getters and Setters

    public String getFilterName() {
        return filterName;
    }

    public void setFilterName(String filterName) {
        this.filterName = filterName;
    }

    public String getFilterClass() {
        return filterClass;
    }

    public void setFilterClass(String filterClass) {
        this.filterClass = filterClass;
    }

    public String[] getUrlPatterns() {
        return urlPatterns;
    }

    public void setUrlPatterns(String[] urlPatterns) {
        this.urlPatterns = urlPatterns;
    }

    public Map<String, String> getInitParams() {
        return initParams;
    }

    public void setInitParams(Map<String, String> initParams) {
        this.initParams = initParams;
    }

    public void addInitParam(String name, String value) {
        this.initParams.put(name, value);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("FilterDef{");
        sb.append("filterName='").append(filterName).append('\'');
        sb.append(", filterClass='").append(filterClass).append('\'');
        sb.append(", urlPatterns=").append(java.util.Arrays.toString(urlPatterns));
        sb.append('}');
        return sb.toString();
    }
}
