package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Container Base Class
 * Provides common implementation for all containers
 *
 * Interview Knowledge:
 * 1. Template Method Pattern - defines skeleton, subclasses fill in details
 * 2. Composite Pattern - parent-child hierarchy management
 * 3. Lifecycle state machine implementation
 *
 * Common Functionality:
 * - Parent-child relationship management
 * - Lifecycle state transitions
 * - Pipeline integration
 * - Thread-safe operations
 *
 * Important Notes:
 * - Abstract class, must be subclassed
 * - Synchronized for thread safety
 * - Lifecycle methods call startInternal/stopInternal hooks
 *
 * @author Mini Tomcat
 */
public abstract class ContainerBase implements Container {

    private static final Logger logger = LoggerFactory.getLogger(ContainerBase.class);

    /**
     * Container name
     */
    protected String name;

    /**
     * Parent container
     */
    protected Container parent;

    /**
     * Child containers indexed by name
     */
    protected final Map<String, Container> children = new HashMap<>();

    /**
     * Pipeline for request processing
     */
    protected final Pipeline pipeline = new StandardPipeline();

    /**
     * Current lifecycle state
     */
    protected volatile LifecycleState state = LifecycleState.NEW;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Container getParent() {
        return parent;
    }

    @Override
    public void setParent(Container parent) {
        this.parent = parent;
    }

    @Override
    public synchronized void addChild(Container child) {
        if (child == null) {
            throw new IllegalArgumentException("Child container cannot be null");
        }

        child.setParent(this);
        children.put(child.getName(), child);

        logger.info("[{}] Added child container: {}", name, child.getName());
    }

    @Override
    public Container findChild(String name) {
        if (name == null) {
            return null;
        }
        synchronized (children) {
            return children.get(name);
        }
    }

    @Override
    public Container[] findChildren() {
        synchronized (children) {
            return children.values().toArray(new Container[0]);
        }
    }

    @Override
    public synchronized void removeChild(Container child) {
        if (child == null) {
            return;
        }

        children.remove(child.getName());
        logger.info("[{}] Removed child container: {}", name, child.getName());
    }

    @Override
    public Pipeline getPipeline() {
        return pipeline;
    }

    @Override
    public void invoke(ServletRequest request, ServletResponse response) throws Exception {
        pipeline.invoke(request, response);
    }

    // ========== Lifecycle Methods ==========

    @Override
    public synchronized void init() throws LifecycleException {
        if (state != LifecycleState.NEW) {
            logger.warn("[{}] Already initialized, current state: {}", name, state);
            return;
        }

        try {
            state = LifecycleState.INITIALIZING;
            logger.info("[{}] Initializing container...", name);

            initInternal();

            state = LifecycleState.INITIALIZED;
            logger.info("[{}] Initialization complete", name);

        } catch (Exception e) {
            state = LifecycleState.FAILED;
            throw new LifecycleException("Failed to initialize container: " + name, e);
        }
    }

    @Override
    public synchronized void start() throws LifecycleException {
        if (state == LifecycleState.STARTED || state == LifecycleState.STARTING) {
            logger.warn("[{}] Already started, current state: {}", name, state);
            return;
        }

        // Must be initialized first
        if (state == LifecycleState.NEW) {
            init();
        }

        try {
            state = LifecycleState.STARTING;
            logger.info("[{}] Starting container...", name);

            startInternal();

            // Start all children
            for (Container child : findChildren()) {
                child.start();
            }

            state = LifecycleState.STARTED;
            logger.info("[{}] Container started successfully", name);

        } catch (Exception e) {
            state = LifecycleState.FAILED;
            throw new LifecycleException("Failed to start container: " + name, e);
        }
    }

    @Override
    public synchronized void stop() throws LifecycleException {
        if (state != LifecycleState.STARTED) {
            logger.warn("[{}] Not started, current state: {}", name, state);
            return;
        }

        try {
            state = LifecycleState.STOPPING;
            logger.info("[{}] Stopping container...", name);

            // Stop all children first
            for (Container child : findChildren()) {
                child.stop();
            }

            stopInternal();

            state = LifecycleState.STOPPED;
            logger.info("[{}] Container stopped successfully", name);

        } catch (Exception e) {
            state = LifecycleState.FAILED;
            throw new LifecycleException("Failed to stop container: " + name, e);
        }
    }

    @Override
    public synchronized void destroy() throws LifecycleException {
        if (state == LifecycleState.DESTROYED || state == LifecycleState.DESTROYING) {
            logger.warn("[{}] Already destroyed, current state: {}", name, state);
            return;
        }

        // Must be stopped first
        if (state == LifecycleState.STARTED) {
            stop();
        }

        try {
            state = LifecycleState.DESTROYING;
            logger.info("[{}] Destroying container...", name);

            // Destroy all children
            for (Container child : findChildren()) {
                child.destroy();
            }

            destroyInternal();

            state = LifecycleState.DESTROYED;
            logger.info("[{}] Container destroyed successfully", name);

        } catch (Exception e) {
            state = LifecycleState.FAILED;
            throw new LifecycleException("Failed to destroy container: " + name, e);
        }
    }

    @Override
    public LifecycleState getState() {
        return state;
    }

    // ========== Template Methods (to be implemented by subclasses) ==========

    /**
     * Subclass-specific initialization logic
     *
     * @throws LifecycleException if initialization fails
     */
    protected abstract void initInternal() throws LifecycleException;

    /**
     * Subclass-specific start logic
     *
     * @throws LifecycleException if start fails
     */
    protected abstract void startInternal() throws LifecycleException;

    /**
     * Subclass-specific stop logic
     *
     * @throws LifecycleException if stop fails
     */
    protected abstract void stopInternal() throws LifecycleException;

    /**
     * Subclass-specific destroy logic
     *
     * @throws LifecycleException if destroy fails
     */
    protected abstract void destroyInternal() throws LifecycleException;
}
