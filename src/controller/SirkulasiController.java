package controller;

import model.DetailPeminjaman;
import model.Peminjaman;
import service.SirkulasiService;
import view.TransaksiSirkulasiPanel;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.List;

public class SirkulasiController {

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
        try {
            view.tableModel.setRowCount(0);
            List<Peminjaman> daftar = service.getDaftarPeminjaman();
            for (Peminjaman p : daftar) {
                view.tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNoPeminjaman(),
                    p.getIdAnggota(),
                    p.getIdPetugas(),
                    p.getTanggalPinjam(),
                    p.getBatasKembali(),
                    p.getTanggalKembali(),
                    p.getHariTerlambat(),
                    p.getTotalDenda(),
                    p.getStatus()
                });
            }
        } catch (Exception ex) {
            System.err.println("Gagal memuat daftar peminjaman: " + ex.getMessage());
        }
    }
}