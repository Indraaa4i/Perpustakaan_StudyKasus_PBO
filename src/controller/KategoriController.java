package controller;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.Kategori;
import service.KategoriService;
import view.buku.KategoriPanel;

public class KategoriController {
    private final KategoriService kategoriService;
    private final KategoriPanel kategoriPanel;

    public KategoriController(KategoriService kategoriService, KategoriPanel kategoriPanel) {
        this.kategoriService = kategoriService;
        this.kategoriPanel = kategoriPanel;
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
        try {
            List<Kategori> list = kategoriService.getAllKategori();
            kategoriPanel.setDataKategori(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(kategoriPanel, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void simpanKategori() {
        try {
            Kategori k = kategoriPanel.getFormKategori();
            boolean sukses = (k.getId() > 0)
                    ? kategoriService.ubahKategori(k)
                    : kategoriService.tambahKategori(k);

            if (sukses) {
                JOptionPane.showMessageDialog(
                    kategoriPanel,
                    k.getId() > 0 ? "Kategori berhasil diperbarui." : "Kategori berhasil disimpan."
                );
                kategoriPanel.clearForm();
                loadInitializeData();
            }
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(kategoriPanel, ex.getMessage());
        }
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

        try {
            if (kategoriService.hapusKategori(id)) {
                JOptionPane.showMessageDialog(kategoriPanel, "Kategori berhasil dihapus.");
                kategoriPanel.clearForm();
                loadInitializeData();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(kategoriPanel, "Tidak dapat menghapus kategori: " + ex.getMessage());
        }
    }
}
