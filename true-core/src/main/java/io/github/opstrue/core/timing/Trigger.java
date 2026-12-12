package io.github.opstrue.core.timing;

import java.util.Date;

/**
 * Determines the next execution time given the previous trigger context.
 */
public interface Trigger {

    Date nextExecutionTime(TriggerContext context);
}
