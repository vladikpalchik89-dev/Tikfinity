package com.smeshnyegolosa;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Игры и команды чата: чистые функции, без Android. */
public final class GameKit {

    private static final Random FALLBACK = new Random();

    private GameKit() {
    }

    public static int randomIndex(int size, Random random) {
        if (size <= 1) {
            return 0;
        }

        Random source = random == null ? FALLBACK : random;
        int value = source.nextInt(size);
        return value < 0 ? 0 : value;
    }

    public static String pick(List<String> items, Random random) {
        if (items == null || items.isEmpty()) {
            return null;
        }

        return items.get(randomIndex(items.size(), random));
    }

    /** Одна строка — один пункт; пустые строки и решётки пропускаем. */
    public static List<String> splitLines(String text) {
        ArrayList<String> result = new ArrayList<>();

        if (text == null) {
            return result;
        }

        for (String line : text.split("\\r?\\n")) {
            String clean = line.trim();

            if (!clean.isEmpty() && !clean.startsWith("#")) {
                result.add(clean);
            }
        }

        return result;
    }

    public static String joinLines(List<String> items) {
        StringBuilder builder = new StringBuilder();

        for (String item : items) {
            if (item == null || item.trim().isEmpty()) {
                continue;
            }

            if (builder.length() > 0) {
                builder.append('\n');
            }

            builder.append(item.trim());
        }

        return builder.toString();
    }

    public static boolean isCommand(String token) {
        return token != null && token.startsWith("!") && token.length() > 1;
    }

    public static String normalizeCommand(String raw) {
        String clean = raw == null ? "" : raw.trim().toLowerCase(java.util.Locale.ROOT);

        if (clean.isEmpty()) {
            return "";
        }

        if (!clean.startsWith("!")) {
            clean = "!" + clean;
        }

        clean = clean.replaceAll("\\s+", "");

        while (clean.length() > 1
                && !Character.isLetterOrDigit(
                        clean.charAt(clean.length() - 1))) {
            clean = clean.substring(0, clean.length() - 1);
        }

        return clean;
    }
}
