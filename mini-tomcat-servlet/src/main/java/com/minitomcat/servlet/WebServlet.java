package com.minitomcat.servlet;

import java.lang.annotation.*;

/**
 * WebServlet Annotation
 * Servlet 3.0+ alternative to web.xml servlet configuration
 *
 * Interview Knowledge:
 * 1. Alternative to web.xml configuration
 * 2. @Retention(RetentionPolicy.RUNTIME) allows runtime reflection
 * 3. @Target(ElementType.TYPE) applies to classes only
 *
 * Important Notes:
 * - Annotation types: @Retention, @Target, @Documented, @Inherited
 * - Retention policies: SOURCE, CLASS, RUNTIME
 * - Priority: web.xml overrides annotations
 *
 * @author Mini Tomcat
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface WebServlet {

    /**
     * Servlet name
     */
    String name() default "";

    /**
     * URL patterns
     */
    String[] urlPatterns() default {};

    /**
     * URL patterns (alias for urlPatterns)
     */
    String[] value() default {};

    /**
     * Load on startup order
     */
    int loadOnStartup() default -1;

    /**
     * Init parameters
     */
    WebInitParam[] initParams() default {};
}
