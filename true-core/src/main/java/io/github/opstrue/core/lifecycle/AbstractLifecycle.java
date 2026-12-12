package io.github.opstrue.core.lifecycle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Base class for lifecycle-managed components. Provides idempotent
 * init / startup / shutdown with a reentrant lock guarding state transitions.
 * Subclasses override the {@code doInit} / {@code doStart} / {@code doStop} hooks.
 */
public abstract class AbstractLifecycle implements Lifecycle {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    private final ReentrantLock lifecycleLock = new ReentrantLock();

    protected volatile boolean inited;

    private volatile boolean running;

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public final boolean isRunning() {
        lifecycleLock.lock();
        try {
            return running;
        } finally {
            lifecycleLock.unlock();
        }
    }

    /**
     * Idempotent initialization. Runs {@link #doInit()} at most once, under the
     * lifecycle lock. The {@code inited} flag is set only after {@code doInit()}
     * succeeds, so a failed initialization can be retried.
     */
    public void init() throws InitializationException {
        lifecycleLock.lock();
        try {
            if (!inited) {
                doInit();
                inited = true;
            }
        } finally {
            lifecycleLock.unlock();
        }
    }

    public final void startup() {
        lifecycleLock.lock();
        try {
            init();
            if (!running) {
                doStart();
                // only mark running AFTER doStart succeeded: a throwing
                // doStart must leave the component restartable
                running = true;
                if (logger.isInfoEnabled()) {
                    logger.info("started {}", this);
                }
            }
        } finally {
            lifecycleLock.unlock();
        }
    }

    public final void shutdown() {
        lifecycleLock.lock();
        try {
            if (running) {
                doStop();
                running = false;
                if (logger.isInfoEnabled()) {
                    logger.info("stopped {}", this);
                }
            }
        } finally {
            lifecycleLock.unlock();
        }
    }

    /**
     * Shut down then run the given action while holding the lifecycle lock.
     */
    public final void stopAndExecute(Runnable action) {
        lifecycleLock.lock();
        try {
            shutdown();
            action.run();
        } finally {
            lifecycleLock.unlock();
        }
    }

    protected void doInit() throws InitializationException {
    }

    protected void doStart() {
    }

    protected void doStop() {
    }

    @Override
    public String toString() {
        return getClass().getName() + ":" + name;
    }
}
