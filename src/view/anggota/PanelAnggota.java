package view.anggota;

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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.Anggota;
import net.miginfocom.swing.MigLayout;

public class PanelAnggota extends JPanel {

    private static final Color BG_CONTENT = new Color(0xF1F5F9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);
    private static final Color ACCENT_DANGER = new Color(0xDC2626);

    private final JTextField txtNoAnggota = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtTelepon = new JTextField();
    private final JTextArea txtAlamat = new JTextArea(3, 20);
    private final JPasswordField txtPassword = new JPasswordField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});

    private final JButton btnSimpan = new JButton("Simpan Anggota");
    private final JButton btnReset = new JButton("Reset");
    private final JLabel lblFormTitle = new JLabel("Tambah Anggota");

    private final JTextField txtCari = new JTextField();
    private final JComboBox<String> cmbFilterStatus =
            new JComboBox<>(new String[]{"Semua Status", "Aktif", "Nonaktif"});
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnRiwayat = new JButton("Lihat Riwayat");
    private final JButton btnHapus = new JButton("Hapus Terpilih");
    private final JLabel lblCount = new JLabel("0 anggota");

    private final DefaultTableModel tableModel;
    private final JTable tableAnggota;
    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final RiwayatPeminjamanPanel riwayatPanel = new RiwayatPeminjamanPanel();
    private List<Anggota> currentData = new ArrayList<>();
    private int selectedId = 0;

    public PanelAnggota() {
        String[] kolom = {"ID", "No. Anggota", "Nama", "Telepon", "Email", "Alamat", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableAnggota = new JTable(tableModel);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 24, gap 16", "[350!][grow, fill]", "[][grow]"));
        setBackground(BG_CONTENT);

        JPanel pageHead = new JPanel(new MigLayout("insets 0, wrap 1, gap 0 2", "[grow]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Data Anggota");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel(
                "Kelola data anggota, status keanggotaan, dan riwayat peminjaman beserta denda");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle);
        pageHead.add(lblSub);

        add(pageHead, "span 2, growx, wrap");

        add(createFormCard(), "top");
        add(createDataCard(), "grow");
    }

    private JPanel createFormCard() {
        txtNoAnggota.putClientProperty("JTextField.placeholderText", "Misal: AGT-001");
        txtNama.putClientProperty("JTextField.placeholderText", "Nama lengkap anggota");
        txtEmail.putClientProperty("JTextField.placeholderText", "email@contoh.com (opsional)");
        txtTelepon.putClientProperty("JTextField.placeholderText", "08xxxxxxxxxx");
        txtAlamat.putClientProperty("JTextArea.placeholderText", "Alamat lengkap");
        txtPassword.putClientProperty("JTextField.placeholderText", "Kosongkan jika tidak diubah");
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        styleButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        btnReset.putClientProperty("JButton.buttonType", "roundRect");
        btnReset.setFocusPainted(false);

        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);
        scrollAlamat.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        JPanel formCard = new JPanel(new MigLayout("wrap 1, insets 18, gap 0 5, fillx", "[grow, fill]"));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        formCard.add(lblFormTitle, "gapbottom 8");
        formCard.add(createFieldLabel("Nomor Anggota *"));
        formCard.add(txtNoAnggota, "gapbottom 4");
        formCard.add(createFieldLabel("Nama Lengkap *"));
        formCard.add(txtNama, "gapbottom 4");
        formCard.add(createFieldLabel("Email"));
        formCard.add(txtEmail, "gapbottom 4");
        formCard.add(createFieldLabel("Nomor Telepon *"));
        formCard.add(txtTelepon, "gapbottom 4");
        formCard.add(createFieldLabel("Alamat *"));
        formCard.add(scrollAlamat, "h 72!, gapbottom 4");
        formCard.add(createFieldLabel("Password (opsional)"));
        formCard.add(txtPassword, "gapbottom 4");
        formCard.add(createFieldLabel("Status Keanggotaan"));
        formCard.add(cmbStatus, "gapbottom 6");

        JLabel lblInfo = new JLabel("<html>Password default: <b>anggota123</b>. "
                + "Password selalu disimpan dalam bentuk hash.</html>");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblInfo.setForeground(TEXT_MUTED);
        formCard.add(lblInfo, "gapbottom 12, growx");

        JPanel formActions = new JPanel(new MigLayout("insets 0, gap 8 0, fillx", "[grow][pref!]"));
        formActions.setOpaque(false);
        formActions.add(btnSimpan, "growx");
        formActions.add(btnReset);
        formCard.add(formActions);

        return formCard;
    }

    private JPanel createDataCard() {
        configureTable();

        txtCari.putClientProperty("JTextField.placeholderText", "Cari nomor, nama, telepon, atau alamat...");
        styleButton(btnCari, new Color(0x1B2430), Color.WHITE);
        btnRiwayat.putClientProperty("JButton.buttonType", "roundRect");
        btnRiwayat.setFocusPainted(false);
        styleButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JPanel toolbar = new JPanel(new MigLayout(
                "insets 0, gap 8 0, fillx", "[grow, 240::][150!][][][][]"));
        toolbar.setOpaque(false);
        toolbar.add(txtCari, "growx");
        toolbar.add(cmbFilterStatus, "growx");
        toolbar.add(btnCari);
        toolbar.add(btnRiwayat);
        toolbar.add(btnHapus);

        JPanel daftarPanel = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[][grow]"));
        daftarPanel.setOpaque(false);

        JPanel infoRow = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        infoRow.setOpaque(false);
        JLabel lblTableTitle = new JLabel("Daftar Anggota");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);
        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);
        infoRow.add(lblTableTitle, "growx");
        infoRow.add(lblCount);

        JScrollPane scroll = new JScrollPane(tableAnggota);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scroll.getViewport().setBackground(BG_CARD);

        daftarPanel.add(toolbar, "growx, wrap");
        daftarPanel.add(infoRow, "growx, gaptop 10, wrap");
        daftarPanel.add(scroll, "grow");

        JPanel card = new JPanel(new MigLayout("fill, insets 16", "[grow]", "[grow]"));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        tabbedPane.setBackground(BG_CARD);
        tabbedPane.addTab("Data Anggota", daftarPanel);
        tabbedPane.addTab("Riwayat Peminjaman", riwayatPanel);
        card.add(tabbedPane, "grow");

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void configureTable() {
        tableAnggota.setRowHeight(30);
        tableAnggota.setShowGrid(false);
        tableAnggota.setShowHorizontalLines(true);
        tableAnggota.setGridColor(BORDER_SOFT);
        tableAnggota.setFillsViewportHeight(true);
        tableAnggota.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableAnggota.getTableHeader().setReorderingAllowed(false);
        tableAnggota.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableColumnModel cols = tableAnggota.getColumnModel();
        cols.getColumn(0).setPreferredWidth(50);
        cols.getColumn(0).setMaxWidth(65);
        cols.getColumn(1).setPreferredWidth(110);
        cols.getColumn(2).setPreferredWidth(190);
        cols.getColumn(3).setPreferredWidth(120);
        cols.getColumn(4).setPreferredWidth(170);
        cols.getColumn(5).setPreferredWidth(220);
        cols.getColumn(6).setPreferredWidth(80);
        cols.getColumn(6).setMaxWidth(95);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
    }

    public void setDataAnggota(List<Anggota> list) {
        this.currentData = new ArrayList<>(list);
        tableModel.setRowCount(0);
        for (Anggota a : list) {
            tableModel.addRow(new Object[]{
                a.getId(), a.getNoAnggota(), a.getNama(), a.getNoTelepon(),
                a.getEmail(), a.getAlamat(), a.getStatusText()
            });
        }
        lblCount.setText("(" + list.size() + " anggota)");
    }

    public void isiFormDariBaris(int row) {
        Anggota a = getAnggotaAt(row);
        if (a == null) {
            return;
        }
        selectedId = a.getId();
        txtNoAnggota.setText(a.getNoAnggota());
        txtNama.setText(a.getNama());
        txtEmail.setText(a.getEmail() != null ? a.getEmail() : "");
        txtTelepon.setText(a.getNoTelepon());
        txtAlamat.setText(a.getAlamat());
        txtPassword.setText("");
        cmbStatus.setSelectedItem(a.isAktif() ? "Aktif" : "Nonaktif");
        lblFormTitle.setText("Edit Anggota #" + selectedId);
        btnSimpan.setText("Perbarui Anggota");
    }

    public Anggota getFormAnggota() {
        Anggota a = new Anggota();
        a.setId(selectedId);
        a.setNoAnggota(txtNoAnggota.getText().trim());
        a.setNama(txtNama.getText().trim());
        a.setEmail(txtEmail.getText().trim());
        a.setNoTelepon(txtTelepon.getText().trim());
        a.setAlamat(txtAlamat.getText().trim());
        a.setAktif("Aktif".equals(cmbStatus.getSelectedItem()));
        return a;
    }

    public String getPasswordInput() {
        return new String(txtPassword.getPassword());
    }

    public void clearForm() {
        selectedId = 0;
        txtNoAnggota.setText("");
        txtNama.setText("");
        txtEmail.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
        txtPassword.setText("");
        cmbStatus.setSelectedIndex(0);
        tableAnggota.clearSelection();
        lblFormTitle.setText("Tambah Anggota");
        btnSimpan.setText("Simpan Anggota");
    }

    public void showRiwayatTab() {
        tabbedPane.setSelectedComponent(riwayatPanel);
    }

    public void showDataTab() {
        tabbedPane.setSelectedIndex(0);
    }

    public Anggota getAnggotaAt(int row) {
        if (row >= 0 && row < currentData.size()) {
            return currentData.get(row);
        }
        return null;
    }

    public Anggota getSelectedAnggota() {
        return getAnggotaAt(tableAnggota.getSelectedRow());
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
    public JButton getBtnCari() { return btnCari; }
    public JButton getBtnRiwayat() { return btnRiwayat; }
    public JButton getBtnHapus() { return btnHapus; }
    public JTextField getTxtCari() { return txtCari; }
    public JComboBox<String> getCmbFilterStatus() { return cmbFilterStatus; }
    public JTable getTableAnggota() { return tableAnggota; }
    public JTabbedPane getTabbedPane() { return tabbedPane; }
    public RiwayatPeminjamanPanel getRiwayatPanel() { return riwayatPanel; }
}
