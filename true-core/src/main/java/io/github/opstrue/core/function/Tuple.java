package io.github.opstrue.core.function;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * An ordered, fixed-arity tuple of elements. Used both as a lightweight value
 * carrier and as the composite key of {@code core.struct.MultiKeyMap}.
 *
 * <p>Element-equality semantics: two tuples are equal when they have the same
 * size and pairwise-equal elements.</p>
 */
public class Tuple implements Iterable<Object>, Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Object> elements;

    public Tuple(Object first, Object... rest) {
        List<Object> list = new ArrayList<Object>();
        list.add(first);
        if (rest != null) {
            list.addAll(Arrays.asList(rest));
        }
        this.elements = list;
    }

    public Tuple(Collection<?> collection) {
        this.elements = new ArrayList<Object>(collection);
    }

    public static Tuple of(Object... values) {
        if (values == null || values.length == 0) {
            return new Tuple(Collections.emptyList());
        }
        Object first = values[0];
        Object[] rest = new Object[values.length - 1];
        System.arraycopy(values, 1, rest, 0, rest.length);
        return new Tuple(first, rest);
    }

    public Object get(int index) {
        return elements.get(index);
    }

    public int size() {
        return elements.size();
    }

    public boolean contains(Object value) {
        return elements.contains(value);
    }

    public List<Object> getTarget() {
        return Collections.unmodifiableList(elements);
    }

    @Override
    public Iterator<Object> iterator() {
        return Collections.unmodifiableList(elements).iterator();
    }

    public Object[] toArray() {
        return elements.toArray();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Tuple)) {
            return false;
        }
        Tuple other = (Tuple) obj;
        return elements.equals(other.elements);
    }

    @Override
    public int hashCode() {
        return elements.hashCode();
    }

    @Override
    public String toString() {
        return elements.toString();
    }
}