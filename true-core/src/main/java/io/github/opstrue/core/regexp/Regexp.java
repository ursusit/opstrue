package io.github.opstrue.core.regexp;

import java.util.List;

/**
 * A compiled regular expression with named-group support, backed by the JDK
 * regex engine.
 */
public interface Regexp {

    /** The original pattern string. */
    String getPattern();

    /** Create a matcher for the given input. */
    RegexpMatcher matcher(CharSequence input);

    /** Split the input around matches of this pattern. */
    String[] split(CharSequence input);

    /** Split the input around matches of this pattern, at most {@code limit} parts. */
    String[] split(CharSequence input, int limit);

    /** The named-group names declared in this pattern, in declaration order. */
    List<String> getNamedGroups();
}