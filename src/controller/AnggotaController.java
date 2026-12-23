package controller;

import model.Anggota;
import network.RealtimeWebSocketClient;
import util.PasswordUtil;
import util.ReportExporter;
import view.PanelAnggota;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.io.File;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AnggotaController {
    private final PanelAnggota view;
    private final Supplier<List<Anggota>> onLoadAllCallback;
    private final Consumer<Anggota> onSaveCallback;
    private final Consumer<Integer> onDeleteCallback;

    private RealtimeWebSocketClient wsClient;
    private List<Anggota> cachedData = new ArrayList<>();
    private int selectedId = 0;
    private LocalDate selectedTanggalDaftar = LocalDate.now();
    private String selectedPasswordHash = "";

    public AnggotaController(
            PanelAnggota view,
            Supplier<List<Anggota>> onLoadAllCallback,
            Consumer<Anggota> onSaveCallback,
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

        view.tblAnggota.getSelectionModel().addListSelectionListener(e -> {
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
        String noAnggota = view.txtNoAnggota.getText().trim();
        String nama = view.txtNama.getText().trim();
        String email = view.txtEmail.getText().trim();
        if (noAnggota.isEmpty() || nama.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Nomor anggota, nama, dan email wajib diisi.");
            return;
        }

        String passwordHash = (selectedId == 0 || selectedPasswordHash.isEmpty())
                ? PasswordUtil.hashPassword("Anggota123!")
                : selectedPasswordHash;

        LocalDate tanggalDaftar = (selectedId == 0) ? LocalDate.now() : selectedTanggalDaftar;

        Anggota anggota = new Anggota(
                selectedId,
                noAnggota,
                email,
                passwordHash,
                nama,
                view.txtTelepon.getText().trim(),
                view.txtAlamat.getText().trim(),
                view.chkAktif.isSelected(),
                tanggalDaftar
        );

        try {
            onSaveCallback.accept(anggota);
            String event = (selectedId == 0) ? "create" : "update";
            broadcastEntityChange("anggota", event, anggota.getId());
            JOptionPane.showMessageDialog(view, "Data anggota berhasil disimpan.");
            resetForm();
            muatDataTabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Gagal menyimpan anggota: " + ex.getMessage());
        }
    }

    private void hapusTerpilih() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(view, "Pilih baris anggota terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                view, "Hapus data anggota terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int idToDelete = selectedId;
                onDeleteCallback.accept(idToDelete);
                broadcastEntityChange("anggota", "delete", idToDelete);
                JOptionPane.showMessageDialog(view, "Data anggota berhasil dihapus.");
                resetForm();
                muatDataTabel();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Gagal menghapus anggota: " + ex.getMessage());
            }
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan_anggota.csv"));
        if (chooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            try {
                ReportExporter.exportTableToCSV(view.tblAnggota, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(view, "Laporan CSV anggota berhasil disimpan.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Gagal export CSV: " + ex.getMessage());
            }
        }
    }

    private void pilihBaris() {
        int row = view.tblAnggota.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = Integer.parseInt(view.tableModel.getValueAt(row, 0).toString());
        view.txtNoAnggota.setText(nullSafe(view.tableModel.getValueAt(row, 1)));
        view.txtNama.setText(nullSafe(view.tableModel.getValueAt(row, 2)));
        view.txtEmail.setText(nullSafe(view.tableModel.getValueAt(row, 3)));
        view.txtTelepon.setText(nullSafe(view.tableModel.getValueAt(row, 4)));
        view.txtAlamat.setText(nullSafe(view.tableModel.getValueAt(row, 5)));

        String tglText = nullSafe(view.tableModel.getValueAt(row, 6));
        selectedTanggalDaftar = tglText.isEmpty() ? LocalDate.now() : LocalDate.parse(tglText);
        view.chkAktif.setSelected("Aktif".equals(nullSafe(view.tableModel.getValueAt(row, 7))));

        cachedData.stream()
                .filter(a -> a.getId() == selectedId)
                .findFirst()
                .ifPresent(a -> selectedPasswordHash = nullSafe(a.getPasswordHash()));
    }

    private void resetForm() {
        selectedId = 0;
        selectedTanggalDaftar = LocalDate.now();
        selectedPasswordHash = "";
        view.txtNoAnggota.setText("");
        view.txtNama.setText("");
        view.txtEmail.setText("");
        view.txtTelepon.setText("");
        view.txtAlamat.setText("");
        view.chkAktif.setSelected(true);
        view.tblAnggota.clearSelection();
    }

    public void muatDataTabel() {
        view.progressBar.setVisible(true);
        SwingWorker<List<Anggota>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Anggota> doInBackground() {
                List<Anggota> result = onLoadAllCallback.get();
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
        for (Anggota a : cachedData) {
            boolean match = keyword.isEmpty()
                    || nullSafe(a.getNoAnggota()).toLowerCase().contains(keyword)
                    || nullSafe(a.getNama()).toLowerCase().contains(keyword)
                    || nullSafe(a.getEmail()).toLowerCase().contains(keyword);
            if (match) {
                view.tableModel.addRow(new Object[]{
                        a.getId(),
                        a.getNoAnggota(),
                        a.getNama(),
                        a.getEmail(),
                        a.getNoTelepon(),
                        a.getAlamat(),
                        a.getTanggalDaftar() == null ? "" : a.getTanggalDaftar().toString(),
                        a.getStatusText()
                });
            }
        }
    }

    private void initRealtimeSync() {
        try {
            wsClient = new RealtimeWebSocketClient(new URI("ws://localhost:8080"), msg -> {
                if (msg.contains("\"entity\":\"anggota\"")) {
                    muatDataTabel();
                }
            });
            wsClient.connect();
        } catch (Exception e) {
            System.err.println("Gagal menghubungkan WebSocket Anggota: " + e.getMessage());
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