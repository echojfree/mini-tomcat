package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import com.minitomcat.servlet.Servlet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Standard Wrapper Implementation
 * Wraps a single Servlet instance
 *
 * Interview Knowledge:
 * 1. Wrapper is the lowest level container
 * 2. One Wrapper per Servlet
 * 3. Manages servlet lifecycle (init, service, destroy)
 * 4. Handles servlet instance pooling/threading
 *
 * Hierarchy Position:
 * Engine → Host → Context → Wrapper (this)
 *
 * Important Notes:
 * - Wrapper has no children
 * - Servlet loaded lazily or on startup (load-on-startup)
 * - Init parameters passed to servlet
 * - Thread-safe servlet instance management
 *
 * @author Mini Tomcat
 */
public class StandardWrapper extends ContainerBase {

    private static final Logger logger = LoggerFactory.getLogger(StandardWrapper.class);

    /**
     * Servlet class name
     */
    private String servletClass;

    /**
     * Servlet instance (singleton model)
     */
    private volatile Servlet servlet;

    /**
     * Init parameters for servlet
     */
    private final Map<String, String> initParameters = new HashMap<>();

    /**
     * Load on startup order (-1 means lazy load)
     */
    private int loadOnStartup = -1;

    /**
     * Servlet initialization flag
     */
    private volatile boolean initialized = false;

    public StandardWrapper() {
        // Set invoker valve for Wrapper
        pipeline.setInvoker(new WrapperInvokerValve(this));
    }

    /**
     * Get servlet class name
     *
     * @return servlet class name
     */
    public String getServletClass() {
        return servletClass;
    }

    /**
     * Set servlet class name
     *
     * @param servletClass servlet class name
     */
    public void setServletClass(String servletClass) {
        this.servletClass = servletClass;
    }

    /**
     * Get servlet instance
     *
     * @return servlet instance
     */
    public Servlet getServlet() {
        return servlet;
    }

    /**
     * Set servlet instance
     *
     * @param servlet servlet instance
     */
    public void setServlet(Servlet servlet) {
        this.servlet = servlet;
    }

    /**
     * Add init parameter
     *
     * @param name parameter name
     * @param value parameter value
     */
    public void addInitParameter(String name, String value) {
        initParameters.put(name, value);
    }

    /**
     * Get init parameter
     *
     * @param name parameter name
     * @return parameter value or null
     */
    public String getInitParameter(String name) {
        return initParameters.get(name);
    }

    /**
     * Get all init parameters
     *
     * @return init parameters map
     */
    public Map<String, String> getInitParameters() {
        return new HashMap<>(initParameters);
    }

    /**
     * Get load-on-startup order
     *
     * @return load order (-1 for lazy load)
     */
    public int getLoadOnStartup() {
        return loadOnStartup;
    }

    /**
     * Set load-on-startup order
     *
     * @param loadOnStartup load order
     */
    public void setLoadOnStartup(int loadOnStartup) {
        this.loadOnStartup = loadOnStartup;
    }

    @Override
    protected void initInternal() throws LifecycleException {
        logger.info("Initializing Wrapper: {} [servlet={}]", name, servletClass);
        // Wrapper-specific initialization
    }

    @Override
    protected void startInternal() throws LifecycleException {
        logger.info("Starting Wrapper: {} [servlet={}]", name, servletClass);

        // Load servlet if load-on-startup >= 0
        if (loadOnStartup >= 0 && !initialized) {
            try {
                loadServlet();
            } catch (Exception e) {
                throw new LifecycleException("Failed to load servlet on startup: " + servletClass, e);
            }
        }
    }

    @Override
    protected void stopInternal() throws LifecycleException {
        logger.info("Stopping Wrapper: {} [servlet={}]", name, servletClass);

        // Destroy servlet if initialized
        if (initialized && servlet != null) {
            try {
                servlet.destroy();
                logger.info("Destroyed servlet: {}", servletClass);
            } catch (Exception e) {
                logger.error("Error destroying servlet: " + servletClass, e);
            }
            initialized = false;
        }
    }

    @Override
    protected void destroyInternal() throws LifecycleException {
        logger.info("Destroying Wrapper: {} [servlet={}]", name, servletClass);
        // Wrapper-specific cleanup
        servlet = null;
    }

    /**
     * Load and initialize servlet
     *
     * Interview: Servlet lifecycle - instantiation and initialization
     *
     * @throws Exception if loading fails
     */
    public synchronized void loadServlet() throws Exception {
        if (initialized) {
            return;  // Already loaded
        }

        logger.info("Loading servlet: {}", servletClass);

        // 1. Load servlet class
        if (servlet == null) {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            Class<?> clazz = classLoader.loadClass(servletClass);
            servlet = (Servlet) clazz.newInstance();
        }

        // 2. Initialize servlet with init parameters
        // In full implementation: create ServletConfig with init parameters
        servlet.init(null);

        initialized = true;
        logger.info("Servlet loaded and initialized: {}", servletClass);
    }

    /**
     * Wrapper Invoker Valve
     * Invokes the servlet's service method
     *
     * Interview: Final step in request processing chain
     */
    private static class WrapperInvokerValve implements Valve {

        private final StandardWrapper wrapper;
        private Valve next;

        public WrapperInvokerValve(StandardWrapper wrapper) {
            this.wrapper = wrapper;
        }

        @Override
        public Valve getNext() {
            return next;
        }

        @Override
        public void setNext(Valve valve) {
            this.next = valve;
        }

        @Override
        public void invoke(ServletRequest request, ServletResponse response) throws Exception {
            // Load servlet if not yet initialized
            if (!wrapper.initialized) {
                wrapper.loadServlet();
            }

            // Get servlet instance
            Servlet servlet = wrapper.getServlet();
            if (servlet == null) {
                response.sendError(500, "Servlet not available: " + wrapper.getServletClass());
                return;
            }

            // Invoke servlet's service method
            try {
                servlet.service(request, response);
            } catch (Exception e) {
                logger.error("Error in servlet service method: " + wrapper.getServletClass(), e);
                throw e;
            }

            // No next valve - Wrapper is the end of the chain
        }
    }
}
