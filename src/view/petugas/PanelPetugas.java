package view.petugas;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.Petugas;
import net.miginfocom.swing.MigLayout;

public class PanelPetugas extends JPanel {

    private static final Color BG_CONTENT = new Color(0xF1F5F9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);
    private static final Color ACCENT_DARK = new Color(0x1B2430);
    private static final Color ACCENT_DANGER = new Color(0xDC2626);

    private final JTextField txtNama = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JComboBox<String> cmbShift =
            new JComboBox<>(new String[]{"Pagi", "Siang", "Malam"});
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});

    private final JButton btnSimpan = new JButton("Simpan Petugas");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnValidasi = new JButton("Validasi Akun");
    private final JLabel lblFormTitle = new JLabel("Tambah Petugas");

    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbFilterStatus =
            new JComboBox<>(new String[]{"Semua Status", "Aktif", "Nonaktif"});
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnHapus = new JButton("Hapus Terpilih");
    private final JLabel lblCount = new JLabel("0 petugas");

    private final DefaultTableModel tableModel;
    private final JTable tablePetugas;
    private List<Petugas> currentData = new ArrayList<>();
    private int selectedId = 0;

    public PanelPetugas() {
        String[] kolom = {"ID", "Nama Petugas", "Username", "Shift", "Status Akun"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablePetugas = new JTable(tableModel);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 24, gap 16", "[350!][grow, fill]", "[][grow]"));
        setBackground(BG_CONTENT);

        JPanel pageHead = new JPanel(new MigLayout("insets 0, wrap 1, gap 0 2", "[grow]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Data Petugas");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel(
                "Kelola akun petugas, hak akses, status akun, dan validasi login dengan password ter-hash");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle);
        pageHead.add(lblSub);

        add(pageHead, "span 2, growx, wrap");
        add(createFormCard(), "top");
        add(createDataCard(), "grow");
    }

    private JPanel createFormCard() {
        txtNama.putClientProperty("JTextField.placeholderText", "Nama lengkap petugas");
        txtUsername.putClientProperty("JTextField.placeholderText", "username unik");
        txtPassword.putClientProperty("JTextField.placeholderText", "Minimal 6 karakter");
        cmbShift.setEditable(true);

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        styleButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        btnReset.putClientProperty("JButton.buttonType", "roundRect");
        btnReset.setFocusPainted(false);
        styleButton(btnValidasi, ACCENT_DARK, Color.WHITE);

        JPanel formCard = new JPanel(new MigLayout("wrap 1, insets 18, gap 0 5, fillx", "[grow, fill]"));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        formCard.add(lblFormTitle, "gapbottom 8");
        formCard.add(createFieldLabel("ID Petugas"));
        JLabel lblId = new JLabel("-");
        lblId.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblId.setForeground(TEXT_MUTED);
        formCard.add(lblId, "gapbottom 4");

        formCard.add(createFieldLabel("Nama Petugas *"));
        formCard.add(txtNama, "gapbottom 4");
        formCard.add(createFieldLabel("Username *"));
        formCard.add(txtUsername, "gapbottom 4");
        formCard.add(createFieldLabel("Password"));
        formCard.add(txtPassword, "gapbottom 4");
        formCard.add(createFieldLabel("Shift"));
        formCard.add(cmbShift, "gapbottom 4");
        formCard.add(createFieldLabel("Status Akun"));
        formCard.add(cmbStatus, "gapbottom 6");

        JLabel lblInfo = new JLabel("<html>Password disimpan menggunakan <b>PBKDF2-HMAC-SHA256</b>. "
                + "Saat mengedit, kosongkan password jika tidak ingin mengubahnya.</html>");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblInfo.setForeground(TEXT_MUTED);
        formCard.add(lblInfo, "gapbottom 12, growx");

        JPanel formActions = new JPanel(new MigLayout("insets 0, gap 8 0, fillx", "[grow][pref!]"));
        formActions.setOpaque(false);
        formActions.add(btnSimpan, "growx");
        formActions.add(btnReset);
        formCard.add(formActions, "growx, gapbottom 6");

        JPanel validasiRow = new JPanel(new MigLayout("insets 0, fillx", "[grow]"));
        validasiRow.setOpaque(false);
        validasiRow.add(btnValidasi, "growx");
        formCard.add(validasiRow, "growx");

        return formCard;
    }

    private JPanel createDataCard() {
        configureTable();

        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama, username, atau shift...");
        styleButton(btnCari, ACCENT_DARK, Color.WHITE);
        styleButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JPanel toolbar = new JPanel(new MigLayout(
                "insets 0, gap 8 0, fillx", "[grow, 240::][150!][][][]"));
        toolbar.setOpaque(false);
        toolbar.add(txtCari, "growx");
        toolbar.add(cmbFilterStatus, "growx");
        toolbar.add(btnCari);
        toolbar.add(btnHapus);

        JPanel infoRow = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        infoRow.setOpaque(false);
        JLabel lblTableTitle = new JLabel("Daftar Petugas");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);
        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);
        infoRow.add(lblTableTitle, "growx");
        infoRow.add(lblCount);

        JScrollPane scroll = new JScrollPane(tablePetugas);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scroll.getViewport().setBackground(BG_CARD);

        JPanel card = new JPanel(new MigLayout("fill, insets 16", "[grow]", "[][][grow]"));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        card.add(toolbar, "growx, wrap");
        card.add(infoRow, "growx, gaptop 10, wrap");
        card.add(scroll, "grow");

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void configureTable() {
        tablePetugas.setRowHeight(30);
        tablePetugas.setShowGrid(false);
        tablePetugas.setShowHorizontalLines(true);
        tablePetugas.setGridColor(BORDER_SOFT);
        tablePetugas.setFillsViewportHeight(true);
        tablePetugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablePetugas.getTableHeader().setReorderingAllowed(false);
        tablePetugas.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableColumnModel cols = tablePetugas.getColumnModel();
        cols.getColumn(0).setPreferredWidth(55);
        cols.getColumn(0).setMaxWidth(75);
        cols.getColumn(1).setPreferredWidth(230);
        cols.getColumn(2).setPreferredWidth(170);
        cols.getColumn(3).setPreferredWidth(120);
        cols.getColumn(4).setPreferredWidth(110);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
    }

    public void setDataPetugas(List<Petugas> list) {
        this.currentData = new ArrayList<>(list);
        tableModel.setRowCount(0);
        for (Petugas p : list) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getNama(), p.getUsername(), p.getShift(), p.getStatusText()
            });
        }
        lblCount.setText("(" + list.size() + " petugas)");
    }

    public void isiFormDariBaris(int row) {
        Petugas p = getPetugasAt(row);
        if (p == null) {
            return;
        }
        selectedId = p.getId();
        txtNama.setText(p.getNama());
        txtUsername.setText(p.getUsername());
        txtPassword.setText("");
        cmbShift.setSelectedItem(p.getShift());
        cmbStatus.setSelectedItem(p.isAktif() ? "Aktif" : "Nonaktif");
        lblFormTitle.setText("Edit Petugas #" + selectedId);
        btnSimpan.setText("Perbarui Petugas");
    }

    public Petugas getFormPetugas() {
        Petugas p = new Petugas();
        p.setId(selectedId);
        p.setNama(txtNama.getText().trim());
        p.setUsername(txtUsername.getText().trim());
        Object shift = cmbShift.getEditor().getItem();
        p.setShift(shift != null ? shift.toString().trim() : "Pagi");
        p.setAktif("Aktif".equals(cmbStatus.getSelectedItem()));
        return p;
    }

    public String getPasswordInput() {
        return new String(txtPassword.getPassword());
    }

    public void clearForm() {
        selectedId = 0;
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbShift.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        tablePetugas.clearSelection();
        lblFormTitle.setText("Tambah Petugas");
        btnSimpan.setText("Simpan Petugas");
    }

    public Petugas getPetugasAt(int row) {
        if (row >= 0 && row < currentData.size()) {
            return currentData.get(row);
        }
        return null;
    }

    public Petugas getSelectedPetugas() {
        return getPetugasAt(tablePetugas.getSelectedRow());
    }

    public int getSelectedId() {
        return selectedId;
    }

    public Boolean getFilterStatus() {
        Object selected = cmbFilterStatus.getSelectedItem();
        if ("Aktif".equals(selected)) {
            return Boolean.TRUE;
        }
        if ("Nonaktif".equals(selected)) {
            return Boolean.FALSE;
        }
        return null;
    }

    public String getKeyword() {
        return txtCari.getText();
    }

    public JButton getBtnSimpan() { return btnSimpan; }
    public JButton getBtnReset() { return btnReset; }
    public JButton getBtnValidasi() { return btnValidasi; }
    public JButton getBtnCari() { return btnCari; }
    public JButton getBtnHapus() { return btnHapus; }
    public JTextField getTxtCari() { return txtCari; }
    public JComboBox<String> getCmbFilterStatus() { return cmbFilterStatus; }
    public JTable getTablePetugas() { return tablePetugas; }
}
