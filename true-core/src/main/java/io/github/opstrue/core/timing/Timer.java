package io.github.opstrue.core.timing;

import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * Schedules one-shot tasks to run after a delay.
 */
public interface Timer {

    Timeout newTimeout(Runnable task, long delay, TimeUnit unit);

    Set<Timeout> stop();

    boolean isRunning();

    Executor getTaskExecutor();
}
