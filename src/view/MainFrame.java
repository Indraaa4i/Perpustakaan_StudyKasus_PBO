package view;

import config.DatabaseConfig;
import controller.SirkulasiController;
import dao.SirkulasiDAO;
import model.MenuItem;
import net.miginfocom.swing.MigLayout;
import service.SirkulasiService;
import view.anggota.PanelAnggota;
import view.buku.BukuPanel;
import view.buku.KategoriPanel;
import view.menu.PanelMenu;
import view.petugas.PanelJadwalShift;
import view.petugas.PanelPetugas;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

/**
 * Frame Utama aplikasi Perpustakaan Kawasan Kwitang.
 * Struktur: Sidebar gelap (#1B2430) + Header putih + Area konten CardLayout (#F1F5F9).
 */
public class MainFrame extends JFrame {

    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_DATA_BUKU = "DATA_BUKU";
    public static final String CARD_KATEGORI_KOLEKSI = "KATEGORI_KOLEKSI";
    public static final String CARD_ANGGOTA = "ANGGOTA";
    public static final String CARD_PETUGAS = "PETUGAS";
    public static final String CARD_JADWAL_SHIFT = "JADWAL_SHIFT";
    public static final String CARD_SIRKULASI = "SIRKULASI";

    private static final Color SIDEBAR_BG = new Color(0x1B2430);
    private static final Color HEADER_BG = Color.WHITE;
    private static final Color CONTENT_BG = new Color(0xF1F5F9);
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);

    private final PanelMenu sidebarMenu = new PanelMenu();
    private final JPanel headerPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final JLabel lblHeaderTitle = new JLabel("Data Koleksi Buku");
    private final JLabel lblPetugas = new JLabel("Petugas Perpustakaan");

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final BukuPanel bukuPanel = new BukuPanel();
    private final KategoriPanel kategoriPanel = new KategoriPanel();
    private final PanelAnggota anggotaPanel = new PanelAnggota();
    private final PanelPetugas petugasPanel = new PanelPetugas();
    private final PanelJadwalShift jadwalShiftPanel = new PanelJadwalShift();
    private TransaksiSirkulasiPanel sirkulasiPanel;

    public MainFrame() {
        setTitle("Sistem Manajemen Perpustakaan — Kawasan Kwitang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(780, 560));
        setLocationRelativeTo(null);

        initPanels();
        initSidebarMenu();

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebarMenu, BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);
        setContentPane(root);

        showBuku();
    }

    private void initPanels() {
        sidebarMenu.setBackground(SIDEBAR_BG);
        sidebarMenu.setPreferredSize(new Dimension(240, 0));
        sidebarMenu.setMinimumSize(new Dimension(200, 0));

        headerPanel.setLayout(new MigLayout("insets 12 24, fill, hidemode 3", "[grow, fill, 0::][pref!]", "[center]"));
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));
        headerPanel.setMinimumSize(new Dimension(0, 60));
        headerPanel.setPreferredSize(new Dimension(0, 64));

        lblHeaderTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblHeaderTitle.setForeground(new Color(0x0F172A));

        lblPetugas.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPetugas.setForeground(new Color(0x334155));
        lblPetugas.setOpaque(true);
        lblPetugas.setBackground(new Color(0xF1F5F9));
        lblPetugas.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        headerPanel.add(lblHeaderTitle, "growx, wmin 0, shrinkprio 200, aligny center");
        headerPanel.add(lblPetugas, "gapleft 12, shrink 0, aligny center");

        contentPanel.setBackground(CONTENT_BG);
        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(bukuPanel, CARD_DATA_BUKU);
        contentPanel.add(kategoriPanel, CARD_KATEGORI_KOLEKSI);
        contentPanel.add(anggotaPanel, CARD_ANGGOTA);
        contentPanel.add(petugasPanel, CARD_PETUGAS);
        contentPanel.add(jadwalShiftPanel, CARD_JADWAL_SHIFT);
    }

    private void initSidebarMenu() {
        sidebarMenu.addMenu(new MenuItem("Dashboard", CARD_DASHBOARD, e -> showDashboard()));

        MenuItem menuDataBuku = new MenuItem("Data Buku", CARD_DATA_BUKU, e -> showBuku());
        MenuItem menuKategori = new MenuItem("Kategori Koleksi", CARD_KATEGORI_KOLEKSI, e -> showKategori());
        sidebarMenu.addMenu(new MenuItem("Koleksi Buku", null, null, menuDataBuku, menuKategori));

        sidebarMenu.addMenu(new MenuItem("Data Anggota", CARD_ANGGOTA, e -> showAnggota()));

        MenuItem menuDataPetugas = new MenuItem("Data Petugas", CARD_PETUGAS, e -> showPetugas());
        MenuItem menuJadwalShift = new MenuItem("Jadwal Shift", CARD_JADWAL_SHIFT, e -> showJadwalShift());
        sidebarMenu.addMenu(new MenuItem("Manajemen Petugas", null, null, menuDataPetugas, menuJadwalShift));

        sidebarMenu.addMenu(new MenuItem("Transaksi Sirkulasi", CARD_SIRKULASI, e -> showTransaksiSirkulasi()));
    }

    public void showDashboard() {
        switchCard(CARD_DASHBOARD, "Dashboard");
    }

    public void showBuku() {
        switchCard(CARD_DATA_BUKU, "Koleksi Buku — Data Buku");
    }

    public void showKategori() {
        switchCard(CARD_KATEGORI_KOLEKSI, "Koleksi Buku — Kategori Koleksi");
    }

    public void showAnggota() {
        switchCard(CARD_ANGGOTA, "Manajemen Anggota — Data Anggota");
    }

    public void showPetugas() {
        switchCard(CARD_PETUGAS, "Manajemen Petugas — Data Petugas");
    }

    public void showJadwalShift() {
        switchCard(CARD_JADWAL_SHIFT, "Manajemen Petugas — Jadwal Shift");
    }

    public void showTransaksiSirkulasi() {
        if (sirkulasiPanel == null) {
            try {
                Connection conn = DatabaseConfig.getConnection();
                SirkulasiDAO dao = new SirkulasiDAO(conn);
                SirkulasiService service = new SirkulasiService(conn, dao);

                TransaksiSirkulasiPanel panel = new TransaksiSirkulasiPanel();
                new SirkulasiController(service, panel);

                sirkulasiPanel = panel;
                contentPanel.add(sirkulasiPanel, CARD_SIRKULASI);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat modul Transaksi Sirkulasi: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        }
        switchCard(CARD_SIRKULASI, "Transaksi Sirkulasi");
    }

    private void switchCard(String cardName, String headerTitle) {
        lblHeaderTitle.setText(headerTitle);
        sidebarMenu.setActiveMenu(cardName);
        cardLayout.show(contentPanel, cardName);
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.add(headerPanel, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    public BukuPanel getBukuPanel() {
        return bukuPanel;
    }

    public KategoriPanel getKategoriPanel() {
        return kategoriPanel;
    }

    public PanelAnggota getAnggotaPanel() {
        return anggotaPanel;
    }

    public PanelPetugas getPetugasPanel() {
        return petugasPanel;
    }

    public PanelJadwalShift getJadwalShiftPanel() {
        return jadwalShiftPanel;
    }
}
