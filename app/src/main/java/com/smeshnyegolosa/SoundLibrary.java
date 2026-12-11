package com.smeshnyegolosa;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Библиотека звуков и личных подборок.
 *
 * Файлы копируются в files/sounds, поэтому не зависят от разрешений
 * медиатеки и не пропадают после перезагрузки телефона. Метаданные
 * (имя, подборка, громкость, тон, скорость) лежат в SharedPreferences.
 */
public final class SoundLibrary {

    public static final String PREFS = "SmeshnyeGolosa";
    public static final String KEY = "sound_library_v2";

    public static final String DEFAULT_COLLECTION = "col_my";

    private final Context context;
    private final SharedPreferences prefs;

    public static final class Collection {
        public final String id;
        public String name;
        public final boolean builtin;

        Collection(String id, String name, boolean builtin) {
            this.id = id;
            this.name = name;
            this.builtin = builtin;
        }
    }

    public static final class Sound {
        public final String id;
        public String name;
        public final String path;
        public String collection;
        public int volume;
        public float pitch;
        public float rate;
        public final long created;

        Sound(String id, String name, String path, String collection,
              int volume, float pitch, float rate, long created) {
            this.id = id;
            this.name = name;
            this.path = path;
            this.collection = collection;
            this.volume = volume;
            this.pitch = pitch;
            this.rate = rate;
            this.created = created;
        }

        /** Компактная ссылка для настроек событий: lib:<id>. */
        public String spec() {
            return "lib:" + id;
        }

        public String displayName() {
            return name == null || name.trim().isEmpty() ? "Звук" : name;
        }

        JSONObject toJson() throws Exception {
            JSONObject json = new JSONObject();

            json.put("id", id);
            json.put("name", name);
            json.put("path", path);
            json.put("collection", collection);
            json.put("volume", volume);
            json.put("pitch", pitch);
            json.put("rate", rate);
            json.put("created", created);

            return json;
        }

        static Sound fromJson(JSONObject json) {
            return new Sound(
                    json.optString("id", ""),
                    json.optString("name", "Звук"),
                    json.optString("path", ""),
                    json.optString("collection", DEFAULT_COLLECTION),
                    clampVolume(json.optInt("volume", 80)),
                    VoiceFx.clampPitch((float) json.optDouble("pitch", 1.0)),
                    VoiceFx.clampRate((float) json.optDouble("rate", 1.0)),
                    json.optLong("created", 0L));
        }
    }

    public SoundLibrary(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ensureDefaults();
    }

    private static int clampVolume(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private synchronized JSONObject root() {
        try {
            return new JSONObject(prefs.getString(KEY, "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private synchronized void save(JSONObject root) {
        prefs.edit().putString(KEY, root.toString()).apply();
    }

    private synchronized JSONArray collectionsJson(JSONObject root) {
        JSONArray array = root.optJSONArray("collections");

        if (array == null) {
            array = new JSONArray();
            try {
                root.put("collections", array);
            } catch (Exception ignored) {
            }
        }

        return array;
    }

    private synchronized JSONArray soundsJson(JSONObject root) {
        JSONArray array = root.optJSONArray("sounds");

        if (array == null) {
            array = new JSONArray();
            try {
                root.put("sounds", array);
            } catch (Exception ignored) {
            }
        }

        return array;
    }

    private synchronized void ensureDefaults() {
        JSONObject root = root();
        JSONArray collections = collectionsJson(root);

        if (collections.length() == 0) {
            addDefaultCollection(collections, DEFAULT_COLLECTION, "⭐ Мои звуки");
            addDefaultCollection(collections, "col_memes", "😂 Мемы");
            addDefaultCollection(collections, "col_funny", "🤣 Фразы");
            addDefaultCollection(collections, "col_melodies", "🎵 Мелодии");
            addDefaultCollection(collections, "col_effects", "💥 Эффекты");
            save(root);
        }
    }

    private void addDefaultCollection(JSONArray collections, String id, String name) {
        try {
            JSONObject item = new JSONObject();
            item.put("id", id);
            item.put("name", name);
            item.put("builtin", true);
            collections.put(item);
        } catch (Exception ignored) {
        }
    }

    public synchronized List<Collection> collections() {
        ArrayList<Collection> result = new ArrayList<>();
        JSONArray array = collectionsJson(root());

        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);

            if (json == null) {
                continue;
            }

            result.add(new Collection(
                    json.optString("id", ""),
                    json.optString("name", "Подборка"),
                    json.optBoolean("builtin", false)));
        }

        return result;
    }

    public synchronized Collection collection(String id) {
        for (Collection collection : collections()) {
            if (collection.id.equals(id)) {
                return collection;
            }
        }

        return null;
    }

    public synchronized Collection addCollection(String name) {
        String clean = name == null ? "" : name.trim();

        if (clean.isEmpty()) {
            clean = "Моя подборка";
        }

        JSONObject root = root();
        JSONArray array = collectionsJson(root);

        String id = "col_" + UUID.randomUUID().toString().replace("-", "");

        try {
            JSONObject json = new JSONObject();
            json.put("id", id);
            json.put("name", clean);
            json.put("builtin", false);
            array.put(json);
        } catch (Exception e) {
            return null;
        }

        save(root);
        return new Collection(id, clean, false);
    }

    public synchronized boolean renameCollection(String id, String name) {
        String clean = name == null ? "" : name.trim();

        if (clean.isEmpty() || DEFAULT_COLLECTION.equals(id)) {
            return false;
        }

        JSONObject root = root();
        JSONArray array = collectionsJson(root);

        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);

            if (json != null && id.equals(json.optString("id", ""))) {
                try {
                    json.put("name", clean);
                    save(root);
                    return true;
                } catch (Exception ignored) {
                    return false;
                }
            }
        }

        return false;
    }

