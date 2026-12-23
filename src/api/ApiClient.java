package api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public class ApiClient {
    private static final String BASE = "http://127.0.0.1:8000";
    private final Gson gson = new Gson();
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final String clientId;

    public ApiClient() {
        this(null);
    }

    public ApiClient(String clientId) {
        this.clientId = (clientId != null && !clientId.isBlank()) ? clientId.trim() : null;
    }

    public String getClientId() {
        return clientId;
    }

    public JsonObject get(String path) throws Exception {
        return kirim(requestBuilder(path).GET());
    }

    public JsonObject post(String path, Map<String, Object> data) throws Exception {
        return kirim(requestBuilder(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(data))));
    }

    public JsonObject put(String path, Map<String, Object> data) throws Exception {
        return kirim(requestBuilder(path)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(gson.toJson(data))));
    }

    public JsonObject delete(String path) throws Exception {
        return kirim(requestBuilder(path).DELETE());
    }

    public static String encode(String teks) {
        return URLEncoder.encode(teks, StandardCharsets.UTF_8);
    }

    private HttpRequest.Builder requestBuilder(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE + path));
        if (clientId != null) {
            builder.header("X-Client-Id", clientId);
        }
        return builder;
    }

    private JsonObject kirim(HttpRequest.Builder builder) throws Exception {
        HttpResponse<String> res = http.send(
                builder.timeout(Duration.ofSeconds(30)).build(),
                HttpResponse.BodyHandlers.ofString()
        );

        JsonObject json;
        try {
            JsonElement parsed = JsonParser.parseString(res.body());
            if (!parsed.isJsonObject()) {
                throw new IOException("Respons server bukan objek JSON yang valid (HTTP " + res.statusCode() + ").");
            }
            json = parsed.getAsJsonObject();
        } catch (IOException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IOException("Respons server tidak dapat dibaca (HTTP " + res.statusCode() + ").", ex);
        }

        if (res.statusCode() >= 400) {
            throw new IOException(ambilPesanError(json, res.statusCode()));
        }
        return json;
    }

    private String ambilPesanError(JsonObject json, int statusCode) {
        if (json.has("message") && !json.get("message").isJsonNull()) {
            return json.get("message").getAsString();
        }
        if (json.has("pesan") && !json.get("pesan").isJsonNull()) {
            return json.get("pesan").getAsString();
        }
        return "Permintaan gagal dengan kode HTTP " + statusCode + ".";
    }
}
