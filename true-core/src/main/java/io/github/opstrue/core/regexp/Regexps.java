package io.github.opstrue.core.regexp;

import java.util.regex.Pattern;

/**
 * Factory and helpers for {@link Regexp}: compile / createRegexp / contains / match.
 */
public final class Regexps {

    private Regexps() {
    }

    public static Regexp compile(String regex) {
        return new JdkRegexp(regex, 0);
    }

    public static Regexp createRegexp(String regex) {
        return compile(regex);
    }

    public static Regexp createRegexp(String regex, int flags) {
        return new JdkRegexp(regex, flags);
    }

    public static Regexp createRegexp(Pattern pattern) {
        return new JdkRegexp(pattern);
    }

    /** Whether the input contains a match of the regexp. */
    public static boolean contains(String input, Regexp regexp) {
        if (input == null || regexp == null) {
            return false;
        }
        return regexp.matcher(input).find();
    }

    /** Whether the whole input matches the regexp. */
    public static boolean match(Regexp regexp, String input) {
        if (input == null || regexp == null) {
            return false;
        }
        return regexp.matcher(input).matches();
    }

    /** Whether the whole input matches the given pattern string. */
    public static boolean match(String regex, String input) {
        return match(compile(regex), input);
    }
}