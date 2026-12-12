package io.github.opstrue.core.util;

/**
 * Formats a template string with arguments.
 */
public interface StringTemplateFormatter {

    String format(String template, Object... args);
}