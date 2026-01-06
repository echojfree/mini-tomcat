package com.minitomcat.container;

import com.minitomcat.servlet.ServletRequest;
import com.minitomcat.servlet.ServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Standard Pipeline Implementation
 * Manages a chain of valves for request processing
 *
 * Interview Knowledge:
 * 1. Chain of Responsibility Pattern - valves form linked list
 * 2. Dynamic valve management - can add/remove at runtime
 * 3. Thread-safe implementation using synchronized blocks
 *
 * Pipeline Structure:
 * first valve → basic valve 1 → basic valve 2 → ... → invoker valve
 *
 * Important Notes:
 * - Invoker valve is always last in chain
 * - Basic valves inserted before invoker
 * - Thread-safe for concurrent access
 *
 * @author Mini Tomcat
 */
public class StandardPipeline implements Pipeline {

    private static final Logger logger = LoggerFactory.getLogger(StandardPipeline.class);

    /**
     * Basic valves (optional processing steps)
     */
    private final List<Valve> valves = new ArrayList<>();

    /**
     * Invoker valve (required, always executed last)
     */
    private Valve invoker;

    /**
     * First valve in the chain (cached for performance)
     */
    private Valve first;

    @Override
    public Valve getFirst() {
        return first;
    }

    @Override
    public Valve[] getValves() {
        synchronized (valves) {
            return valves.toArray(new Valve[0]);
        }
    }

    @Override
    public void addValve(Valve valve) {
        if (valve == null) {
            throw new IllegalArgumentException("Valve cannot be null");
        }

        synchronized (valves) {
            valves.add(valve);
            rebuildChain();
        }

        logger.debug("Added valve: {}", valve.getClass().getSimpleName());
    }

    @Override
    public void removeValve(Valve valve) {
        synchronized (valves) {
            valves.remove(valve);
            rebuildChain();
        }

        logger.debug("Removed valve: {}", valve.getClass().getSimpleName());
    }

    @Override
    public void setInvoker(Valve valve) {
        this.invoker = valve;
        rebuildChain();
        logger.debug("Set invoker valve: {}", valve.getClass().getSimpleName());
    }

    @Override
    public Valve getInvoker() {
        return invoker;
    }

    @Override
    public void invoke(ServletRequest request, ServletResponse response) throws Exception {
        // Start processing from first valve in chain
        if (first != null) {
            first.invoke(request, response);
        } else if (invoker != null) {
            // No basic valves, directly invoke invoker
            invoker.invoke(request, response);
        } else {
            logger.warn("Pipeline has no valves to invoke");
        }
    }

    /**
     * Rebuild valve chain after modifications
     * Links valves: basic valve 1 → basic valve 2 → ... → invoker valve
     *
     * Interview: Chain of Responsibility pattern implementation
     */
    private void rebuildChain() {
        synchronized (valves) {
            Valve current = null;
            Valve previous = null;

            // Link basic valves
            for (Valve valve : valves) {
                if (previous == null) {
                    first = valve;
                    current = valve;
                } else {
                    previous.setNext(valve);
                    current = valve;
                }
                previous = current;
            }

            // Link to invoker valve
            if (current != null && invoker != null) {
                current.setNext(invoker);
            } else if (invoker != null) {
                // No basic valves, invoker is first
                first = invoker;
            }

            // Clear next reference on invoker (it's the last)
            if (invoker != null) {
                invoker.setNext(null);
            }
        }
    }
}
