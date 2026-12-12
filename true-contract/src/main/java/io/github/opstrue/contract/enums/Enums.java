package io.github.opstrue.contract.enums;

import io.github.opstrue.core.registry.Named;

import java.lang.reflect.Field;

/**
 * Internal lookup helpers shared by the enum JSON serializers and the JDBC type
 * handler. Name resolution prefers the common-enum/Named name, then the Java
 * constant name; code resolution prefers getCode(), then the ordinal.
 */
final public class Enums {

    private Enums() {
    }

    /** JSON-facing name: CommonEnum/Named getName(), otherwise Enum.name(). */
    public static String getName(Enum<?> value) {
        if (value instanceof Named) {
            return ((Named) value).getName();
        }
        return value.name();
    }

    public static <T extends Enum<T>> T ofCode(Class<T> type, int code) {
        T[] constants = type.getEnumConstants();
        if (constants == null) {
            return null;
        }
        if (CommonEnum.class.isAssignableFrom(type)) {
            for (T c : constants) {
                if (((CommonEnum) c).getCode() == code) {
                    return c;
                }
            }
        }
        for (T c : constants) {
            if (c.ordinal() == code) {
                return c;
            }
        }
        return null;
    }

    /**
     * Resolves a CommonEnum by code.
     */
    public static <T extends Enum<T>> T ofValue(int code, Class<T> type) {
        return ofCode(type, code);
    }

    public static <T extends Enum<T>> T ofName(Class<T> type, String name) {
        if (name == null) {
            return null;
        }
        T[] constants = type.getEnumConstants();
        if (constants == null) {
            return null;
        }
        if (Named.class.isAssignableFrom(type)) {
            for (T c : constants) {
                if (name.equals(((Named) c).getName())) {
                    return c;
                }
            }
        }
        for (T c : constants) {
            if (name.equals(c.name())) {
                return c;
            }
        }
        return ofField(type, "name", name);
    }

    public static <T extends Enum<T>> T ofToString(Class<T> type, String value) {
        if (value == null) {
            return null;
        }
        T[] constants = type.getEnumConstants();
        if (constants == null) {
            return null;
        }
        for (T c : constants) {
            if (value.equals(c.toString())) {
                return c;
            }
        }
        return null;
    }

    public static <T extends Enum<T>> T ofField(Class<T> type, String fieldName, Object value) {
        T[] constants = type.getEnumConstants();
        if (constants == null) {
            return null;
        }
        Field field;
        try {
            field = type.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            return null;
        }
        field.setAccessible(true);
        for (T c : constants) {
            try {
                Object fieldValue = field.get(c);
                if (value == null ? fieldValue == null : value.equals(fieldValue)) {
                    return c;
                }
            } catch (IllegalAccessException e) {
                return null;
            }
        }
        return null;
    }
}