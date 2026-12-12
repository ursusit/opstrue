package io.github.opstrue.core.struct;

/**
 * A mutable single-value holder, for values filled in later such as
 * out-parameters read back from a callback.
 *
 * @param <V> value type
 */
public class Holder<V> {

    private V value;

    public Holder() {
    }

    public Holder(V value) {
        this.value = value;
    }

    public V get() {
        return value;
    }

    public void set(V value) {
        this.value = value;
    }

    public void reset() {
        this.value = null;
    }

    public boolean isNull() {
        return value == null;
    }

    public boolean isEmpty() {
        return value == null;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}