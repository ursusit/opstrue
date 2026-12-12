package io.github.opstrue.core.regexp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * JDK {@link Matcher}-backed {@link RegexpMatcher} with named-group access.
 */
final class JdkRegexpMatcher implements RegexpMatcher {

    private final Matcher matcher;
    private final List<String> names;

    JdkRegexpMatcher(Matcher matcher, List<String> names) {
        this.matcher = matcher;
        this.names = names;
    }

    @Override
    public boolean matches() {
        return matcher.matches();
    }

    @Override
    public boolean find() {
        return matcher.find();
    }

    @Override
    public boolean find(int start) {
        return matcher.find(start);
    }

    @Override
    public RegexpMatcher reset() {
        matcher.reset();
        return this;
    }

    @Override
    public String group() {
        return matcher.group();
    }

    @Override
    public String group(int group) {
        return matcher.group(group);
    }

    @Override
    public String group(String name) {
        return matcher.group(name);
    }

    @Override
    public int start() {
        return matcher.start();
    }

    @Override
    public int start(int group) {
        return matcher.start(group);
    }

    @Override
    public int start(String name) {
        return matcher.start(name);
    }

    @Override
    public int end() {
        return matcher.end();
    }

    @Override
    public int end(int group) {
        return matcher.end(group);
    }

    @Override
    public int end(String name) {
        return matcher.end(name);
    }

    @Override
    public int groupCount() {
        return matcher.groupCount();
    }

    @Override
    public RegexpMatcher appendReplacement(StringBuffer sb, String replacement) {
        matcher.appendReplacement(sb, replacement);
        return this;
    }

    @Override
    public void appendTail(StringBuffer sb) {
        matcher.appendTail(sb);
    }

    @Override
    public List<Map<String, String>> namedGroups() {
        List<Map<String, String>> result = new ArrayList<Map<String, String>>();
        Map<String, String> groups = new LinkedHashMap<String, String>();
        try {
            for (String name : names) {
                groups.put(name, matcher.group(name));
            }
        } catch (IllegalStateException noMatchYet) {
            return result;
        }
        result.add(groups);
        return result;
    }

    @Override
    public List<String> names() {
        return names;
    }
}