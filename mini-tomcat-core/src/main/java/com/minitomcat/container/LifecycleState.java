package com.minitomcat.container;

/**
 * Lifecycle State Enumeration
 * Represents the current state of a lifecycle-managed component
 *
 * Interview Knowledge:
 * 1. Enum for type-safe state representation
 * 2. State transitions follow specific order
 * 3. Illegal state transitions should throw exceptions
 *
 * State Flow:
 * NEW → INITIALIZING → INITIALIZED → STARTING → STARTED →
 * STOPPING → STOPPED → DESTROYING → DESTROYED
 *
 * @author Mini Tomcat
 */
public enum LifecycleState {

    /**
     * Component has been instantiated but not initialized
     */
    NEW(false, null),

    /**
     * Component is currently being initialized
     */
    INITIALIZING(false, "before_init"),

    /**
     * Component has been initialized successfully
     */
    INITIALIZED(false, "after_init"),

    /**
     * Component is currently starting
     */
    STARTING(true, "before_start"),

    /**
     * Component has started and is running
     */
    STARTED(true, "after_start"),

    /**
     * Component is currently stopping
     */
    STOPPING(false, "before_stop"),

    /**
     * Component has stopped
     */
    STOPPED(false, "after_stop"),

    /**
     * Component is being destroyed
     */
    DESTROYING(false, "before_destroy"),

    /**
     * Component has been destroyed and cannot be reused
     */
    DESTROYED(false, "after_destroy"),

    /**
     * Component encountered an error
     */
    FAILED(false, null);

    private final boolean available;
    private final String lifecycleEvent;

    LifecycleState(boolean available, String lifecycleEvent) {
        this.available = available;
        this.lifecycleEvent = lifecycleEvent;
    }

    /**
     * Check if component is available for processing requests
     *
     * @return true if component can handle requests
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Get lifecycle event name associated with this state
     *
     * @return event name or null
     */
    public String getLifecycleEvent() {
        return lifecycleEvent;
    }
}
