package io.github.opstrue.core.concurrent;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Strategy computing the backoff time for a retry attempt.
 *
 * <p>Contract (aligned with {@code RetryableExecutionHandler}): {@link #getBackoffTime}
 * returns the backoff in <b>milliseconds</b>, regardless of the config's time unit
 * (the internal interval is converted via {@code config.getTimeUnit().toMillis}).
 * A <b>negative</b> result is a graceful "do not retry" signal and is passed through
 * unchanged; zero means no sleep. Positive results get jitter applied and are capped
 * by the configured maximum sleep time (also converted to milliseconds).</p>
 */
public abstract class BackoffPolicy {

    public final long getBackoffTime(RetryConfig config, int attempt) {
        long internal = getBackoffTimeInternal(config, attempt);
        if (internal < 0) {
            // negative = no-retry signal for the execution handler; pass through as-is
            return internal;
        }
        long millis = config.getTimeUnit().toMillis(internal);
        millis = addJitter(millis, config.getJitter());
        long maxSleepMillis = config.getMaxSleepTime() > 0
                ? config.getTimeUnit().toMillis(config.getMaxSleepTime()) : -1L;
        return maxSleepMillis > 0 ? Math.min(millis, maxSleepMillis) : millis;
    }

    protected long getBackoffTimeInternal(RetryConfig config, int attempt) {
        return config.getSleepInterval();
    }

    private long addJitter(long millis, float jitter) {
        if (jitter <= 0f || millis <= 0L) {
            return millis;
        }
        long delta = (long) (millis * ThreadLocalRandom.current().nextFloat() * jitter);
        return millis + delta;
    }
}
