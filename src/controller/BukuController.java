package controller;

import java.awt.Frame;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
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
    private static final Logger LOGGER = Logger.getLogger(BukuController.class.getName());

    private final BukuService bukuService;
    private final KategoriService kategoriService;
    private final BukuPanel bukuPanel;
    private int currentPage = 1;
    private final int pageSize = 100;
    private boolean updatingKategoriFilter = false;
    private BukuLoadWorker activeWorker;

    public BukuController(BukuService bukuService, KategoriService kategoriService, BukuPanel bukuPanel) {
        this.bukuService = Objects.requireNonNull(bukuService, "BukuService tidak boleh null.");
        this.kategoriService = Objects.requireNonNull(kategoriService, "KategoriService tidak boleh null.");
        this.bukuPanel = Objects.requireNonNull(bukuPanel, "BukuPanel tidak boleh null.");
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
        updatingKategoriFilter = true;
        try {
            List<Kategori> kategoriList = kategoriService.getAllKategori();
            bukuPanel.setKategoriFilter(kategoriList);
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Gagal memuat daftar filter kategori.", ex);
            bukuPanel.setStatusText("Filter kategori gagal dimuat.");
        } finally {
            updatingKategoriFilter = false;
        }
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void refreshData() {
        muatData(currentPage);
    }

    public void muatData(int page) {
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
            daftar -> {
                bukuPanel.setDataBuku(daftar);
                bukuPanel.setLoading(false);
                bukuPanel.setPageInfo(targetPage, daftar.size() >= pageSize);
            },
            ex -> {
                bukuPanel.setLoading(false);
                bukuPanel.setPageInfo(targetPage, false);
                bukuPanel.setStatusText("Gagal memuat data buku.");
                JOptionPane.showMessageDialog(
                    bukuPanel,
                    "Gagal memuat data buku: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            },
            bukuPanel::setStatusText
        );
        this.activeWorker = worker;
        worker.execute();
    }

    private void tambahBuku() {
        try {
            List<Kategori> kategoriList = kategoriService.getAllKategori();
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(bukuPanel);
            BukuFormDialog dialog = new BukuFormDialog(owner, kategoriList, null);
            dialog.setVisible(true);

            if (dialog.isSaved() && bukuService.tambahBuku(dialog.getBuku())) {
                JOptionPane.showMessageDialog(
                    bukuPanel,
                    "Data buku berhasil ditambahkan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );
                muatData(currentPage);
            }
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(bukuPanel, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                JOptionPane.showMessageDialog(
                    bukuPanel,
                    "Data buku berhasil diperbarui.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );
                muatData(currentPage);
            }
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(bukuPanel, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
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

        try {
            if (bukuService.hapusBuku(idBuku)) {
                JOptionPane.showMessageDialog(
                    bukuPanel,
                    "Data buku berhasil dihapus.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );
                muatData(currentPage);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                bukuPanel,
                "Error database: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
