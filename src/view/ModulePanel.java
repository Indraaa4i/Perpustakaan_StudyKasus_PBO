package view;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panel modul generik: judul, toolbar (cari + tombol aksi), dan tabel data.
 * Nanti bisa diganti/di-extend untuk tiap modul sesuai pembagian tugas.
 */
public class ModulePanel extends JPanel {

    protected final DefaultTableModel tableModel;
    protected final JTable table;
    protected final JTextField txtCari = new JTextField();
    protected final JButton btnTambah = new JButton("Tambah");
    protected final JButton btnUbah = new JButton("Ubah");
    protected final JButton btnHapus = new JButton("Hapus");

    public ModulePanel(String title, String subtitle, String[] columns, Object[][] data) {
        setLayout(new MigLayout("insets 24, fill", "[grow]", "[][grow]"));
        setBackground(new Color(0xF1F5F9));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, 16f));
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setForeground(new Color(0x64748B));

        JPanel head = new JPanel(new MigLayout("insets 0, wrap 1", "[grow]", "[]2[]"));
        head.setOpaque(false);
        head.add(lblTitle);
        head.add(lblSub);

        // Toolbar
        txtCari.putClientProperty("JTextField.placeholderText", "Cari...");
        btnTambah.putClientProperty("JButton.buttonType", "roundRect");
        btnTambah.setBackground(new Color(0x2563EB));
        btnTambah.setForeground(Color.WHITE);

        JPanel toolbar = new JPanel(new MigLayout("insets 0", "[300!][grow][][][]"));
        toolbar.setOpaque(false);
        toolbar.add(txtCari, "growx");
        toolbar.add(new JLabel(), "growx");
        toolbar.add(btnTambah);
        toolbar.add(btnUbah);
        toolbar.add(btnHapus);

        JPanel top = new JPanel(new MigLayout("insets 0, fillx, wrap 1", "[grow]", "[]12[]"));
        top.setOpaque(false);
        top.add(head, "growx");
        top.add(toolbar, "growx");

        // Tabel
        tableModel = new DefaultTableModel(data, columns) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xE2E8F0));
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xE2E8F0)));
        scroll.getViewport().setBackground(Color.WHITE);

        add(top, "growx, wrap");
        add(scroll, "grow, gaptop 12");
    }
}