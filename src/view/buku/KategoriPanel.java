package view.buku;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Font;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.Kategori;
import net.miginfocom.swing.MigLayout;

public class KategoriPanel extends JPanel {

    private static final Color BG_CONTENT = new Color(0xF1F5F9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);
    private static final Color ACCENT_DANGER = new Color(0xDC2626);

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtRak = new JTextField();
    private final JButton btnSimpan = new JButton("Simpan Kategori");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnHapus = new JButton("Hapus Terpilih");
    private final JLabel lblFormTitle = new JLabel();
    private final JLabel lblCount = new JLabel();

    private final DefaultTableModel tableModel;
    private final JTable tableKategori;
    private int selectedId = 0;

    public KategoriPanel() {
        String[] kolom = {"ID", "Kode Kategori", "Nama Kategori", "Lokasi Rak"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableKategori = new JTable(tableModel);

        initializeUI();
        setupEventHandler();
        loadInitializeData();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 24, gap 16", "[330!, fill][grow, fill]", "[][grow, fill]"));
        setBackground(BG_CONTENT);

        // Header halaman
        JPanel pageHead = new JPanel(new MigLayout("wrap 1, insets 0, gap 0 2", "[grow, fill]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Kategori Koleksi");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Kelola kode kategori, nama kategori, dan lokasi rak penyimpanan buku");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle);
        pageHead.add(lblSub);

        // Form Card (kiri)
        configureTextField(txtKode, "Misal: KTG-01");
        configureTextField(txtNama, "Misal: Teknologi Informasi");
        configureTextField(txtRak, "Misal: Rak A-02");

        stylePrimaryButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        btnReset.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btnReset.setFocusPainted(false);

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        JPanel formCard = new JPanel(new MigLayout(
            "wrap 1, insets 18, gap 0 6, fillx",
            "[grow, fill]",
            "[]10[]2[]8[]2[]8[]2[]14[]"
        ));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        formCard.add(lblFormTitle);
        formCard.add(createFieldLabel("Kode Kategori"));
        formCard.add(txtKode);
        formCard.add(createFieldLabel("Nama Kategori"));
        formCard.add(txtNama);
        formCard.add(createFieldLabel("Lokasi Rak"));
        formCard.add(txtRak);

        JPanel formActions = new JPanel(new MigLayout("insets 0, gap 8 0, fillx", "[grow, fill][]"));
        formActions.setOpaque(false);
        formActions.add(btnSimpan);
        formActions.add(btnReset);
        formCard.add(formActions);

        // Table Card (kanan)
        configureTable();
        stylePrimaryButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JLabel lblTableTitle = new JLabel("Daftar Kategori");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);

        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);

        JScrollPane scroll = new JScrollPane(tableKategori);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scroll.getViewport().setBackground(BG_CARD);

        JPanel tableCard = new JPanel(new MigLayout(
            "fill, insets 16, gap 10",
            "[][grow, fill][]",
            "[][grow, fill]"
        ));
        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(lblTableTitle);
        tableCard.add(lblCount);
        tableCard.add(btnHapus, "wrap");
        tableCard.add(scroll, "span 3");

        add(pageHead, "span 2, wrap");
        add(formCard, "aligny top");
        add(tableCard);
    }

    private void setupEventHandler() {
        // Navigasi input berurutan dengan tombol Enter pada form kategori
        txtKode.addActionListener(e -> txtNama.requestFocusInWindow());
        txtNama.addActionListener(e -> txtRak.requestFocusInWindow());
        txtRak.addActionListener(e -> btnSimpan.doClick());
    }

    private void loadInitializeData() {
        clearForm();
        lblCount.setText("(0 kategori)");
    }

    private void configureTextField(JTextField field, String placeholder) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void configureTable() {
        tableKategori.setRowHeight(32);
        tableKategori.setShowGrid(false);
        tableKategori.setShowHorizontalLines(true);
        tableKategori.setGridColor(BORDER_SOFT);
        tableKategori.setFillsViewportHeight(true);
        tableKategori.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableKategori.getTableHeader().setReorderingAllowed(false);
        tableKategori.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableColumnModel cols = tableKategori.getColumnModel();
        cols.getColumn(0).setPreferredWidth(55);
        cols.getColumn(0).setMaxWidth(75);
        cols.getColumn(1).setPreferredWidth(120);
        cols.getColumn(2).setPreferredWidth(220);
        cols.getColumn(3).setPreferredWidth(140);
    }

    private void stylePrimaryButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
    }

    public void setDataKategori(List<Kategori> list) {
        List<Kategori> safeList = (list != null) ? list : Collections.emptyList();
        tableModel.setRowCount(0);
        for (Kategori k : safeList) {
            tableModel.addRow(new Object[]{
                k.getId(), k.getKodeKategori(), k.getNamaKategori(), k.getRakLokasi()
            });
        }
        lblCount.setText("(" + safeList.size() + " kategori)");
    }

    public void isiFormDariBaris(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        txtKode.setText(toSafeString(tableModel.getValueAt(row, 1)));
        txtNama.setText(toSafeString(tableModel.getValueAt(row, 2)));
        txtRak.setText(toSafeString(tableModel.getValueAt(row, 3)));
        lblFormTitle.setText("Edit Kategori #" + selectedId);
        btnSimpan.setText("Perbarui Kategori");
    }

    private String toSafeString(Object value) {
        return value != null ? value.toString() : "";
    }

    public Kategori getFormKategori() {
        Kategori k = new Kategori();
        k.setId(selectedId);
        k.setKodeKategori(txtKode.getText().trim());
        k.setNamaKategori(txtNama.getText().trim());
        k.setRakLokasi(txtRak.getText().trim());
        return k;
    }

    public int getSelectedId() {
        return selectedId;
    }

    public void clearForm() {
        selectedId = 0;
        txtKode.setText("");
        txtNama.setText("");
        txtRak.setText("");
        tableKategori.clearSelection();
        lblFormTitle.setText("Tambah Kategori");
        btnSimpan.setText("Simpan Kategori");
    }

    public JButton getBtnSimpan() { return btnSimpan; }
    public JButton getBtnReset() { return btnReset; }
    public JButton getBtnHapus() { return btnHapus; }
    public JTable getTableKategori() { return tableKategori; }
}
