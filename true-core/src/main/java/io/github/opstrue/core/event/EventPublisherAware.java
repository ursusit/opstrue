package io.github.opstrue.core.event;

/**
 * A component that holds a reference to an {@link EventPublisher}.
 */
@SuppressWarnings("rawtypes")
public interface EventPublisherAware {

    EventPublisher getEventPublisher();

    void setEventPublisher(EventPublisher eventPublisher);
}