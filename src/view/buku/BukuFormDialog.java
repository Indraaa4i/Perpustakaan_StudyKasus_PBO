package view.buku;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import model.Buku;
import model.Kategori;
import net.miginfocom.swing.MigLayout;
import view.buku.BukuPanel.Breakpoint;

public class BukuFormDialog extends JDialog {

    private static final Color BG_HEADER = Color.WHITE;
    private static final Color BG_BODY = new Color(0xF1F5F9);
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);

    private static final int CONTROL_HEIGHT = 36;
    private static final int DIALOG_MIN_WIDTH = 360;
    private static final int DIALOG_MIN_HEIGHT = 420;
    private static final int DIALOG_PREF_WIDTH = 580;

    private final List<Kategori> daftarKategori;
    private final MigLayout headerLayout = new MigLayout("wrap 1, insets 16 24, gap 0 2, fillx, hidemode 3", "[grow, fill, 0::]");
    private final JPanel header = new JPanel(headerLayout);
    private final JLabel lblTitle;
    private final JLabel lblSub = new JLabel("Lengkapi informasi bibliografi dan stok koleksi buku");

    private final MigLayout formLayout = new MigLayout();
    private final JPanel formBody = new JPanel(formLayout);
    private final JScrollPane formScroll;

    private final MigLayout footerLayout = new MigLayout();
    private final JPanel footer = new JPanel(footerLayout);

    private final JLabel lblKategori = createFormLabel("Kategori:");
    private final JLabel lblIsbn = createFormLabel("ISBN:");
    private final JLabel lblJudul = createFormLabel("Judul Buku:");
    private final JLabel lblPenulis = createFormLabel("Penulis:");
    private final JLabel lblPenerbit = createFormLabel("Penerbit:");
    private final JLabel lblTahun = createFormLabel("Tahun Terbit:");
    private final JLabel lblStok = createFormLabel("Stok:");
    private final JLabel lblStatus = createFormLabel("Status:");

    private final JComboBox<Kategori> cmbKategori = new JComboBox<>();
    private final JTextField txtIsbn = new JTextField(20);
    private final JTextField txtJudul = new JTextField(25);
    private final JTextField txtPenulis = new JTextField(20);
    private final JTextField txtPenerbit = new JTextField(20);
    private final JTextField txtTahun = new JTextField(8);
    private final JTextField txtStok = new JTextField(8);
    private final JCheckBox chkAktif = new JCheckBox("Buku Aktif (Tersedia di Katalog)", true);
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnBatal = new JButton("Batal");

    private Buku bukuEdit;
    private boolean saved = false;
    private Breakpoint activeBreakpoint = null;

    public BukuFormDialog(Frame owner, List<Kategori> daftarKategori, Buku bukuEdit) {
        super(owner, bukuEdit == null ? "Tambah Data Buku" : "Edit Data Buku", true);
        this.daftarKategori = (daftarKategori != null) ? daftarKategori : Collections.emptyList();
        this.bukuEdit = bukuEdit;
        this.lblTitle = new JLabel(bukuEdit == null ? "Tambah Data Buku" : "Edit Data Buku");
        this.formScroll = new JScrollPane(formBody);

        initializeUI();
        setupEventHandler();
        loadInitializeData();
        configureDialogBounds(owner);
    }

    private void initializeUI() {
        setResizable(true);
        setLayout(new MigLayout("fill, wrap 1, insets 0, gap 0, hidemode 3", "[grow, fill, 0::]", "[][grow, fill, 0::][]"));

        // Header dialog
        header.setBackground(BG_HEADER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(TEXT_PRIMARY);

        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        header.add(lblTitle, "growx, wmin 0");
        header.add(lblSub, "growx, wmin 0");

        // Form body di dalam JScrollPane vertikal tanpa horizontal overflow agar tetap nyaman di layar Compact
        formBody.setBackground(BG_BODY);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(BG_BODY);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        formScroll.getVerticalScrollBar().setUnitIncrement(14);

        configureTextField(txtIsbn, "978-xxx-xxx-xxx-x");
        configureTextField(txtJudul, "Judul lengkap buku");
        configureTextField(txtPenulis, "Nama penulis");
        configureTextField(txtPenerbit, "Nama penerbit");
        txtTahun.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "2024");
        txtStok.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "1");

        chkAktif.setOpaque(false);
        chkAktif.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chkAktif.setForeground(TEXT_PRIMARY);

        formBody.add(lblKategori);
        formBody.add(cmbKategori);
        formBody.add(lblIsbn);
        formBody.add(txtIsbn);
        formBody.add(lblJudul);
        formBody.add(txtJudul);
        formBody.add(lblPenulis);
        formBody.add(txtPenulis);
        formBody.add(lblPenerbit);
        formBody.add(txtPenerbit);
        formBody.add(lblTahun);
        formBody.add(txtTahun);
        formBody.add(lblStok);
        formBody.add(txtStok);
        formBody.add(lblStatus);
        formBody.add(chkAktif);

        // Footer tombol aksi
        stylePrimaryButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        styleSecondaryButton(btnBatal);

        footer.setBackground(BG_HEADER);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SOFT));
        footer.add(btnBatal);
        footer.add(btnSimpan);

        add(header, "growx, wmin 0");
        add(formScroll, "grow, push, wmin 0");
        add(footer, "growx, wmin 0");

        applyBreakpointLayout(Breakpoint.SMALL);
        getRootPane().setDefaultButton(btnSimpan);
    }

    private void setupEventHandler() {
        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpanData());
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveLayout();
            }
        });
    }

    private void updateResponsiveLayout() {
        int width = getWidth();
        if (width <= 0) {
            return;
        }
        Breakpoint next = Breakpoint.fromWidth(width);
        if (next != activeBreakpoint) {
            applyBreakpointLayout(next);
            header.revalidate();
            formBody.revalidate();
            footer.revalidate();
            revalidate();
            repaint();
        }
    }

    private void applyBreakpointLayout(Breakpoint bp) {
        this.activeBreakpoint = bp;
        String hSpec = "h " + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ", aligny center";

        if (bp == Breakpoint.COMPACT) {
            // <= 576px: Label menumpuk di atas field (1 kolom penuh) agar tidak ada teks/input terpotong
            headerLayout.setLayoutConstraints("wrap 1, insets 12 16, gap 0 2, fillx, hidemode 3");
            lblSub.setVisible(false);

            formLayout.setLayoutConstraints("insets 14 16, gap 8 4, fillx, hidemode 3");
            formLayout.setColumnConstraints("[grow, fill, 0::][grow, fill, 0::]");
            formLayout.setComponentConstraints(lblKategori, "span 2, growx, wrap");
            formLayout.setComponentConstraints(cmbKategori, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", gapbottom 4, wrap");
            formLayout.setComponentConstraints(lblIsbn, "span 2, growx, wrap");
            formLayout.setComponentConstraints(txtIsbn, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", gapbottom 4, wrap");
            formLayout.setComponentConstraints(lblJudul, "span 2, growx, wrap");
            formLayout.setComponentConstraints(txtJudul, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", gapbottom 4, wrap");
            formLayout.setComponentConstraints(lblPenulis, "span 2, growx, wrap");
            formLayout.setComponentConstraints(txtPenulis, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", gapbottom 4, wrap");
            formLayout.setComponentConstraints(lblPenerbit, "span 2, growx, wrap");
            formLayout.setComponentConstraints(txtPenerbit, "span 2, growx, wmin 0, shrinkprio 200, " + hSpec + ", gapbottom 4, wrap");
            formLayout.setComponentConstraints(lblTahun, "growx");
            formLayout.setComponentConstraints(lblStok, "growx, wrap");
            formLayout.setComponentConstraints(txtTahun, "growx, wmin 60, " + hSpec + ", gapbottom 4");
            formLayout.setComponentConstraints(txtStok, "growx, wmin 60, " + hSpec + ", gapbottom 4, wrap");
            formLayout.setComponentConstraints(lblStatus, "span 2, growx, wrap");
            formLayout.setComponentConstraints(chkAktif, "span 2, h 30!, aligny center, wrap");

            footerLayout.setLayoutConstraints("insets 10 16, gap 8 0, fillx, hidemode 3");
            footerLayout.setColumnConstraints("[grow, fill, 0::][grow, fill, 0::]");
            footerLayout.setComponentConstraints(btnBatal, "growx, wmin 72, " + hSpec);
            footerLayout.setComponentConstraints(btnSimpan, "growx, wmin 84, " + hSpec);
        } else if (bp == Breakpoint.SMALL) {
            // 577 - 767px: 2 kolom standar (Label kanan + Input melebar)
            headerLayout.setLayoutConstraints("wrap 1, insets 14 20, gap 0 2, fillx, hidemode 3");
            lblSub.setVisible(true);

            formLayout.setLayoutConstraints("insets 18 20, gap 12 10, fillx, hidemode 3");
            formLayout.setColumnConstraints("[right, 105!][grow, fill, 180::]");
            formLayout.setComponentConstraints(lblKategori, "aligny center");
            formLayout.setComponentConstraints(cmbKategori, "growx, wmin 140, shrinkprio 200, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblIsbn, "aligny center");
            formLayout.setComponentConstraints(txtIsbn, "growx, wmin 140, shrinkprio 200, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblJudul, "aligny center");
            formLayout.setComponentConstraints(txtJudul, "growx, wmin 140, shrinkprio 200, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblPenulis, "aligny center");
            formLayout.setComponentConstraints(txtPenulis, "growx, wmin 140, shrinkprio 200, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblPenerbit, "aligny center");
            formLayout.setComponentConstraints(txtPenerbit, "growx, wmin 140, shrinkprio 200, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblTahun, "aligny center");
            formLayout.setComponentConstraints(txtTahun, "split 3, growx, wmin 70, " + hSpec);
            formLayout.setComponentConstraints(lblStok, "gapleft 12, shrink 0, aligny center");
            formLayout.setComponentConstraints(txtStok, "growx, wmin 70, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblStatus, "aligny center");
            formLayout.setComponentConstraints(chkAktif, "h 32!, aligny center, wrap");

            footerLayout.setLayoutConstraints("insets 12 20, gap 10 0, fillx, hidemode 3");
            footerLayout.setColumnConstraints("push[pref!][pref!]");
            footerLayout.setComponentConstraints(btnBatal, "wmin 96, " + hSpec);
            footerLayout.setComponentConstraints(btnSimpan, "wmin 110, " + hSpec);
        } else {
            // >= 768px (Medium, Desktop, Desktop Wide, Desktop Large): Grid 4 kolom untuk pasangan field pendek
            String insets = (bp == Breakpoint.DESKTOP_LARGE || bp == Breakpoint.DESKTOP_WIDE)
                    ? "insets 22 28"
                    : "insets 20 24";
            headerLayout.setLayoutConstraints("wrap 1, insets 16 24, gap 0 2, fillx, hidemode 3");
            lblSub.setVisible(true);

            formLayout.setLayoutConstraints(insets + ", gap 14 10, fillx, hidemode 3");
            formLayout.setColumnConstraints("[right, 105!][grow, fill, 140::][right, 85!][grow, fill, 140::]");
            formLayout.setComponentConstraints(lblKategori, "aligny center");
            formLayout.setComponentConstraints(cmbKategori, "growx, wmin 130, shrinkprio 150, " + hSpec);
            formLayout.setComponentConstraints(lblIsbn, "aligny center");
            formLayout.setComponentConstraints(txtIsbn, "growx, wmin 130, shrinkprio 150, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblJudul, "aligny center");
            formLayout.setComponentConstraints(txtJudul, "span 3, growx, wmin 200, shrinkprio 200, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblPenulis, "aligny center");
            formLayout.setComponentConstraints(txtPenulis, "growx, wmin 130, shrinkprio 150, " + hSpec);
            formLayout.setComponentConstraints(lblPenerbit, "aligny center");
            formLayout.setComponentConstraints(txtPenerbit, "growx, wmin 130, shrinkprio 150, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblTahun, "aligny center");
            formLayout.setComponentConstraints(txtTahun, "growx, wmin 80, " + hSpec);
            formLayout.setComponentConstraints(lblStok, "aligny center");
            formLayout.setComponentConstraints(txtStok, "growx, wmin 80, " + hSpec + ", wrap");
            formLayout.setComponentConstraints(lblStatus, "aligny center");
            formLayout.setComponentConstraints(chkAktif, "span 3, h 32!, aligny center, wrap");

            footerLayout.setLayoutConstraints("insets 12 24, gap 10 0, fillx, hidemode 3");
            footerLayout.setColumnConstraints("push[pref!][pref!]");
            footerLayout.setComponentConstraints(btnBatal, "wmin 100, " + hSpec);
            footerLayout.setComponentConstraints(btnSimpan, "wmin 118, " + hSpec);
        }
    }

    private void loadInitializeData() {
        cmbKategori.removeAllItems();
        for (Kategori k : daftarKategori) {
            cmbKategori.addItem(k);
        }

        if (bukuEdit == null) {
            txtTahun.setText("2024");
            txtStok.setText("1");
            return;
        }

        txtIsbn.setText(bukuEdit.getIsbn() != null ? bukuEdit.getIsbn() : "");
        txtJudul.setText(bukuEdit.getJudul() != null ? bukuEdit.getJudul() : "");
        txtPenulis.setText(bukuEdit.getPenulis() != null ? bukuEdit.getPenulis() : "");
        txtPenerbit.setText(bukuEdit.getPenerbit() != null ? bukuEdit.getPenerbit() : "");
        txtTahun.setText(String.valueOf(bukuEdit.getTahunTerbit()));
        txtStok.setText(String.valueOf(bukuEdit.getStok()));
        chkAktif.setSelected(bukuEdit.isAktif());

        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            Kategori item = cmbKategori.getItemAt(i);
            if (item.getId() == bukuEdit.getIdKategori()) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }
    }

    private void simpanData() {
        try {
            Kategori kategoriDipilih = (Kategori) cmbKategori.getSelectedItem();
            if (kategoriDipilih == null) {
                JOptionPane.showMessageDialog(this, "Kategori wajib dipilih.");
                return;
            }

            int tahun = Integer.parseInt(txtTahun.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());

            if (bukuEdit == null) {
                bukuEdit = new Buku();
            }

            bukuEdit.setIdKategori(kategoriDipilih.getId());
            bukuEdit.setNamaKategori(kategoriDipilih.getNamaKategori());
            bukuEdit.setIsbn(txtIsbn.getText().trim());
            bukuEdit.setJudul(txtJudul.getText().trim());
            bukuEdit.setPenulis(txtPenulis.getText().trim());
            bukuEdit.setPenerbit(txtPenerbit.getText().trim());
            bukuEdit.setTahunTerbit(tahun);
            bukuEdit.setStok(stok);
            bukuEdit.setAktif(chkAktif.isSelected());

            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun terbit dan stok harus berupa angka bulat.");
        }
    }

    public boolean isSaved() { return saved; }
    public Buku getBuku() { return bukuEdit; }

    private void configureDialogBounds(Frame owner) {
        pack();
        Dimension packed = getSize();
        int initialHeight = Math.max(DIALOG_MIN_HEIGHT, packed.height + 8);
        int initialWidth = Math.max(DIALOG_PREF_WIDTH, packed.width);
        if (owner != null && owner.getWidth() > 0) {
            // Sesuaikan lebar awal dialog secara proporsional terhadap lebar jendela induk
            int adaptive = Math.min(820, Math.max(DIALOG_MIN_WIDTH, (int) (owner.getWidth() * 0.58)));
            initialWidth = Math.max(adaptive, Math.min(DIALOG_PREF_WIDTH, owner.getWidth() - 40));
        }
        setMinimumSize(new Dimension(DIALOG_MIN_WIDTH, DIALOG_MIN_HEIGHT));
        setSize(new Dimension(initialWidth, initialHeight));
        setLocationRelativeTo(owner);
        updateResponsiveLayout();
    }

    private static JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void configureTextField(JTextField field, String placeholder) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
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
        btn.setMargin(new Insets(0, 14, 0, 14));
    }
}
