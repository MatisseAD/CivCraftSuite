package fr.jachou.reputation.utils;

public final class TextUtil {
    private TextUtil() {
    }

    public static String signed(int value) {
        return value > 0 ? "+" + value : String.valueOf(value);
    }

    public static String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
