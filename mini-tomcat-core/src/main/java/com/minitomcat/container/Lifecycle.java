package com.minitomcat.container;

/**
 * Lifecycle Interface
 * Defines component lifecycle management with state transitions
 *
 * Interview Knowledge:
 * 1. Lifecycle management pattern - common in server frameworks
 * 2. State machine design for component initialization/destruction
 * 3. Event-driven architecture for lifecycle listeners
 *
 * Important Notes:
 * - All containers must implement this interface
 * - State transitions must be in correct order
 * - Thread-safety required for concurrent start/stop
 *
 * @author Mini Tomcat
 */
public interface Lifecycle {

    /**
     * Initialize the component
     * Called before start(), sets up resources
     *
     * @throws LifecycleException if initialization fails
     */
    void init() throws LifecycleException;

    /**
     * Start the component
     * Begins accepting requests and performing work
     *
     * @throws LifecycleException if start fails
     */
    void start() throws LifecycleException;

    /**
     * Stop the component gracefully
     * Completes current work, rejects new requests
     *
     * @throws LifecycleException if stop fails
     */
    void stop() throws LifecycleException;

    /**
     * Destroy the component
     * Called after stop(), releases all resources
     *
     * @throws LifecycleException if destruction fails
     */
    void destroy() throws LifecycleException;

    /**
     * Get current lifecycle state
     *
     * @return current state
     */
    LifecycleState getState();
}
