package view.buku;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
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
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import model.Buku;
import model.Kategori;
import net.miginfocom.swing.MigLayout;

public class BukuPanel extends JPanel {

    /**
     * 6 Breakpoint responsivitas UI dinamis (berdasarkan lebar jendela / viewport):
     * 1. COMPACT       (<= 576px)
     * 2. SMALL         (577px - 767px)
     * 3. MEDIUM        (768px - 991px)
     * 4. DESKTOP       (992px - 1199px)
     * 5. DESKTOP_WIDE  (1200px - 1399px)
     * 6. DESKTOP_LARGE (>= 1400px)
     */
    public enum Breakpoint {
        COMPACT,        // <= 576px
        SMALL,          // 577 - 767px
        MEDIUM,         // 768 - 991px
        DESKTOP,        // 992 - 1199px
        DESKTOP_WIDE,   // 1200 - 1399px
        DESKTOP_LARGE;  // >= 1400px

        public static Breakpoint fromWidth(int width) {
            if (width <= BP_COMPACT_MAX) {
                return COMPACT;
            }
            if (width < BP_MEDIUM_MIN) {
                return SMALL;
            }
            if (width < BP_DESKTOP_MIN) {
                return MEDIUM;
            }
            if (width < BP_DESKTOP_WIDE_MIN) {
                return DESKTOP;
            }
            if (width < BP_DESKTOP_LARGE_MIN) {
                return DESKTOP_WIDE;
            }
            return DESKTOP_LARGE;
        }
    }

    public static final int BP_COMPACT_MAX = 576;
    public static final int BP_MEDIUM_MIN = 768;
    public static final int BP_DESKTOP_MIN = 992;
    public static final int BP_DESKTOP_WIDE_MIN = 1200;
    public static final int BP_DESKTOP_LARGE_MIN = 1400;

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
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final MigLayout rootLayout = new MigLayout(
        "fill, wrap 1, insets 20 24 20 24, gap 0 14, hidemode 3",
        "[grow, fill, 0::]",
        "[][][grow, fill, 0::][]"
    );
    private final JPanel pageHead = new JPanel(
        new MigLayout("wrap 1, insets 0, gap 0 2, fillx, hidemode 3", "[grow, fill, 0::]", "[][]")
    );
    private final JLabel lblTitle = new JLabel("Data Koleksi Buku");
    private final JLabel lblSub = new JLabel(
        "Pencarian dan paginasi asynchronous (SwingWorker) untuk katalog buku skala besar"
    );

    private final MigLayout toolbarLayout = new MigLayout();
    private final JPanel toolbarCard = new JPanel(toolbarLayout);
    private final JPanel tableCard = new JPanel(
        new MigLayout("fill, insets 0, hidemode 3", "[grow, fill, 0::]", "[grow, fill, 0::]")
    );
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
    private Breakpoint activeBreakpoint = null;
    private Window observedWindow = null;

