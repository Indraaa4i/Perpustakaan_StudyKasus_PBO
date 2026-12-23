package api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/**
 * Klien WebSocket khusus kanal modul Koleksi Buku (ws://localhost:8081/koleksi)
 * dengan mekanisme auto-reconnect di background dan pengiriman callback aman ke Swing EDT.
 */
public class KoleksiRealtimeClient {
    private static final String DEFAULT_WS_URI = "ws://localhost:8081/koleksi";
    private static final long RECONNECT_DELAY_SECONDS = 5L;

    private final URI endpoint;
    private final HttpClient httpClient;
    private final List<Consumer<JsonObject>> listeners = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "koleksi-ws-reconnect");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean connecting = new AtomicBoolean(false);
    private volatile boolean closed = false;
    private volatile WebSocket socket;

    public KoleksiRealtimeClient() {
        this(DEFAULT_WS_URI);
    }

    public KoleksiRealtimeClient(String wsUri) {
        this.endpoint = URI.create(Objects.requireNonNull(wsUri, "URI WebSocket tidak boleh null."));
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        connectAsync();
    }

    public void addEventListener(Consumer<JsonObject> listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void close() {
        closed = true;
        scheduler.shutdownNow();
        WebSocket active = socket;
        if (active != null) {
            active.abort();
        }
    }

    private void connectAsync() {
        if (closed || !connecting.compareAndSet(false, true)) {
            return;
        }

        httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(endpoint, new InternalListener())
                .whenComplete((ws, error) -> {
                    connecting.set(false);
                    if (error != null) {
                        scheduleReconnect();
                    } else {
                        socket = ws;
                    }
                });
    }

    private void scheduleReconnect() {
        if (closed || scheduler.isShutdown()) {
            return;
        }
        scheduler.schedule(this::connectAsync, RECONNECT_DELAY_SECONDS, TimeUnit.SECONDS);
    }

    private void dispatchMessage(String rawText) {
        try {
            JsonElement parsed = JsonParser.parseString(rawText);
            if (!parsed.isJsonObject()) {
                return;
            }
            JsonObject payload = parsed.getAsJsonObject();
            SwingUtilities.invokeLater(() -> {
                for (Consumer<JsonObject> listener : listeners) {
                    try {
                        listener.accept(payload);
                    } catch (Exception ex) {
                        System.err.println("[KoleksiWS] Error pada listener: " + ex.getMessage());
                    }
                }
            });
        } catch (Exception ex) {
            System.err.println("[KoleksiWS] Pesan bukan JSON valid: " + ex.getMessage());
        }
    }

    private final class InternalListener implements WebSocket.Listener {
        private final StringBuilder buffer = new StringBuilder();

        @Override
        public void onOpen(WebSocket webSocket) {
            webSocket.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                String message = buffer.toString();
                buffer.setLength(0);
                dispatchMessage(message);
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            socket = null;
            scheduleReconnect();
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            socket = null;
            scheduleReconnect();
        }
    }
}
