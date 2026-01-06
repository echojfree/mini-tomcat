package com.minitomcat.container;

/**
 * Lifecycle Exception
 * Thrown when lifecycle operations fail
 *
 * Interview Knowledge:
 * 1. Custom exceptions for domain-specific errors
 * 2. Checked exception forces error handling
 * 3. Exception chaining preserves root cause
 *
 * @author Mini Tomcat
 */
public class LifecycleException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Create exception with message
     *
     * @param message error description
     */
    public LifecycleException(String message) {
        super(message);
    }

    /**
     * Create exception with message and cause
     *
     * @param message error description
     * @param cause root cause exception
     */
    public LifecycleException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Create exception with cause only
     *
     * @param cause root cause exception
     */
    public LifecycleException(Throwable cause) {
        super(cause);
    }
}
