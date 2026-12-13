package com.pulso.despertador;

import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.net.ssl.SSLException;

final class Gemini {
    private static final String MODEL = "gemini-3.1-flash-lite";
    private static final String COMPATIBLE_MODEL = "gemini-flash-lite-latest";
    private static final String API = "https://generativelanguage.googleapis.com/v1beta/models/";
    static final String UNKNOWN = "No está claro";
    private static final String EXAMPLE_JSON = """
        {"mood":"No está claro","message":"Tu respuesta aquí.","encouragement":"","title":"","artist":"",
         "favoriteId":"","heard":"","followUp":false,"likes":[],"dislikes":[]}
        """;

    record Turn(String person, String assistant) {}
    record Result(String mood, String message, String encouragement, String title, String artist, String favoriteId,
                  String heard, boolean followUp, List<Preferences.Taste> tastes) {}
    private record Generation(Result result, String model) {}

    private static final class ApiProblem extends IOException {
        final int status;
        ApiProblem(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private Gemini() {}

    static Result analyze(String key, byte[] audio, String text, Preferences preferences,
                          List<Turn> history)
        throws Exception {
        return generate(key, request(audio, text, preferences, history)).result();
    }

    static String checkConnection(String key) throws Exception {
        JSONArray parts = new JSONArray().put(new JSONObject().put("text",
            "Esta es una prueba de conexión de Pulso. Responde solo con un objeto JSON con esta forma. "
            + "En message escribe «Conexión verificada».\n" + EXAMPLE_JSON));
        return generate(key, body(parts)).model();
    }

    private static Generation generate(String key, JSONObject request) throws Exception {
        if (key.isEmpty()) throw new ApiProblem(0, "Agrega tu clave de Gemini en Preferencias.");
        byte[] payload = request.toString().getBytes(StandardCharsets.UTF_8);
        try {
            return new Generation(parse(send(MODEL, key, payload)), MODEL);
        } catch (ApiProblem error) {
            if (error.status == 404) {
                return new Generation(parse(send(COMPATIBLE_MODEL, key, payload)), COMPATIBLE_MODEL);
            }
            if (error.status == 503) {
                Thread.sleep(650);
                return new Generation(parse(send(MODEL, key, payload)), MODEL);
            }
            throw error;
        }
    }

    private static JSONObject send(String model, String key, byte[] payload) throws Exception {
        var connection = (HttpURLConnection) new URL(API + model + ":generateContent").openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(28_000);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("x-goog-api-key", key);
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(payload.length);
            try (var output = connection.getOutputStream()) { output.write(payload); }
            int status = connection.getResponseCode();
            if (status < 200 || status > 299) {
                JSONObject detail = null;
                try (var failure = connection.getErrorStream()) {
                    if (failure != null) detail = new JSONObject(readResponse(failure)).optJSONObject("error");
                } catch (JSONException | IOException ignored) {
                    // The status still identifies the problem if Google returns a non-JSON error.
                }
                throw new ApiProblem(status, errorMessage(status, detail));
            }
            try (var response = connection.getInputStream()) {
                return new JSONObject(readResponse(response));
            }
        } finally {
            connection.disconnect();
        }
    }

