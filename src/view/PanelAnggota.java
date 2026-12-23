package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelAnggota extends JPanel {
    public final JTextField txtNoAnggota = new JTextField();
    public final JTextField txtNama = new JTextField();
    public final JTextField txtEmail = new JTextField();
    public final JTextField txtTelepon = new JTextField();
    public final JTextArea txtAlamat = new JTextArea(3, 20);
    public final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    public final JTextField txtCari = new JTextField();

    public final JButton btnSimpan = new JButton("Simpan / Perbarui");
    public final JButton btnHapus = new JButton("Hapus");
    public final JButton btnReset = new JButton("Bersihkan");
    public final JButton btnExportCsv = new JButton("Export CSV");

    public final JProgressBar progressBar = new JProgressBar();
    public final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "No. Anggota", "Nama", "Email", "Telepon", "Alamat", "Tanggal Daftar", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    public final JTable tblAnggota = new JTable(tableModel);

    public PanelAnggota() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nomor Anggota:"));
        form.add(txtNoAnggota);
        form.add(new JLabel("Nama Lengkap:"));
        form.add(txtNama);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("No. Telepon:"));
        form.add(txtTelepon);
        form.add(new JLabel("Alamat:"));
        form.add(new JScrollPane(txtAlamat));
        form.add(new JLabel("Status Keanggotaan:"));
        form.add(chkAktif);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.add(btnSimpan);
        actions.add(btnHapus);
        actions.add(btnReset);
        actions.add(btnExportCsv);
        actions.add(new JLabel("Cari:"));
        txtCari.setPreferredSize(new Dimension(180, 28));
        actions.add(txtCari);

        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        JPanel north = new JPanel(new BorderLayout(8, 8));
        north.add(form, BorderLayout.CENTER);
        north.add(actions, BorderLayout.SOUTH);

        tblAnggota.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblAnggota.setFillsViewportHeight(true);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tblAnggota), BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);
    }
}