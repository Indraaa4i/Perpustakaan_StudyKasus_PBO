package view;

import config.DatabaseConfig;
import controller.SirkulasiController;
import dao.SirkulasiDAO;
import net.miginfocom.swing.MigLayout;
import service.SirkulasiService;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

/**
 * Frame Utama aplikasi Perpustakaan.
 * Struktur: Sidebar (kiri) + Header (atas) + Konten (tengah).
 */
public class MainFrame extends JFrame {

    private static final Color SIDEBAR_BG = new Color(0x1E293B);
    private static final Color HEADER_BG = Color.WHITE;
    private static final Color CONTENT_BG = new Color(0xF1F5F9);

    private final JPanel sidebarPanel = new JPanel();
    private final JPanel headerPanel = new JPanel();
    private final JPanel contentPanel = new JPanel();

    private final JLabel lblHeaderTitle = new JLabel("Dashboard");

    public MainFrame() {
        setTitle("Perpustakaan Kwitang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        initPanels();
        initSidebarMenu();

        // Root: sidebar di kiri, area utama di tengah
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private void initPanels() {
        sidebarPanel.setLayout(new MigLayout("insets 16, gap 8, fillx, wrap 1", "[grow]", ""));
        sidebarPanel.setBackground(SIDEBAR_BG);
        sidebarPanel.setPreferredSize(new Dimension(240, 0));

        headerPanel.setLayout(new MigLayout("insets 16 24 16 24, fillx", "[grow]"));
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE2E8F0)));
        headerPanel.setPreferredSize(new Dimension(0, 64));

        lblHeaderTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblHeaderTitle.setForeground(new Color(0x0F172A));
        headerPanel.add(lblHeaderTitle, "growx");

        contentPanel.setLayout(new MigLayout("insets 24, fill"));
        contentPanel.setBackground(CONTENT_BG);
    }

    private void initSidebarMenu() {
        JLabel lblBrand = new JLabel("Perpustakaan Kwitang");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblBrand.setForeground(Color.WHITE);
        sidebarPanel.add(lblBrand, "gapbottom 12");

        JButton btnMenuSirkulasi = new JButton("Transaksi Sirkulasi");
        btnMenuSirkulasi.setFocusPainted(false);
        btnMenuSirkulasi.addActionListener(e -> showTransaksiSirkulasi());
        sidebarPanel.add(btnMenuSirkulasi, "growx");
    }

    public void showTransaksiSirkulasi() {
        try {
            Connection conn = DatabaseConfig.getConnection();
            SirkulasiDAO dao = new SirkulasiDAO(conn);
            SirkulasiService service = new SirkulasiService(conn, dao);

            TransaksiSirkulasiPanel panel = new TransaksiSirkulasiPanel();
            new SirkulasiController(service, panel);

            lblHeaderTitle.setText("Transaksi Sirkulasi");
            contentPanel.removeAll();
            contentPanel.add(panel, "grow, push");
            contentPanel.revalidate();
            contentPanel.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat modul Transaksi Sirkulasi: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.add(headerPanel, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }
}