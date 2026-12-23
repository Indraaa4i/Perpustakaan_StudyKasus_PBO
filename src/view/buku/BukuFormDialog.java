package view.buku;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Insets;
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
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import model.Buku;
import model.Kategori;
import net.miginfocom.swing.MigLayout;

public class BukuFormDialog extends JDialog {

    private static final Color BG_HEADER = Color.WHITE;
    private static final Color BG_BODY = new Color(0xF1F5F9);
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);

    private static final int CONTROL_HEIGHT = 36;
    private static final int DIALOG_MIN_WIDTH = 480;
    private static final int DIALOG_PREF_WIDTH = 550;
    private static final int DIALOG_MAX_WIDTH = 880;
    private static final int DIALOG_MAX_HEIGHT = 720;

    private final List<Kategori> daftarKategori;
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

    public BukuFormDialog(Frame owner, List<Kategori> daftarKategori, Buku bukuEdit) {
        super(owner, bukuEdit == null ? "Tambah Data Buku" : "Edit Data Buku", true);
        this.daftarKategori = (daftarKategori != null) ? daftarKategori : Collections.emptyList();
        this.bukuEdit = bukuEdit;

        initializeUI();
        setupEventHandler();
        loadInitializeData();
        configureDialogBounds(owner);
    }

    private void initializeUI() {
        setResizable(true);
        setLayout(new MigLayout("fill, wrap 1, insets 0, gap 0", "[grow, fill]", "[][grow, fill][]"));

        String hSpec = "h " + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ":" + CONTROL_HEIGHT + ", aligny center";

        // Header dialog
        JPanel header = new JPanel(new MigLayout("wrap 1, insets 16 24, gap 0 2, fillx", "[grow, fill]"));
        header.setBackground(BG_HEADER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));

        JLabel lblTitle = new JLabel(bukuEdit == null ? "Tambah Data Buku" : "Edit Data Buku");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Lengkapi informasi bibliografi dan stok koleksi buku");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        header.add(lblTitle, "growx, wmin 0");
        header.add(lblSub, "growx, wmin 0");

        // Form body responsif dengan label sejajar dan input growx/fill
        JPanel formBody = new JPanel(new MigLayout(
            "wrap 2, insets 20 24, gap 14 10, fillx",
            "[right, 110!][grow, fill, 200::]"
        ));
        formBody.setBackground(BG_BODY);

        configureTextField(txtIsbn, "978-xxx-xxx-xxx-x");
        configureTextField(txtJudul, "Judul lengkap buku");
        configureTextField(txtPenulis, "Nama penulis");
        configureTextField(txtPenerbit, "Nama penerbit");
        txtTahun.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "2024");
        txtStok.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "1");

        chkAktif.setOpaque(false);
        chkAktif.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chkAktif.setForeground(TEXT_PRIMARY);

        formBody.add(createFormLabel("Kategori:"), "aligny center");
        formBody.add(cmbKategori, "growx, wmin 160, wmax 100%, " + hSpec);

        formBody.add(createFormLabel("ISBN:"), "aligny center");
        formBody.add(txtIsbn, "growx, wmin 160, " + hSpec);

        formBody.add(createFormLabel("Judul Buku:"), "aligny center");
        formBody.add(txtJudul, "growx, wmin 160, " + hSpec);

        formBody.add(createFormLabel("Penulis:"), "aligny center");
        formBody.add(txtPenulis, "growx, wmin 160, " + hSpec);

        formBody.add(createFormLabel("Penerbit:"), "aligny center");
        formBody.add(txtPenerbit, "growx, wmin 160, " + hSpec);

        formBody.add(createFormLabel("Tahun Terbit:"), "aligny center");
        formBody.add(txtTahun, "split 3, growx, sg numericField, wmin 75, " + hSpec);
        formBody.add(createFormLabel("Stok:"), "gapleft 16, shrink 0, aligny center");
        formBody.add(txtStok, "growx, sg numericField, wmin 75, " + hSpec);

        formBody.add(createFormLabel("Status:"), "aligny center");
        formBody.add(chkAktif, "h 32!, aligny center");

        // Footer tombol aksi konsisten
        stylePrimaryButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        styleSecondaryButton(btnBatal);

        JPanel footer = new JPanel(new MigLayout("insets 12 24, gap 10 0, fillx", "push[pref!][pref!]"));
        footer.setBackground(BG_HEADER);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SOFT));
        footer.add(btnBatal, "wmin 96, " + hSpec);
        footer.add(btnSimpan, "wmin 110, " + hSpec);

        add(header, "growx");
        add(formBody, "grow, push");
        add(footer, "growx");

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
        int minHeight = packed.height;
        int initialWidth = Math.max(DIALOG_PREF_WIDTH, packed.width);
        setMinimumSize(new Dimension(DIALOG_MIN_WIDTH, minHeight));
        setMaximumSize(new Dimension(DIALOG_MAX_WIDTH, Math.max(DIALOG_MAX_HEIGHT, minHeight)));
        setSize(new Dimension(initialWidth, minHeight));
        setLocationRelativeTo(owner);
    }

    private JLabel createFormLabel(String text) {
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
