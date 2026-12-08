package controller;

import java.awt.event.HierarchyEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.JadwalShift;
import model.Petugas;
import service.JadwalShiftService;
import view.petugas.PanelJadwalShift;

public class JadwalShiftController {
    private final JadwalShiftService jadwalService;
    private final PanelJadwalShift panel;

    public JadwalShiftController(JadwalShiftService jadwalService, PanelJadwalShift panel) {
        this.jadwalService = jadwalService;
        this.panel = panel;
        setupEventHandler();
        muatPetugas();
        muatData();
    }

    private void setupEventHandler() {
        panel.getBtnSimpan().addActionListener(e -> simpanJadwal());
        panel.getBtnReset().addActionListener(e -> panel.clearForm());
        panel.getBtnCari().addActionListener(e -> muatData());
        panel.getTxtCari().addActionListener(e -> muatData());
        panel.getCmbFilterPetugas().addActionListener(e -> muatData());
        panel.getBtnHapus().addActionListener(e -> hapusJadwal());

        panel.getTableJadwal().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getTableJadwal().getSelectedRow();
                if (row >= 0) {
                    panel.isiFormDariBaris(row);
                }
            }
        });

        // Segarkan daftar petugas setiap panel ditampilkan (mis. setelah menambah petugas baru).
        panel.addHierarchyListener(ev -> {
            if ((ev.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && panel.isShowing()) {
                muatPetugas();
                muatData();
            }
        });
    }

    public void muatPetugas() {
        try {
            List<Petugas> list = jadwalService.getDaftarPetugasAktif();
            panel.setDaftarPetugas(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal memuat daftar petugas: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatData() {
        try {
            List<JadwalShift> list = jadwalService.cariJadwal(panel.getKeyword(), panel.getFilterPetugasId());
            panel.setDataJadwal(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal memuat jadwal shift: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanJadwal() {
        try {
            JadwalShift j = panel.getFormJadwal();
            boolean ubah = j.getId() > 0;
            boolean berhasil = ubah
                    ? jadwalService.ubahJadwal(j)
                    : jadwalService.tambahJadwal(j);

            if (berhasil) {
                JOptionPane.showMessageDialog(panel,
                        ubah ? "Jadwal shift berhasil diperbarui." : "Jadwal shift berhasil ditambahkan.");
                panel.clearForm();
                muatData();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(),
                    "Validasi Jadwal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal menyimpan jadwal shift: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusJadwal() {
        JadwalShift j = panel.getSelectedJadwal();
        if (j == null) {
            JOptionPane.showMessageDialog(panel, "Pilih jadwal yang akan dihapus terlebih dahulu.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                panel,
                "Yakin ingin menghapus jadwal " + j.getNamaPetugas() + " hari " + j.getHari() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (jadwalService.hapusJadwal(j.getId())) {
                JOptionPane.showMessageDialog(panel, "Jadwal shift berhasil dihapus.");
                panel.clearForm();
                muatData();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal menghapus jadwal shift: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
