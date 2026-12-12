/*
 * Copyright (c) OpsTrue contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.opstrue.core.concurrent;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Pins the retry/backoff contract that consuming products rely on: result unit is
 * always milliseconds, a negative internal value is a "do not retry" signal passed
 * through untouched, and the sleep cap is applied after jitter.
 */
public class BackoffPolicyContractTest {

    private static final BackoffPolicy FIXED = new BackoffPolicy() {
        @Override
        protected long getBackoffTimeInternal(RetryConfig config, int attempt) {
            return config.getSleepInterval();
        }
    };

    @Test
    public void defaultPolicyIsExponentialAndReturnsMilliseconds() {
        RetryConfig config = new RetryConfig(5, 100L, -1L, TimeUnit.MILLISECONDS, null);
        assertEquals(ExponentialBackoffPolicy.class, config.getBackoffPolicy().getClass());
        assertEquals(800L, config.getBackoffPolicy().getBackoffTime(config, 3));
    }

    @Test
    public void configuredTimeUnitIsConvertedToMilliseconds() {
        RetryConfig config = new RetryConfig(3, 2L, -1L, TimeUnit.SECONDS, FIXED);
        assertEquals(2000L, config.getBackoffPolicy().getBackoffTime(config, 7));
    }

    @Test
    public void negativeIntervalPassesThroughAsNoRetrySignal() {
        RetryConfig config = RetryConfig.noneRetryConfig();
        assertEquals(-1L, config.getBackoffPolicy().getBackoffTime(config, 0));
        assertEquals(-8L, ExponentialBackoffPolicy.INSTANCE.getBackoffTime(
                new RetryConfig(3, -1L, -1L, TimeUnit.MILLISECONDS, null), 3));
    }

    @Test
    public void maxSleepTimeCapsTheResult() {
        RetryConfig config = new RetryConfig(5, 100L, 500L, TimeUnit.MILLISECONDS, null);
        assertEquals(500L, config.getBackoffPolicy().getBackoffTime(config, 4));
    }

    @Test
    public void zeroJitterIsDeterministicAndPositiveJitterStaysInRange() {
        RetryConfig plain = new RetryConfig(3, 1000L, -1L, TimeUnit.MILLISECONDS, FIXED);
        assertEquals(1000L, plain.getBackoffPolicy().getBackoffTime(plain, 1));

        RetryConfig noisy = new RetryConfig(3, 1000L, -1L, TimeUnit.MILLISECONDS, FIXED).setJitter(0.5f);
        for (int i = 0; i < 50; i++) {
            long v = noisy.getBackoffPolicy().getBackoffTime(noisy, 1);
            assertTrue("jittered value out of range: " + v, v >= 1000L && v < 1500L);
        }
    }

    @Test
    public void infiniteAttemptsUsesNegativeSentinel() {
        RetryConfig config = RetryConfig.buildInfiniteAttempts(250L, 4000L, FIXED);
        assertEquals(-1, config.getMaxAttempts());
        assertEquals(250L, config.getBackoffPolicy().getBackoffTime(config, 2));
    }
}
