package io.github.opstrue.core.timing;

/**
 * Handle to a scheduled {@link Timer} task.
 */
public interface Timeout {

    Timer timer();

    boolean isExpired();

    boolean isCancelled();

    boolean cancel();
}
