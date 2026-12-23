package controller;

import api.KoleksiRealtimeClient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.net.ConnectException;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import model.Kategori;
import service.KategoriService;
import view.buku.KategoriPanel;

public class KategoriController {
    private final KategoriService kategoriService;
    private final KategoriPanel kategoriPanel;
    private final Runnable onKategoriChanged;
    private final String clientId;

    public KategoriController(KategoriService kategoriService, KategoriPanel kategoriPanel) {
        this(kategoriService, kategoriPanel, null, null, null);
    }

    public KategoriController(
            KategoriService kategoriService,
            KategoriPanel kategoriPanel,
            Runnable onKategoriChanged
    ) {
        this(kategoriService, kategoriPanel, onKategoriChanged, null, null);
    }

    public KategoriController(
            KategoriService kategoriService,
            KategoriPanel kategoriPanel,
            Runnable onKategoriChanged,
            KoleksiRealtimeClient realtimeClient,
            String clientId
    ) {
        this.kategoriService = Objects.requireNonNull(kategoriService, "KategoriService tidak boleh null.");
        this.kategoriPanel = Objects.requireNonNull(kategoriPanel, "KategoriPanel tidak boleh null.");
        this.onKategoriChanged = onKategoriChanged;
        this.clientId = clientId;

        if (realtimeClient != null) {
            realtimeClient.addEventListener(this::handleRealtimeEvent);
        }

        setupEventHandler();
        loadInitializeData();
    }

    private void setupEventHandler() {
        kategoriPanel.getBtnSimpan().addActionListener(e -> simpanKategori());
        kategoriPanel.getBtnReset().addActionListener(e -> kategoriPanel.clearForm());
        kategoriPanel.getBtnHapus().addActionListener(e -> hapusKategori());
        kategoriPanel.getTableKategori().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = kategoriPanel.getTableKategori().getSelectedRow();
                if (row >= 0) {
                    kategoriPanel.isiFormDariBaris(row);
                }
            }
        });
    }

    public void loadInitializeData() {
        muatDaftarKategori(true);
    }

    private void muatDaftarKategori(boolean showDialogOnError) {
        jalankanAsync(
            kategoriService::getAllKategori,
            kategoriPanel::setDataKategori,
            ex -> {
                if (showDialogOnError) {
                    JOptionPane.showMessageDialog(
                        kategoriPanel,
                        "Gagal memuat kategori: " + ringkasPesanError(ex),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            },
            null
        );
    }

    private void simpanKategori() {
        Kategori k = kategoriPanel.getFormKategori();
        boolean isUpdate = k.getId() > 0;

        setFormBusy(true);
        jalankanAsync(
            () -> isUpdate ? kategoriService.ubahKategori(k) : kategoriService.tambahKategori(k),
            saved -> {
                JOptionPane.showMessageDialog(
                    kategoriPanel,
                    isUpdate ? "Kategori berhasil diperbarui." : "Kategori berhasil disimpan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );
                kategoriPanel.clearForm();
                muatDaftarKategori(false);
                notifyKategoriChanged();
            },
            ex -> JOptionPane.showMessageDialog(
                kategoriPanel,
                ringkasPesanError(ex),
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            ),
            () -> setFormBusy(false)
        );
    }

    private void hapusKategori() {
        int row = kategoriPanel.getTableKategori().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(kategoriPanel, "Pilih kategori yang akan dihapus.");
            return;
        }
        int id = Integer.parseInt(kategoriPanel.getTableKategori().getValueAt(row, 0).toString());
        int konfirmasi = JOptionPane.showConfirmDialog(
            kategoriPanel,
            "Yakin ingin menghapus kategori dengan ID " + id + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        setFormBusy(true);
        jalankanAsync(
            () -> kategoriService.hapusKategori(id),
            sukses -> {
                if (Boolean.TRUE.equals(sukses)) {
                    JOptionPane.showMessageDialog(
                        kategoriPanel,
                        "Kategori berhasil dihapus.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    kategoriPanel.clearForm();
                    muatDaftarKategori(false);
                    notifyKategoriChanged();
                }
            },
            ex -> JOptionPane.showMessageDialog(
                kategoriPanel,
                "Tidak dapat menghapus kategori: " + ringkasPesanError(ex),
                "Error",
                JOptionPane.ERROR_MESSAGE
            ),
            () -> setFormBusy(false)
        );
    }

    private void handleRealtimeEvent(JsonObject payload) {
        String event = ambilString(payload, "event");
        if (!event.startsWith("kategori_")) {
            return;
        }
        String senderId = ambilString(payload, "sender_id");
        if (clientId != null && clientId.equals(senderId)) {
            return;
        }
        muatDaftarKategori(false);
    }

    private void setFormBusy(boolean busy) {
        kategoriPanel.getBtnSimpan().setEnabled(!busy);
        kategoriPanel.getBtnReset().setEnabled(!busy);
        kategoriPanel.getBtnHapus().setEnabled(!busy);
    }

    private <T> void jalankanAsync(
            Callable<T> task,
            Consumer<T> onSuccess,
            Consumer<Throwable> onError,
            Runnable onFinally
    ) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                if (onFinally != null) {
                    onFinally.run();
                }
                try {
                    T result = get();
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    if (onError != null) {
                        onError.accept(cause);
                    }
                }
            }
        }.execute();
    }

    private void notifyKategoriChanged() {
        if (onKategoriChanged != null) {
            onKategoriChanged.run();
        }
    }

    private static String ambilString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return "";
        }
        JsonElement el = obj.get(key);
        return (el == null || el.isJsonNull()) ? "" : el.getAsString();
    }

    private static String ringkasPesanError(Throwable ex) {
        if (ex == null) {
            return "Terjadi kesalahan tidak diketahui.";
        }
        if (ex instanceof ConnectException || (ex.getCause() instanceof ConnectException)) {
            return "Server Application-Tier PHP (http://127.0.0.1:8000) tidak dapat dihubungi.";
        }
        String msg = ex.getMessage();
        return (msg != null && !msg.isBlank())
                ? msg
                : "Server Application-Tier PHP (http://127.0.0.1:8000) tidak dapat dihubungi.";
    }
}
