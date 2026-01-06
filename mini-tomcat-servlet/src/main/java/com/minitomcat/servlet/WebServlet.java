package com.minitomcat.servlet;

import java.lang.annotation.*;

/**
 * WebServlet èã
 * Servlet 3.0+ e(èã¹Mn Servlet
 *
 * åÆ¹
 * 1. èãÿã web.xml Mn
 * 2. @Retention(RetentionPolicy.RUNTIME) h:ĞLöïÇÍ·Ö
 * 3. @Target(ElementType.TYPE) h:êı({
 *
 * bÕ¹
 * - èã„Cèã@Retention@Target@Documented@Inherited
 * - èã„}hSOURCECLASSRUNTIME
 * - èã web.xml „H§web.xml > èã
 *
 * @author Mini Tomcat
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface WebServlet {

    /**
     * Servlet ğ
     */
    String name() default "";

    /**
     * URL  !
     */
    String[] urlPatterns() default {};

    /**
     * URL  !urlPatterns „+	
     */
    String[] value() default {};

    /**
     *  }z
     */
    int loadOnStartup() default -1;

    /**
     * ËÂp
     */
    WebInitParam[] initParams() default {};
}
