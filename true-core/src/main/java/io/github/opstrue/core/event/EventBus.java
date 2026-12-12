package io.github.opstrue.core.event;

import io.github.opstrue.core.registry.Named;

/**
 * A named bus that publishes domain events.
 *
 * @param <EVENT> event type
 */
@SuppressWarnings("rawtypes")
public interface EventBus<EVENT extends DomainEvent> extends Named {

    void publish(EVENT event);
}