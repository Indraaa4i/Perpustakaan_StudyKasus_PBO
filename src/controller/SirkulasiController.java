package controller;

import api.ApiClient;
import api.RealtimeClient;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import view.TransaksiSirkulasiPanel;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class SirkulasiController {
    private static final String[] KOLOM = {
        "id", "no_peminjaman", "id_anggota", "id_petugas", "tanggal_pinjam",
        "batas_kembali", "tanggal_kembali", "hari_terlambat", "total_denda", "status"
    };

    private final TransaksiSirkulasiPanel view;
    private final ApiClient api = new ApiClient();
    private final RealtimeClient realtime;
    private final String idAplikasi = UUID.randomUUID().toString();
    private int halaman = 0;

    public SirkulasiController(TransaksiSirkulasiPanel view) {
        this.view = view;
        this.realtime = new RealtimeClient(this::terimaPesan);
        view.btnSimpanPinjam.addActionListener(e -> prosesPinjam());
        view.btnCariPinjam.addActionListener(e -> cariPinjam());
        view.btnProsesKembali.addActionListener(e -> prosesKembali());
        view.btnSebelum.addActionListener(e -> { halaman--; muatTabel(); });
        view.btnBerikut.addActionListener(e -> { halaman++; muatTabel(); });
        muatTabel();
    }

    // Semua panggilan API berjalan di background agar UI tidak macet
    private void jalankan(Callable<JsonObject> tugas, Consumer<JsonObject> sukses, Runnable selesai) {
        new SwingWorker<JsonObject, Void>() {
            @Override
            protected JsonObject doInBackground() throws Exception {
                return tugas.call();
            }

            @Override
            protected void done() {
                selesai.run();
                try {
                    sukses.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    String pesan = ex.getCause().getMessage();
                    JOptionPane.showMessageDialog(view,
                            pesan != null ? pesan : "Server PHP tidak dapat dihubungi.",
                            "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void prosesPinjam() {
        Map<String, Object> data;
        try {
            data = Map.of(
                "noPeminjaman", view.txtNoPinjam.getText().trim(),
                "idAnggota", Long.parseLong(view.txtIdAnggota.getText().trim()),
                "idPetugas", Long.parseLong(view.txtIdPetugas.getText().trim()),
                "idBuku", Long.parseLong(view.txtIdBuku.getText().trim()),
                "qty", Integer.parseInt(view.txtQty.getText().trim()),
                "kondisiPinjam", view.txtKondisiPinjam.getText().trim(),
                "tanggalPinjam", view.txtTglPinjam.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(view, "ID dan jumlah harus berupa angka.");
            return;
        }
        view.btnSimpanPinjam.setEnabled(false);
        jalankan(() -> api.post("/peminjaman", data), hasil -> {
            siarkan("PEMINJAMAN", "Peminjaman baru: " + data.get("noPeminjaman"));
            view.kosongkanFormPinjam();
            halaman = 0;
            muatTabel();
            JOptionPane.showMessageDialog(view, "Peminjaman berhasil. Batas kembali: "
                    + hasil.get("batasKembali").getAsString());
        }, () -> view.btnSimpanPinjam.setEnabled(true));
    }

    private void cariPinjam() {
        String no = view.txtCariNoPinjam.getText().trim();
        jalankan(() -> api.get("/peminjaman/cari?no=" + ApiClient.encode(no)), p -> {
            StringBuilder sb = new StringBuilder("No. Pinjam: " + teks(p, "no_peminjaman")
                    + " | Status: " + teks(p, "status")
                    + " | Batas Kembali: " + teks(p, "batas_kembali") + "\n");
            for (JsonElement e : p.getAsJsonArray("details")) {
                JsonObject d = e.getAsJsonObject();
                sb.append("- Buku [ID ").append(teks(d, "id_buku")).append("] ").append(teks(d, "judul"))
                  .append(" | Qty: ").append(teks(d, "qty"))
                  .append(" | Kondisi Pinjam: ").append(teks(d, "kondisi_pinjam")).append("\n");
            }
            view.txtInfoBukuDipinjam.setText(sb.toString());
        }, () -> { });
    }

    private void prosesKembali() {
        Map<String, Object> data = Map.of(
                "noPeminjaman", view.txtCariNoPinjam.getText().trim(),
                "tanggalKembali", view.txtTglKembali.getText().trim(),
                "kondisiKembali", String.valueOf(view.cmbKondisiKembali.getSelectedItem()));
        view.btnProsesKembali.setEnabled(false);
        jalankan(() -> api.post("/pengembalian", data), hasil -> {
            String ringkas = "Keterlambatan: " + teks(hasil, "hariTerlambat")
                    + " hari | Total Denda: Rp" + teks(hasil, "totalDenda");
            view.lblHasilDenda.setText(ringkas);
            siarkan("PENGEMBALIAN", "Pengembalian " + data.get("noPeminjaman") + ". " + ringkas);
            halaman = 0;
            muatTabel();
            JOptionPane.showMessageDialog(view, "Pengembalian berhasil.\n" + ringkas);
        }, () -> view.btnProsesKembali.setEnabled(true));
    }

    public void muatTabel() {
        final int diminta = halaman;
        view.btnSebelum.setEnabled(false);
        view.btnBerikut.setEnabled(false);
        view.lblHalaman.setText("Memuat...");
        jalankan(() -> api.get("/peminjaman?page=" + (diminta + 1)), json -> {
            if (diminta != halaman) {
                return;
            }
            view.tableModel.setRowCount(0);
            for (JsonElement e : json.getAsJsonArray("data")) {
                JsonObject p = e.getAsJsonObject();
                Object[] baris = new Object[KOLOM.length];
                for (int i = 0; i < KOLOM.length; i++) {
                    baris[i] = teks(p, KOLOM[i]);
                }
                view.tableModel.addRow(baris);
            }
            view.lblHalaman.setText("Halaman " + (diminta + 1));
            view.btnBerikut.setEnabled(json.get("adaBerikutnya").getAsBoolean());
        }, () -> view.btnSebelum.setEnabled(diminta > 0));
    }

    private String teks(JsonObject o, String kunci) {
        JsonElement e = o.get(kunci);
        return e == null || e.isJsonNull() ? "" : e.getAsString();
    }

    private void siarkan(String jenis, String pesan) {
        realtime.kirim(new Gson().toJson(Map.of("jenis", jenis, "pesan", pesan, "pengirim", idAplikasi)));
    }

    // Realtime: tabel ter-update + notifikasi di aplikasi lain
    private void terimaPesan(String mentah) {
        JsonObject m = JsonParser.parseString(mentah).getAsJsonObject();
        if (idAplikasi.equals(teks(m, "pengirim"))) {
            return;
        }
        muatTabel();
        String judul = "PENGEMBALIAN".equals(teks(m, "jenis")) ? "Pengembalian & Denda" : "Peminjaman Baru";
        JDialog notif = new JOptionPane(teks(m, "pesan"), JOptionPane.INFORMATION_MESSAGE)
                .createDialog(view, judul);
        notif.setModal(false);
        notif.setVisible(true);
    }
}