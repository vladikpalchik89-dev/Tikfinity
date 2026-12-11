package com.smeshnyegolosa;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Голосовые пресеты для звуков и TTS. Чистая логика без Android. */
public final class VoiceFx {

    public static final float MIN_PITCH = 0.5f;
    public static final float MAX_PITCH = 2.0f;
    public static final float MIN_RATE = 0.5f;
    public static final float MAX_RATE = 2.0f;

    public static final class Preset {
        public final String name;
        public final float pitch;
        public final float rate;

        public Preset(String name, float pitch, float rate) {
            this.name = name;
            this.pitch = pitch;
            this.rate = rate;
        }
    }

    private static final Preset[] PRESETS = {
            new Preset("Обычный", 1.0f, 1.0f),
            new Preset("Бурундук", 1.45f, 1.15f),
            new Preset("Малыш", 1.6f, 1.05f),
            new Preset("Монстр", 0.72f, 0.9f),
            new Preset("Дед", 0.78f, 0.85f),
            new Preset("Инопланетянин", 1.3f, 0.85f),
            new Preset("Робот", 0.9f, 1.0f),
            new Preset("Сломанный робот", 0.8f, 0.7f),
            new Preset("Замедление", 0.85f, 0.7f),
            new Preset("Ускорение", 1.15f, 1.45f)
    };

    private VoiceFx() {
    }

    public static Preset[] presets() {
        return PRESETS.clone();
    }

    public static Preset preset(String name) {
        for (Preset preset : PRESETS) {
            if (preset.name.equals(name)) {
                return preset;
            }
        }

        return PRESETS[0];
    }

    public static float clampPitch(float value) {
        return Math.max(MIN_PITCH, Math.min(MAX_PITCH, value));
    }

    public static float clampRate(float value) {
        return Math.max(MIN_RATE, Math.min(MAX_RATE, value));
    }

    public static String describe(float pitch, float rate) {
        return "тон " + Math.round(pitch * 100) + "% · скорость "
                + Math.round(rate * 100) + "%";
    }

    /** «!Колесо» -> «!колесо». Команда — первое слово сообщения. */
    public static String commandToken(String text) {
        if (text == null) {
            return "";
        }

        String trimmed = text.trim();

        if (trimmed.isEmpty()) {
            return "";
        }

        int space = -1;

        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isWhitespace(trimmed.charAt(i))) {
                space = i;
                break;
            }
        }

        String token = space < 0 ? trimmed : trimmed.substring(0, space);
        token = token.toLowerCase(Locale.ROOT);

        // «!колесо!» и «!колесо,» — одна и та же команда.
        while (token.length() > 1
                && !Character.isLetterOrDigit(
                        token.charAt(token.length() - 1))) {
            token = token.substring(0, token.length() - 1);
        }

        return token;
    }

    /** Случайный порядок для анимации колеса; последний элемент — итог. */
    public static List<String> spinFrames(List<String> items, int steps, Random random) {
        ArrayList<String> frames = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return frames;
        }

        int count = Math.max(1, steps);

        for (int i = 0; i < count; i++) {
            frames.add(items.get(GameKit.randomIndex(items.size(), random)));
        }

        return frames;
    }
}
