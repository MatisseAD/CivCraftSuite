package fr.jachou.tribunal.utils;

import java.util.Collection;
import java.util.StringJoiner;

public final class TextUtil {
    private TextUtil() {
    }

    public static String join(Collection<String> values) {
        StringJoiner joiner = new StringJoiner(", ");
        for (String value : values) {
            joiner.add(value);
        }
        return joiner.toString();
    }
}
