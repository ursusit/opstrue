package io.github.opstrue.core.struct;

import io.github.opstrue.core.function.Tuple;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * A map keyed by a composite {@link Tuple} of one or two keys, offering
 * two-key {@code put/get/containsKey}, {@code size} and {@code entrySet} (Tuple keys).
 *
 * <p>Converged SPI (YAGNI): 3/4/5-key overloads are omitted until a consumer
 * needs them. The delegate is a {@link HashMap}.</p>
 *
 * @param <V> value type
 */
public class MultiKeyMap<V> implements Map<Object, V> {

    private final Map<Tuple, V> delegate = new HashMap<Tuple, V>();

    public MultiKeyMap() {
    }

    private static Tuple key(Object first) {
        return new Tuple(first);
    }

    /** Accept an already-composite key as-is so {@code putAll} round-trips without double-wrapping. */
    private static Tuple asTuple(Object key) {
        return key instanceof Tuple ? (Tuple) key : new Tuple(key);
    }

    private static Tuple key(Object first, Object second) {
        return new Tuple(first, second);
    }

    @Override
    public V put(Object k1, V value) {
        return delegate.put(asTuple(k1), value);
    }

    public <K2> V put(Object k1, K2 k2, V value) {
        return delegate.put(key(k1, k2), value);
    }

    @Override
    public V get(Object key) {
        if (key instanceof Tuple && delegate.containsKey(key)) {
            return delegate.get(key);
        }
        return delegate.get(key(key));
    }

    public <K2> V get(Object k1, K2 k2) {
        return delegate.get(key(k1, k2));
    }

    @Override
    public boolean containsKey(Object key) {
        if (key instanceof Tuple) {
            return delegate.containsKey(key);
        }
        return delegate.containsKey(key(key));
    }

    public <K2> boolean containsKey(Object k1, K2 k2) {
        return delegate.containsKey(key(k1, k2));
    }

    @Override
    public V remove(Object key) {
        if (key instanceof Tuple) {
            return delegate.remove(key);
        }
        return delegate.remove(key(key));
    }

    public <K2> V remove2(Object k1, K2 k2) {
        return delegate.remove(key(k1, k2));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public boolean containsValue(Object value) {
        return delegate.containsValue(value);
    }

    @Override
    public void putAll(Map<? extends Object, ? extends V> map) {
        for (Entry<? extends Object, ? extends V> entry : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void clear() {
        delegate.clear();
    }

    @Override
    @SuppressWarnings("rawtypes")
    public Set keySet() {
        return delegate.keySet();
    }

    @Override
    public Collection<V> values() {
        return delegate.values();
    }

    @Override
    @SuppressWarnings("rawtypes")
    public Set entrySet() {
        return delegate.entrySet();
    }
}