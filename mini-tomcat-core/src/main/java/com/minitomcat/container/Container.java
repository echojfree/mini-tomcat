package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;

/**
 * Container Interface
 * Defines the basic contract for all containers in the hierarchy
 *
 * Interview Knowledge:
 * 1. Composite Pattern - containers can contain child containers
 * 2. Responsibility Chain - request flows through container hierarchy
 * 3. Pipeline/Valve pattern - flexible request processing chain
 *
 * Container Hierarchy:
 * Engine (top-level) → Host (virtual host) → Context (web app) → Wrapper (servlet)
 *
 * Important Notes:
 * - Each container has a Pipeline for request processing
 * - Parent-child relationships enable multi-app deployment
 * - Lifecycle management cascades through hierarchy
 *
 * @author Mini Tomcat
 */
public interface Container extends Lifecycle {

    /**
     * Get container name
     *
     * @return container name
     */
    String getName();

    /**
     * Set container name
     *
     * @param name new container name
     */
    void setName(String name);

    /**
     * Get parent container
     *
     * @return parent container or null if top-level
     */
    Container getParent();

    /**
     * Set parent container
     *
     * @param parent new parent container
     */
    void setParent(Container parent);

    /**
     * Add child container
     *
     * @param child child container to add
     */
    void addChild(Container child);

    /**
     * Find child container by name
     *
     * @param name child name
     * @return child container or null if not found
     */
    Container findChild(String name);

    /**
     * Get all child containers
     *
     * @return array of child containers
     */
    Container[] findChildren();

    /**
     * Remove child container
     *
     * @param child child to remove
     */
    void removeChild(Container child);

    /**
     * Get pipeline for request processing
     *
     * @return pipeline instance
     */
    Pipeline getPipeline();

    /**
     * Invoke this container's pipeline to process the request
     *
     * @param request HTTP request
     * @param response HTTP response
     * @throws Exception if processing fails
     */
    void invoke(ServletRequest request, ServletResponse response) throws Exception;
}
