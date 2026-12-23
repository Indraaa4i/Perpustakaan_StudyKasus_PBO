package controller;

import model.DetailPeminjaman;
import model.Peminjaman;
import config.DatabaseConfig;
import dao.SirkulasiDAO;
import service.SirkulasiService;
import view.TransaksiSirkulasiPanel;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public class SirkulasiController {

    private static final int UKURAN = 50;
    private int halaman = 0;
    private final SirkulasiService service;
    private final TransaksiSirkulasiPanel view;

    public SirkulasiController(SirkulasiService service, TransaksiSirkulasiPanel view) {
        this.service = service;
        this.view = view;
        initListeners();
        muatTabel();
    }

    private void initListeners() {
        view.btnSimpanPinjam.addActionListener(e -> prosesPinjam());
        view.btnCariPinjam.addActionListener(e -> cariPinjam());
        view.btnProsesKembali.addActionListener(e -> prosesKembali());
        view.btnSebelum.addActionListener(e -> { halaman--; muatTabel(); });
        view.btnBerikut.addActionListener(e -> { halaman++; muatTabel(); });
    }

    private void prosesPinjam() {
        try {
            long idAnggota = Long.parseLong(view.txtIdAnggota.getText().trim());
            long idPetugas = Long.parseLong(view.txtIdPetugas.getText().trim());
            long idBuku = Long.parseLong(view.txtIdBuku.getText().trim());
            int qty = Integer.parseInt(view.txtQty.getText().trim());
            LocalDate tglPinjam = LocalDate.parse(view.txtTglPinjam.getText().trim());

            Peminjaman hasil = service.pinjamBuku(
                view.txtNoPinjam.getText(),
                idAnggota,
                idPetugas,
                idBuku,
                qty,
                view.txtKondisiPinjam.getText(),
                tglPinjam
            );

            JOptionPane.showMessageDialog(
                view,
                "Peminjaman berhasil disimpan. Batas kembali: " + hasil.getBatasKembali()
            );
            view.kosongkanFormPinjam();
            halaman = 0;
            muatTabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                view,
                ex.getMessage(),
                "Gagal Memproses Peminjaman",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cariPinjam() {
        try {
            Peminjaman p = service.cariTransaksiUntukKembali(view.txtCariNoPinjam.getText());
            StringBuilder sb = new StringBuilder();
            sb.append("No. Pinjam: ").append(p.getNoPeminjaman())
              .append(" | Status: ").append(p.getStatus())
              .append(" | Batas Kembali: ").append(p.getBatasKembali()).append("\n");

            for (DetailPeminjaman d : p.getDetails()) {
                sb.append("- Buku [ID ").append(d.getIdBuku()).append("] ")
                  .append(d.getJudulBuku())
                  .append(" | Qty: ").append(d.getQty())
                  .append(" | Kondisi Pinjam: ").append(d.getKondisiPinjam()).append("\n");
            }
            view.txtInfoBukuDipinjam.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                view,
                ex.getMessage(),
                "Pencarian Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void prosesKembali() {
        try {
            LocalDate tglKembali = LocalDate.parse(view.txtTglKembali.getText().trim());
            String kondisiKembali = (String) view.cmbKondisiKembali.getSelectedItem();

            Peminjaman hasil = service.prosesPengembalian(
                view.txtCariNoPinjam.getText(),
                tglKembali,
                kondisiKembali
            );

            view.lblHasilDenda.setText(
                "Keterlambatan: " + hasil.getHariTerlambat() + " hari | Total Denda: Rp" + hasil.getTotalDenda()
            );

            JOptionPane.showMessageDialog(
                view,
                "Pengembalian berhasil diproses.\n"
                + "Hari terlambat: " + hasil.getHariTerlambat() + "\n"
                + "Total denda: Rp" + hasil.getTotalDenda()
            );
            halaman = 0;
            muatTabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                view,
                ex.getMessage(),
                "Gagal Memproses Pengembalian",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void muatTabel() {
        final int diminta = halaman;
        view.btnSebelum.setEnabled(false);
        view.btnBerikut.setEnabled(false);
        view.lblHalaman.setText("Memuat...");

        new SwingWorker<List<Peminjaman>, Void>() {
            @Override
            protected List<Peminjaman> doInBackground() throws Exception {
                // Koneksi terpisah agar tidak bentrok dengan transaksi simpan
                try (Connection c = DatabaseConfig.getConnection()) {
                    // Ambil 1 baris ekstra untuk tahu apakah ada halaman berikutnya
                    return new SirkulasiDAO(c).findPage(UKURAN + 1, diminta * UKURAN);
                }
            }

            @Override
            protected void done() {
                if (diminta != halaman) {
                    return; // hasil lama, abaikan
                }
                try {
                    List<Peminjaman> daftar = get();
                    view.tableModel.setRowCount(0);
                    for (Peminjaman p : daftar.subList(0, Math.min(UKURAN, daftar.size()))) {
                        view.tableModel.addRow(new Object[]{
                            p.getId(), p.getNoPeminjaman(), p.getIdAnggota(), p.getIdPetugas(),
                            p.getTanggalPinjam(), p.getBatasKembali(), p.getTanggalKembali(),
                            p.getHariTerlambat(), p.getTotalDenda(), p.getStatus()
                        });
                    }
                    view.lblHalaman.setText("Halaman " + (diminta + 1));
                    view.btnBerikut.setEnabled(daftar.size() > UKURAN);
                } catch (Exception ex) {
                    view.lblHalaman.setText("Gagal memuat data");
                    System.err.println("Gagal memuat daftar peminjaman: " + ex.getMessage());
                }
                view.btnSebelum.setEnabled(diminta > 0);
            }
        }.execute();
    }
}