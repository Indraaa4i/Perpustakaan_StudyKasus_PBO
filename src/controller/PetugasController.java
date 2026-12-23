package controller;

import model.Petugas;
import network.RealtimeWebSocketClient;
import util.PasswordUtil;
import util.ReportExporter;
import view.PanelPetugas;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PetugasController {
    private final PanelPetugas view;
    private final Supplier<List<Petugas>> onLoadAllCallback;
    private final Consumer<Petugas> onSaveCallback;
    private final Consumer<Integer> onDeleteCallback;

    private RealtimeWebSocketClient wsClient;
    private List<Petugas> cachedData = new ArrayList<>();
    private int selectedId = 0;
    private String selectedPasswordHash = "";

    public PetugasController(
            PanelPetugas view,
            Supplier<List<Petugas>> onLoadAllCallback,
            Consumer<Petugas> onSaveCallback,
            Consumer<Integer> onDeleteCallback
    ) {
        this.view = view;
        this.onLoadAllCallback = onLoadAllCallback;
        this.onSaveCallback = onSaveCallback;
        this.onDeleteCallback = onDeleteCallback;
        initEvents();
        initRealtimeSync();
        muatDataTabel();
    }

    private void initEvents() {
        view.btnSimpan.addActionListener(e -> simpanAtauPerbarui());
        view.btnHapus.addActionListener(e -> hapusTerpilih());
        view.btnReset.addActionListener(e -> resetForm());
        view.btnExportCsv.addActionListener(e -> exportCsv());

        view.tblPetugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });

        view.txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        });
    }

    private void simpanAtauPerbarui() {
        String nama = view.txtNama.getText().trim();
        String username = view.txtUsername.getText().trim();
        String rawPassword = new String(view.txtPassword.getPassword()).trim();
        String shift = String.valueOf(view.cmbShift.getSelectedItem());

        if (nama.isEmpty() || username.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Nama dan username petugas wajib diisi.");
            return;
        }
        if (selectedId == 0 && rawPassword.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Password wajib diisi untuk petugas baru.");
            return;
        }

        String passwordHash = !rawPassword.isEmpty()
                ? PasswordUtil.hashPassword(rawPassword)
                : selectedPasswordHash;

        Petugas petugas = new Petugas(
                selectedId,
                nama,
                username,
                passwordHash,
                shift,
                view.chkAktif.isSelected()
        );

        try {
            onSaveCallback.accept(petugas);
            String event = (selectedId == 0) ? "create" : "update";
            broadcastEntityChange("petugas", event, petugas.getId());
            JOptionPane.showMessageDialog(view, "Data petugas berhasil disimpan.");
            resetForm();
            muatDataTabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan petugas: " + ex.getMessage());
        }
    }

    private void hapusTerpilih() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(view, "Pilih baris petugas terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                view, "Hapus data petugas terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int idToDelete = selectedId;
                onDeleteCallback.accept(idToDelete);
                broadcastEntityChange("petugas", "delete", idToDelete);
                JOptionPane.showMessageDialog(view, "Data petugas berhasil dihapus.");
                resetForm();
                muatDataTabel();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Gagal menghapus petugas: " + ex.getMessage());
            }
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan_petugas.csv"));
        if (chooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            try {
                ReportExporter.exportTableToCSV(view.tblPetugas, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(view, "Laporan CSV petugas berhasil disimpan.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Gagal export CSV: " + ex.getMessage());
            }
        }
    }

    private void pilihBaris() {
        int row = view.tblPetugas.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = Integer.parseInt(view.tableModel.getValueAt(row, 0).toString());
        view.txtNama.setText(nullSafe(view.tableModel.getValueAt(row, 1)));
        view.txtUsername.setText(nullSafe(view.tableModel.getValueAt(row, 2)));
        view.cmbShift.setSelectedItem(nullSafe(view.tableModel.getValueAt(row, 3)));
        view.chkAktif.setSelected("Aktif".equals(nullSafe(view.tableModel.getValueAt(row, 4))));
        view.txtPassword.setText("");

        cachedData.stream()
                .filter(p -> p.getId() == selectedId)
                .findFirst()
                .ifPresent(p -> selectedPasswordHash = nullSafe(p.getPasswordHash()));
    }

    private void resetForm() {
        selectedId = 0;
        selectedPasswordHash = "";
        view.txtNama.setText("");
        view.txtUsername.setText("");
        view.txtPassword.setText("");
        view.cmbShift.setSelectedIndex(0);
        view.chkAktif.setSelected(true);
        view.tblPetugas.clearSelection();
    }

    public void muatDataTabel() {
        view.progressBar.setVisible(true);
        SwingWorker<List<Petugas>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Petugas> doInBackground() {
                List<Petugas> result = onLoadAllCallback.get();
                return result == null ? new ArrayList<>() : result;
            }

            @Override
            protected void done() {
                try {
                    cachedData = get();
                    terapkanFilter();
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    view.progressBar.setVisible(false);
                }
            }
        };
        worker.execute();
    }

    private void terapkanFilter() {
        String keyword = view.txtCari.getText().trim().toLowerCase();
        view.tableModel.setRowCount(0);
        for (Petugas p : cachedData) {
            boolean match = keyword.isEmpty()
                    || nullSafe(p.getNama()).toLowerCase().contains(keyword)
                    || nullSafe(p.getUsername()).toLowerCase().contains(keyword)
                    || nullSafe(p.getShift()).toLowerCase().contains(keyword);
            if (match) {
                view.tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getNama(),
                        p.getUsername(),
                        p.getShift(),
                        p.getStatusText()
                });
            }
        }
    }

    private void initRealtimeSync() {
        try {
            wsClient = new RealtimeWebSocketClient(new URI("ws://localhost:8080"), msg -> {
                if (msg.contains("\"entity\":\"petugas\"")) {
                    muatDataTabel();
                }
            });
            wsClient.connect();
        } catch (Exception e) {
            System.err.println("Gagal menghubungkan WebSocket Petugas: " + e.getMessage());
        }
    }

    private void broadcastEntityChange(String entity, String action, int id) {
        if (wsClient != null && wsClient.isOpen()) {
            String json = String.format("{\"event\":\"%s\",\"entity\":\"%s\",\"id\":%d}", action, entity, id);
            wsClient.send(json);
        }
    }

    private String nullSafe(Object val) {
        return val == null ? "" : val.toString();
    }
}