    private final ComponentAdapter windowResizeHandler = new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
            updateResponsiveLayout();
        }
    };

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
        setLayout(rootLayout);
        setBackground(BG_CONTENT);

        // Header section dengan hidemode 3 agar subtitle dapat disembunyikan saat Compact (<= 576px)
        pageHead.setOpaque(false);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle, "growx, wmin 0, shrinkprio 100");
        pageHead.add(lblSub, "growx, wmin 0, shrinkprio 200");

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

        // Tabel koleksi buku di dalam JScrollPane responsif
        configureTable();
        scrollBuku = new JScrollPane(tableBuku);
        scrollBuku.setBorder(BorderFactory.createEmptyBorder());
        scrollBuku.getViewport().setBackground(BG_CARD);
        scrollBuku.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollBuku.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(scrollBuku, "grow, push, wmin 0, hmin 120");

        // Footer bar responsif (progress indicator hidemode 3 + info rentang data + kontrol paginasi)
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

        add(pageHead, "growx, wmin 0");
        add(toolbarCard, "growx, wmin 0");
        add(tableCard, "grow, push, wmin 0");
        add(footerBar, "growx, wmin 0");

        applyBreakpointLayout(Breakpoint.DESKTOP_WIDE);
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

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.PARENT_CHANGED) != 0) {
                bindWindowResizeListener();
                SwingUtilities.invokeLater(this::updateResponsiveLayout);
            }
        });

        scrollBuku.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateTableResizeMode();
            }
        });
    }

    private void bindWindowResizeListener() {
        Window nextWindow = SwingUtilities.getWindowAncestor(this);
        if (observedWindow == nextWindow) {
            return;
        }
        if (observedWindow != null) {
            observedWindow.removeComponentListener(windowResizeHandler);
        }
        observedWindow = nextWindow;
        if (observedWindow != null) {
            observedWindow.addComponentListener(windowResizeHandler);
        }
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
        updatePaginationLabels(activeBreakpoint != null ? activeBreakpoint : Breakpoint.DESKTOP_WIDE);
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
        String safe = status != null ? status : "";
        lblStatus.setText(safe);
        lblStatus.setToolTipText(safe.isEmpty() ? null : safe);
    }

    public String getKeyword() {
        return txtCari.getText();
    }

    public Breakpoint getActiveBreakpoint() {
        return activeBreakpoint;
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
        configureColumn(cols.getColumn(0), 54, 68, 95, centerRenderer);
        configureColumn(cols.getColumn(1), 115, 140, 220, leftRenderer);
        configureColumn(cols.getColumn(2), 200, 300, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(3), 135, 180, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(4), 120, 150, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(5), 64, 76, 95, centerRenderer);
        configureColumn(cols.getColumn(6), 58, 70, 90, centerRenderer);
        configureColumn(cols.getColumn(7), 80, 92, 115, centerRenderer);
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

    private int resolveResponsiveWidth() {
        int panelW = getWidth();
        if (panelW <= 0) {
            return 0;
        }
        Window win = SwingUtilities.getWindowAncestor(this);
        if (win != null && win.getWidth() > 0) {
            // Memperhitungkan lebar aktual panel sekaligus batas lebar jendela utama (6 breakpoint)
            return Math.min(win.getWidth(), panelW + 240);
        }
        return panelW;
    }

    private void updateResponsiveLayout() {
        int panelWidth = getWidth();
        if (panelWidth <= 0) {
            return;
        }
        // Gunakan lebar efektif panel apabila panel sangat sempit (misal split view),
        // atau lebar jendela untuk pemetaan 6 breakpoint Compact (<=576) s.d. Desktop Large (>=1400).
        int effectiveWidth = (panelWidth <= BP_COMPACT_MAX)
                ? panelWidth
                : resolveResponsiveWidth();
        Breakpoint next = Breakpoint.fromWidth(effectiveWidth);

        if (next != activeBreakpoint) {
            applyBreakpointLayout(next);
            pageHead.revalidate();
            toolbarCard.revalidate();
            tableCard.revalidate();
            footerBar.revalidate();
            revalidate();
            repaint();
        }
        updateTableResizeMode();
    }

    private void applyBreakpointLayout(Breakpoint bp) {
        this.activeBreakpoint = bp;

        // 1. Root padding, kepadatan baris tabel, dan visibilitas subjudul (hidemode 3)
        switch (bp) {
            case COMPACT:
                rootLayout.setLayoutConstraints("fill, wrap 1, insets 12 12 12 12, gap 0 10, hidemode 3");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
                lblSub.setVisible(false);
                tableBuku.setRowHeight(30);
                btnTambah.setText("+ Tambah");
                break;
            case SMALL:
                rootLayout.setLayoutConstraints("fill, wrap 1, insets 14 16 14 16, gap 0 10, hidemode 3");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
                lblSub.setVisible(true);
                tableBuku.setRowHeight(32);
                btnTambah.setText("+ Tambah Buku");
                break;
            case MEDIUM:
                rootLayout.setLayoutConstraints("fill, wrap 1, insets 16 20 16 20, gap 0 12, hidemode 3");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblSub.setVisible(true);
                tableBuku.setRowHeight(33);
                btnTambah.setText("+ Tambah Buku");
                break;
            case DESKTOP:
                rootLayout.setLayoutConstraints("fill, wrap 1, insets 18 22 18 22, gap 0 12, hidemode 3");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblSub.setVisible(true);
                tableBuku.setRowHeight(34);
                btnTambah.setText("+ Tambah Buku");
                break;
            case DESKTOP_WIDE:
                rootLayout.setLayoutConstraints("fill, wrap 1, insets 20 24 20 24, gap 0 14, hidemode 3");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblSub.setVisible(true);
                tableBuku.setRowHeight(34);
                btnTambah.setText("+ Tambah Buku");
                break;
            case DESKTOP_LARGE:
            default:
                rootLayout.setLayoutConstraints("fill, wrap 1, insets 24 32 24 32, gap 0 16, hidemode 3");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
                lblSub.setVisible(true);
                tableBuku.setRowHeight(36);
                btnTambah.setText("+ Tambah Buku");
                break;
        }

        // 2. Toolbar MigLayout per breakpoint
        applyToolbarBreakpoint(bp);

        // 3. Footer / paginasi MigLayout per breakpoint
        applyFooterBreakpoint(bp);
        updatePaginationLabels(bp);
    }

    private void applyToolbarBreakpoint(Breakpoint bp) {
        String hSpec = "h " + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ", aligny center";

        switch (bp) {
            case DESKTOP_LARGE:
                // >= 1400px: 1 baris lega dengan input pencarian & dropdown ekstra lebar
                toolbarLayout.setLayoutConstraints("insets 14 20, gap 12 8, fillx, hidemode 3");
                toolbarLayout.setColumnConstraints(
                    "[grow, fill, 260::][200:240:280, fill][pref!]32:push[pref!][pref!][pref!]"
                );
                toolbarLayout.setRowConstraints("[center]");
                toolbarLayout.setComponentConstraints(txtCari, hSpec + ", growx, wmin 220, shrinkprio 200");
                toolbarLayout.setComponentConstraints(cmbFilterKategori, hSpec + ", growx, wmin 180, shrinkprio 150");
                toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 86, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnTambah, hSpec + ", wmin 142, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 80, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 86, grow 0, shrink 0");
                break;

            case DESKTOP_WIDE:
                // 1200 - 1399px: 1 baris proporsional standar desktop
                toolbarLayout.setLayoutConstraints("insets 12 16, gap 10 8, fillx, hidemode 3");
                toolbarLayout.setColumnConstraints(
                    "[grow, fill, 180::][165:200:240, fill][pref!]24:push[pref!][pref!][pref!]"
                );
                toolbarLayout.setRowConstraints("[center]");
                toolbarLayout.setComponentConstraints(txtCari, hSpec + ", growx, wmin 160, shrinkprio 200");
                toolbarLayout.setComponentConstraints(cmbFilterKategori, hSpec + ", growx, wmin 155, shrinkprio 150");
                toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 78, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnTambah, hSpec + ", wmin 134, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 74, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 80, grow 0, shrink 0");
                break;

            case DESKTOP:
                // 992 - 1199px: 1 baris kompak dengan shrinkprio bertingkat agar tidak berpotongan
                toolbarLayout.setLayoutConstraints("insets 10 14, gap 8 8, fillx, hidemode 3");
                toolbarLayout.setColumnConstraints(
                    "[grow, fill, 130::][135:165:200, fill][pref!]12:push[pref!][pref!][pref!]"
                );
                toolbarLayout.setRowConstraints("[center]");
                toolbarLayout.setComponentConstraints(txtCari, hSpec + ", growx, wmin 120, shrinkprio 200");
                toolbarLayout.setComponentConstraints(cmbFilterKategori, hSpec + ", growx, wmin 130, shrinkprio 160");
                toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 72, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnTambah, hSpec + ", wmin 124, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 68, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 74, grow 0, shrink 0");
                break;

            case MEDIUM:
                // 768 - 991px: 2 baris (Baris 1: Pencarian + Filter + Cari; Baris 2: Tombol CRUD rata kanan)
                toolbarLayout.setLayoutConstraints("insets 12 14, gap 10 10, fillx, hidemode 3");
                toolbarLayout.setColumnConstraints("[grow, fill, 140::][140:180:220, fill][pref!]");
                toolbarLayout.setRowConstraints("[center][center]");
                toolbarLayout.setComponentConstraints(txtCari, hSpec + ", growx, wmin 120, shrinkprio 200");
                toolbarLayout.setComponentConstraints(cmbFilterKategori, hSpec + ", growx, wmin 130, shrinkprio 150");
                toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 78, grow 0, shrink 0, wrap");
                toolbarLayout.setComponentConstraints(
                    btnTambah, "span 3, split 3, alignx right, " + hSpec + ", wmin 130, grow 0, shrink 0"
                );
                toolbarLayout.setComponentConstraints(btnEdit, hSpec + ", wmin 74, grow 0, shrink 0");
                toolbarLayout.setComponentConstraints(btnHapus, hSpec + ", wmin 80, grow 0, shrink 0");
                break;

            case SMALL:
                // 577 - 767px: 3 baris terstruktur, aksi CRUD merata (growx) agar mudah diklik tanpa terpotong
                toolbarLayout.setLayoutConstraints("insets 10 12, gap 8 8, fillx, hidemode 3");
                toolbarLayout.setColumnConstraints("[grow, fill, 0::][pref!]");
                toolbarLayout.setRowConstraints("[center][center][center]");
                toolbarLayout.setComponentConstraints(txtCari, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", wrap");
                toolbarLayout.setComponentConstraints(cmbFilterKategori, "growx, wmin 0, shrinkprio 150, " + hSpec);
                toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 76, grow 0, shrink 0, wrap");
                toolbarLayout.setComponentConstraints(
                    btnTambah, "span 2, split 3, growx, wmin 96, " + hSpec
                );
                toolbarLayout.setComponentConstraints(btnEdit, "growx, wmin 64, " + hSpec);
                toolbarLayout.setComponentConstraints(btnHapus, "growx, wmin 70, " + hSpec);
                break;

            case COMPACT:
            default:
                // <= 576px: Mode Compact penuh (tiap grup kontrol menumpuk vertikal dengan lebar penuh)
                toolbarLayout.setLayoutConstraints("insets 10 10, gap 6 6, fillx, hidemode 3");
                toolbarLayout.setColumnConstraints("[grow, fill, 0::][pref!]");
                toolbarLayout.setRowConstraints("[center][center][center]");
                toolbarLayout.setComponentConstraints(txtCari, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", wrap");
                toolbarLayout.setComponentConstraints(cmbFilterKategori, "growx, wmin 0, shrinkprio 180, " + hSpec);
                toolbarLayout.setComponentConstraints(btnCari, hSpec + ", wmin 68, grow 0, shrink 0, wrap");
                toolbarLayout.setComponentConstraints(
                    btnTambah, "span 2, split 3, growx, wmin 72, shrinkprio 120, " + hSpec
                );
                toolbarLayout.setComponentConstraints(btnEdit, "growx, wmin 56, shrinkprio 120, " + hSpec);
                toolbarLayout.setComponentConstraints(btnHapus, "growx, wmin 62, shrinkprio 120, " + hSpec);
                break;
        }
    }

    private void applyFooterBreakpoint(Breakpoint bp) {
        String hFoot = "h " + FOOTER_HEIGHT + ":" + FOOTER_HEIGHT + ":" + FOOTER_HEIGHT + ", aligny center";

        switch (bp) {
            case DESKTOP_LARGE:
            case DESKTOP_WIDE:
            case DESKTOP:
                // >= 992px: 1 baris (Status + Progress di kiri, navigasi halaman di kanan)
                footerLayout.setLayoutConstraints("insets 2 0 0 0, gap 8 6, fillx, hidemode 3");
                footerLayout.setColumnConstraints("[grow, fill, 0::]16:push[pref!][pref!][pref!][pref!]");
                footerLayout.setRowConstraints("[center]");
                footerLayout.setComponentConstraints(progressBar, "cell 0 0, split 2, w 100!, h 8!, aligny center, shrink 0");
                footerLayout.setComponentConstraints(lblStatus, "cell 0 0, growx, wmin 0, shrinkprio 200, aligny center");
                footerLayout.setComponentConstraints(btnFirst, "cell 1 0, " + hFoot + ", wmin 42, grow 0, shrink 0");
                footerLayout.setComponentConstraints(btnPrev, "cell 2 0, " + hFoot + ", wmin 110, grow 0, shrink 0");
                footerLayout.setComponentConstraints(lblPageInfo, "cell 3 0, " + hFoot + ", wmin 96, grow 0, shrink 0");
                footerLayout.setComponentConstraints(btnNext, "cell 4 0, " + hFoot + ", wmin 110, grow 0, shrink 0");
                break;

            case MEDIUM:
            case SMALL:
                // 577 - 991px: 2 baris (Baris 1: Status penuh; Baris 2: Navigasi rata kanan)
                footerLayout.setLayoutConstraints("insets 2 0 0 0, gap 8 8, fillx, hidemode 3");
                footerLayout.setColumnConstraints("[grow, fill, 0::]");
                footerLayout.setRowConstraints("[center][center]");
                footerLayout.setComponentConstraints(progressBar, "cell 0 0, split 2, w 90!, h 8!, aligny center, shrink 0");
                footerLayout.setComponentConstraints(lblStatus, "cell 0 0, growx, wmin 0, shrinkprio 200, aligny center");
                footerLayout.setComponentConstraints(
                    btnFirst, "cell 0 1, split 4, alignx right, " + hFoot + ", wmin 38, grow 0, shrink 0"
                );
                footerLayout.setComponentConstraints(btnPrev, "cell 0 1, " + hFoot + ", wmin 96, grow 0, shrink 0");
                footerLayout.setComponentConstraints(lblPageInfo, "cell 0 1, " + hFoot + ", wmin 86, grow 0, shrink 0");
                footerLayout.setComponentConstraints(btnNext, "cell 0 1, " + hFoot + ", wmin 96, grow 0, shrink 0");
                break;

            case COMPACT:
            default:
                // <= 576px: Navigasi memakai label ringkas dan mengisi lebar baris secara fleksibel tanpa overflow
                footerLayout.setLayoutConstraints("insets 2 0 0 0, gap 6 6, fillx, hidemode 3");
                footerLayout.setColumnConstraints("[grow, fill, 0::]");
                footerLayout.setRowConstraints("[center][center]");
                footerLayout.setComponentConstraints(progressBar, "cell 0 0, split 2, w 72!, h 8!, aligny center, shrink 0");
                footerLayout.setComponentConstraints(lblStatus, "cell 0 0, growx, wmin 0, shrinkprio 200, aligny center");
                footerLayout.setComponentConstraints(
                    btnFirst, "cell 0 1, split 4, " + hFoot + ", wmin 36, grow 0, shrink 0"
                );
                footerLayout.setComponentConstraints(btnPrev, "cell 0 1, " + hFoot + ", growx, wmin 52, shrinkprio 120");
                footerLayout.setComponentConstraints(lblPageInfo, "cell 0 1, " + hFoot + ", growx, wmin 64, shrinkprio 100");
                footerLayout.setComponentConstraints(btnNext, "cell 0 1, " + hFoot + ", growx, wmin 52, shrinkprio 120");
                break;
        }
    }

    private void updatePaginationLabels(Breakpoint bp) {
        if (bp == Breakpoint.COMPACT) {
            btnPrev.setText("< Sblm");
            btnNext.setText("Brkt >");
            lblPageInfo.setText("Hal. " + formatNumber(this.currentPage));
        } else {
            btnPrev.setText("< Sebelumnya");
            btnNext.setText("Berikutnya >");
            lblPageInfo.setText("Halaman " + formatNumber(this.currentPage));
        }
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
            tableBuku.revalidate();
            tableBuku.repaint();
        }
    }

    private void updateRangeStatusText() {
        if (currentData.isEmpty()) {
            if (currentPage <= 1) {
                setStatusText("Menampilkan 0 data buku");
            } else {
                setStatusText("Tidak ada data buku pada halaman " + formatNumber(currentPage));
            }
            return;
        }

        int pageSize = Math.max(DEFAULT_PAGE_SIZE, currentData.size());
        int start = (currentPage - 1) * pageSize + 1;
        int end = start + currentData.size() - 1;
        if (!hasMorePages) {
            setStatusText(
                "Menampilkan " + formatNumber(start) + "–" + formatNumber(end)
                + " dari " + formatNumber(end) + " data buku"
            );
        } else {
            setStatusText(
                "Menampilkan " + formatNumber(start) + "–" + formatNumber(end)
                + " data buku (Halaman " + formatNumber(currentPage) + ")"
            );
        }
    }

    private String formatNumber(int value) {
        return NumberFormat.getIntegerInstance(LOCALE_ID).format(value);
    }
}
