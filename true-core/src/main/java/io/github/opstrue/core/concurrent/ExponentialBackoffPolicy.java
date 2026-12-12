package io.github.opstrue.core.concurrent;

/**
 * Exponential backoff: sleep interval multiplied by 2^attempt.
 */
public class ExponentialBackoffPolicy extends BackoffPolicy {

    public static final ExponentialBackoffPolicy INSTANCE = new ExponentialBackoffPolicy();

    @Override
    protected long getBackoffTimeInternal(RetryConfig config, int attempt) {
        return (long) (config.getSleepInterval() * Math.pow(2.0d, attempt));
    }
}
