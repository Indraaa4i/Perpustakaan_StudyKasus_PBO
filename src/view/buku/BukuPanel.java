package view.buku;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.Buku;
import model.Kategori;
import net.miginfocom.swing.MigLayout;

public class BukuPanel extends JPanel {

    private static final Color BG_CONTENT = new Color(0xF1F5F9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);
    private static final Color ACCENT_DARK = new Color(0x1B2430);
    private static final Color ACCENT_DANGER = new Color(0xDC2626);

    private final JTextField txtCari = new JTextField();
    private final JComboBox<Object> cmbFilterKategori = new JComboBox<>();
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnTambah = new JButton("+ Tambah Buku");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnHapus = new JButton("Hapus");

    private final JProgressBar progressBar = new JProgressBar();
    private final JLabel lblStatus = new JLabel("Siap");
    private final JButton btnPrev = new JButton("< Sebelumnya");
    private final JLabel lblPageInfo = new JLabel("Halaman 1");
    private final JButton btnNext = new JButton("Berikutnya >");

    private final DefaultTableModel tableModel;
    private final JTable tableBuku;
    private List<Buku> currentData = new ArrayList<>();

    public BukuPanel() {
        String[] kolom = {"ID", "ISBN", "Judul", "Penulis", "Kategori", "Tahun", "Stok", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableBuku = new JTable(tableModel);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 24, gap 0 14", "[grow, fill]", "[][][grow][]"));
        setBackground(BG_CONTENT);

        // Header bagian halaman
        JPanel pageHead = new JPanel(new MigLayout("insets 0, wrap 1, gap 0 2", "[grow]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Data Koleksi Buku");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Pencarian dan paginasi asynchronous (SwingWorker) untuk katalog buku skala besar");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle);
        pageHead.add(lblSub);

        // Toolbar card
        txtCari.putClientProperty("JTextField.placeholderText", "Cari judul, penulis, atau ISBN...");
        cmbFilterKategori.addItem("Semua Kategori");

        styleButton(btnCari, ACCENT_DARK, Color.WHITE);
        styleButton(btnTambah, ACCENT_PRIMARY, Color.WHITE);
        btnEdit.putClientProperty("JButton.buttonType", "roundRect");
        styleButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JPanel toolbarCard = new JPanel(new MigLayout(
            "insets 12 16, gap 10 0, fillx",
            "[grow, 220::][180!][][grow][][][]"
        ));
        toolbarCard.setBackground(BG_CARD);
        toolbarCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        toolbarCard.add(txtCari, "growx");
        toolbarCard.add(cmbFilterKategori, "growx");
        toolbarCard.add(btnCari);
        toolbarCard.add(new JLabel()); // spacer
        toolbarCard.add(btnTambah);
        toolbarCard.add(btnEdit);
        toolbarCard.add(btnHapus);

        // Table card
        configureTable();
        JScrollPane scroll = new JScrollPane(tableBuku);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BG_CARD);

        JPanel tableCard = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[grow]"));
        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(scroll, "grow");

        // Footer bar (status SwingWorker + paginasi)
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setForeground(TEXT_MUTED);

        lblPageInfo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPageInfo.setForeground(TEXT_PRIMARY);

        btnPrev.putClientProperty("JButton.buttonType", "roundRect");
        btnNext.putClientProperty("JButton.buttonType", "roundRect");
        btnPrev.setEnabled(false);
        btnNext.setEnabled(false);

        JPanel footerBar = new JPanel(new MigLayout("insets 0, gap 10 0, fillx", "[][grow][][][]"));
        footerBar.setOpaque(false);
        footerBar.add(progressBar, "w 120!, hidemode 3");
        footerBar.add(lblStatus, "growx");
        footerBar.add(btnPrev);
        footerBar.add(lblPageInfo, "gapleft 4, gapright 4");
        footerBar.add(btnNext);

        add(pageHead, "wrap");
        add(toolbarCard, "wrap");
        add(tableCard, "grow, wrap");
        add(footerBar);
    }

    private void configureTable() {
        tableBuku.setRowHeight(32);
        tableBuku.setShowGrid(false);
        tableBuku.setShowHorizontalLines(true);
        tableBuku.setGridColor(BORDER_SOFT);
        tableBuku.setFillsViewportHeight(true);
        tableBuku.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableBuku.getTableHeader().setReorderingAllowed(false);
        tableBuku.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableColumnModel cols = tableBuku.getColumnModel();
        cols.getColumn(0).setPreferredWidth(60);
        cols.getColumn(0).setMaxWidth(85);
        cols.getColumn(1).setPreferredWidth(130);
        cols.getColumn(2).setPreferredWidth(250);
        cols.getColumn(3).setPreferredWidth(160);
        cols.getColumn(4).setPreferredWidth(130);
        cols.getColumn(5).setPreferredWidth(70);
        cols.getColumn(5).setMaxWidth(85);
        cols.getColumn(6).setPreferredWidth(65);
        cols.getColumn(6).setMaxWidth(80);
        cols.getColumn(7).setPreferredWidth(85);
        cols.getColumn(7).setMaxWidth(100);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
    }

    public void setKategoriFilter(List<Kategori> kategoriList) {
        Object selected = cmbFilterKategori.getSelectedItem();
        Integer selectedId = (selected instanceof Kategori) ? ((Kategori) selected).getId() : null;

        cmbFilterKategori.removeAllItems();
        cmbFilterKategori.addItem("Semua Kategori");
        for (Kategori k : kategoriList) {
            cmbFilterKategori.addItem(k);
            if (selectedId != null && selectedId == k.getId()) {
                cmbFilterKategori.setSelectedItem(k);
            }
        }
    }

    public Integer getSelectedKategoriId() {
        Object selected = cmbFilterKategori.getSelectedItem();
        if (selected instanceof Kategori) {
            return ((Kategori) selected).getId();
        }
        return null;
    }

    public void setDataBuku(List<Buku> daftarBuku) {
        this.currentData = new ArrayList<>(daftarBuku);
        tableModel.setRowCount(0);
        for (Buku b : daftarBuku) {
            tableModel.addRow(new Object[]{
                b.getId(),
                b.getIsbn(),
                b.getJudul(),
                b.getPenulis(),
                b.getNamaKategori() != null ? b.getNamaKategori() : b.getIdKategori(),
                b.getTahunTerbit(),
                b.getStok(),
                b.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
        lblStatus.setText("Menampilkan " + daftarBuku.size() + " data buku.");
    }

    public Buku getBukuAt(int row) {
        if (row >= 0 && row < currentData.size()) {
            return currentData.get(row);
        }
        return null;
    }

    public void setPageInfo(int page, boolean hasMore) {
        lblPageInfo.setText("Halaman " + page);
        btnPrev.setEnabled(page > 1);
        btnNext.setEnabled(hasMore);
    }

    public void setLoading(boolean loading) {
        btnCari.setEnabled(!loading);
        btnTambah.setEnabled(!loading);
        btnEdit.setEnabled(!loading);
        btnHapus.setEnabled(!loading);
        cmbFilterKategori.setEnabled(!loading);
        if (loading) {
            btnPrev.setEnabled(false);
            btnNext.setEnabled(false);
            progressBar.setVisible(true);
            lblStatus.setText("Memuat data di background thread (SwingWorker)...");
        } else {
            progressBar.setVisible(false);
        }
    }

    public String getKeyword() {
        return txtCari.getText();
    }

    public JTextField getTxtCari() { return txtCari; }
    public JComboBox<Object> getCmbFilterKategori() { return cmbFilterKategori; }
    public JButton getBtnCari() { return btnCari; }
    public JButton getBtnTambah() { return btnTambah; }
    public JButton getBtnEdit() { return btnEdit; }
    public JButton getBtnHapus() { return btnHapus; }
    public JButton getBtnPrev() { return btnPrev; }
    public JButton getBtnNext() { return btnNext; }
    public JTable getTableBuku() { return tableBuku; }
}
