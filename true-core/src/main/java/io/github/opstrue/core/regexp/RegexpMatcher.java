package io.github.opstrue.core.regexp;

import java.util.List;
import java.util.Map;

/**
 * A match result with named-group access, following the JDK {@code MatchResult}
 * contract; converged to the operations used by the project.
 */
public interface RegexpMatcher {

    boolean matches();

    boolean find();

    boolean find(int start);

    RegexpMatcher reset();

    /** The full matched subsequence (group 0). */
    String group();

    String group(int group);

    /** The matched subsequence of the named group, or {@code null} when absent. */
    String group(String name);

    int start();

    int start(int group);

    int start(String name);

    int end();

    int end(int group);

    int end(String name);

    int groupCount();

    RegexpMatcher appendReplacement(StringBuffer sb, String replacement);

    void appendTail(StringBuffer sb);

    /** One map of name to matched value per successful match region. */
    List<Map<String, String>> namedGroups();

    /** The named-group names of the underlying pattern. */
    List<String> names();
}