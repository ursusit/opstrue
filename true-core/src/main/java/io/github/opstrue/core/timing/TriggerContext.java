package io.github.opstrue.core.timing;

import java.util.Date;

/**
 * Context of the last execution used by a {@link Trigger} to compute the next time.
 */
public interface TriggerContext {

    Date lastScheduledExecutionTime();

    Date lastActualExecutionTime();

    Date lastCompletionTime();
}
