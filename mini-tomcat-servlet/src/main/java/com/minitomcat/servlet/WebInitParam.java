package com.minitomcat.servlet;

import java.lang.annotation.*;

/**
 * WebInitParam annotation
 * Used for init parameters in WebServlet and WebFilter
 *
 * @author Mini Tomcat
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({})
@Documented
public @interface WebInitParam {

    /**
     * Parameter name
     */
    String name();

    /**
     * Parameter value
     */
    String value();

    /**
     * Parameter description
     */
    String description() default "";
}
