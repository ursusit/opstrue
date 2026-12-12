package io.github.opstrue.core.concurrent;

import java.util.concurrent.TimeUnit;

/**
 * Retry configuration: attempt limit, sleep interval, max sleep, time unit,
 * backoff policy and jitter. Setters are fluent.
 */
public class RetryConfig {

    private int maxAttempts;

    private long sleepInterval;

    private long maxSleepTime;

    private TimeUnit timeUnit;

    private BackoffPolicy backoffPolicy;

    private float jitter;

    public RetryConfig() {
        this(1, 1000L, -1L, null, null);
    }

    public RetryConfig(int maxAttempts, long sleepInterval, long maxSleepTime,
                       TimeUnit timeUnit, BackoffPolicy backoffPolicy) {
        this.maxAttempts = maxAttempts;
        this.sleepInterval = sleepInterval;
        this.maxSleepTime = maxSleepTime;
        this.timeUnit = timeUnit == null ? TimeUnit.MILLISECONDS : timeUnit;
        this.backoffPolicy = backoffPolicy == null ? ExponentialBackoffPolicy.INSTANCE : backoffPolicy;
    }

    public static RetryConfig noneRetryConfig() {
        return new RetryConfig().setSleepInterval(-1L);
    }

    public static RetryConfig buildInfiniteAttempts(long sleepInterval, long maxSleepTime, BackoffPolicy backoffPolicy) {
        return new RetryConfig(-1, sleepInterval, maxSleepTime, TimeUnit.MILLISECONDS, backoffPolicy);
    }

    public RetryConfig setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
        return this;
    }

    public RetryConfig setSleepInterval(long sleepInterval) {
        this.sleepInterval = sleepInterval;
        return this;
    }

    public RetryConfig setMaxSleepTime(long maxSleepTime) {
        this.maxSleepTime = maxSleepTime;
        return this;
    }

    public RetryConfig setTimeUnit(TimeUnit timeUnit) {
        if (timeUnit == null) {
            throw new IllegalArgumentException("timeUnit is required");
        }
        this.timeUnit = timeUnit;
        return this;
    }

    public RetryConfig setBackoffPolicy(BackoffPolicy backoffPolicy) {
        if (backoffPolicy == null) {
            throw new IllegalArgumentException("backoffPolicy is required");
        }
        this.backoffPolicy = backoffPolicy;
        return this;
    }

    public RetryConfig setJitter(float jitter) {
        if (jitter < 0f || jitter >= 1f) {
            throw new IllegalArgumentException("jitter must be in [0,1): " + jitter);
        }
        this.jitter = jitter;
        return this;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getSleepInterval() {
        return sleepInterval;
    }

    public long getMaxSleepTime() {
        return maxSleepTime;
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    public BackoffPolicy getBackoffPolicy() {
        return backoffPolicy;
    }

    public float getJitter() {
        return jitter;
    }
}
