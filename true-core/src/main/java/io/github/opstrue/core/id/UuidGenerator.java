package io.github.opstrue.core.id;

import java.util.UUID;

/**
 * Generates random UUID strings via {@link UUID#randomUUID()}.
 */
public class UuidGenerator implements IdGenerator<Object> {

    public static final UuidGenerator INSTANCE = new UuidGenerator();

    @Override
    public String get(Object input) {
        return UUID.randomUUID().toString();
    }

    @Override
    public String get() {
        return get(null);
    }
}
