package view.anggota;

import java.awt.Color;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Anggota;
import model.DetailPeminjaman;
import model.Peminjaman;
import net.miginfocom.swing.MigLayout;

/**
 * Panel riwayat peminjaman anggota. Dapat dipakai berdiri sendiri maupun
 * ditanam pada PanelAnggota.
 */
public class RiwayatPeminjamanPanel extends JPanel {

    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);

    private final JLabel lblAnggota = new JLabel("Pilih anggota pada tab Data Anggota untuk melihat riwayat.");
    private final JLabel lblRingkasan = new JLabel("0 transaksi • Total denda Rp0");
    private final JButton btnCetak = new JButton("Cetak Laporan");
    private final JButton btnRefresh = new JButton("Muat Ulang");

    private final DefaultTableModel tableModel;
    private final JTable tableRiwayat;
    private Anggota anggotaAktif;

    public RiwayatPeminjamanPanel() {
        String[] kolom = {
            "No. Pinjam", "Buku", "Tgl Pinjam", "Batas Kembali",
            "Tgl Kembali", "Status", "Denda (Rp)"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableRiwayat = new JTable(tableModel);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 0", "[grow]", "[][grow]"));
        setOpaque(false);

        JPanel header = new JPanel(new MigLayout("insets 0, fillx, gap 8", "[grow][]"));
        header.setOpaque(false);

        JLabel lblTitle = new JLabel("Riwayat Peminjaman");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitle.setForeground(TEXT_PRIMARY);

        lblAnggota.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblAnggota.setForeground(TEXT_MUTED);

        JPanel judulPanel = new JPanel(new MigLayout("insets 0, wrap 1, gap 0 2", "[grow]"));
        judulPanel.setOpaque(false);
        judulPanel.add(lblTitle);
        judulPanel.add(lblAnggota);

        btnCetak.putClientProperty("JButton.buttonType", "roundRect");
        btnCetak.setBackground(ACCENT_PRIMARY);
        btnCetak.setForeground(Color.WHITE);
        btnCetak.setFocusPainted(false);
        btnCetak.setEnabled(false);

        btnRefresh.putClientProperty("JButton.buttonType", "roundRect");
        btnRefresh.setFocusPainted(false);
        btnRefresh.setEnabled(false);

        header.add(judulPanel, "growx");
        header.add(btnRefresh);
        header.add(btnCetak);

        tableRiwayat.setRowHeight(28);
        tableRiwayat.setShowGrid(false);
        tableRiwayat.setShowHorizontalLines(true);
        tableRiwayat.setGridColor(BORDER_SOFT);
        tableRiwayat.setFillsViewportHeight(true);
        tableRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableRiwayat.getTableHeader().setReorderingAllowed(false);
        tableRiwayat.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tableRiwayat.getColumnModel().getColumn(1).setPreferredWidth(220);
        tableRiwayat.getColumnModel().getColumn(5).setPreferredWidth(95);
        tableRiwayat.getColumnModel().getColumn(6).setPreferredWidth(95);

        JScrollPane scroll = new JScrollPane(tableRiwayat);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scroll.getViewport().setBackground(BG_CARD);

        JPanel footer = new JPanel(new MigLayout("insets 8 2 0 2, fillx", "[grow]"));
        footer.setOpaque(false);
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRingkasan.setForeground(TEXT_PRIMARY);
        footer.add(lblRingkasan);

        add(header, "growx, wrap");
        add(scroll, "grow, wrap");
        add(footer, "growx");
    }

    public void setRiwayat(Anggota anggota, List<Peminjaman> daftar) {
        this.anggotaAktif = anggota;
        tableModel.setRowCount(0);

        if (anggota == null) {
            lblAnggota.setText("Pilih anggota pada tab Data Anggota untuk melihat riwayat.");
            lblRingkasan.setText("0 transaksi • Total denda Rp0");
            btnCetak.setEnabled(false);
            btnRefresh.setEnabled(false);
            return;
        }

        lblAnggota.setText(anggota.getNama() + " — " + anggota.getNoAnggota()
                + " • " + anggota.getStatusText());
        btnCetak.setEnabled(true);
        btnRefresh.setEnabled(true);

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        int totalDenda = 0;
        int jumlahTransaksi = 0;

        if (daftar != null) {
            jumlahTransaksi = daftar.size();
            for (Peminjaman p : daftar) {
                totalDenda += p.getTotalDenda();
                if (p.getDetails() == null || p.getDetails().isEmpty()) {
                    tableModel.addRow(new Object[]{
                        p.getNoPeminjaman(), "-", p.getTanggalPinjam(), p.getBatasKembali(),
                        p.getTanggalKembali() != null ? p.getTanggalKembali() : "-",
                        p.getStatus(), rupiah.format(p.getTotalDenda())
                    });
                } else {
                    for (DetailPeminjaman d : p.getDetails()) {
                        String judul = d.getJudulBuku() != null ? d.getJudulBuku() : "-";
                        if (d.getQty() > 1) {
                            judul += " (" + d.getQty() + " eks.)";
                        }
                        tableModel.addRow(new Object[]{
                            p.getNoPeminjaman(), judul, p.getTanggalPinjam(), p.getBatasKembali(),
                            p.getTanggalKembali() != null ? p.getTanggalKembali() : "-",
                            p.getStatus(), rupiah.format(p.getTotalDenda())
                        });
                    }
                }
            }
        }

        lblRingkasan.setText(jumlahTransaksi + " transaksi • Total denda " + rupiah.format(totalDenda));
    }

    public void clear() {
        setRiwayat(null, null);
    }

    public void cetakLaporan() {
        if (anggotaAktif == null || tableRiwayat.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada riwayat peminjaman yang dapat dicetak.",
                    "Cetak Laporan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        MessageFormat header = new MessageFormat(
                "Riwayat Peminjaman Anggota - " + anggotaAktif.getNama()
                + " (" + anggotaAktif.getNoAnggota() + ")");
        MessageFormat footer = new MessageFormat("Halaman {0,number,integer}");

        try {
            boolean dicetak = tableRiwayat.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (dicetak) {
                JOptionPane.showMessageDialog(this, "Laporan riwayat peminjaman berhasil dicetak.");
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencetak laporan: " + ex.getMessage(),
                    "Error Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Anggota getAnggotaAktif() {
        return anggotaAktif;
    }

    public JTable getTableRiwayat() {
        return tableRiwayat;
    }

    public JButton getBtnCetak() {
        return btnCetak;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }
}
