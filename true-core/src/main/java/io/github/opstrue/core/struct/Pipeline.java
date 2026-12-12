package io.github.opstrue.core.struct;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * A minimal, eager streaming pipeline over a collection, providing the operations
 * used by the business code:
 * {@code of(...).filter/map/clearNulls/forEach/asList/findFirst}.
 *
 * <p>Converged SPI (YAGNI): only the fluent operations consumed by the project are
 * provided; each intermediate operation materializes a new pipeline.</p>
 *
 * @param <E> element type
 */
public class Pipeline<E> {

    private final List<E> elements;

    private Pipeline(List<E> elements) {
        this.elements = elements;
    }

    public static <T> Pipeline<T> of(Iterable<T> iterable) {
        List<T> list = new ArrayList<T>();
        if (iterable != null) {
            for (T t : iterable) {
                list.add(t);
            }
        }
        return new Pipeline<T>(list);
    }

    @SafeVarargs
    public static <T> Pipeline<T> of(T... values) {
        List<T> list = new ArrayList<T>();
        if (values != null) {
            list.addAll(Arrays.asList(values));
        }
        return new Pipeline<T>(list);
    }

    public Pipeline<E> filter(Predicate<E> predicate) {
        List<E> result = new ArrayList<E>();
        for (E e : elements) {
            if (predicate == null || predicate.test(e)) {
                result.add(e);
            }
        }
        return new Pipeline<E>(result);
    }

    public <O> Pipeline<O> map(Function<E, O> function) {
        List<O> result = new ArrayList<O>();
        for (E e : elements) {
            result.add(function.apply(e));
        }
        return new Pipeline<O>(result);
    }

    public Pipeline<E> clearNulls() {
        List<E> result = new ArrayList<E>();
        for (E e : elements) {
            if (e != null) {
                result.add(e);
            }
        }
        return new Pipeline<E>(result);
    }

    public void forEach(Consumer<E> consumer) {
        for (E e : elements) {
            consumer.accept(e);
        }
    }

    public boolean anyMatch(Predicate<E> predicate) {
        return findFirst(predicate) != null;
    }

    public boolean allMatch(Predicate<E> predicate) {
        for (E e : elements) {
            if (predicate == null || !predicate.test(e)) {
                return false;
            }
        }
        return true;
    }

    public boolean noneMatch(Predicate<E> predicate) {
        return !anyMatch(predicate);
    }

    public E findFirst() {
        return elements.isEmpty() ? null : elements.get(0);
    }

    public E findFirst(Predicate<E> predicate) {
        for (E e : elements) {
            if (predicate == null || predicate.test(e)) {
                return e;
            }
        }
        return null;
    }

    public List<E> asList() {
        return new ArrayList<E>(elements);
    }

    public Collection<E> getAll() {
        return new ArrayList<E>(elements);
    }

    public int count() {
        return elements.size();
    }
}