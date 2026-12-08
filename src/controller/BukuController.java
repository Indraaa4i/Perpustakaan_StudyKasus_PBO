package controller;

import java.awt.Frame;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.Buku;
import model.Kategori;
import service.BukuService;
import service.KategoriService;
import view.buku.BukuFormDialog;
import view.buku.BukuPanel;
import worker.BukuLoadWorker;

public class BukuController {
    private final BukuService bukuService;
    private final KategoriService kategoriService;
    private final BukuPanel bukuPanel;
    private int currentPage = 1;
    private final int pageSize = 100;

    public BukuController(BukuService bukuService, KategoriService kategoriService, BukuPanel bukuPanel) {
        this.bukuService = bukuService;
        this.kategoriService = kategoriService;
        this.bukuPanel = bukuPanel;
        setupEventHandler();
        loadInitializeData();
    }

    private void setupEventHandler() {
        bukuPanel.getBtnCari().addActionListener(e -> muatData(1));
        bukuPanel.getTxtCari().addActionListener(e -> muatData(1));
        bukuPanel.getCmbFilterKategori().addActionListener(e -> {
            if (bukuPanel.getCmbFilterKategori().isFocusOwner()) {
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
        try {
            List<Kategori> kategoriList = kategoriService.getAllKategori();
            bukuPanel.setKategoriFilter(kategoriList);
        } catch (SQLException ex) {
            // Biarkan filter tetap default jika kategori gagal dimuat
        }
    }

    public void muatData(int page) {
        this.currentPage = Math.max(1, page);
        Integer idKategori = bukuPanel.getSelectedKategoriId();
        bukuPanel.setLoading(true);

        BukuLoadWorker worker = new BukuLoadWorker(
            bukuService,
            bukuPanel.getKeyword(),
            idKategori,
            currentPage,
            pageSize,
            daftar -> {
                bukuPanel.setDataBuku(daftar);
                bukuPanel.setLoading(false);
                bukuPanel.setPageInfo(currentPage, daftar.size() >= pageSize);
            },
            ex -> {
                bukuPanel.setLoading(false);
                bukuPanel.setPageInfo(currentPage, false);
                JOptionPane.showMessageDialog(bukuPanel, "Gagal memuat data buku: " + ex.getMessage());
            }
        );
        worker.execute();
    }

    private void tambahBuku() {
        try {
            List<Kategori> kategoriList = kategoriService.getAllKategori();
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(bukuPanel);
            BukuFormDialog dialog = new BukuFormDialog(owner, kategoriList, null);
            dialog.setVisible(true);

            if (dialog.isSaved() && bukuService.tambahBuku(dialog.getBuku())) {
                JOptionPane.showMessageDialog(bukuPanel, "Data buku berhasil ditambahkan.");
                muatData(currentPage);
            }
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(bukuPanel, ex.getMessage());
        }
    }

    private void editBuku() {
        int row = bukuPanel.getTableBuku().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(bukuPanel, "Pilih baris buku yang akan diubah.");
            return;
        }

        try {
            Buku bukuDipilih = bukuPanel.getBukuAt(row);
            if (bukuDipilih == null) {
                JOptionPane.showMessageDialog(bukuPanel, "Data buku pada baris terpilih tidak ditemukan.");
                return;
            }
            List<Kategori> kategoriList = kategoriService.getAllKategori();
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(bukuPanel);

            BukuFormDialog dialog = new BukuFormDialog(owner, kategoriList, bukuDipilih);
            dialog.setVisible(true);

            if (dialog.isSaved() && bukuService.ubahBuku(dialog.getBuku())) {
                JOptionPane.showMessageDialog(bukuPanel, "Data buku berhasil diperbarui.");
                muatData(currentPage);
            }
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(bukuPanel, ex.getMessage());
        }
    }

    private void hapusBukuTerpilih() {
        int row = bukuPanel.getTableBuku().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(bukuPanel, "Pilih baris buku terlebih dahulu.");
            return;
        }

        long idBuku = Long.parseLong(bukuPanel.getTableBuku().getValueAt(row, 0).toString());
        int konfirmasi = JOptionPane.showConfirmDialog(
            bukuPanel,
            "Yakin ingin menghapus buku dengan ID " + idBuku + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (bukuService.hapusBuku(idBuku)) {
                JOptionPane.showMessageDialog(bukuPanel, "Data buku berhasil dihapus.");
                muatData(currentPage);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(bukuPanel, "Error database: " + ex.getMessage());
        }
    }
}
