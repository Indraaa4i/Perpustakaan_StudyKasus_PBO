package controller;

import api.KoleksiRealtimeClient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Frame;
import java.net.ConnectException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import model.Buku;
import model.Kategori;
import service.BukuService;
import service.KategoriService;
import view.buku.BukuFormDialog;
import view.buku.BukuPanel;
import worker.BukuLoadWorker;

public class BukuController {
    private static final Logger LOGGER = Logger.getLogger(BukuController.class.getName());

    private final BukuService bukuService;
    private final KategoriService kategoriService;
    private final BukuPanel bukuPanel;
    private final String clientId;
    private int currentPage = 1;
    private final int pageSize = 100;
    private boolean updatingKategoriFilter = false;
    private BukuLoadWorker activeWorker;
    private List<Kategori> cachedKategori = Collections.emptyList();

    public BukuController(BukuService bukuService, KategoriService kategoriService, BukuPanel bukuPanel) {
        this(bukuService, kategoriService, bukuPanel, null, null);
    }

    public BukuController(
            BukuService bukuService,
            KategoriService kategoriService,
            BukuPanel bukuPanel,
            KoleksiRealtimeClient realtimeClient,
            String clientId
    ) {
        this.bukuService = Objects.requireNonNull(bukuService, "BukuService tidak boleh null.");
        this.kategoriService = Objects.requireNonNull(kategoriService, "KategoriService tidak boleh null.");
        this.bukuPanel = Objects.requireNonNull(bukuPanel, "BukuPanel tidak boleh null.");
        this.clientId = clientId;

        if (realtimeClient != null) {
            realtimeClient.addEventListener(this::handleRealtimeEvent);
        }

        setupEventHandler();
        loadInitializeData();
    }

    private void setupEventHandler() {
        bukuPanel.getBtnCari().addActionListener(e -> muatData(1));
        bukuPanel.getTxtCari().addActionListener(e -> muatData(1));
        bukuPanel.getCmbFilterKategori().addActionListener(e -> {
            if (!updatingKategoriFilter) {
                muatData(1);
            }
        });
        bukuPanel.getBtnPrev().addActionListener(e -> muatData(currentPage - 1));
        bukuPanel.getBtnNext().addActionListener(e -> muatData(currentPage + 1));
        bukuPanel.getBtnTambah().addActionListener(e -> tambahBuku());
        bukuPanel.getBtnEdit().addActionListener(e -> editBuku());
        bukuPanel.getBtnHapus().addActionListener(e -> hapusBukuTerpilih());
    }

    public void loadInitializeData() {
        muatFilterKategori();
        muatData(1);
    }

