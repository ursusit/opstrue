package io.github.opstrue.core.concurrent;

import java.lang.management.ManagementFactory;

/**
 * Platform/runtime information helpers.
 */
public final class Platform {

    /** Current process id (best-effort, derived from the runtime MXBean name). */
    public static final String processId = resolveProcessId();

    private Platform() {
    }

    public static int cpuCore() {
        return Runtime.getRuntime().availableProcessors();
    }

    private static String resolveProcessId() {
        String name = ManagementFactory.getRuntimeMXBean().getName();
        int idx = name.indexOf('@');
        return idx > 0 ? name.substring(0, idx) : name;
    }
}
