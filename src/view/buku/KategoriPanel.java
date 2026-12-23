package view.buku;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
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

    private static final int CONTROL_HEIGHT = 36;
    private static final int MIN_TABLE_WIDTH = 460;
    private static final int BP_SPLIT_WIDE = 760;

    private final MigLayout mainLayout = new MigLayout();
    private final JPanel pageHead = new JPanel();
    private final JPanel formCard = new JPanel();
    private final JPanel tableCard = new JPanel();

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
    private int layoutMode = -1;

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

        String hSpec = "h " + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT;

        // Header section sejajar dengan margin kiri-kanan 24px
        pageHead.setLayout(new MigLayout("wrap 1, insets 0, gap 0 2, fillx", "[grow, fill]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Kategori Koleksi");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Kelola kode kategori, nama kategori, dan lokasi rak penyimpanan buku");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle, "growx, wmin 0");
        pageHead.add(lblSub, "growx, wmin 0");

        // Form Card (input growx/fill, label sejajar, tombol aksi konsisten)
        configureTextField(txtKode, "Misal: KTG-01");
        configureTextField(txtNama, "Misal: Teknologi Informasi");
        configureTextField(txtRak, "Misal: Rak A-02");

        stylePrimaryButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        styleSecondaryButton(btnReset);

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        formCard.setLayout(new MigLayout(
            "wrap 1, insets 18, gap 0 6, fillx",
            "[grow, fill]",
            "[]8[]2[]8[]2[]8[]2[]14[]"
        ));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        formCard.add(lblFormTitle, "growx, wmin 0");
        formCard.add(createFieldLabel("Kode Kategori"));
        formCard.add(txtKode, "growx, wmin 120, " + hSpec);
        formCard.add(createFieldLabel("Nama Kategori"));
        formCard.add(txtNama, "growx, wmin 120, " + hSpec);
        formCard.add(createFieldLabel("Lokasi Rak"));
        formCard.add(txtRak, "growx, wmin 120, " + hSpec);

        JPanel formActions = new JPanel(new MigLayout("insets 0, gap 8 0, fillx", "[grow, fill][pref!]"));
        formActions.setOpaque(false);
        formActions.add(btnSimpan, "growx, wmin 130, " + hSpec);
        formActions.add(btnReset, "wmin 84, shrink 0, " + hSpec);
        formCard.add(formActions, "growx");

        // Table Card responsif
        configureTable();
        stylePrimaryButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JLabel lblTableTitle = new JLabel("Daftar Kategori");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);

        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);

        scrollKategori = new JScrollPane(tableKategori);
        scrollKategori.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scrollKategori.getViewport().setBackground(BG_CARD);
        scrollKategori.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollKategori.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        tableCard.setLayout(new MigLayout(
            "fill, insets 16, gap 8 12",
            "[pref!][grow, fill, 0::][pref!]",
            "[][grow, fill, 0::]"
        ));
        tableCard.setBackground(BG_CARD);
        tableCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        tableCard.add(lblTableTitle, "aligny center, shrink 0");
        tableCard.add(lblCount, "growx, wmin 0, aligny center");
        tableCard.add(btnHapus, "aligny center, wmin 124, shrink 0, " + hSpec + ", wrap");
        tableCard.add(scrollKategori, "span 3, grow, push, wmin 0, hmin 120");

        add(pageHead);
        add(formCard);
        add(tableCard);
        applyLayoutMode(0);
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

        scrollKategori.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateTableResizeMode();
            }
        });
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

    public void clearForm() {
        selectedId = 0;
        txtKode.setText("");
        txtNama.setText("");
        txtRak.setText("");
        tableKategori.clearSelection();
        lblFormTitle.setText("Tambah Kategori");
        btnSimpan.setText("Simpan Kategori");
    }

    public int getSelectedId() {
        return selectedId;
    }

    public JButton getBtnSimpan() { return btnSimpan; }
    public JButton getBtnReset() { return btnReset; }
    public JButton getBtnHapus() { return btnHapus; }
    public JTable getTableKategori() { return tableKategori; }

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

    private void updateResponsiveLayout() {
        int width = getWidth();
        if (width <= 0) {
            return;
        }
        int nextMode = (width >= BP_SPLIT_WIDE) ? 0 : 1;
        if (nextMode != layoutMode) {
            applyLayoutMode(nextMode);
            formCard.invalidate();
            tableCard.invalidate();
            invalidate();
            revalidate();
            repaint();
        }
    }

    private void applyLayoutMode(int mode) {
        this.layoutMode = mode;
        if (mode == 0) {
            mainLayout.setLayoutConstraints("fill, insets 20 24 20 24, gap 16 14");
            mainLayout.setColumnConstraints("[280:320:350, fill][grow, fill, 0::]");
            mainLayout.setRowConstraints("[][grow, fill, 0::]");
            mainLayout.setComponentConstraints(pageHead, "span 2, growx, wmin 0, wrap");
            mainLayout.setComponentConstraints(formCard, "aligny top, growx, wmin 260");
            mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0");
        } else {
            mainLayout.setLayoutConstraints("fill, insets 20 24 20 24, gap 0 14");
            mainLayout.setColumnConstraints("[grow, fill, 0::]");
            mainLayout.setRowConstraints("[][][grow, fill, 0::]");
            mainLayout.setComponentConstraints(pageHead, "growx, wmin 0, wrap");
            mainLayout.setComponentConstraints(formCard, "growx, wmin 0, wrap");
            mainLayout.setComponentConstraints(tableCard, "grow, push, wmin 0, hmin 200");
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
        }
    }

    private String toSafeString(Object value) {
        return value != null ? value.toString() : "";
    }
}
