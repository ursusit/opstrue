package io.github.opstrue.core.id;

/**
 * SPI for string identifier generation.
 *
 * @param <E> the type of the optional seed/context argument
 */
public interface IdGenerator<E> {

    String get(E input);

    String get();
}
