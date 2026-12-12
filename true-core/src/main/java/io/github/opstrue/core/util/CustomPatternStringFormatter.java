package io.github.opstrue.core.util;

import java.util.function.BiFunction;
import io.github.opstrue.core.regexp.Regexp;
import io.github.opstrue.core.regexp.RegexpMatcher;
import io.github.opstrue.core.regexp.Regexps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;

/**
 * Replaces regexp-matched variables in a template via a value getter, preserving
 * the exact output format:
 * <ol>
 *   <li>find each match of the variable pattern;</li>
 *   <li>compute {@code valueGetter.apply(matched, args)} (a thrown exception is
 *       swallowed and treated as {@code null});</li>
 *   <li>a {@code null} replacement keeps the original matched text;</li>
 *   <li>append with {@link Matcher#quoteReplacement(String)} so {@code $}/{@code \}
 *       in replacements are inserted literally.</li>
 * </ol>
 *
 * <p>Parent of the business {@code LogPatternStringFormatter}.</p>
 */
public class CustomPatternStringFormatter implements StringTemplateFormatter {

    private static final Logger logger = LoggerFactory.getLogger(CustomPatternStringFormatter.class);

    private Regexp variablePattern;
    private BiFunction<String, Object[], String> valueGetter;

    public CustomPatternStringFormatter() {
    }

    public CustomPatternStringFormatter(Regexp variablePattern, BiFunction<String, Object[], String> valueGetter) {
        this.variablePattern = variablePattern;
        this.valueGetter = valueGetter;
    }

    public CustomPatternStringFormatter(String variablePattern, BiFunction<String, Object[], String> valueGetter) {
        this(Regexps.compile(variablePattern), valueGetter);
    }

    @Override
    public String format(String template, Object... args) {
        final Object[] arguments = args == null ? new Object[0] : args;
        RegexpMatcher matcher = variablePattern.matcher(template);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String matched = matcher.group();
            String replacement;
            try {
                replacement = valueGetter.apply(matched, arguments);
            } catch (Throwable t) {
                // ignore getter failures: log and fall back to the matched text
                logger.debug("variable value getter failed for {}", matched, t);
                replacement = null;
            }
            if (replacement == null) {
                replacement = matched;
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public Regexp getVariablePattern() {
        return variablePattern;
    }

    public void setVariablePattern(Regexp variablePattern) {
        this.variablePattern = variablePattern;
    }

    public BiFunction<String, Object[], String> getValueGetter() {
        return valueGetter;
    }

    public void setValueGetter(BiFunction<String, Object[], String> valueGetter) {
        this.valueGetter = valueGetter;
    }
}