    /** Удаляет подборку, звуки из неё переезжают в «Мои звуки». */
    public synchronized boolean deleteCollection(String id) {
        if (id == null
                || DEFAULT_COLLECTION.equals(id)
                || collection(id) == null
                || collection(id).builtin) {
            return false;
        }

        JSONObject root = root();
        JSONArray collections = collectionsJson(root);
        JSONArray kept = new JSONArray();

        for (int i = 0; i < collections.length(); i++) {
            JSONObject json = collections.optJSONObject(i);

            if (json != null && !id.equals(json.optString("id", ""))) {
                kept.put(json);
            }
        }

        JSONArray sounds = soundsJson(root);

        for (int i = 0; i < sounds.length(); i++) {
            JSONObject json = sounds.optJSONObject(i);

            if (json != null && id.equals(json.optString("collection", ""))) {
                try {
                    json.put("collection", DEFAULT_COLLECTION);
                } catch (Exception ignored) {
                }
            }
        }

        try {
            root.put("collections", kept);
        } catch (Exception e) {
            return false;
        }

        save(root);
        return true;
    }

    public synchronized int count(String collectionId) {
        int total = 0;

        for (Sound sound : sounds(null)) {
            if (collectionId == null || collectionId.equals(sound.collection)) {
                total++;
            }
        }

        return total;
    }

    public synchronized List<Sound> sounds(String collectionId) {
        ArrayList<Sound> result = new ArrayList<>();
        JSONArray array = soundsJson(root());

        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);

            if (json == null) {
                continue;
            }

            Sound sound = Sound.fromJson(json);

            if (collectionId == null || collectionId.equals(sound.collection)) {
                result.add(sound);
            }
        }

        return result;
    }

    public synchronized int countAll() {
        return soundsJson(root()).length();
    }

    public synchronized Sound find(String id) {
        if (id == null) {
            return null;
        }

        for (Sound sound : sounds(null)) {
            if (id.equals(sound.id)) {
                return sound;
            }
        }

        return null;
    }

    public synchronized Sound random() {
        List<Sound> all = sounds(null);

        if (all.isEmpty()) {
            return null;
        }

        return all.get(GameKit.randomIndex(all.size(), null));
    }

    /** Копирует выбранный аудиофайл в приложение и добавляет в подборку. */
    public Sound importUri(Uri uri, String displayName, String collectionId) {
        if (uri == null) {
            return null;
        }

        String name = displayName;

        if (name == null || name.trim().isEmpty()) {
            name = queryDisplayName(uri);
        }

        if (name == null || name.trim().isEmpty()) {
            name = "Аудиозапись";
        }

        String extension = extensionOf(name);
        String id = "snd_" + UUID.randomUUID().toString().replace("-", "");

        File dir = new File(context.getFilesDir(), "sounds");

        if (!dir.exists() && !dir.mkdirs()) {
            return null;
        }

        File target = new File(dir, id + extension);

        try (InputStream input = context.getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(target)) {

            if (input == null) {
                target.delete();
                return null;
            }

            byte[] buffer = new byte[64 * 1024];
            int read;

            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }

            output.flush();
        } catch (Exception e) {
            target.delete();
            return null;
        }

        if (target.length() == 0) {
            target.delete();
            return null;
        }

        String collection = collectionId;

        if (collection == null || collection(collection) == null) {
            collection = DEFAULT_COLLECTION;
        }

        Sound sound = new Sound(
                id,
                stripExtension(name),
                target.getAbsolutePath(),
                collection,
                80,
                1.0f,
                1.0f,
                System.currentTimeMillis());

        synchronized (this) {
            JSONObject root = root();
            JSONArray array = soundsJson(root);

            try {
                array.put(sound.toJson());
            } catch (Exception e) {
                target.delete();
                return null;
            }

            save(root);
        }

        return sound;
    }

    public synchronized void update(Sound sound) {
        if (sound == null) {
            return;
        }

        JSONObject root = root();
        JSONArray array = soundsJson(root);

        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);

            if (json != null && sound.id.equals(json.optString("id", ""))) {
                try {
                    array.put(i, sound.toJson());
                } catch (Exception ignored) {
                }

                save(root);
                return;
            }
        }
    }

    public synchronized boolean delete(Sound sound) {
        if (sound == null) {
            return false;
        }

        JSONObject root = root();
        JSONArray array = soundsJson(root);
        JSONArray kept = new JSONArray();
        boolean removed = false;

        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);

            if (json != null && sound.id.equals(json.optString("id", ""))) {
                removed = true;
            } else if (json != null) {
                kept.put(json);
            }
        }

        if (!removed) {
            return false;
        }

        try {
            root.put("sounds", kept);
        } catch (Exception e) {
            return false;
        }

        save(root);

        try {
            new File(sound.path).delete();
        } catch (Exception ignored) {
        }

        return true;
    }

    private String queryDisplayName(Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(
                uri, null, null, null, null)) {

            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);

                if (index >= 0) {
                    return cursor.getString(index);
                }
            }
        } catch (Exception ignored) {
        }

        return null;
    }

    private static String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');

        if (dot < 0 || dot == name.length() - 1) {
            return ".mp3";
        }

        String extension = name.substring(dot).toLowerCase(Locale.ROOT);

        if (extension.matches("\\.(mp3|wav|m4a|aac|ogg|oga|opus|flac|mp4|3gp)")) {
            return extension;
        }

        return ".mp3";
    }
}
