package io.github.opstrue.core.util;

import java.util.function.BiFunction;
import io.github.opstrue.core.regexp.Regexps;

/**
 * String template helpers preserving the consumed output formats:
 * <ul>
 *   <li>{@code formatWithPlaceholder}: sequential {@code {}} substitution;</li>
 *   <li>{@code formatWithIndex}: indexed {@code {0}}/{@code {1}} substitution;</li>
 *   <li>{@code fluenter}: fluent {@code fluenter(t).format(formatter, args).get()}.</li>
 * </ul>
 * Both placeholder and index formatters reuse {@link CustomPatternStringFormatter}
 * (regexp match + quoteReplacement), matching the consumed format byte-for-byte.
 */
public final class StringTemplates {

    private StringTemplates() {
    }

    public static String formatWithPlaceholder(String template, Object... args) {
        final int[] index = {-1};
        BiFunction<String, Object[], String> getter = new BiFunction<String, Object[], String>() {
            @Override
            public String apply(String matched, Object[] arguments) {
                int i = ++index[0];
                Object value = arguments[i];
                return value == null ? "" : value.toString();
            }
        };
        return new CustomPatternStringFormatter(Regexps.compile("\\{}"), getter).format(template, args);
    }

    public static String formatWithIndex(String template, Object... args) {
        BiFunction<String, Object[], String> getter = new BiFunction<String, Object[], String>() {
            @Override
            public String apply(String matched, Object[] arguments) {
                Object value = arguments[indexOf(matched)];
                return value == null ? "" : value.toString();
            }
        };
        return new CustomPatternStringFormatter(Regexps.compile("\\{\\d+}"), getter).format(template, args);
    }

    private static int indexOf(String matched) {
        String text = matched;
        if (text.startsWith("{") && text.endsWith("}")) {
            text = text.substring(1, text.length() - 1);
        }
        int index = Integer.parseInt(text);
        return index < 0 ? 0 : index;
    }

    public static TemplateFluenter fluenter(String template) {
        return new TemplateFluenter(template);
    }

    /**
     * Fluent template builder.
     */
    public static final class TemplateFluenter {

        private String template;

        private TemplateFluenter(String template) {
            this.template = template;
        }

        public TemplateFluenter format(StringTemplateFormatter formatter, Object... args) {
            this.template = formatter.format(template, args);
            return this;
        }

        public TemplateFluenter formatWithPlaceHolder(Object... args) {
            this.template = formatWithPlaceholder(template, args);
            return this;
        }

        public TemplateFluenter formatWithIndex(Object... args) {
            this.template = StringTemplates.formatWithIndex(template, args);
            return this;
        }

        public String get() {
            return template;
        }
    }
}