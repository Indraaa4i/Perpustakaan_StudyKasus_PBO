package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BG_CARD);
        tabbedPane.addTab("Peminjaman Buku", buatPanelPinjam());
        tabbedPane.addTab("Pengembalian & Denda Keterlambatan", buatPanelKembali());

        JPanel kartuTabel = new JPanel(new BorderLayout(8, 8));
        kartuTabel.setBackground(BG_CARD);
        kartuTabel.setBorder(new CompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true),
            new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTabel = new JLabel("Daftar Transaksi Sirkulasi");
        lblTabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTabel.setForeground(TEXT_PRIMARY);

        tblPeminjaman.setRowHeight(26);
        tblPeminjaman.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblPeminjaman.setFillsViewportHeight(true);

        JScrollPane scrollTabel = new JScrollPane(tblPeminjaman);
        scrollTabel.setBorder(new LineBorder(BORDER_SOFT, 1, true));

        kartuTabel.add(lblTabel, BorderLayout.NORTH);
        kartuTabel.add(scrollTabel, BorderLayout.CENTER);

        konten.add(tabbedPane, BorderLayout.NORTH);
        konten.add(kartuTabel, BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatPanelPinjam() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        row = tambahBarisField(card, gbc, row, "No. Peminjaman", txtNoPinjam, "ID Anggota", txtIdAnggota);
        row = tambahBarisField(card, gbc, row, "ID Petugas", txtIdPetugas, "ID Buku", txtIdBuku);
        row = tambahBarisField(card, gbc, row, "Jumlah (Qty)", txtQty, "Kondisi Pinjam", txtKondisiPinjam);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        card.add(new JLabel("Tanggal Pinjam (YYYY-MM-DD)"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(txtTglPinjam, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        card.add(btnSimpanPinjam, gbc);
        gbc.gridwidth = 1;

        return card;
    }

    private int tambahBarisField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String labelKiri,
            JTextField fieldKiri,
            String labelKanan,
            JTextField fieldKanan
    ) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(labelKiri), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(fieldKiri, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        panel.add(new JLabel(labelKanan), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;
        panel.add(fieldKanan, gbc);

        return row + 1;
    }

    private JPanel buatPanelKembali() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_SOFT, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cariPanel.setOpaque(false);
        cariPanel.add(new JLabel("No. Peminjaman:"));
        cariPanel.add(txtCariNoPinjam);
        cariPanel.add(btnCariPinjam);

        txtInfoBukuDipinjam.setEditable(false);
        txtInfoBukuDipinjam.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtInfoBukuDipinjam.setBackground(BG_CANVAS);
        txtInfoBukuDipinjam.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollInfo = new JScrollPane(txtInfoBukuDipinjam);
        scrollInfo.setBorder(new LineBorder(BORDER_SOFT, 1, true));

        JPanel aksiPanel = new JPanel(new GridBagLayout());
        aksiPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        aksiPanel.add(new JLabel("Tanggal Kembali (YYYY-MM-DD)"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        aksiPanel.add(txtTglKembali, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        aksiPanel.add(new JLabel("Kondisi Kembali"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        aksiPanel.add(cmbKondisiKembali, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        aksiPanel.add(new JLabel("Hasil Perhitungan"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1;
        lblHasilDenda.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblHasilDenda.setForeground(TEXT_PRIMARY);
        aksiPanel.add(lblHasilDenda, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0.5;
        aksiPanel.add(btnProsesKembali, gbc);

        card.add(cariPanel, BorderLayout.NORTH);
        card.add(scrollInfo, BorderLayout.CENTER);
        card.add(aksiPanel, BorderLayout.SOUTH);

        return card;
    }

    private void stylingKomponen() {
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