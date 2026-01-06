package com.minitomcat.servlet;

import java.lang.annotation.*;

/**
 * WebListener annotation for Servlet 3.0+
 * Alternative to web.xml listener configuration
 *
 * @author Mini Tomcat
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface WebListener {

    /**
     * Listener description
     */
    String value() default "";
}
