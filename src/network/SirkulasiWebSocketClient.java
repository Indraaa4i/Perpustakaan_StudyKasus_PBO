package network;

import com.google.gson.JsonObject;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class SirkulasiWebSocketClient extends WebSocketClient {

    public interface OnUpdateListener {
        void onDataUpdated(String rawMessage);
    }

    private final OnUpdateListener listener;

    public SirkulasiWebSocketClient(String serverUri, OnUpdateListener listener) throws Exception {
        super(new URI(serverUri));
        this.listener = listener;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("[WS-CLIENT] Terhubung ke server realtime.");
    }

    @Override
    public void onMessage(String message) {
        if (listener != null) {
            listener.onDataUpdated(message);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("[WS-CLIENT] Koneksi ditutup: " + reason);
    }

    @Override
    public void onError(Exception ex) {
        System.err.println("[WS-CLIENT] Error: " + ex.getMessage());
    }

    public void kirimEventSirkulasi(String aksi, String noPeminjaman) {
        if (!isOpen()) return;
        JsonObject payload = new JsonObject();
        payload.addProperty("modul", "SIRKULASI");
        payload.addProperty("aksi", aksi);
        payload.addProperty("no_peminjaman", noPeminjaman);
        send(payload.toString());
    }
}