package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

/**
 * Pipeline Interface
 * Manages a chain of Valves for request processing
 *
 * Interview Knowledge:
 * 1. Chain of Responsibility Pattern implementation
 * 2. Pipeline manages valve chain lifecycle
 * 3. Basic valve (first) and invoker valve (last) distinction
 *
 * Pipeline Structure:
 * [Basic Valve 1] → [Basic Valve 2] → ... → [Basic Valve N] → [Invoker Valve]
 *
 * Important Notes:
 * - Each container has its own Pipeline
 * - Basic valves are optional, added dynamically
 * - Invoker valve is required, calls child container
 * - Thread-safe implementation needed
 *
 * @author Mini Tomcat
 */
public interface Pipeline {

    /**
     * Get first valve in the pipeline (head of chain)
     *
     * @return first valve or null if empty
     */
    Valve getFirst();

    /**
     * Get basic valves (all except invoker valve)
     *
     * @return array of basic valves
     */
    Valve[] getValves();

    /**
     * Add a valve to the end of basic valve chain
     * Will be executed before the invoker valve
     *
     * @param valve valve to add
     */
    void addValve(Valve valve);

    /**
     * Remove a valve from the pipeline
     *
     * @param valve valve to remove
     */
    void removeValve(Valve valve);

    /**
     * Set the invoker valve (always executed last)
     * This valve typically calls the next container in hierarchy
     *
     * @param valve invoker valve
     */
    void setInvoker(Valve valve);

    /**
     * Get the invoker valve
     *
     * @return invoker valve
     */
    Valve getInvoker();

    /**
     * Start processing request through the pipeline
     * Invokes first valve which chains to subsequent valves
     *
     * @param request HTTP request
     * @param response HTTP response
     * @throws Exception if processing fails
     */
    void invoke(ServletRequest request, ServletResponse response) throws Exception;
}
