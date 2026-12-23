package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public class RealtimeClient implements WebSocket.Listener {
    private final Consumer<String> onPesan;
    private final StringBuilder buffer = new StringBuilder();
    private volatile WebSocket socket;

    public RealtimeClient(Consumer<String> onPesan) {
        this.onPesan = onPesan;
        HttpClient.newHttpClient().newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:8081"), this)
                .whenComplete((ws, error) -> {
                    if (error != null) {
                        System.err.println("WebSocket tidak tersambung: " + error.getMessage());
                    } else {
                        socket = ws;
                    }
                });
    }

    @Override
    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
        buffer.append(data);
        if (last) {
            String pesan = buffer.toString();
            buffer.setLength(0);
            SwingUtilities.invokeLater(() -> onPesan.accept(pesan));
        }
        ws.request(1);
        return null;
    }

    public void kirim(String pesan) {
        if (socket != null) {
            socket.sendText(pesan, true);
        }
    }
}