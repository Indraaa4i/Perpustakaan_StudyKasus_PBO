package network;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import javax.swing.SwingUtilities;
import java.net.URI;
import java.util.function.Consumer;

public class RealtimeWebSocketClient extends WebSocketClient {
    private final Consumer<String> onMessageReceived;

    public RealtimeWebSocketClient(URI serverUri, Consumer<String> onMessageReceived) {
        super(serverUri);
        this.onMessageReceived = onMessageReceived;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("[WebSocket Client] Terhubung ke " + getURI());
    }

    @Override
    public void onMessage(String message) {
        if (onMessageReceived != null) {
            SwingUtilities.invokeLater(() -> onMessageReceived.accept(message));
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("[WebSocket Client] Terputus: " + reason + " (" + code + ")");
    }

    @Override
    public void onError(Exception ex) {
        System.err.println("[WebSocket Client] Error: " + ex.getMessage());
    }
}