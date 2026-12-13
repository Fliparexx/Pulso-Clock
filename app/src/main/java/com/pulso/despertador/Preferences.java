package com.pulso.despertador;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

final class Preferences {
    static final String[] MOODS = {"Con energía", "Tranquilo", "Cansado", "Preocupado", "Desanimado"};
    static final String[] STYLES = {"Directo y frío", "Con un chiste", "Con una oración", "Personalizado"};
    static final String[] PROVIDERS = {"Spotify", "YouTube Music", "YouTube", "Archivos del teléfono"};
    static final String[] GOALS = {"Acompañar mi ánimo", "Cambiar mi ánimo"};
    private static final String KEY_ALIAS = "PulsoGeminiKey";
    private final SharedPreferences data;

    record Favorite(String id, String title, String artist, String mood, String provider, String uri) {
        static Favorite create(String title, String artist, String mood, String provider, String uri) {
            return new Favorite(UUID.randomUUID().toString(), title, artist, mood, provider, uri);
        }
        String titleLine() {
            return artist.isEmpty() ? title : title + " · " + artist;
        }
    }

    record Taste(String name, boolean likes) {}

    Preferences(Context context) {
        data = context.getSharedPreferences("preferences", Context.MODE_PRIVATE);
    }

    String provider() { return data.getString("provider", PROVIDERS[0]); }
    String style() { return data.getString("style", STYLES[0]); }
    String goal() { return data.getString("goal", GOALS[0]); }
    String taste() { return data.getString("taste", ""); }
    String instructions() { return data.getString("instructions", ""); }
    boolean speak() { return data.getBoolean("conversationVoice", true); }
    boolean encourage() { return data.getBoolean("dailyEncouragement", false); }
    String moodStyle(String mood) { return data.getString("style:" + mood, ""); }
    String recent() { return data.getString("recent", ""); }

    void recordPlayed(Favorite song) {
        data.edit().putString("recent", song.titleLine()).apply();
    }

    void save(String provider, String style, String goal, String taste, String instructions, boolean speak,
              boolean encourage) {
        data.edit().putString("provider", provider).putString("style", style).putString("goal", goal)
            .putString("taste", taste).putString("instructions", instructions)
            .putBoolean("conversationVoice", speak).putBoolean("dailyEncouragement", encourage).apply();
    }

    List<Taste> learned() {
        List<Taste> result = new ArrayList<>();
        try {
            var source = new JSONArray(data.getString("learnedMusic", "[]"));
            for (int i = 0; i < source.length(); i++) {
                JSONObject item = source.optJSONObject(i);
                if (item != null && !item.optString("name").isEmpty()) {
                    result.add(new Taste(item.optString("name"), item.optBoolean("likes")));
                }
            }
        } catch (JSONException invalid) {
            return result;
        }
        return result;
    }

    void learn(List<Taste> newTastes) {
        if (newTastes.isEmpty()) return;
        List<Taste> previous = learned();
        for (Taste taste : newTastes) {
            String name = taste.name().trim();
            if (name.isEmpty() || name.length() > 100 || name.indexOf('\n') != -1) continue;
            String key = normalize(name);
            previous.removeIf(item -> normalize(item.name()).equals(key));
            previous.add(0, new Taste(name, taste.likes()));
        }
        writeTastes(previous.subList(0, Math.min(previous.size(), 40)));
    }

    void forget(Taste taste) {
        List<Taste> previous = learned();
        previous.remove(taste);
        writeTastes(previous);
    }

    void forgetLearned() {
        data.edit().remove("learnedMusic").apply();
    }

    boolean dislikes(Favorite song) {
        String title = normalize(song.title());
        String artist = normalize(song.artist());
        String full = normalize(song.titleLine());
        return learned().stream().anyMatch(item -> {
            String word = normalize(item.name());
            return !item.likes() && (word.equals(title) || word.equals(artist) || word.equals(full));
        });
    }

    private static String normalize(String term) {
        return Normalizer.normalize(term.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").replaceAll("\\s+", " ");
    }

    private void writeTastes(List<Taste> tastes) {
        JSONArray encoded = new JSONArray();
        try {
            for (Taste taste : tastes) encoded.put(new JSONObject().put("name", taste.name()).put("likes", taste.likes()));
        } catch (JSONException invalid) { throw new IllegalArgumentException(invalid); }
        data.edit().putString("learnedMusic", encoded.toString()).apply();
    }

    void setMoodStyle(String mood, String style) {
        data.edit().putString("style:" + mood, style).apply();
    }

    List<Favorite> favorites() {
        List<Favorite> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(data.getString("favorites", "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item != null && !item.optString("title").trim().isEmpty()) {
                    result.add(new Favorite(item.optString("id"), item.optString("title"),
                        item.optString("artist"), item.optString("mood"), item.optString("provider"),
                        item.optString("uri")));
                }
            }
        } catch (JSONException invalid) {
            return result;
        }
        return result;
    }

    boolean add(Favorite favorite) {
        List<Favorite> list = favorites();
        for (Favorite item : list) {
            if (item.provider().equals(favorite.provider()) && item.mood().equals(favorite.mood())
                && ((!favorite.uri().isEmpty() && item.uri().equals(favorite.uri()))
                    || (favorite.uri().isEmpty() && item.titleLine().equalsIgnoreCase(favorite.titleLine())))) {
                return false;
            }
        }
        list.add(0, favorite);
        writeFavorites(list);
        return true;
    }

    void remove(String id) {
        List<Favorite> list = favorites();
        list.removeIf(item -> item.id().equals(id));
        writeFavorites(list);
    }

    private void writeFavorites(List<Favorite> list) {
        JSONArray items = new JSONArray();
        for (Favorite favorite : list) {
            try {
                items.put(new JSONObject().put("id", favorite.id()).put("title", favorite.title())
                    .put("artist", favorite.artist()).put("mood", favorite.mood())
                    .put("provider", favorite.provider()).put("uri", favorite.uri()));
            } catch (JSONException invalid) {
                throw new IllegalArgumentException("No se pudo guardar la canción.", invalid);
            }
        }
        data.edit().putString("favorites", items.toString()).apply();
    }

    boolean hasKey() { return !data.getString("keyData", "").isEmpty(); }

    void removeKey() { data.edit().remove("keyData").apply(); }

    void saveKey(String value) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey(true));
        String iv = Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP);
        String secret = Base64.encodeToString(
            cipher.doFinal(value.getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);
        data.edit().putString("keyData", iv + ":" + secret).apply();
    }

    String readKey() throws Exception {
        String encoded = data.getString("keyData", "");
        if (encoded.isEmpty()) return "";
        String[] parts = encoded.split(":", 2);
        if (parts.length != 2) throw new GeneralSecurityException("Configuración inválida.");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, encryptionKey(false),
            new GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)));
        return new String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), StandardCharsets.UTF_8);
    }

    private SecretKey encryptionKey(boolean create) throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        if (store.containsAlias(KEY_ALIAS)) return (SecretKey) store.getKey(KEY_ALIAS, null);
        if (!create) throw new GeneralSecurityException("Clave de almacenamiento no disponible.");
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
}