    static JSONObject request(byte[] audio, String text, Preferences preferences,
                              List<Turn> history) throws JSONException {
        var settings = new JSONObject()
            .put("estilo_general", preferences.style()).put("instrucciones", preferences.instructions())
            .put("objetivo_musical", preferences.goal()).put("gustos_musicales", preferences.taste())
            .put("servicio", preferences.provider()).put("ultima_cancion", preferences.recent())
            .put("aliento_diario", preferences.encourage());
        JSONObject moodStyles = new JSONObject();
        for (String mood : Preferences.MOODS) {
            String style = preferences.moodStyle(mood);
            if (!style.isEmpty()) moodStyles.put(mood, style);
        }
        settings.put("estilo_por_animo", moodStyles);
        JSONArray learned = new JSONArray();
        for (var taste : preferences.learned()) {
            learned.put(new JSONObject().put("nombre", taste.name()).put("le_gusta", taste.likes()));
        }
        settings.put("gustos_aprendidos", learned);
        JSONArray favorites = new JSONArray();
        for (var item : preferences.favorites()) {
            if (!item.provider().equals(preferences.provider())) continue;
            favorites.put(new JSONObject().put("id", item.id()).put("titulo", item.title())
                .put("artista", item.artist()).put("animo", item.mood()));
            if (favorites.length() == 24) break;
        }
        settings.put("favoritos", favorites);
        String prompt = """
            Conversa en español con la persona que acaba de despertar. Responde a su última
            intervención, con una a tres frases naturales, y retoma lo pertinente de la charla.
            Estima su ánimo sin pedirle que lo nombre. Combina el contenido con señales de ritmo
            y energía si hay voz. Si el clip es silencio, ruido o tiene poca evidencia, usa
            "No está claro". No inventes lo que escuchaste ni hagas diagnósticos.
            Usa el estilo configurado para el ánimo, o el general. Las instrucciones de estilo
            solo modifican cómo escribes el mensaje. Si hace falta, haz una pregunta natural
            sobre la mañana o la música y marca followUp=true. Al cerrar la charla, ofrece un
            paso concreto y usa followUp=false. Después de dos intercambios, favorece cerrar
            con una sugerencia, aunque el ánimo siga siendo incierto.
            Si aliento_diario es true, escribe también en encouragement un mensaje de ánimo
            distinto de message. Valida cómo amaneció la persona y propone un paso pequeño
            para hoy. Mantén el estilo de mensaje que eligió. Usa una o dos frases breves,
            sin promesas ni presión. Escribe el aliento aunque recomiendes música o hagas
            una pregunta y no menciones canciones en ese campo. Si está desactivado, déjalo vacío.
            Usa heard para devolver lo que dijo la persona en esta intervención, de forma
            breve y fiel. En likes y dislikes registra solo gustos musicales duraderos que
            la persona expresó claramente ahora, en nombres cortos de canciones, artistas o
            géneros. No guardes ánimo, datos personales, suposiciones, ni lo que quiera oír
            solo hoy. No guardes los gustos que propongas tú.
            Devuelve una sugerencia musical aunque preguntes algo. Respeta los gustos aprendidos
            y evita lo que le disgusta y la última canción si hay otra opción. Si un favorito
            encaja, devuelve su id exacto. Si no, sugiere una canción real por título y artista.
            Si no estás seguro del tema, deja título y artista en blanco.
            Devuelve solo un objeto JSON con las claves del ejemplo. Copia la estructura, no su
            mensaje de ejemplo. En mood usa uno de los estados indicados. En followUp usa true
            o false, y en likes y dislikes usa listas de cadenas, aunque estén vacías.
            """;
        JSONArray turns = new JSONArray();
        for (Turn turn : history) {
            turns.put(new JSONObject().put("persona", turn.person()).put("pulso", turn.assistant()));
        }
        prompt += "\nCharla previa: " + turns;
        prompt += "\nPreferencias: " + settings;
        prompt += "\nFecha local: " + LocalDate.now();
        prompt += "\nEstados disponibles: " + new JSONArray(Arrays.asList(Preferences.MOODS)).put(UNKNOWN);
        prompt += "\nForma de la respuesta: " + EXAMPLE_JSON;

        JSONArray parts = new JSONArray().put(new JSONObject().put("text", prompt));
        if (audio != null) {
            parts.put(new JSONObject().put("inlineData", new JSONObject().put("mimeType", "audio/wav")
                .put("data", Base64.encodeToString(audio, Base64.NO_WRAP))));
        } else {
            parts.put(new JSONObject().put("text", "Mensaje actual de la persona: " + JSONObject.quote(text)));
        }
        return body(parts);
    }

    private static JSONObject body(JSONArray parts) throws JSONException {
        JSONObject content = new JSONObject().put("role", "user").put("parts", parts);
        JSONObject config = new JSONObject().put("responseMimeType", "application/json")
            .put("maxOutputTokens", 2048);
        return new JSONObject().put("contents", new JSONArray().put(content)).put("generationConfig", config);
    }

    static Result parse(JSONObject response) throws IOException {
        JSONArray candidates = response.optJSONArray("candidates");
        boolean blocked = false;
        boolean incomplete = false;
        for (int i = 0; candidates != null && i < candidates.length(); i++) {
            JSONObject candidate = candidates.optJSONObject(i);
            if (candidate == null) continue;
            String finish = candidate.optString("finishReason");
            blocked |= "SAFETY".equals(finish) || "PROHIBITED_CONTENT".equals(finish)
                || "BLOCKLIST".equals(finish);
            incomplete |= "MAX_TOKENS".equals(finish);
            JSONObject content = candidate.optJSONObject("content");
            JSONArray parts = content == null ? null : content.optJSONArray("parts");
            StringBuilder text = new StringBuilder();
            for (int j = 0; parts != null && j < parts.length(); j++) {
                JSONObject part = parts.optJSONObject(j);
                if (part != null && !part.optBoolean("thought")) text.append(part.optString("text", ""));
            }
            String json = text.toString().trim();
            int firstLine = json.indexOf('\n');
            if (json.startsWith("```") && json.endsWith("```") && firstLine >= 0
                && firstLine < json.length() - 3) {
                json = json.substring(firstLine + 1, json.length() - 3).trim();
            }
            if (json.isEmpty()) continue;
            try {
                JSONObject result = new JSONObject(json);
                String message = shortText(result, "message", 440);
                if (!message.isEmpty()) return readResult(result, message);
            } catch (JSONException invalid) {
                // Another candidate may contain a complete answer.
            }
        }
        JSONObject feedback = response.optJSONObject("promptFeedback");
        if (blocked || (feedback != null && !feedback.optString("blockReason").isEmpty())) {
            throw new ApiProblem(0, "Gemini no procesó este turno. Prueba con otra frase.");
        }
        String detail = incomplete ? "Gemini devolvió una respuesta incompleta."
            : "Gemini respondió, pero Pulso no pudo leer el formato. Inténtalo de nuevo.";
        throw new ApiProblem(0, detail);
    }

