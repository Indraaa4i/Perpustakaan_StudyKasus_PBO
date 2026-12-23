package view.buku;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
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

    private static final int CONTROL_HEIGHT = 36;
    private static final int FOOTER_HEIGHT = 34;
    private static final int DEFAULT_PAGE_SIZE = 100;
    private static final int MIN_TABLE_WIDTH = 860;
    private static final int BP_TOOLBAR_WIDE = 830;
    private static final int BP_TOOLBAR_COMPACT = 540;
    private static final int BP_FOOTER_WIDE = 680;
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final MigLayout toolbarLayout = new MigLayout();
    private final JPanel toolbarCard = new JPanel(toolbarLayout);
    private final MigLayout footerLayout = new MigLayout();
    private final JPanel footerBar = new JPanel(footerLayout);

    private final JTextField txtCari = new JTextField();
    private final JComboBox<Object> cmbFilterKategori = new JComboBox<>();
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnTambah = new JButton("+ Tambah Buku");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnHapus = new JButton("Hapus");

    private final JProgressBar progressBar = new JProgressBar();
    private final JLabel lblStatus = new JLabel();
    private final JButton btnFirst = new JButton("<<");
    private final JButton btnPrev = new JButton("< Sebelumnya");
    private final JLabel lblPageInfo = new JLabel();
    private final JButton btnNext = new JButton("Berikutnya >");

    private final DefaultTableModel tableModel;
    private final JTable tableBuku;
    private JScrollPane scrollBuku;

    private List<Buku> currentData = new ArrayList<>();
    private int currentPage = 1;
    private boolean hasMorePages = false;
    private boolean hasLoadedData = false;
    private int toolbarMode = -1;
    private int footerMode = -1;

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
        setupEventHandler();
        loadInitializeData();
    }

    private void initializeUI() {
        setLayout(new MigLayout(
            "fill, wrap 1, insets 20 24 20 24, gap 0 14, hidemode 3",
            "[grow, fill, 0::]",
            "[][][grow, fill, 0::][]"
        ));
        setBackground(BG_CONTENT);

        // Header section sejajar dengan margin kiri-kanan 24px
        JPanel pageHead = new JPanel(new MigLayout("wrap 1, insets 0, gap 0 2, fillx", "[grow, fill]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Data Koleksi Buku");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Pencarian dan paginasi asynchronous (SwingWorker) untuk katalog buku skala besar");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle, "growx, wmin 0");
        pageHead.add(lblSub, "growx, wmin 0");

        // Toolbar / filter bar responsif dengan tinggi komponen seragam
        txtCari.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari judul, penulis, atau ISBN...");
        txtCari.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);

        stylePrimaryButton(btnCari, ACCENT_DARK, Color.WHITE);
        stylePrimaryButton(btnTambah, ACCENT_PRIMARY, Color.WHITE);
        styleSecondaryButton(btnEdit);
        stylePrimaryButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        toolbarCard.setBackground(BG_CARD);
        toolbarCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        toolbarCard.add(txtCari);
        toolbarCard.add(cmbFilterKategori);
        toolbarCard.add(btnCari);
        toolbarCard.add(btnTambah);
        toolbarCard.add(btnEdit);
        toolbarCard.add(btnHapus);
        applyToolbarMode(0);

        // Tabel koleksi buku di dalam JScrollPane responsif
        configureTable();
        scrollBuku = new JScrollPane(tableBuku);
        scrollBuku.setBorder(BorderFactory.createEmptyBorder());
        scrollBuku.getViewport().setBackground(BG_CARD);
        scrollBuku.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollBuku.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel tableCard = new JPanel(new MigLayout("fill, insets 0", "[grow, fill, 0::]", "[grow, fill, 0::]"));
        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(scrollBuku, "grow, push, wmin 0, hmin 120");

        // Footer bar responsif (loading indicator hidemode 3 + info rentang data + kontrol halaman)
        progressBar.setIndeterminate(true);

        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setForeground(TEXT_MUTED);

        lblPageInfo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPageInfo.setForeground(TEXT_PRIMARY);
        lblPageInfo.setHorizontalAlignment(SwingConstants.CENTER);
        lblPageInfo.setOpaque(true);
        lblPageInfo.setBackground(BG_CARD);
        lblPageInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));

        styleSecondaryButton(btnFirst);
        styleSecondaryButton(btnPrev);
        styleSecondaryButton(btnNext);
        btnFirst.setToolTipText("Kembali ke halaman pertama");
        btnPrev.setToolTipText("Halaman sebelumnya");
        btnNext.setToolTipText("Halaman berikutnya");

        footerBar.setOpaque(false);
        footerBar.add(progressBar);
        footerBar.add(lblStatus);
        footerBar.add(btnFirst);
        footerBar.add(btnPrev);
        footerBar.add(lblPageInfo);
        footerBar.add(btnNext);
        applyFooterMode(0);

        add(pageHead, "growx, wmin 0");
        add(toolbarCard, "growx, wmin 0");
        add(tableCard, "grow, push, wmin 0");
        add(footerBar, "growx, wmin 0");
    }

    private void setupEventHandler() {
        txtCari.registerKeyboardAction(
            e -> txtCari.setText(""),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_FOCUSED
        );

        btnFirst.addActionListener(e -> {
            if (currentPage > 1 && btnCari.isEnabled()) {
                btnCari.doClick();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveLayout();
            }
        });

        scrollBuku.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateTableResizeMode();
            }
        });
    }

    private void loadInitializeData() {
        cmbFilterKategori.removeAllItems();
        cmbFilterKategori.addItem("Semua Kategori");
        progressBar.setVisible(false);
        hasLoadedData = false;
        lblStatus.setText("Siap memuat data buku");
        setPageInfo(1, false);
    }

    public void setKategoriFilter(List<Kategori> kategoriList) {
        Object selected = cmbFilterKategori.getSelectedItem();
        Integer selectedId = (selected instanceof Kategori) ? ((Kategori) selected).getId() : null;

        cmbFilterKategori.removeAllItems();
        cmbFilterKategori.addItem("Semua Kategori");
        if (kategoriList != null) {
            for (Kategori k : kategoriList) {
                cmbFilterKategori.addItem(k);
                if (selectedId != null && selectedId == k.getId()) {
                    cmbFilterKategori.setSelectedItem(k);
                }
            }
        }
    }

    public void setDataBuku(List<Buku> daftarBuku) {
        List<Buku> safeList = (daftarBuku != null) ? daftarBuku : Collections.emptyList();
        this.currentData = new ArrayList<>(safeList);
        this.hasLoadedData = true;
        tableModel.setRowCount(0);
        for (Buku b : safeList) {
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
        updateRangeStatusText();
    }

    public Buku getBukuAt(int row) {
        if (row >= 0 && row < currentData.size()) {
            return currentData.get(row);
        }
        return null;
    }

    public void setPageInfo(int page, boolean hasMore) {
        this.currentPage = Math.max(1, page);
        this.hasMorePages = hasMore;
        lblPageInfo.setText("Halaman " + formatNumber(this.currentPage));
        btnFirst.setEnabled(this.currentPage > 1);
        btnPrev.setEnabled(this.currentPage > 1);
        btnNext.setEnabled(hasMore);
        if (hasLoadedData) {
            updateRangeStatusText();
        }
    }

    public void setLoading(boolean loading) {
        btnCari.setEnabled(!loading);
        btnTambah.setEnabled(!loading);
        btnEdit.setEnabled(!loading);
        btnHapus.setEnabled(!loading);
        cmbFilterKategori.setEnabled(!loading);
        if (loading) {
            btnFirst.setEnabled(false);
            btnPrev.setEnabled(false);
            btnNext.setEnabled(false);
            progressBar.setVisible(true);
            lblStatus.setText("Memuat data di background thread (SwingWorker)...");
        } else {
            progressBar.setVisible(false);
        }
        footerBar.revalidate();
        footerBar.repaint();
    }

    public Integer getSelectedKategoriId() {
        Object selected = cmbFilterKategori.getSelectedItem();
        if (selected instanceof Kategori) {
            return ((Kategori) selected).getId();
        }
        return null;
    }

    public void setStatusText(String status) {
        lblStatus.setText(status != null ? status : "");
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

    private void configureTable() {
        tableBuku.setRowHeight(34);
        tableBuku.setShowGrid(false);
        tableBuku.setShowHorizontalLines(true);
        tableBuku.setGridColor(BORDER_SOFT);
        tableBuku.setFillsViewportHeight(true);
        tableBuku.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableBuku.setAutoCreateRowSorter(false);
        tableBuku.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tableBuku.getTableHeader().setReorderingAllowed(false);
        tableBuku.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableCellRenderer baseHeaderRenderer = tableBuku.getTableHeader().getDefaultRenderer();
        tableBuku.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
            Component comp = baseHeaderRenderer.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );
            if (comp instanceof JLabel) {
                JLabel lbl = (JLabel) comp;
                boolean centered = (column == 0 || column == 5 || column == 6 || column == 7);
                lbl.setHorizontalAlignment(centered ? SwingConstants.CENTER : SwingConstants.LEFT);
            }
            return comp;
        });

        DefaultTableCellRenderer centerRenderer = createCellRenderer(SwingConstants.CENTER);
        DefaultTableCellRenderer leftRenderer = createCellRenderer(SwingConstants.LEFT);

        TableColumnModel cols = tableBuku.getColumnModel();
        configureColumn(cols.getColumn(0), 56, 68, 95, centerRenderer);
        configureColumn(cols.getColumn(1), 120, 140, 200, leftRenderer);
        configureColumn(cols.getColumn(2), 210, 290, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(3), 140, 180, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(4), 120, 145, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(5), 66, 76, 95, centerRenderer);
        configureColumn(cols.getColumn(6), 60, 70, 90, centerRenderer);
        configureColumn(cols.getColumn(7), 82, 92, 115, centerRenderer);
    }

    private void configureColumn(
            TableColumn col, int minWidth, int prefWidth, int maxWidth, TableCellRenderer renderer) {
        col.setMinWidth(minWidth);
        col.setPreferredWidth(prefWidth);
        if (maxWidth < Integer.MAX_VALUE) {
            col.setMaxWidth(maxWidth);
        }
        col.setCellRenderer(renderer);
    }

    private DefaultTableCellRenderer createCellRenderer(int horizontalAlignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                setHorizontalAlignment(horizontalAlignment);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                String text = (value != null) ? value.toString().trim() : "";
                setToolTipText(text.isEmpty() ? null : text);
                return comp;
            }
        };
    }

    private void stylePrimaryButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(0, 14, 0, 14));
    }

    private void styleSecondaryButton(JButton btn) {
        btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(0, 12, 0, 12));
    }

    private void updateResponsiveLayout() {
        int width = getWidth();
        if (width <= 0) {
            return;
        }

        int nextToolbarMode;
        if (width >= BP_TOOLBAR_WIDE) {
            nextToolbarMode = 0;
        } else if (width >= BP_TOOLBAR_COMPACT) {
            nextToolbarMode = 1;
        } else {
            nextToolbarMode = 2;
        }

        int nextFooterMode = (width >= BP_FOOTER_WIDE) ? 0 : 1;

        boolean changed = false;
        if (nextToolbarMode != toolbarMode) {
            applyToolbarMode(nextToolbarMode);
            changed = true;
        }
        if (nextFooterMode != footerMode) {
            applyFooterMode(nextFooterMode);
            changed = true;
        }

        if (changed) {
            toolbarCard.invalidate();
            footerBar.invalidate();
            invalidate();
            revalidate();
            repaint();
        }
    }

    private void applyToolbarMode(int mode) {
        this.toolbarMode = mode;
        String hSpec = "h " + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ", aligny center";

        if (mode == 0) {
            toolbarLayout.setLayoutConstraints("insets 12 16, gap 10 8, fillx, hidemode 3");
            toolbarLayout.setColumnConstraints(
                "[grow, 160::][150:190:230][pref!]24:push[pref!][pref!][pref!]"
            );
            toolbarLayout.setComponentConstraints(txtCari, hSpec + ", growx, wmin 160, shrinkprio 200");
            toolbarLayout.setComponentConstraints(cmbFilterKategori, hSpec + ", growx, wmin 150, shrinkprio 150");
            toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 78, grow 0, shrink 0");
            toolbarLayout.setComponentConstraints(btnTambah, hSpec + ", wmin 134, grow 0, shrink 0");
            toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 74, grow 0, shrink 0");
            toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 80, grow 0, shrink 0");
        } else if (mode == 1) {
            toolbarLayout.setLayoutConstraints("insets 12 16, gap 10 10, fillx, hidemode 3");
            toolbarLayout.setColumnConstraints("[grow, 120::][140:180:220][pref!]");
            toolbarLayout.setComponentConstraints(txtCari, hSpec + ", growx, wmin 120, shrinkprio 200");
            toolbarLayout.setComponentConstraints(cmbFilterKategori, hSpec + ", growx, wmin 140, shrinkprio 150");
            toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 78, grow 0, shrink 0, wrap");
            toolbarLayout.setComponentConstraints(
                btnTambah, "span 3, split 3, alignx right, " + hSpec + ", wmin 134, grow 0, shrink 0"
            );
            toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 74, grow 0, shrink 0");
            toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 80, grow 0, shrink 0");
        } else {
            toolbarLayout.setLayoutConstraints("insets 12 16, gap 8 8, fillx, hidemode 3");
            toolbarLayout.setColumnConstraints("[grow, 0::][pref!]");
            toolbarLayout.setComponentConstraints(txtCari, "span 2, growx, " + hSpec + ", wmin 80, wrap");
            toolbarLayout.setComponentConstraints(cmbFilterKategori, "growx, " + hSpec + ", wmin 80");
            toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 76, grow 0, shrink 0, wrap");
            toolbarLayout.setComponentConstraints(
                btnTambah, "span 2, split 3, alignx right, " + hSpec + ", wmin 122, grow 0, shrink 0"
            );
            toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 66, grow 0, shrink 0");
            toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 72, grow 0, shrink 0");
        }
        toolbarCard.revalidate();
        toolbarCard.repaint();
    }

    private void applyFooterMode(int mode) {
        this.footerMode = mode;
        String hFoot = "h " + FOOTER_HEIGHT + ":" + FOOTER_HEIGHT + ":" + FOOTER_HEIGHT + ", aligny center";

        if (mode == 0) {
            footerLayout.setLayoutConstraints("insets 2 0 0 0, gap 8 6, fillx, hidemode 3");
            footerLayout.setColumnConstraints("[grow, 0::]16:push[pref!][pref!][pref!][pref!]");
            footerLayout.setComponentConstraints(progressBar, "cell 0 0, w 100!, h 8!, aligny center");
            footerLayout.setComponentConstraints(lblStatus, "cell 0 0, growx, wmin 0, aligny center");
            footerLayout.setComponentConstraints(btnFirst, "cell 1 0, " + hFoot + ", wmin 42, grow 0, shrink 0");
            footerLayout.setComponentConstraints(btnPrev, "cell 2 0, " + hFoot + ", wmin 110, grow 0, shrink 0");
            footerLayout.setComponentConstraints(lblPageInfo, "cell 3 0, " + hFoot + ", wmin 96, grow 0, shrink 0");
            footerLayout.setComponentConstraints(btnNext, "cell 4 0, " + hFoot + ", wmin 110, grow 0, shrink 0");
        } else {
            footerLayout.setLayoutConstraints("insets 2 0 0 0, gap 8 8, fillx, hidemode 3");
            footerLayout.setColumnConstraints("[grow, 0::]");
            footerLayout.setComponentConstraints(progressBar, "cell 0 0, w 90!, h 8!, aligny center");
            footerLayout.setComponentConstraints(lblStatus, "cell 0 0, growx, wmin 0, aligny center");
            footerLayout.setComponentConstraints(
                btnFirst, "cell 0 1, alignx right, " + hFoot + ", wmin 38, grow 0, shrink 0"
            );
            footerLayout.setComponentConstraints(btnPrev, "cell 0 1, " + hFoot + ", wmin 100, grow 0, shrink 0");
            footerLayout.setComponentConstraints(lblPageInfo, "cell 0 1, " + hFoot + ", wmin 88, grow 0, shrink 0");
            footerLayout.setComponentConstraints(btnNext, "cell 0 1, " + hFoot + ", wmin 100, grow 0, shrink 0");
        }
        footerBar.revalidate();
        footerBar.repaint();
    }

    private void updateTableResizeMode() {
        if (scrollBuku == null) {
            return;
        }
        int viewportWidth = scrollBuku.getViewport().getWidth();
        if (viewportWidth <= 0) {
            return;
        }
        int targetMode = (viewportWidth < MIN_TABLE_WIDTH)
            ? JTable.AUTO_RESIZE_OFF
            : JTable.AUTO_RESIZE_ALL_COLUMNS;
        if (tableBuku.getAutoResizeMode() != targetMode) {
            tableBuku.setAutoResizeMode(targetMode);
        }
    }

    private void updateRangeStatusText() {
        if (currentData.isEmpty()) {
            if (currentPage <= 1) {
                lblStatus.setText("Menampilkan 0 data buku");
            } else {
                lblStatus.setText("Tidak ada data buku pada halaman " + formatNumber(currentPage));
            }
            return;
        }

        int pageSize = Math.max(DEFAULT_PAGE_SIZE, currentData.size());
        int start = (currentPage - 1) * pageSize + 1;
        int end = start + currentData.size() - 1;
        if (!hasMorePages) {
            lblStatus.setText(
                "Menampilkan " + formatNumber(start) + "–" + formatNumber(end)
                + " dari " + formatNumber(end) + " data buku"
            );
        } else {
            lblStatus.setText(
                "Menampilkan " + formatNumber(start) + "–" + formatNumber(end)
                + " data buku (Halaman " + formatNumber(currentPage) + ")"
            );
        }
    }

    private String formatNumber(int value) {
        return NumberFormat.getIntegerInstance(LOCALE_ID).format(value);
    }
}
