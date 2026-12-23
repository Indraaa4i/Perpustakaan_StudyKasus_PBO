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
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import model.Kategori;
import net.miginfocom.swing.MigLayout;
import view.buku.BukuPanel.Breakpoint;

public class KategoriPanel extends JPanel {

    private static final Color BG_CONTENT = new Color(0xF1F5F9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);
    private static final Color ACCENT_DANGER = new Color(0xDC2626);

    private static final int CONTROL_HEIGHT = 36;
    private static final int MIN_TABLE_WIDTH = 480;

    private final MigLayout mainLayout = new MigLayout();
    private final JPanel pageHead = new JPanel();
    private final MigLayout formLayout = new MigLayout();
    private final JPanel formCard = new JPanel(formLayout);
    private final MigLayout formActionsLayout = new MigLayout();
    private final JPanel formActions = new JPanel(formActionsLayout);
    private final MigLayout tableCardLayout = new MigLayout();
    private final JPanel tableCard = new JPanel(tableCardLayout);

    private final JLabel lblTitle = new JLabel("Kategori Koleksi");
    private final JLabel lblSub = new JLabel("Kelola kode kategori, nama kategori, dan lokasi rak penyimpanan buku");
    private final JLabel lblKode = createFieldLabel("Kode Kategori");
    private final JLabel lblNama = createFieldLabel("Nama Kategori");
    private final JLabel lblRak = createFieldLabel("Lokasi Rak");
    private final JLabel lblTableTitle = new JLabel("Daftar Kategori");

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
    private JScrollPane scrollKategori;

    private int selectedId = 0;
    private Breakpoint activeBreakpoint = null;
    private Window observedWindow = null;