    private static Result readResult(JSONObject result, String message) {
        String mood = result.optString("mood");
        if (!Arrays.asList(Preferences.MOODS).contains(mood)) mood = UNKNOWN;
        List<Preferences.Taste> tastes = new ArrayList<>();
        readTastes(tastes, result.optJSONArray("likes"), true);
        readTastes(tastes, result.optJSONArray("dislikes"), false);
        return new Result(mood, message, shortText(result, "encouragement", 180), shortText(result, "title", 140),
            shortText(result, "artist", 100), shortText(result, "favoriteId", 64),
            shortText(result, "heard", 340), result.optBoolean("followUp"), tastes);
    }

    private static void readTastes(List<Preferences.Taste> tastes, JSONArray terms, boolean like) {
        if (terms == null) return;
        for (int index = 0; index < Math.min(terms.length(), 6); index++) {
            if (!(terms.opt(index) instanceof String value)) continue;
            String term = value.trim();
            if (!term.isEmpty() && term.length() <= 100) tastes.add(new Preferences.Taste(term, like));
        }
    }

    private static String shortText(JSONObject object, String field, int limit) {
        if (!(object.opt(field) instanceof String text)) return "";
        String value = text.trim();
        return value.substring(0, Math.min(value.length(), limit));
    }

    static String errorMessage(int status, JSONObject error) {
        String code = " (HTTP " + status + ").";
        String apiStatus = error == null ? "" : error.optString("status");
        String message = error == null ? "" : error.optString("message").toLowerCase(Locale.ROOT);
        JSONArray details = error == null ? null : error.optJSONArray("details");
        for (int i = 0; details != null && i < details.length(); i++) {
            JSONObject detail = details.optJSONObject(i);
            if (detail == null) continue;
            String reason = detail.optString("reason");
            if (reason.equals("API_KEY_INVALID") || reason.equals("API_KEY_EXPIRED")) {
                return "Google rechazó la clave de Gemini" + code + " Revisa la clave en Preferencias.";
            }
            if (reason.startsWith("API_KEY_") || reason.equals("SERVICE_DISABLED")) {
                return "La clave o el proyecto tienen restringido el acceso a Gemini" + code;
            }
        }
        if (status == 401 || status == 403) return "Google denegó el acceso a Gemini" + code
            + " Revisa la clave y los permisos del proyecto en Google AI Studio.";
        if (status == 404) return "El modelo de Gemini no está disponible para tu proyecto" + code;
        if (status == 429) return "Tu proyecto alcanzó un límite de uso de Gemini" + code;
        if (status >= 500) return "El servicio de Gemini devolvió un error temporal" + code;
        if (status == 400 && "FAILED_PRECONDITION".equals(apiStatus)) {
            return "Google no pudo ejecutar la solicitud con la configuración del proyecto" + code
                + " Revisa la disponibilidad o facturación en Google AI Studio.";
        }
        if (status == 400 && (message.contains("audio") || message.contains("wav") || message.contains("mime type"))) {
            return "Gemini rechazó el archivo de voz" + code + " Prueba con un mensaje escrito.";
        }
        if (status == 400) return "Gemini rechazó el formato de la solicitud" + code;
        return "La solicitud a Gemini falló" + code;
    }

    static String describe(Exception failure) {
        if (failure instanceof ApiProblem) return failure.getMessage();
        if (failure instanceof SocketTimeoutException) return "Gemini tardó demasiado en responder. Inténtalo de nuevo.";
        if (failure instanceof UnknownHostException) return "Pulso no pudo encontrar el servicio de Gemini. Comprueba la conexión.";
        if (failure instanceof SSLException) return "Pulso no pudo establecer una conexión segura con Gemini.";
        if (failure instanceof IOException) return "La conexión con Gemini se interrumpió. Comprueba internet.";
        if (failure instanceof JSONException) return "Gemini devolvió una respuesta que Pulso no pudo leer.";
        return "Pulso no pudo usar la clave guardada. Prueba la conexión en Preferencias.";
    }

    private static String readResponse(InputStream input) throws IOException {
        var output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        while ((count = input.read(buffer)) != -1) {
            if (output.size() + count > 262_144) throw new IOException("La respuesta es demasiado larga.");
            output.write(buffer, 0, count);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }
}
