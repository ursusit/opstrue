package io.github.opstrue.core.concurrent;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread factory producing named threads {@code prefix(factoryNo-threadNo)}.
 * The factory number is allocated per prefix (globally), the thread number per factory.
 */
public class CommonThreadFactory implements ThreadFactory {

    private static final String DEFAULT_PREFIX = "COMMON";

    private static final ConcurrentHashMap<String, AtomicInteger> PREFIX_TO_FACTORY =
            new ConcurrentHashMap<String, AtomicInteger>();

    private final boolean daemon;

    private final String prefix;

    private final int factoryNo;

    private final AtomicInteger threadNo = new AtomicInteger(0);

    public CommonThreadFactory() {
        this(DEFAULT_PREFIX, false);
    }

    public CommonThreadFactory(String prefix, boolean daemon) {
        String p = (prefix == null || prefix.trim().isEmpty()) ? DEFAULT_PREFIX : prefix;
        this.daemon = daemon;
        this.prefix = p;
        AtomicInteger counter = PREFIX_TO_FACTORY.get(p);
        if (counter == null) {
            counter = new AtomicInteger(0);
            AtomicInteger existing = PREFIX_TO_FACTORY.putIfAbsent(p, counter);
            if (existing != null) {
                counter = existing;
            }
        }
        this.factoryNo = counter.getAndIncrement();
    }

    @Override
    public Thread newThread(Runnable runnable) {
        String name = prefix + "(" + factoryNo + "-" + threadNo.getAndIncrement() + ")";
        Thread thread = new Thread(runnable, name);
        thread.setDaemon(daemon);
        return thread;
    }
}
