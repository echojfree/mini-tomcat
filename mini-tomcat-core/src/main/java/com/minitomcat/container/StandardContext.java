package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Standard Context Implementation
 * Represents a web application (like /myapp)
 *
 * Interview Knowledge:
 * 1. Context is a web application unit
 * 2. Each Context has its own ClassLoader for isolation
 * 3. Routes requests to servlets (Wrapper) based on URL patterns
 *
 * Hierarchy Position:
 * Engine → Host → Context (this) → Wrapper
 *
 * Important Notes:
 * - Context path identifies the web application
 * - Children are Wrapper containers (servlets)
 * - Contains web.xml configuration
 * - Has its own session manager
 *
 * @author Mini Tomcat
 */
public class StandardContext extends ContainerBase {

    private static final Logger logger = LoggerFactory.getLogger(StandardContext.class);

    /**
     * Context path (e.g., "/myapp" or "" for root)
     */
    private String path = "";

    /**
     * Document base directory
     */
    private String docBase;

    /**
     * Reload flag for development mode
     */
    private boolean reloadable = false;

    public StandardContext() {
        // Set invoker valve for Context
        pipeline.setInvoker(new ContextInvokerValve(this));
    }

    /**
     * Get context path
     *
     * @return context path
     */
    public String getPath() {
        return path;
    }

    /**
     * Set context path
     *
     * @param path context path
     */
    public void setPath(String path) {
        this.path = path;
        this.name = path.isEmpty() ? "/" : path;
    }

    /**
     * Get document base directory
     *
     * @return doc base path
     */
    public String getDocBase() {
        return docBase;
    }

    /**
     * Set document base directory
     *
     * @param docBase doc base path
     */
    public void setDocBase(String docBase) {
        this.docBase = docBase;
    }

    /**
     * Get reloadable flag
     *
     * @return true if reloadable
     */
    public boolean isReloadable() {
        return reloadable;
    }

    /**
     * Set reloadable flag
     *
     * @param reloadable reloadable flag
     */
    public void setReloadable(boolean reloadable) {
        this.reloadable = reloadable;
    }

    @Override
    protected void initInternal() throws LifecycleException {
        logger.info("Initializing Context: {} [path={}]", name, path);
        // Context-specific initialization
        // In full implementation: parse web.xml, create filters, listeners, etc.
    }

    @Override
    protected void startInternal() throws LifecycleException {
        logger.info("Starting Context: {} [path={}]", name, path);
        // Context-specific startup
        // In full implementation: load servlets with load-on-startup > 0
    }

    @Override
    protected void stopInternal() throws LifecycleException {
        logger.info("Stopping Context: {} [path={}]", name, path);
        // Context-specific shutdown
    }

    @Override
    protected void destroyInternal() throws LifecycleException {
        logger.info("Destroying Context: {} [path={}]", name, path);
        // Context-specific cleanup
    }

    /**
     * Context Invoker Valve
     * Routes request to appropriate Wrapper (servlet)
     *
     * Interview: Servlet URL pattern matching
     */
    private static class ContextInvokerValve implements Valve {

        private final StandardContext context;
        private Valve next;

        public ContextInvokerValve(StandardContext context) {
            this.context = context;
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
            // Get servlet path from request
            String servletPath = findServletPath(request);

            // Find matching Wrapper (servlet) container
            Container wrapper = findWrapper(servletPath);

            if (wrapper != null) {
                // Set servlet path in request
                request.setAttribute("javax.servlet.include.servlet_path", servletPath);

                // Delegate to Wrapper container
                wrapper.invoke(request, response);
            } else {
                // No servlet found, return 404
                response.sendError(404, "Servlet not found for path: " + servletPath);
            }

            // No next valve for Context invoker
        }

        /**
         * Extract servlet path from request URI
         * Remove context path to get servlet path
         *
         * Example: URI="/myapp/servlet/test", contextPath="/myapp" → "/servlet/test"
         *
         * Interview: URL path manipulation
         */
        private String findServletPath(ServletRequest request) {
            String uri = request.getRequestURI();
            String contextPath = context.getPath();

            if (contextPath.isEmpty()) {
                return uri;  // Root context
            } else {
                return uri.substring(contextPath.length());
            }
        }

        /**
         * Find wrapper matching the servlet path
         * Uses URL pattern matching rules
         *
         * Interview: URL pattern matching priority
         * 1. Exact match (e.g., /servlet/exact)
         * 2. Longest path match (e.g., /servlet/*)
         * 3. Extension match (e.g., *.jsp)
         * 4. Default servlet (/)
         */
        private Container findWrapper(String servletPath) {
            // 1. Try exact match
            Container wrapper = context.findChild(servletPath);
            if (wrapper != null) {
                return wrapper;
            }

            // 2. Try longest path match
            String longestMatch = null;
            for (Container child : context.findChildren()) {
                String pattern = child.getName();
                if (pattern.endsWith("/*")) {
                    String prefix = pattern.substring(0, pattern.length() - 2);
                    if (servletPath.startsWith(prefix)) {
                        if (longestMatch == null || prefix.length() > longestMatch.length()) {
                            longestMatch = pattern;
                        }
                    }
                }
            }
            if (longestMatch != null) {
                return context.findChild(longestMatch);
            }

            // 3. Try extension match
            int dotIndex = servletPath.lastIndexOf('.');
            if (dotIndex > 0) {
                String extension = "*" + servletPath.substring(dotIndex);
                wrapper = context.findChild(extension);
                if (wrapper != null) {
                    return wrapper;
                }
            }

            // 4. Try default servlet
            return context.findChild("/");
        }
    }
}
