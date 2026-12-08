package controller;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.Anggota;
import model.Peminjaman;
import service.AnggotaService;
import view.anggota.PanelAnggota;
import view.anggota.RiwayatPeminjamanPanel;

public class AnggotaController {
    private final AnggotaService anggotaService;
    private final PanelAnggota panel;

    public AnggotaController(AnggotaService anggotaService, PanelAnggota panel) {
        this.anggotaService = anggotaService;
        this.panel = panel;
        setupEventHandler();
        muatData();
    }

    private void setupEventHandler() {
        panel.getBtnSimpan().addActionListener(e -> simpanAnggota());
        panel.getBtnReset().addActionListener(e -> resetForm());
        panel.getBtnCari().addActionListener(e -> muatData());
        panel.getTxtCari().addActionListener(e -> muatData());
        panel.getCmbFilterStatus().addActionListener(e -> muatData());
        panel.getBtnHapus().addActionListener(e -> hapusAnggota());
        panel.getBtnRiwayat().addActionListener(e -> tampilkanRiwayat(true));

        panel.getTableAnggota().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getTableAnggota().getSelectedRow();
                if (row >= 0) {
                    panel.isiFormDariBaris(row);
                    tampilkanRiwayat(false);
                }
            }
        });

        RiwayatPeminjamanPanel riwayat = panel.getRiwayatPanel();
        riwayat.getBtnCetak().addActionListener(e -> riwayat.cetakLaporan());
        riwayat.getBtnRefresh().addActionListener(e -> tampilkanRiwayat(false));
    }

    public void muatData() {
        try {
            List<Anggota> list = anggotaService.cariAnggota(panel.getKeyword(), panel.getFilterStatus());
            panel.setDataAnggota(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal memuat data anggota: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanAnggota() {
        try {
            Anggota a = panel.getFormAnggota();
            boolean ubah = a.getId() > 0;
            String password = panel.getPasswordInput();

            boolean berhasil = ubah
                    ? anggotaService.ubahAnggota(a, password)
                    : anggotaService.tambahAnggota(a, password);

            if (berhasil) {
                JOptionPane.showMessageDialog(panel,
                        ubah ? "Data anggota berhasil diperbarui." : "Data anggota berhasil ditambahkan.");
                panel.clearForm();
                panel.getRiwayatPanel().clear();
                panel.showDataTab();
                muatData();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(),
                    "Validasi Data", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal menyimpan anggota: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusAnggota() {
        Anggota a = panel.getSelectedAnggota();
        if (a == null) {
            JOptionPane.showMessageDialog(panel, "Pilih anggota yang akan dihapus terlebih dahulu.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                panel,
                "Yakin ingin menghapus anggota " + a.getNama() + " (" + a.getNoAnggota() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (anggotaService.hapusAnggota(a.getId())) {
                JOptionPane.showMessageDialog(panel, "Data anggota berhasil dihapus.");
                panel.clearForm();
                panel.getRiwayatPanel().clear();
                muatData();
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(),
                    "Tidak Dapat Menghapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal menghapus anggota: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanRiwayat(boolean pindahTab) {
        Anggota a = panel.getSelectedAnggota();
        if (a == null) {
            if (pindahTab) {
                JOptionPane.showMessageDialog(panel,
                        "Pilih anggota pada tabel terlebih dahulu untuk melihat riwayat.");
            }
            return;
        }

        try {
            List<Peminjaman> riwayat = anggotaService.getRiwayatPeminjaman(a.getId());
            panel.getRiwayatPanel().setRiwayat(a, riwayat);
            if (pindahTab) {
                panel.showRiwayatTab();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal memuat riwayat peminjaman: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        panel.clearForm();
        panel.getRiwayatPanel().clear();
        panel.showDataTab();
    }
}
