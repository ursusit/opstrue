package io.github.opstrue.core.event;

import java.util.List;

/**
 * An {@link EventBus} with named listener registration.
 *
 * @param <EVENT> event type
 */
@SuppressWarnings("rawtypes")
public interface EventPublisher<EVENT extends DomainEvent> extends EventBus<EVENT> {

    @Override
    void publish(EVENT event);

    void addEventListener(String name, EventListener listener);

    void addFirst(String name, EventListener listener);

    void removeEventListener(String name, EventListener listener);

    List<EventListener> getListeners(String name);
}