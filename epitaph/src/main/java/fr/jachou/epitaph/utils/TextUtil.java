package fr.jachou.epitaph.utils;

import java.text.Normalizer;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TextUtil {
    private static final DateTimeFormatter SIGN_DATE = DateTimeFormatter.ofPattern("dd/MM HH:mm")
            .withZone(ZoneId.systemDefault());

    private TextUtil() {
    }

    public static String shortDate(Instant instant) {
        return SIGN_DATE.format(instant);
    }

    public static String fit(String value, int max) {
        if (value == null) {
            return "";
        }
        String ascii = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        if (ascii.length() <= max) {
            return ascii;
        }
        return ascii.substring(0, Math.max(0, max - 1)) + ".";
    }

    public static String enumName(String value) {
        if (value == null || value.isBlank()) {
            return "Inconnue";
        }
        return value.toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
