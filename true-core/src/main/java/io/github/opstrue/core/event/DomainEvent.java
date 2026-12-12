package io.github.opstrue.core.event;

import java.util.EventObject;

/**
 * A domain event carrying a domain (routing key) and a source payload.
 * Extends {@link EventObject} with its own {@code source} field and an
 * empty-source placeholder used by the no-arg constructor so a serialized
 * event never carries a null source.
 *
 * @param <Source> payload type
 */
public class DomainEvent<Source> extends EventObject {

    private static final long serialVersionUID = 1L;

    private String domain;

    private Source source;

    public DomainEvent() {
        // EventObject rejects a null source; use an empty Object[] placeholder.
        super(new Object[0]);
    }

    public DomainEvent(String domain, Source source) {
        super(source);
        this.domain = domain;
        this.source = source;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public void setSource(Source source) {
        this.source = source;
    }

    @Override
    public Source getSource() {
        return source;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}