    public void muatFilterKategori() {
        jalankanAsync(
            kategoriService::getAllKategori,
            kategoriList -> {
                cachedKategori = (kategoriList != null) ? kategoriList : Collections.emptyList();
                updatingKategoriFilter = true;
                try {
                    bukuPanel.setKategoriFilter(cachedKategori);
                } finally {
                    updatingKategoriFilter = false;
                }
            },
            ex -> {
                LOGGER.log(Level.WARNING, "Gagal memuat daftar filter kategori.", ex);
                bukuPanel.setStatusText("Filter kategori gagal dimuat: " + ringkasPesanError(ex));
            }
        );
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void refreshData() {
        muatData(currentPage);
    }

    public void muatData(int page) {
        muatDataInternal(page, true, null);
    }

    private void muatDataInternal(int page, boolean showDialogOnError, String customSuccessNote) {
        if (activeWorker != null && !activeWorker.isDone()) {
            activeWorker.cancel(true);
        }

        this.currentPage = Math.max(1, page);
        final int targetPage = this.currentPage;
        Integer idKategori = bukuPanel.getSelectedKategoriId();
        bukuPanel.setLoading(true);

        BukuLoadWorker worker = new BukuLoadWorker(
            bukuService,
            bukuPanel.getKeyword(),
            idKategori,
            targetPage,
            pageSize,
            hasil -> {
                List<Buku> daftar = hasil.getItems();
                if (daftar.isEmpty() && targetPage > 1) {
                    muatDataInternal(targetPage - 1, showDialogOnError, customSuccessNote);
                    return;
                }
                bukuPanel.setDataBuku(daftar);
                bukuPanel.setLoading(false);
                bukuPanel.setPageInfo(hasil.getPage(), hasil.isHasMore());
                if (customSuccessNote != null && !customSuccessNote.isBlank()) {
                    bukuPanel.setStatusText(customSuccessNote);
                }
            },
            ex -> {
                bukuPanel.setLoading(false);
                bukuPanel.setPageInfo(targetPage, false);
                String pesan = ringkasPesanError(ex);
                bukuPanel.setStatusText("Gagal memuat data buku: " + pesan);
                if (showDialogOnError) {
                    JOptionPane.showMessageDialog(
                        bukuPanel,
                        "Gagal memuat data buku: " + pesan,
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            },
            bukuPanel::setStatusText
        );
        this.activeWorker = worker;
        worker.execute();
    }

    private void tambahBuku() {
        bukaFormDenganKategori(null, bukuBaru -> {
            bukuPanel.setLoading(true);
            jalankanAsync(
                () -> bukuService.tambahBuku(bukuBaru),
                created -> {
                    bukuPanel.setLoading(false);
                    JOptionPane.showMessageDialog(
                        bukuPanel,
                        "Data buku berhasil ditambahkan.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    muatData(currentPage);
                },
                ex -> {
                    bukuPanel.setLoading(false);
                    JOptionPane.showMessageDialog(
                        bukuPanel,
                        ringkasPesanError(ex),
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            );
        });
    }

    private void editBuku() {
        int row = bukuPanel.getTableBuku().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(bukuPanel, "Pilih baris buku yang akan diubah.");
            return;
        }

        Buku bukuDipilih = bukuPanel.getBukuAt(row);
        if (bukuDipilih == null) {
            JOptionPane.showMessageDialog(bukuPanel, "Data buku pada baris terpilih tidak ditemukan.");
            return;
        }

        Buku salinanEdit = salinBuku(bukuDipilih);
        bukaFormDenganKategori(salinanEdit, bukuDiubah -> {
            bukuPanel.setLoading(true);
            jalankanAsync(
                () -> bukuService.ubahBuku(bukuDiubah),
                updated -> {
                    bukuPanel.setLoading(false);
                    JOptionPane.showMessageDialog(
                        bukuPanel,
                        "Data buku berhasil diperbarui.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    muatData(currentPage);
                },
                ex -> {
                    bukuPanel.setLoading(false);
                    JOptionPane.showMessageDialog(
                        bukuPanel,
                        ringkasPesanError(ex),
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            );
        });
    }

    private void hapusBukuTerpilih() {
        int row = bukuPanel.getTableBuku().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(bukuPanel, "Pilih baris buku terlebih dahulu.");
            return;
        }

        Buku bukuDipilih = bukuPanel.getBukuAt(row);
        if (bukuDipilih == null) {
            JOptionPane.showMessageDialog(bukuPanel, "Data buku pada baris terpilih tidak ditemukan.");
            return;
        }

        long idBuku = bukuDipilih.getId();
        int konfirmasi = JOptionPane.showConfirmDialog(
            bukuPanel,
            "Yakin ingin menghapus buku \"" + bukuDipilih.getJudul() + "\" (ID " + idBuku + ")?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        bukuPanel.setLoading(true);
        jalankanAsync(
            () -> bukuService.hapusBuku(idBuku),
            sukses -> {
                bukuPanel.setLoading(false);
                if (Boolean.TRUE.equals(sukses)) {
                    JOptionPane.showMessageDialog(
                        bukuPanel,
                        "Data buku berhasil dihapus.",
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    muatData(currentPage);
                }
            },
            ex -> {
                bukuPanel.setLoading(false);
                JOptionPane.showMessageDialog(
                    bukuPanel,
                    "Gagal menghapus buku: " + ringkasPesanError(ex),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        );
    }

    private void bukaFormDenganKategori(Buku bukuAwal, Consumer<Buku> onSaved) {
        jalankanAsync(
            kategoriService::getAllKategori,
            kategoriList -> {
                cachedKategori = (kategoriList != null) ? kategoriList : Collections.emptyList();
                Frame owner = (Frame) SwingUtilities.getWindowAncestor(bukuPanel);
                BukuFormDialog dialog = new BukuFormDialog(owner, cachedKategori, bukuAwal);
                dialog.setVisible(true);
                if (dialog.isSaved()) {
                    onSaved.accept(dialog.getBuku());
                }
            },
            ex -> JOptionPane.showMessageDialog(
                bukuPanel,
                "Gagal memuat daftar kategori: " + ringkasPesanError(ex),
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            )
        );
    }

    private void handleRealtimeEvent(JsonObject payload) {
        String event = ambilString(payload, "event");
        if (event.isEmpty()) {
            return;
        }

        String senderId = ambilString(payload, "sender_id");
        if (clientId != null && clientId.equals(senderId)) {
            return;
        }

        JsonObject data = (payload.has("data") && payload.get("data").isJsonObject())
                ? payload.getAsJsonObject("data")
                : new JsonObject();
        String judul = ambilString(data, "judul");
        String infoBuku = judul.isEmpty() ? "" : " (\"" + judul + "\")";

        switch (event) {
            case "buku_created":
                muatDataInternal(currentPage, false, "Realtime: Buku baru ditambahkan" + infoBuku + ".");
                break;
            case "buku_updated":
                muatDataInternal(currentPage, false, "Realtime: Data buku diperbarui" + infoBuku + ".");
                break;
            case "buku_deleted":
                muatDataInternal(currentPage, false, "Realtime: Data buku dihapus" + infoBuku + ".");
                break;
            case "kategori_created":
            case "kategori_updated":
            case "kategori_deleted":
                muatFilterKategori();
                muatDataInternal(currentPage, false, "Realtime: Data kategori koleksi diperbarui.");
                break;
            default:
                break;
        }
    }

    private <T> void jalankanAsync(Callable<T> task, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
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

    private Buku salinBuku(Buku b) {
        Buku copy = new Buku(
            b.getId(),
            b.getIdKategori(),
            b.getIsbn(),
            b.getJudul(),
            b.getPenulis(),
            b.getPenerbit(),
            b.getTahunTerbit(),
            b.getStok(),
            b.isAktif()
        );
        copy.setNamaKategori(b.getNamaKategori());
        return copy;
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
