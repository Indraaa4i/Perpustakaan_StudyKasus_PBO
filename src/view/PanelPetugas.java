package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelPetugas extends JPanel {
    public final JTextField txtNama = new JTextField();
    public final JTextField txtUsername = new JTextField();
    public final JPasswordField txtPassword = new JPasswordField();
    public final JComboBox<String> cmbShift = new JComboBox<>(new String[]{"Pagi", "Siang", "Malam"});
    public final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    public final JTextField txtCari = new JTextField();

    public final JButton btnSimpan = new JButton("Simpan / Perbarui");
    public final JButton btnHapus = new JButton("Hapus");
    public final JButton btnReset = new JButton("Bersihkan");
    public final JButton btnExportCsv = new JButton("Export CSV");

    public final JProgressBar progressBar = new JProgressBar();
    public final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama", "Username", "Shift", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    public final JTable tblPetugas = new JTable(tableModel);

    public PanelPetugas() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nama Petugas:"));
        form.add(txtNama);
        form.add(new JLabel("Username:"));
        form.add(txtUsername);
        form.add(new JLabel("Password (kosongkan jika tidak diubah):"));
        form.add(txtPassword);
        form.add(new JLabel("Shift:"));
        form.add(cmbShift);
        form.add(new JLabel("Status Akun:"));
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

        tblPetugas.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblPetugas.setFillsViewportHeight(true);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tblPetugas), BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);
    }
}