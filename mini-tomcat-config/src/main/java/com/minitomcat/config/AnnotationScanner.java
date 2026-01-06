package com.minitomcat.config;

import com.minitomcat.servlet.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Annotation Scanner
 * Scans packages to find classes annotated with @WebServlet, @WebFilter, @WebListener
 *
 * Interview Knowledge:
 * 1. Package scanning mechanism
 * 2. ClassLoader usage
 * 3. Reflection to check annotations
 *
 * Important Notes:
 * - Need to handle package naming correctly
 * - ClassLoader isolation and security
 * - ClassLoader hierarchy and delegation
 *
 * @author Mini Tomcat
 */
public class AnnotationScanner {

    private static final Logger logger = LoggerFactory.getLogger(AnnotationScanner.class);

    /**
     * Scan package for annotated classes
     *
     * @param basePackage  base package name (e.g., com.example)
     * @param classLoader  class loader to use
     * @param config       web application configuration
     */
    public static void scanPackage(String basePackage, ClassLoader classLoader, WebAppConfig config) {
        try {
            // 1. Convert package to path
            String packagePath = basePackage.replace('.', '/');

            // 2. Get package URL
            URL resource = classLoader.getResource(packagePath);
            if (resource == null) {
                logger.warn("Package not found: {}", basePackage);
                return;
            }

            // 3. Scan directory for class files
            File packageDir = new File(resource.getFile());
            if (packageDir.exists() && packageDir.isDirectory()) {
                scanDirectory(packageDir, basePackage, classLoader, config);
            }

            logger.info("Finished scanning package: {}", basePackage);

        } catch (Exception e) {
            logger.error("Failed to scan package: " + basePackage, e);
        }
    }

    /**
     * Scan directory recursively
     */
    private static void scanDirectory(File dir, String packageName, ClassLoader classLoader, WebAppConfig config) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                // Recursively scan subdirectories
                scanDirectory(file, packageName + "." + file.getName(), classLoader, config);

            } else if (file.getName().endsWith(".class")) {
                // Process class file
                String className = packageName + "." + file.getName().replace(".class", "");
                processClass(className, classLoader, config);
            }
        }
    }

    /**
     * Process class (check for annotations)
     */
    private static void processClass(String className, ClassLoader classLoader, WebAppConfig config) {
        try {
            // 1. Load class
            Class<?> clazz = classLoader.loadClass(className);

            // 2. Check for @WebServlet annotation
            if (clazz.isAnnotationPresent(WebServlet.class)) {
                processWebServlet(clazz, config);
            }

            // 3. Check for @WebFilter annotation
            if (clazz.isAnnotationPresent(WebFilter.class)) {
                processWebFilter(clazz, config);
            }

            // 4. Check for @WebListener annotation
            if (clazz.isAnnotationPresent(WebListener.class)) {
                processWebListener(clazz, config);
            }

        } catch (ClassNotFoundException e) {
            logger.error("Failed to load class: " + className, e);
        }
    }

    /**
     * Process @WebServlet annotation
     */
    private static void processWebServlet(Class<?> clazz, WebAppConfig config) {
        WebServlet annotation = clazz.getAnnotation(WebServlet.class);

        // 1. Get servlet name
        String servletName = annotation.name();
        if (servletName == null || servletName.isEmpty()) {
            servletName = clazz.getSimpleName();
        }

        // 2. Get URL patterns
        String[] urlPatterns = annotation.urlPatterns();
        if (urlPatterns.length == 0) {
            urlPatterns = annotation.value(); // value and urlPatterns are equivalent
        }

        // 3. Create ServletDef
        ServletDef servletDef = new ServletDef(servletName, clazz.getName(), urlPatterns);
        servletDef.setLoadOnStartup(annotation.loadOnStartup());

        // 4. Process init parameters
        for (WebInitParam initParam : annotation.initParams()) {
            servletDef.addInitParam(initParam.name(), initParam.value());
        }

        config.addServlet(servletDef);
        logger.info("Found @WebServlet: {}", servletDef);
    }

    /**
     * Process @WebFilter annotation
     */
    private static void processWebFilter(Class<?> clazz, WebAppConfig config) {
        WebFilter annotation = clazz.getAnnotation(WebFilter.class);

        // 1. Get filter name
        String filterName = annotation.filterName();
        if (filterName == null || filterName.isEmpty()) {
            filterName = clazz.getSimpleName();
        }

        // 2. Get URL patterns
        String[] urlPatterns = annotation.urlPatterns();
        if (urlPatterns.length == 0) {
            urlPatterns = annotation.value();
        }

        // 3. Create FilterDef
        FilterDef filterDef = new FilterDef(filterName, clazz.getName(), urlPatterns);

        // 4. Process init parameters
        for (WebInitParam initParam : annotation.initParams()) {
            filterDef.addInitParam(initParam.name(), initParam.value());
        }

        config.addFilter(filterDef);
        logger.info("Found @WebFilter: {}", filterDef);
    }

    /**
     * Process @WebListener annotation
     */
    private static void processWebListener(Class<?> clazz, WebAppConfig config) {
        ListenerDef listenerDef = new ListenerDef(clazz.getName());
        config.addListener(listenerDef);
        logger.info("Found @WebListener: {}", listenerDef);
    }
}
