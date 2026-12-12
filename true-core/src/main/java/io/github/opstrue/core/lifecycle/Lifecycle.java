package io.github.opstrue.core.lifecycle;

/**
 * Minimal lifecycle contract: a component can be started up and shut down.
 */
public interface Lifecycle {

    void startup();

    void shutdown();
}
