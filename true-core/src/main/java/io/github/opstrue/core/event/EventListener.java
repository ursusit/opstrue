package io.github.opstrue.core.event;

/**
 * A listener notified when a matching domain event is published.
 *
 * @param <EVENT> event type
 */
@SuppressWarnings("rawtypes")
public interface EventListener<EVENT extends DomainEvent> extends java.util.EventListener {

    void on(EVENT event);
}