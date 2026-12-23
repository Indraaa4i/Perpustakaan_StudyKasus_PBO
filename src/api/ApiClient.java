package api;

import com.google.gson.Gson;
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
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public JsonObject get(String path) throws Exception {
        return kirim(HttpRequest.newBuilder(URI.create(BASE + path)).GET());
    }

    public JsonObject post(String path, Map<String, Object> data) throws Exception {
        return kirim(HttpRequest.newBuilder(URI.create(BASE + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(data))));
    }

    public static String encode(String teks) {
        return URLEncoder.encode(teks, StandardCharsets.UTF_8);
    }

    private JsonObject kirim(HttpRequest.Builder builder) throws Exception {
        HttpResponse<String> res = http.send(builder.timeout(Duration.ofSeconds(30)).build(),
                HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonParser.parseString(res.body()).getAsJsonObject();
        if (res.statusCode() >= 400) {
            throw new IOException(json.get("pesan").getAsString());
        }
        return json;
    }
}