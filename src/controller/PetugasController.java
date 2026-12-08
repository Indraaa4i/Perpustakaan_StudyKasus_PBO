package controller;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import model.Petugas;
import service.PetugasService;
import view.petugas.PanelPetugas;

public class PetugasController {
    private final PetugasService petugasService;
    private final PanelPetugas panel;

    public PetugasController(PetugasService petugasService, PanelPetugas panel) {
        this.petugasService = petugasService;
        this.panel = panel;
        setupEventHandler();
        muatData();
    }

    private void setupEventHandler() {
        panel.getBtnSimpan().addActionListener(e -> simpanPetugas());
        panel.getBtnReset().addActionListener(e -> panel.clearForm());
        panel.getBtnCari().addActionListener(e -> muatData());
        panel.getTxtCari().addActionListener(e -> muatData());
        panel.getCmbFilterStatus().addActionListener(e -> muatData());
        panel.getBtnHapus().addActionListener(e -> hapusPetugas());
        panel.getBtnValidasi().addActionListener(e -> validasiAkun());

        panel.getTablePetugas().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getTablePetugas().getSelectedRow();
                if (row >= 0) {
                    panel.isiFormDariBaris(row);
                }
            }
        });
    }

    public void muatData() {
        try {
            List<Petugas> list = petugasService.cariPetugas(panel.getKeyword(), panel.getFilterStatus());
            panel.setDataPetugas(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal memuat data petugas: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanPetugas() {
        try {
            Petugas p = panel.getFormPetugas();
            boolean ubah = p.getId() > 0;
            String password = panel.getPasswordInput();

            boolean berhasil = ubah
                    ? petugasService.ubahPetugas(p, password)
                    : petugasService.tambahPetugas(p, password);

            if (berhasil) {
                JOptionPane.showMessageDialog(panel,
                        ubah ? "Data petugas berhasil diperbarui." : "Data petugas berhasil ditambahkan.");
                panel.clearForm();
                muatData();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(),
                    "Validasi Data", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal menyimpan petugas: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusPetugas() {
        Petugas p = panel.getSelectedPetugas();
        if (p == null) {
            JOptionPane.showMessageDialog(panel, "Pilih petugas yang akan dihapus terlebih dahulu.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                panel,
                "Yakin ingin menghapus petugas " + p.getNama() + " (" + p.getUsername() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (petugasService.hapusPetugas(p.getId())) {
                JOptionPane.showMessageDialog(panel, "Data petugas berhasil dihapus.");
                panel.clearForm();
                muatData();
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(),
                    "Tidak Dapat Menghapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal menghapus petugas: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validasiAkun() {
        Petugas form = panel.getFormPetugas();
        String username = form.getUsername();
        String password = panel.getPasswordInput();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            JOptionPane.showMessageDialog(panel,
                    "Isi username dan password pada form untuk melakukan validasi akun.",
                    "Validasi Akun", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            Petugas p = petugasService.validasiAkun(username, password);
            JOptionPane.showMessageDialog(panel,
                    "Akun valid.\nID Petugas: " + p.getId()
                    + "\nNama: " + p.getNama()
                    + "\nUsername: " + p.getUsername()
                    + "\nShift: " + p.getShift()
                    + "\nStatus: " + p.getStatusText(),
                    "Validasi Akun Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(panel, ex.getMessage(),
                    "Validasi Akun Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Gagal memvalidasi akun: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
