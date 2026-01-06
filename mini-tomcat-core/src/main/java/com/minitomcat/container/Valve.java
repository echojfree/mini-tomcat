package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

/**
 * Valve Interface
 * Represents a single processing unit in the request processing pipeline
 *
 * Interview Knowledge:
 * 1. Chain of Responsibility Pattern - each valve processes and passes to next
 * 2. Flexible request processing - can add/remove valves dynamically
 * 3. Similar to Filter but at container level
 *
 * Common Use Cases:
 * - Access logging
 * - Authentication/authorization
 * - Request modification
 * - Error handling
 *
 * Important Notes:
 * - Each valve must call next.invoke() to continue chain
 * - Can short-circuit by not calling next
 * - Thread-safe implementation required
 *
 * @author Mini Tomcat
 */
public interface Valve {

    /**
     * Get next valve in the pipeline
     *
     * @return next valve or null if this is the last
     */
    Valve getNext();

    /**
     * Set next valve in the pipeline
     *
     * @param valve next valve
     */
    void setNext(Valve valve);

    /**
     * Process the request/response
     * Must call next.invoke() to continue the chain
     *
     * @param request HTTP request
     * @param response HTTP response
     * @throws Exception if processing fails
     */
    void invoke(ServletRequest request, ServletResponse response) throws Exception;
}
