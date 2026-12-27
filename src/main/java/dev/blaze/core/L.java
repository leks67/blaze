package dev.blaze.core;

import java.util.Locale;

public final class L {
    public static String t(String ru, String en, String zh) {
        return switch (Config.data.lang) { case 1 -> en; case 2 -> zh; default -> ru; };
    }
    public static Locale locale() {
        return switch (Config.data.lang) { case 1 -> Locale.ENGLISH; case 2 -> Locale.CHINA; default -> Locale.forLanguageTag("ru"); };
    }
}
