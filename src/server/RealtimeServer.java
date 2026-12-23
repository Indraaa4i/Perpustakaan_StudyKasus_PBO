package server;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

public class RealtimeServer extends WebSocketServer {

    public RealtimeServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("[WS-SERVER] Klien terhubung: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("[WS-SERVER] Klien terputus: " + conn.getRemoteSocketAddress() + " (" + reason + ")");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        System.out.println("[WS-SERVER] Pesan diterima: " + message);
        // Siarkan ke semua klien yang terhubung (termasuk pengirim agar sinkron)
        broadcast(message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.err.println("[WS-SERVER] Error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        System.out.println("[WS-SERVER] Berjalan di ws://localhost:" + getPort());
    }

    public static void main(String[] args) {
        int port = 8080;
        RealtimeServer server = new RealtimeServer(port);
        server.start();
    }
}