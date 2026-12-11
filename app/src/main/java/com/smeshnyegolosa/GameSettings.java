package com.smeshnyegolosa;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Настройки игр: колесо, задания и команды чата. */
public final class GameSettings {

    public static final String KEY_WHEEL = "game_wheel_actions";
    public static final String KEY_TASKS = "game_tasks";
    public static final String KEY_COMMANDS = "game_chat_commands";

    public static final String ACTION_WHEEL = "wheel";
    public static final String ACTION_TASK = "task";
    public static final String ACTION_SOUND = "sound";
    public static final String ACTION_TTS = "tts";

    public static final String[] DEFAULT_WHEEL = {
            "Спеть припев песни",
            "Станцевать 10 секунд",
            "Рассказать смешной факт",
            "Сказать комплимент чату",
            "Изобразить любимого персонажа",
            "Говорить 1 минуту смешным голосом",
            "Придумать кричалку для эфира",
            "Показать эмоцию без слов"
    };

    public static final String[] DEFAULT_TASKS = {
            "Смешным голосом сказать: «Я самая звезда этого эфира»",
            "Назвать три вещи, которые поднимают настроение",
            "Спеть строчку любой песни",
            "Придумать ник для нового зрителя",
            "Сказать чату «спасибо» тремя разными голосами",
            "Показать пантомиму на 10 секунд"
    };

    private GameSettings() {
    }

    public static List<String> lines(SharedPreferences prefs, String key, String[] defaults) {
        String saved = prefs.getString(key, "");

        if (saved == null || saved.trim().isEmpty()) {
            ArrayList<String> fallback = new ArrayList<>();

            if (defaults != null) {
                for (String item : defaults) {
                    fallback.add(item);
                }
            }

            return fallback;
        }

        return GameKit.splitLines(saved);
    }

    public static void saveLines(SharedPreferences prefs, String key, List<String> lines) {
        prefs.edit().putString(key, GameKit.joinLines(lines)).apply();
    }

    public static JSONArray commands(SharedPreferences prefs) {
        String saved = prefs.getString(KEY_COMMANDS, "");

        if (saved != null && !saved.trim().isEmpty()) {
            try {
                return new JSONArray(saved);
            } catch (Exception ignored) {
            }
        }

        return defaultCommands();
    }

    public static void saveCommands(SharedPreferences prefs, JSONArray commands) {
        prefs.edit().putString(KEY_COMMANDS, commands.toString()).apply();
    }

    public static JSONObject findCommand(SharedPreferences prefs, String token) {
        String command = GameKit.normalizeCommand(token);

        if (command.isEmpty()) {
            return null;
        }

        JSONArray commands = commands(prefs);

        for (int i = 0; i < commands.length(); i++) {
            JSONObject item = commands.optJSONObject(i);

            if (item == null) {
                continue;
            }

            if (command.equals(GameKit.normalizeCommand(
                    item.optString("cmd", "")))) {
                return item;
            }
        }

        return null;
    }

    public static JSONObject command(String cmd, String action, String value) {
        try {
            JSONObject item = new JSONObject();
            item.put("cmd", cmd);
            item.put("action", action);
            item.put("value", value == null ? "" : value);
            return item;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static String actionLabel(String action) {
        if (ACTION_WHEEL.equals(action)) {
            return "🎡 Крутить колесо";
        }

        if (ACTION_TASK.equals(action)) {
            return "🎲 Выдать задание";
        }

        if (ACTION_SOUND.equals(action)) {
            return "🔊 Проиграть звук";
        }

        if (ACTION_TTS.equals(action)) {
            return "🗣 Сказать фразу";
        }

        return action;
    }

    private static JSONArray defaultCommands() {
        JSONArray commands = new JSONArray();
        commands.put(command("!колесо", ACTION_WHEEL, ""));
        commands.put(command("!задание", ACTION_TASK, ""));
        return commands;
    }
}
