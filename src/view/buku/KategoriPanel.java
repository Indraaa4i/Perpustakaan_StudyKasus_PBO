package view.buku;

import java.awt.Color;
import java.awt.Font;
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
    private final JLabel lblFormTitle = new JLabel("Tambah Kategori");
    private final JLabel lblCount = new JLabel("0 kategori");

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
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 24, gap 16", "[330!][grow, fill]", "[][grow]"));
        setBackground(BG_CONTENT);

        // Header bagian halaman
        JPanel pageHead = new JPanel(new MigLayout("insets 0, wrap 1, gap 0 2", "[grow]"));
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
        txtKode.putClientProperty("JTextField.placeholderText", "Misal: KTG-01");
        txtNama.putClientProperty("JTextField.placeholderText", "Misal: Teknologi Informasi");
        txtRak.putClientProperty("JTextField.placeholderText", "Misal: Rak A-02");

        styleButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        btnReset.putClientProperty("JButton.buttonType", "roundRect");
        btnReset.setFocusPainted(false);

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        JPanel formCard = new JPanel(new MigLayout("wrap 1, insets 18, gap 0 6, fillx", "[grow, fill]"));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        formCard.add(lblFormTitle, "gapbottom 8");
        formCard.add(createFieldLabel("Kode Kategori"));
        formCard.add(txtKode, "gapbottom 6");
        formCard.add(createFieldLabel("Nama Kategori"));
        formCard.add(txtNama, "gapbottom 6");
        formCard.add(createFieldLabel("Lokasi Rak"));
        formCard.add(txtRak, "gapbottom 14");

        JPanel formActions = new JPanel(new MigLayout("insets 0, gap 8 0, fillx", "[grow][pref!]"));
        formActions.setOpaque(false);
        formActions.add(btnSimpan, "growx");
        formActions.add(btnReset);
        formCard.add(formActions);

        // Table Card (kanan)
        configureTable();
        styleButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JLabel lblTableTitle = new JLabel("Daftar Kategori");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);

        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);

        JScrollPane scroll = new JScrollPane(tableKategori);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scroll.getViewport().setBackground(BG_CARD);

        JPanel tableCard = new JPanel(new MigLayout("fill, insets 16, gap 10", "[][grow][]", "[][grow]"));
        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(lblTableTitle);
        tableCard.add(lblCount, "growx");
        tableCard.add(btnHapus, "wrap");
        tableCard.add(scroll, "span 3, grow");

        add(pageHead, "span 2, growx, wrap");
        add(formCard, "top");
        add(tableCard, "grow");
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

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
    }

    public void setDataKategori(List<Kategori> list) {
        tableModel.setRowCount(0);
        for (Kategori k : list) {
            tableModel.addRow(new Object[]{
                k.getId(), k.getKodeKategori(), k.getNamaKategori(), k.getRakLokasi()
            });
        }
        lblCount.setText("(" + list.size() + " kategori)");
    }

    public void isiFormDariBaris(int row) {
        if (row < 0) return;
        selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        txtKode.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtNama.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtRak.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        lblFormTitle.setText("Edit Kategori #" + selectedId);
        btnSimpan.setText("Perbarui Kategori");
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
