package io.github.opstrue.core.regexp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JDK {@link Pattern}-backed {@link Regexp}. Named-group names are parsed from the
 * pattern source (the JDK 8 API does not expose them programmatically).
 */
final class JdkRegexp implements Regexp {

    private static final Pattern NAMED_GROUP = Pattern.compile("\\(\\?<([a-zA-Z][a-zA-Z0-9]*)>");

    private final Pattern pattern;
    private final List<String> namedGroups;

    JdkRegexp(String regex, int flags) {
        this(Pattern.compile(regex, flags));
    }

    JdkRegexp(Pattern pattern) {
        this.pattern = pattern;
        this.namedGroups = parseNamedGroups(pattern.pattern());
    }

    static List<String> parseNamedGroups(String regex) {
        List<String> names = new ArrayList<String>();
        Matcher matcher = NAMED_GROUP.matcher(regex);
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        return Collections.unmodifiableList(names);
    }

    @Override
    public String getPattern() {
        return pattern.pattern();
    }

    @Override
    public RegexpMatcher matcher(CharSequence input) {
        return new JdkRegexpMatcher(pattern.matcher(input), namedGroups);
    }

    @Override
    public String[] split(CharSequence input) {
        return pattern.split(input);
    }

    @Override
    public String[] split(CharSequence input, int limit) {
        return pattern.split(input, limit);
    }

    @Override
    public List<String> getNamedGroups() {
        return namedGroups;
    }

    Pattern pattern() {
        return pattern;
    }
}