    private final ComponentAdapter windowResizeHandler = new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
            updateResponsiveLayout();
        }
    };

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
        setLayout(mainLayout);
        setBackground(BG_CONTENT);

        // Header section dengan hidemode 3 agar subjudul tidak makan ruang di layar Compact (<= 576px)
        pageHead.setLayout(new MigLayout("wrap 1, insets 0, gap 0 2, fillx, hidemode 3", "[grow, fill, 0::]", "[][]"));
        pageHead.setOpaque(false);

        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle, "growx, wmin 0, shrinkprio 100");
        pageHead.add(lblSub, "growx, wmin 0, shrinkprio 200");

        // Form Card responsif
        configureTextField(txtKode, "Misal: KTG-01");
        configureTextField(txtNama, "Misal: Teknologi Informasi");
        configureTextField(txtRak, "Misal: Rak A-02");

        stylePrimaryButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        styleSecondaryButton(btnReset);

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        formCard.add(lblFormTitle);
        formCard.add(lblKode);
        formCard.add(txtKode);
        formCard.add(lblNama);
        formCard.add(txtNama);
        formCard.add(lblRak);
        formCard.add(txtRak);

        formActions.setOpaque(false);
        formActions.add(btnSimpan);
        formActions.add(btnReset);
        formCard.add(formActions);

        // Table Card responsif
        configureTable();
        stylePrimaryButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);

        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);

        scrollKategori = new JScrollPane(tableKategori);
        scrollKategori.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scrollKategori.getViewport().setBackground(BG_CARD);
        scrollKategori.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollKategori.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(lblTableTitle);
        tableCard.add(lblCount);
        tableCard.add(btnHapus);
        tableCard.add(scrollKategori);

        add(pageHead);
        add(formCard);
        add(tableCard);

        applyBreakpointLayout(Breakpoint.DESKTOP_WIDE);
    }

    private void setupEventHandler() {
        txtKode.addActionListener(e -> txtNama.requestFocusInWindow());
        txtNama.addActionListener(e -> txtRak.requestFocusInWindow());
        txtRak.addActionListener(e -> btnSimpan.doClick());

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

        scrollKategori.getViewport().addComponentListener(new ComponentAdapter() {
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
        clearForm();
        lblCount.setText("(0 kategori)");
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
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }
        selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        txtKode.setText(toSafeString(tableModel.getValueAt(row, 1)));
        txtNama.setText(toSafeString(tableModel.getValueAt(row, 2)));
        txtRak.setText(toSafeString(tableModel.getValueAt(row, 3)));
        lblFormTitle.setText("Edit Kategori #" + selectedId);
        btnSimpan.setText(activeBreakpoint == Breakpoint.COMPACT ? "Perbarui" : "Perbarui Kategori");
    }

    public Kategori getFormKategori() {
        Kategori k = new Kategori();
        k.setId(selectedId);
        k.setKodeKategori(txtKode.getText().trim());
        k.setNamaKategori(txtNama.getText().trim());
        k.setRakLokasi(txtRak.getText().trim());
        return k;
    }

    public void clearForm() {
        selectedId = 0;
        txtKode.setText("");
        txtNama.setText("");
        txtRak.setText("");
        tableKategori.clearSelection();
        lblFormTitle.setText("Tambah Kategori");
        btnSimpan.setText(activeBreakpoint == Breakpoint.COMPACT ? "Simpan" : "Simpan Kategori");
    }

    public int getSelectedId() {
        return selectedId;
    }

    public Breakpoint getActiveBreakpoint() {
        return activeBreakpoint;
    }

    public JButton getBtnSimpan() { return btnSimpan; }
    public JButton getBtnReset() { return btnReset; }
    public JButton getBtnHapus() { return btnHapus; }
    public JTable getTableKategori() { return tableKategori; }

    private void configureTextField(JTextField field, String placeholder) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    }

    private static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void configureTable() {
        tableKategori.setRowHeight(34);
        tableKategori.setShowGrid(false);
        tableKategori.setShowHorizontalLines(true);
        tableKategori.setGridColor(BORDER_SOFT);
        tableKategori.setFillsViewportHeight(true);
        tableKategori.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableKategori.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tableKategori.getTableHeader().setReorderingAllowed(false);
        tableKategori.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableCellRenderer baseHeaderRenderer = tableKategori.getTableHeader().getDefaultRenderer();
        tableKategori.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
            Component comp = baseHeaderRenderer.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );
            if (comp instanceof JLabel) {
                JLabel lbl = (JLabel) comp;
                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
            }
            return comp;
        });

        DefaultTableCellRenderer centerRenderer = createCellRenderer(SwingConstants.CENTER);
        DefaultTableCellRenderer leftRenderer = createCellRenderer(SwingConstants.LEFT);

        TableColumnModel cols = tableKategori.getColumnModel();
        configureColumn(cols.getColumn(0), 54, 64, 85, centerRenderer);
        configureColumn(cols.getColumn(1), 105, 130, 180, leftRenderer);
        configureColumn(cols.getColumn(2), 180, 240, Integer.MAX_VALUE, leftRenderer);
        configureColumn(cols.getColumn(3), 115, 150, Integer.MAX_VALUE, leftRenderer);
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
            return Math.min(win.getWidth(), panelW + 240);
        }
        return panelW;
    }

    private void updateResponsiveLayout() {
        int panelWidth = getWidth();
        if (panelWidth <= 0) {
            return;
        }
        int effectiveWidth = (panelWidth <= BukuPanel.BP_COMPACT_MAX)
                ? panelWidth
                : resolveResponsiveWidth();
        Breakpoint next = Breakpoint.fromWidth(effectiveWidth);

        if (next != activeBreakpoint) {
            applyBreakpointLayout(next);
            pageHead.revalidate();
            formActions.revalidate();
            formCard.revalidate();
            tableCard.revalidate();
            revalidate();
            repaint();
        }
        updateTableResizeMode();
    }

    private void applyBreakpointLayout(Breakpoint bp) {
        this.activeBreakpoint = bp;
        String hSpec = "h " + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT;

        // 1. Struktur utama panel & proporsi kolom form vs tabel pada 6 breakpoint
        switch (bp) {
            case DESKTOP_LARGE:
                // >= 1400px: Split 2 kolom lega dengan padding ekstra
                mainLayout.setLayoutConstraints("fill, insets 24 32 24 32, gap 20 16, hidemode 3");
                mainLayout.setColumnConstraints("[320:350:390, fill][grow, fill, 0::]");
                mainLayout.setRowConstraints("[][grow, fill, 0::]");
                mainLayout.setComponentConstraints(pageHead, "span 2, growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(formCard, "aligny top, growx, wmin 280");
                mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
                lblSub.setVisible(true);
                tableKategori.setRowHeight(36);
                break;

            case DESKTOP_WIDE:
                // 1200 - 1399px: Split 2 kolom standar desktop
                mainLayout.setLayoutConstraints("fill, insets 20 24 20 24, gap 16 14, hidemode 3");
                mainLayout.setColumnConstraints("[290:320:350, fill][grow, fill, 0::]");
                mainLayout.setRowConstraints("[][grow, fill, 0::]");
                mainLayout.setComponentConstraints(pageHead, "span 2, growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(formCard, "aligny top, growx, wmin 260");
                mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblSub.setVisible(true);
                tableKategori.setRowHeight(34);
                break;

            case DESKTOP:
                // 992 - 1199px: Split 2 kolom ramping agar tabel tetap memiliki ruang baca optimal
                mainLayout.setLayoutConstraints("fill, insets 18 20 18 20, gap 14 12, hidemode 3");
                mainLayout.setColumnConstraints("[250:280:310, fill][grow, fill, 0::]");
                mainLayout.setRowConstraints("[][grow, fill, 0::]");
                mainLayout.setComponentConstraints(pageHead, "span 2, growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(formCard, "aligny top, growx, wmin 235");
                mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblSub.setVisible(true);
                tableKategori.setRowHeight(34);
                break;

            case MEDIUM:
                // 768 - 991px: Tumpuk atas-bawah, tetapi input form disusun horizontal 3 kolom agar hemat tinggi vertikal
                mainLayout.setLayoutConstraints("fill, insets 16 20 16 20, gap 0 12, hidemode 3");
                mainLayout.setColumnConstraints("[grow, fill, 0::]");
                mainLayout.setRowConstraints("[][][grow, fill, 0::]");
                mainLayout.setComponentConstraints(pageHead, "growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(formCard, "growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0, hmin 180");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblSub.setVisible(true);
                tableKategori.setRowHeight(33);
                break;

            case SMALL:
                // 577 - 767px: Tumpuk atas-bawah dengan form 2 kolom kompak
                mainLayout.setLayoutConstraints("fill, insets 14 16 14 16, gap 0 10, hidemode 3");
                mainLayout.setColumnConstraints("[grow, fill, 0::]");
                mainLayout.setRowConstraints("[][][grow, fill, 0::]");
                mainLayout.setComponentConstraints(pageHead, "growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(formCard, "growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0, hmin 170");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
                lblSub.setVisible(true);
                tableKategori.setRowHeight(32);
                break;

            case COMPACT:
            default:
                // <= 576px: Mode Compact 1 kolom penuh, subjudul disembunyikan (hidemode 3)
                mainLayout.setLayoutConstraints("fill, insets 12 12 12 12, gap 0 10, hidemode 3");
                mainLayout.setColumnConstraints("[grow, fill, 0::]");
                mainLayout.setRowConstraints("[][][grow, fill, 0::]");
                mainLayout.setComponentConstraints(pageHead, "growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(formCard, "growx, wmin 0, wrap");
                mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0, hmin 150");
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
                lblSub.setVisible(false);
                tableKategori.setRowHeight(30);
                break;
        }

        // 2. Tata letak internal Form Card per breakpoint
        applyFormCardBreakpoint(bp, hSpec);

        // 3. Tata letak internal Table Card Header per breakpoint
        applyTableCardBreakpoint(bp, hSpec);
    }

    private void applyFormCardBreakpoint(Breakpoint bp, String hSpec) {
        if (bp == Breakpoint.MEDIUM) {
            // 3 kolom sejajar pada layar Medium (768 - 991px) agar tabel di bawahnya tetap luas
            formLayout.setLayoutConstraints("insets 14 16, gap 10 4, fillx, hidemode 3");
            formLayout.setColumnConstraints("[110:140:180, fill][grow, fill, 160::][130:170:220, fill]");
            formLayout.setRowConstraints("[]6[][]10[]");
            formLayout.setComponentConstraints(lblFormTitle, "cell 0 0 3 1, growx, wmin 0");
            formLayout.setComponentConstraints(lblKode, "cell 0 1, growx");
            formLayout.setComponentConstraints(lblNama, "cell 1 1, growx");
            formLayout.setComponentConstraints(lblRak, "cell 2 1, growx");
            formLayout.setComponentConstraints(txtKode, "cell 0 2, growx, wmin 90, shrinkprio 150, " + hSpec);
            formLayout.setComponentConstraints(txtNama, "cell 1 2, growx, wmin 130, shrinkprio 200, " + hSpec);
            formLayout.setComponentConstraints(txtRak, "cell 2 2, growx, wmin 100, shrinkprio 150, " + hSpec);
            formLayout.setComponentConstraints(formActions, "cell 0 3 3 1, alignx right");

            formActionsLayout.setLayoutConstraints("insets 0, gap 8 0, hidemode 3");
            formActionsLayout.setColumnConstraints("[pref!][pref!]");
            formActionsLayout.setRowConstraints("[center]");
            formActionsLayout.setComponentConstraints(btnSimpan, "wmin 140, " + hSpec);
            formActionsLayout.setComponentConstraints(btnReset, "wmin 86, " + hSpec);
        } else if (bp == Breakpoint.SMALL) {
            // 2 kolom pada layar Small (577 - 767px)
            formLayout.setLayoutConstraints("insets 12 14, gap 10 4, fillx, hidemode 3");
            formLayout.setColumnConstraints("[120:150:190, fill][grow, fill, 140::]");
            formLayout.setRowConstraints("[]4[][]6[][]10[]");
            formLayout.setComponentConstraints(lblFormTitle, "cell 0 0 2 1, growx, wmin 0");
            formLayout.setComponentConstraints(lblKode, "cell 0 1, growx");
            formLayout.setComponentConstraints(lblRak, "cell 1 1, growx");
            formLayout.setComponentConstraints(txtKode, "cell 0 2, growx, wmin 90, shrinkprio 150, " + hSpec);
            formLayout.setComponentConstraints(txtRak, "cell 1 2, growx, wmin 100, shrinkprio 150, " + hSpec);
            formLayout.setComponentConstraints(lblNama, "cell 0 3 2 1, growx");
            formLayout.setComponentConstraints(txtNama, "cell 0 4 2 1, growx, wmin 120, shrinkprio 200, " + hSpec);
            formLayout.setComponentConstraints(formActions, "cell 0 5 2 1, growx");

            formActionsLayout.setLayoutConstraints("insets 0, gap 8 0, fillx, hidemode 3");
            formActionsLayout.setColumnConstraints("[grow, fill][pref!]");
            formActionsLayout.setRowConstraints("[center]");
            formActionsLayout.setComponentConstraints(btnSimpan, "growx, wmin 120, " + hSpec);
            formActionsLayout.setComponentConstraints(btnReset, "wmin 84, shrink 0, " + hSpec);
        } else {
            // 1 kolom vertikal pada sidebar split (Desktop/Wide/Large) maupun mode Compact (<= 576px)
            String insets = (bp == Breakpoint.COMPACT) ? "insets 12" : "insets 18";
            formLayout.setLayoutConstraints("wrap 1, " + insets + ", gap 0 6, fillx, hidemode 3");
            formLayout.setColumnConstraints("[grow, fill, 0::]");
            formLayout.setRowConstraints("[]6[]2[]6[]2[]6[]2[]12[]");
            formLayout.setComponentConstraints(lblFormTitle, "growx, wmin 0");
            formLayout.setComponentConstraints(lblKode, "growx, wmin 0");
            formLayout.setComponentConstraints(txtKode, "growx, wmin 0, shrinkprio 200, " + hSpec);
            formLayout.setComponentConstraints(lblNama, "growx, wmin 0");
            formLayout.setComponentConstraints(txtNama, "growx, wmin 0, shrinkprio 200, " + hSpec);
            formLayout.setComponentConstraints(lblRak, "growx, wmin 0");
            formLayout.setComponentConstraints(txtRak, "growx, wmin 0, shrinkprio 200, " + hSpec);
            formLayout.setComponentConstraints(formActions, "growx, wmin 0");

            formActionsLayout.setLayoutConstraints("insets 0, gap 8 6, fillx, hidemode 3");
            formActionsLayout.setColumnConstraints("[grow, fill, 0::][pref!]");
            formActionsLayout.setRowConstraints("[center]");
            formActionsLayout.setComponentConstraints(btnSimpan, "growx, wmin 96, shrinkprio 150, " + hSpec);
            formActionsLayout.setComponentConstraints(btnReset, "wmin 76, shrink 0, " + hSpec);
        }

        if (selectedId > 0) {
            btnSimpan.setText(bp == Breakpoint.COMPACT ? "Perbarui" : "Perbarui Kategori");
        } else {
            btnSimpan.setText(bp == Breakpoint.COMPACT ? "Simpan" : "Simpan Kategori");
        }
    }

    private void applyTableCardBreakpoint(Breakpoint bp, String hSpec) {
        if (bp == Breakpoint.COMPACT) {
            tableCardLayout.setLayoutConstraints("fill, insets 12, gap 6 8, hidemode 3");
            tableCardLayout.setColumnConstraints("[grow, fill, 0::][pref!]");
            tableCardLayout.setRowConstraints("[][][grow, fill, 0::]");
            tableCardLayout.setComponentConstraints(lblTableTitle, "cell 0 0, aligny center, growx, wmin 0");
            tableCardLayout.setComponentConstraints(lblCount, "cell 1 0, aligny center, alignx right, shrink 0");
            tableCardLayout.setComponentConstraints(btnHapus, "cell 0 1 2 1, growx, wmin 0, " + hSpec);
            tableCardLayout.setComponentConstraints(scrollKategori, "cell 0 2 2 1, grow, push, wmin 0, hmin 120");
            btnHapus.setText("Hapus");
        } else {
            String insets = (bp == Breakpoint.SMALL) ? "insets 12" : "insets 16";
            tableCardLayout.setLayoutConstraints("fill, " + insets + ", gap 8 12, hidemode 3");
            tableCardLayout.setColumnConstraints("[pref!][grow, fill, 0::][pref!]");
            tableCardLayout.setRowConstraints("[center][grow, fill, 0::]");
            tableCardLayout.setComponentConstraints(lblTableTitle, "cell 0 0, aligny center, shrink 0");
            tableCardLayout.setComponentConstraints(lblCount, "cell 1 0, growx, wmin 0, shrinkprio 200, aligny center");
            tableCardLayout.setComponentConstraints(btnHapus, "cell 2 0, aligny center, wmin 124, shrink 0, " + hSpec);
            tableCardLayout.setComponentConstraints(scrollKategori, "cell 0 1 3 1, grow, push, wmin 0, hmin 120");
            btnHapus.setText("Hapus Terpilih");
        }
    }

    private void updateTableResizeMode() {
        if (scrollKategori == null) {
            return;
        }
        int viewportWidth = scrollKategori.getViewport().getWidth();
        if (viewportWidth <= 0) {
            return;
        }
        int targetMode = (viewportWidth < MIN_TABLE_WIDTH)
            ? JTable.AUTO_RESIZE_OFF
            : JTable.AUTO_RESIZE_ALL_COLUMNS;
        if (tableKategori.getAutoResizeMode() != targetMode) {
            tableKategori.setAutoResizeMode(targetMode);
            tableKategori.revalidate();
            tableKategori.repaint();
        }
    }

    private String toSafeString(Object value) {
        return value != null ? value.toString() : "";
    }
}
