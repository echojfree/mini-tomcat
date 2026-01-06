package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Standard Engine Implementation
 * Top-level container that manages multiple virtual hosts
 *
 * Interview Knowledge:
 * 1. Engine is the entry point for all requests
 * 2. Routes requests to appropriate Host based on hostname
 * 3. One Engine per Service (in Tomcat architecture)
 *
 * Hierarchy Position:
 * Engine (this) → Host → Context → Wrapper
 *
 * Important Notes:
 * - Engine has no parent container
 * - Children are Host containers
 * - Default host handles unmatched hostnames
 *
 * @author Mini Tomcat
 */
public class StandardEngine extends ContainerBase {

    private static final Logger logger = LoggerFactory.getLogger(StandardEngine.class);

    /**
     * Default host name (used when no host matches)
     */
    private String defaultHost = "localhost";

    public StandardEngine() {
        this.name = "StandardEngine";
        // Set invoker valve for Engine
        pipeline.setInvoker(new EngineInvokerValve(this));
    }

    /**
     * Get default host name
     *
     * @return default host name
     */
    public String getDefaultHost() {
        return defaultHost;
    }

    /**
     * Set default host name
     *
     * @param defaultHost default host name
     */
    public void setDefaultHost(String defaultHost) {
        this.defaultHost = defaultHost;
    }

    @Override
    protected void initInternal() throws LifecycleException {
        logger.info("Initializing Engine: {}", name);
        // Engine-specific initialization if needed
    }

    @Override
    protected void startInternal() throws LifecycleException {
        logger.info("Starting Engine: {}", name);
        // Engine-specific startup if needed
    }

    @Override
    protected void stopInternal() throws LifecycleException {
        logger.info("Stopping Engine: {}", name);
        // Engine-specific shutdown if needed
    }

    @Override
    protected void destroyInternal() throws LifecycleException {
        logger.info("Destroying Engine: {}", name);
        // Engine-specific cleanup if needed
    }

    /**
     * Engine Invoker Valve
     * Routes request to appropriate Host container
     *
     * Interview: Chain of Responsibility pattern
     */
    private static class EngineInvokerValve implements Valve {

        private final StandardEngine engine;
        private Valve next;

        public EngineInvokerValve(StandardEngine engine) {
            this.engine = engine;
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
            // Get requested hostname from request
            String hostname = request.getServerName();
            if (hostname == null || hostname.isEmpty()) {
                hostname = engine.getDefaultHost();
            }

            // Find matching Host container
            Container host = engine.findChild(hostname);
            if (host == null) {
                // Try default host
                host = engine.findChild(engine.getDefaultHost());
            }

            if (host != null) {
                // Delegate to Host container
                host.invoke(request, response);
            } else {
                // No host found, return 404
                response.sendError(404, "Host not found: " + hostname);
            }

            // No next valve - Engine is top-level
        }
    }
}
