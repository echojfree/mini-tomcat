package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Standard Host Implementation
 * Represents a virtual host (like www.example.com)
 *
 * Interview Knowledge:
 * 1. Virtual hosting - multiple domains on one server
 * 2. Routes requests to web applications (Context) based on path
 * 3. Each Host can have multiple Context (web apps)
 *
 * Hierarchy Position:
 * Engine → Host (this) → Context → Wrapper
 *
 * Important Notes:
 * - Host name typically matches DNS name
 * - Children are Context containers (web applications)
 * - App base directory contains deployed applications
 *
 * @author Mini Tomcat
 */
public class StandardHost extends ContainerBase {

    private static final Logger logger = LoggerFactory.getLogger(StandardHost.class);

    /**
     * Application base directory
     */
    private String appBase = "webapps";

    /**
     * Auto-deploy applications on startup
     */
    private boolean autoDeploy = true;

    public StandardHost() {
        // Set invoker valve for Host
        pipeline.setInvoker(new HostInvokerValve(this));
    }

    /**
     * Get application base directory
     *
     * @return app base path
     */
    public String getAppBase() {
        return appBase;
    }

    /**
     * Set application base directory
     *
     * @param appBase app base path
     */
    public void setAppBase(String appBase) {
        this.appBase = appBase;
    }

    /**
     * Get auto-deploy flag
     *
     * @return true if auto-deploy enabled
     */
    public boolean isAutoDeploy() {
        return autoDeploy;
    }

    /**
     * Set auto-deploy flag
     *
     * @param autoDeploy auto-deploy flag
     */
    public void setAutoDeploy(boolean autoDeploy) {
        this.autoDeploy = autoDeploy;
    }

    @Override
    protected void initInternal() throws LifecycleException {
        logger.info("Initializing Host: {}", name);
        // Host-specific initialization
    }

    @Override
    protected void startInternal() throws LifecycleException {
        logger.info("Starting Host: {}", name);
        // Auto-deploy applications if enabled
        if (autoDeploy) {
            logger.info("Auto-deploy enabled for host: {}", name);
            // In a full implementation, scan appBase and deploy apps
        }
    }

    @Override
    protected void stopInternal() throws LifecycleException {
        logger.info("Stopping Host: {}", name);
        // Host-specific shutdown
    }

    @Override
    protected void destroyInternal() throws LifecycleException {
        logger.info("Destroying Host: {}", name);
        // Host-specific cleanup
    }

    /**
     * Host Invoker Valve
     * Routes request to appropriate Context (web application)
     *
     * Interview: URL path mapping to web applications
     */
    private static class HostInvokerValve implements Valve {

        private final StandardHost host;
        private Valve next;

        public HostInvokerValve(StandardHost host) {
            this.host = host;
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
            // Get context path from request URI
            String uri = request.getRequestURI();
            String contextPath = findContextPath(uri);

            // Find matching Context container
            Container context = host.findChild(contextPath);
            if (context == null) {
                // Try root context "/"
                context = host.findChild("");
            }

            if (context != null) {
                // Delegate to Context container
                context.invoke(request, response);
            } else {
                // No context found, return 404
                response.sendError(404, "Context not found for path: " + contextPath);
            }

            // No next valve for Host invoker
        }

        /**
         * Extract context path from request URI
         * Example: /myapp/servlet/test → /myapp
         *
         * Interview: URL parsing and path matching
         */
        private String findContextPath(String uri) {
            if (uri == null || uri.equals("/")) {
                return "";
            }

            // Find first segment after leading slash
            int secondSlash = uri.indexOf('/', 1);
            if (secondSlash == -1) {
                return uri;  // /myapp
            } else {
                return uri.substring(0, secondSlash);  // /myapp from /myapp/servlet
            }
        }
    }
}
