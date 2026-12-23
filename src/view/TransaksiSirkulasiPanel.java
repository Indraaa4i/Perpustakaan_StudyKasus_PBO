package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class TransaksiSirkulasiPanel extends JPanel {

    private static final Color BG_CANVAS = new Color(244, 246, 250);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_DARK = new Color(15, 28, 46);

    // Form Peminjaman Buku
    public final JTextField txtNoPinjam = new JTextField(16);
    public final JTextField txtIdAnggota = new JTextField(16);
    public final JTextField txtIdPetugas = new JTextField(16);
    public final JTextField txtIdBuku = new JTextField(16);
    public final JTextField txtQty = new JTextField("1", 16);
    public final JTextField txtKondisiPinjam = new JTextField("Baik", 16);
    public final JTextField txtTglPinjam = new JTextField(16); // Format: YYYY-MM-DD
    public final JButton btnSimpanPinjam = new JButton("Simpan Peminjaman (Maks 7 Hari)");

    // Form Pengembalian & Denda Keterlambatan
    public final JTextField txtCariNoPinjam = new JTextField(16);
    public final JButton btnCariPinjam = new JButton("Cari Transaksi");
    public final JTextArea txtInfoBukuDipinjam = new JTextArea(4, 32);
    public final JTextField txtTglKembali = new JTextField(16); // Format: YYYY-MM-DD
    public final JComboBox<String> cmbKondisiKembali =
            new JComboBox<>(new String[]{"Baik", "Rusak Ringan", "Rusak Berat", "Hilang"});
    public final JLabel lblHasilDenda = new JLabel("Keterlambatan: 0 hari | Total Denda: Rp0");
    public final JButton btnProsesKembali = new JButton("Proses Pengembalian & Denda");

    // Tabel Riwayat Sirkulasi
    public final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[]{
            "ID", "No. Pinjam", "ID Anggota", "ID Petugas",
            "Tgl Pinjam", "Batas Kembali", "Tgl Kembali",
            "Telat (Hari)", "Denda (Rp)", "Status"
        },
        0
    );
    public final JTable tblPeminjaman = new JTable(tableModel);

    public final JButton btnSebelum = new JButton("< Sebelumnya");
    public final JButton btnBerikut = new JButton("Berikutnya >");
    public final JLabel lblHalaman = new JLabel("Halaman 1");

    private static final int BATAS_LEBAR = 1200;
    private final JTabbedPane tabs = new JTabbedPane();
    private JPanel formPinjam;
    private JPanel formKembali;
    private JScrollPane scrollInfo;
    private boolean modeLebar = false;

    public TransaksiSirkulasiPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(BG_CANVAS);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        add(buatHeaderPanel(), BorderLayout.NORTH);
        add(buatKontenUtama(), BorderLayout.CENTER);
        stylingKomponen();
    }

    private JPanel buatHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setOpaque(false);

        JLabel lblJudul = new JLabel("Transaksi Sirkulasi");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblJudul.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Peminjaman buku (maksimal 7 hari), validasi pengembalian, dan denda Rp2.000/hari");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        header.add(lblJudul, BorderLayout.NORTH);
        header.add(lblSub, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buatKontenUtama() {
        JPanel konten = new JPanel(new BorderLayout(16, 16));
        konten.setOpaque(false);

        tabs.addTab("Peminjaman", buatPanelPinjam());
        tabs.addTab("Pengembalian & Denda", buatPanelKembali());

        tblPeminjaman.setRowHeight(28);
        tblPeminjaman.setFillsViewportHeight(true);
        tblPeminjaman.setDefaultEditor(Object.class, null);
        tblPeminjaman.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel lblTabel = new JLabel("Daftar Transaksi Sirkulasi");
        lblTabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel navigasi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navigasi.setOpaque(false);
        navigasi.add(btnSebelum);
        navigasi.add(lblHalaman);
        navigasi.add(btnBerikut);

        JPanel kartuTabel = kartu(new BorderLayout(8, 8));
        kartuTabel.add(lblTabel, BorderLayout.NORTH);
        kartuTabel.add(new JScrollPane(tblPeminjaman), BorderLayout.CENTER);
        kartuTabel.add(navigasi, BorderLayout.SOUTH);

        konten.add(tabs, BorderLayout.NORTH);
        konten.add(kartuTabel, BorderLayout.CENTER);

        // Responsif: lebar -> form di kiri, sempit -> form di atas tabel
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean lebar = getWidth() >= BATAS_LEBAR;
                if (lebar == modeLebar) {
                    return;
                }
                modeLebar = lebar;
                konten.remove(tabs);
                konten.add(tabs, lebar ? BorderLayout.WEST : BorderLayout.NORTH);
                susunForm();
                konten.revalidate();
                konten.repaint();
            }
        });
        return konten;
    }

    private JPanel kartu(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true), new EmptyBorder(14, 16, 14, 16)));
        return card;
    }

    private JPanel buatPanelPinjam() {
        formPinjam = kartu(new GridBagLayout());
        susunForm();
        return formPinjam;
    }

    private JPanel buatPanelKembali() {
        formKembali = kartu(new GridBagLayout());
        txtInfoBukuDipinjam.setEditable(false);
        txtInfoBukuDipinjam.setLineWrap(true);
        txtInfoBukuDipinjam.setWrapStyleWord(true);
        susunForm();
        return formKembali;
    }

    // Mode lebar: 1 pasang label-field per baris. Mode sempit: 2 pasang.
    private void susunForm() {
        int pasang = modeLebar ? 1 : 2;
        if (formPinjam != null) {
            susun(formPinjam, pasang, new String[]{
                "No. Peminjaman", "ID Anggota", "ID Petugas", "ID Buku",
                "Jumlah", "Kondisi Pinjam", "Tanggal Pinjam"
            }, new JComponent[]{
                txtNoPinjam, txtIdAnggota, txtIdPetugas, txtIdBuku,
                txtQty, txtKondisiPinjam, txtTglPinjam
            }, btnSimpanPinjam);
        }
        if (formKembali != null) {
            if (scrollInfo == null) {
                scrollInfo = new JScrollPane(txtInfoBukuDipinjam);
                scrollInfo.setMinimumSize(new Dimension(200, 60));
            }
            susun(formKembali, pasang, new String[]{
                "No. Peminjaman", "", "Detail Buku", "Tanggal Kembali", "Kondisi Kembali", "Hasil"
            }, new JComponent[]{
                txtCariNoPinjam, btnCariPinjam, scrollInfo, txtTglKembali, cmbKondisiKembali, lblHasilDenda
            }, btnProsesKembali);
        }
    }

    private void susun(JPanel panel, int pasang, String[] label, JComponent[] isi, JButton tombol) {
        panel.removeAll();
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < isi.length; i++) {
            g.gridy = i / pasang;
            g.gridx = (i % pasang) * 2;
            g.weightx = 0;
            panel.add(new JLabel(label[i]), g);
            g.gridx++;
            g.weightx = 1;
            panel.add(isi[i], g);
        }
        g.gridy = (isi.length + pasang - 1) / pasang;
        g.gridx = 0;
        g.gridwidth = pasang * 2;
        panel.add(tombol, g);
    }

    public void kosongkanFormPinjam() {
        txtNoPinjam.setText("");
        txtIdAnggota.setText("");
        txtIdBuku.setText("");
        txtQty.setText("1");
        txtNoPinjam.requestFocusInWindow();
    }

    private void stylingKomponen() {
        txtNoPinjam.putClientProperty("JTextField.placeholderText", "Contoh: PJM-001");
        txtTglPinjam.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
        txtTglKembali.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
        txtTglPinjam.setText(java.time.LocalDate.now().toString());
        txtTglKembali.setText(java.time.LocalDate.now().toString());

        btnSimpanPinjam.setBackground(ACCENT_DARK);
        btnSimpanPinjam.setForeground(Color.WHITE);
        btnSimpanPinjam.setFocusPainted(false);

        btnProsesKembali.setBackground(ACCENT_DARK);
        btnProsesKembali.setForeground(Color.WHITE);
        btnProsesKembali.setFocusPainted(false);

        btnCariPinjam.setBackground(BG_CANVAS);
        btnCariPinjam.setForeground(TEXT_PRIMARY);
        btnCariPinjam.setFocusPainted(false);
        btnCariPinjam.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true),
            new EmptyBorder(5, 12, 5, 12)
        ));
    }
}