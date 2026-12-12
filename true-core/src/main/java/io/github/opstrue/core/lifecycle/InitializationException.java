package io.github.opstrue.core.lifecycle;

/**
 * Thrown when a component fails to initialize.
 */
public class InitializationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InitializationException(String message) {
        super(message);
    }

    public InitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
