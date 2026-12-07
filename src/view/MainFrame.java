package view;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

/**
 * Frame Utama aplikasi Perpustakaan (kerangka saja).
 * Struktur: Sidebar (kiri) + Header (atas) + Konten (tengah).
 */
public class MainFrame extends JFrame {

    private static final Color SIDEBAR_BG = new Color(0x1E293B);
    private static final Color HEADER_BG = Color.WHITE;
    private static final Color CONTENT_BG = new Color(0xF1F5F9);

    private final JPanel sidebarPanel = new JPanel();
    private final JPanel headerPanel = new JPanel();
    private final JPanel contentPanel = new JPanel();

    public MainFrame() {
        setTitle("Sistem Informasi Perpustakaan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        initPanels();

        // Root: sidebar di kiri, area utama di tengah
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private void initPanels() {
        sidebarPanel.setLayout(new MigLayout("insets 0, gap 0, fillx, wrap 1", "[grow]", ""));
        sidebarPanel.setBackground(SIDEBAR_BG);
        sidebarPanel.setPreferredSize(new Dimension(240, 0));

        headerPanel.setLayout(new MigLayout("insets 16 24 16 24, fillx", "[grow]"));
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE2E8F0)));
        headerPanel.setPreferredSize(new Dimension(0, 64));

        contentPanel.setLayout(new MigLayout("insets 24, fill"));
        contentPanel.setBackground(CONTENT_BG);
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.add(headerPanel, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }
}