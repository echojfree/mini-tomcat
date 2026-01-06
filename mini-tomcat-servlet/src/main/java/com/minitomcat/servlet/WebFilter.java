package com.minitomcat.servlet;

import java.lang.annotation.*;

/**
 * WebFilter annotation for Servlet 3.0+
 * Alternative to web.xml filter configuration
 *
 * @author Mini Tomcat
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface WebFilter {

    /**
     * Filter name
     */
    String filterName() default "";

    /**
     * URL patterns
     */
    String[] urlPatterns() default {};

    /**
     * URL patterns (alias for urlPatterns)
     */
    String[] value() default {};

    /**
     * Init parameters
     */
    WebInitParam[] initParams() default {};
}
