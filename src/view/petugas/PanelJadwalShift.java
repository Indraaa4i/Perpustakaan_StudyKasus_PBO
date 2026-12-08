package view.petugas;

import java.awt.Color;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import model.JadwalShift;
import model.Petugas;
import net.miginfocom.swing.MigLayout;
import service.JadwalShiftService;

public class PanelJadwalShift extends JPanel {

    private static final Color BG_CONTENT = new Color(0xF1F5F9);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_MUTED = new Color(0x64748B);
    private static final Color ACCENT_PRIMARY = new Color(0x2563EB);
    private static final Color ACCENT_DARK = new Color(0x1B2430);
    private static final Color ACCENT_DANGER = new Color(0xDC2626);
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");

    private final JComboBox<Petugas> cmbPetugas = new JComboBox<>();
    private final JComboBox<String> cmbHari =
            new JComboBox<>(JadwalShiftService.HARI);
    private final JTextField txtJamMulai = new JTextField();
    private final JTextField txtJamSelesai = new JTextField();
    private final JTextField txtKeterangan = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});

    private final JButton btnSimpan = new JButton("Simpan Jadwal");
    private final JButton btnReset = new JButton("Reset");
    private final JLabel lblFormTitle = new JLabel("Tambah Jadwal Shift");

    private final JTextField txtCari = new JTextField();
    private final JComboBox<Object> cmbFilterPetugas = new JComboBox<>();
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnHapus = new JButton("Hapus Terpilih");
    private final JLabel lblCount = new JLabel("0 jadwal");

    private final DefaultTableModel tableModel;
    private final JTable tableJadwal;
    private List<JadwalShift> currentData = new ArrayList<>();
    private int selectedId = 0;

    public PanelJadwalShift() {
        String[] kolom = {
            "ID", "Petugas", "Hari", "Jam Mulai", "Jam Selesai", "Keterangan", "Status"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableJadwal = new JTable(tableModel);
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new MigLayout("fill, insets 24, gap 16", "[350!][grow, fill]", "[][grow]"));
        setBackground(BG_CONTENT);

        JPanel pageHead = new JPanel(new MigLayout("insets 0, wrap 1, gap 0 2", "[grow]"));
        pageHead.setOpaque(false);

        JLabel lblTitle = new JLabel("Jadwal Shift Petugas");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel(
                "Atur jadwal kerja petugas per hari, validasi bentrok jam, dan status jadwal");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pageHead.add(lblTitle);
        pageHead.add(lblSub);

        add(pageHead, "span 2, growx, wrap");
        add(createFormCard(), "top");
        add(createDataCard(), "grow");
    }

    private JPanel createFormCard() {
        txtJamMulai.putClientProperty("JTextField.placeholderText", "08:00");
        txtJamSelesai.putClientProperty("JTextField.placeholderText", "16:00");
        txtKeterangan.putClientProperty("JTextField.placeholderText", "Keterangan (opsional)");

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblFormTitle.setForeground(TEXT_PRIMARY);

        styleButton(btnSimpan, ACCENT_PRIMARY, Color.WHITE);
        btnReset.putClientProperty("JButton.buttonType", "roundRect");
        btnReset.setFocusPainted(false);

        JPanel formCard = new JPanel(new MigLayout("wrap 1, insets 18, gap 0 5, fillx", "[grow, fill]"));
        formCard.setBackground(BG_CARD);
        formCard.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        formCard.add(lblFormTitle, "gapbottom 8");
        formCard.add(createFieldLabel("Petugas *"));
        formCard.add(cmbPetugas, "gapbottom 4");
        formCard.add(createFieldLabel("Hari *"));
        formCard.add(cmbHari, "gapbottom 4");
        formCard.add(createFieldLabel("Jam Mulai (HH:mm) *"));
        formCard.add(txtJamMulai, "gapbottom 4");
        formCard.add(createFieldLabel("Jam Selesai (HH:mm) *"));
        formCard.add(txtJamSelesai, "gapbottom 4");
        formCard.add(createFieldLabel("Keterangan"));
        formCard.add(txtKeterangan, "gapbottom 4");
        formCard.add(createFieldLabel("Status Jadwal"));
        formCard.add(cmbStatus, "gapbottom 6");

        JLabel lblInfo = new JLabel("<html>Jadwal aktif tidak boleh bertabrakan dengan jadwal aktif "
                + "petugas lain pada hari yang sama.</html>");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblInfo.setForeground(TEXT_MUTED);
        formCard.add(lblInfo, "gapbottom 12, growx");

        JPanel formActions = new JPanel(new MigLayout("insets 0, gap 8 0, fillx", "[grow][pref!]"));
        formActions.setOpaque(false);
        formActions.add(btnSimpan, "growx");
        formActions.add(btnReset);
        formCard.add(formActions);

        return formCard;
    }

    private JPanel createDataCard() {
        configureTable();

        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama petugas, hari, atau keterangan...");
        styleButton(btnCari, ACCENT_DARK, Color.WHITE);
        styleButton(btnHapus, ACCENT_DANGER, Color.WHITE);

        JPanel toolbar = new JPanel(new MigLayout(
                "insets 0, gap 8 0, fillx", "[grow, 230::][170!][][][]"));
        toolbar.setOpaque(false);
        toolbar.add(txtCari, "growx");
        toolbar.add(cmbFilterPetugas, "growx");
        toolbar.add(btnCari);
        toolbar.add(btnHapus);

        JPanel infoRow = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        infoRow.setOpaque(false);
        JLabel lblTableTitle = new JLabel("Daftar Jadwal Shift");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTableTitle.setForeground(TEXT_PRIMARY);
        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);
        infoRow.add(lblTableTitle, "growx");
        infoRow.add(lblCount);

        JScrollPane scroll = new JScrollPane(tableJadwal);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        scroll.getViewport().setBackground(BG_CARD);

        JPanel card = new JPanel(new MigLayout("fill, insets 16", "[grow]", "[][][grow]"));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        card.add(toolbar, "growx, wrap");
        card.add(infoRow, "growx, gaptop 10, wrap");
        card.add(scroll, "grow");

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private void configureTable() {
        tableJadwal.setRowHeight(30);
        tableJadwal.setShowGrid(false);
        tableJadwal.setShowHorizontalLines(true);
        tableJadwal.setGridColor(BORDER_SOFT);
        tableJadwal.setFillsViewportHeight(true);
        tableJadwal.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableJadwal.getTableHeader().setReorderingAllowed(false);
        tableJadwal.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        TableColumnModel cols = tableJadwal.getColumnModel();
        cols.getColumn(0).setPreferredWidth(50);
        cols.getColumn(0).setMaxWidth(65);
        cols.getColumn(1).setPreferredWidth(190);
        cols.getColumn(2).setPreferredWidth(90);
        cols.getColumn(3).setPreferredWidth(85);
        cols.getColumn(4).setPreferredWidth(85);
        cols.getColumn(5).setPreferredWidth(220);
        cols.getColumn(6).setPreferredWidth(80);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
    }

    public void setDaftarPetugas(List<Petugas> list) {
        Object selectedForm = cmbPetugas.getSelectedItem();
        int selectedFormId = selectedForm instanceof Petugas ? ((Petugas) selectedForm).getId() : 0;
        Object selectedFilter = cmbFilterPetugas.getSelectedItem();
        int selectedFilterId = selectedFilter instanceof Petugas
                ? ((Petugas) selectedFilter).getId() : 0;

        cmbPetugas.removeAllItems();
        cmbFilterPetugas.removeAllItems();
        cmbFilterPetugas.addItem("Semua Petugas");

        for (Petugas p : list) {
            cmbPetugas.addItem(p);
            cmbFilterPetugas.addItem(p);
            if (p.getId() == selectedFormId) {
                cmbPetugas.setSelectedItem(p);
            }
            if (p.getId() == selectedFilterId) {
                cmbFilterPetugas.setSelectedItem(p);
            }
        }
    }

    public void setDataJadwal(List<JadwalShift> list) {
        this.currentData = new ArrayList<>(list);
        tableModel.setRowCount(0);
        for (JadwalShift j : list) {
            tableModel.addRow(new Object[]{
                j.getId(),
                j.getNamaPetugas(),
                j.getHari(),
                j.getJamMulai() != null ? j.getJamMulai().format(JAM) : "-",
                j.getJamSelesai() != null ? j.getJamSelesai().format(JAM) : "-",
                j.getKeterangan() != null ? j.getKeterangan() : "",
                j.getStatusText()
            });
        }
        lblCount.setText("(" + list.size() + " jadwal)");
    }

    public void isiFormDariBaris(int row) {
        JadwalShift j = getJadwalAt(row);
        if (j == null) {
            return;
        }
        selectedId = j.getId();
        for (int i = 0; i < cmbPetugas.getItemCount(); i++) {
            Petugas p = cmbPetugas.getItemAt(i);
            if (p.getId() == j.getIdPetugas()) {
                cmbPetugas.setSelectedIndex(i);
                break;
            }
        }
        cmbHari.setSelectedItem(j.getHari());
        txtJamMulai.setText(j.getJamMulai() != null ? j.getJamMulai().format(JAM) : "");
        txtJamSelesai.setText(j.getJamSelesai() != null ? j.getJamSelesai().format(JAM) : "");
        txtKeterangan.setText(j.getKeterangan() != null ? j.getKeterangan() : "");
        cmbStatus.setSelectedItem(j.isAktif() ? "Aktif" : "Nonaktif");
        lblFormTitle.setText("Edit Jadwal #" + selectedId);
        btnSimpan.setText("Perbarui Jadwal");
    }

    public JadwalShift getFormJadwal() {
        JadwalShift j = new JadwalShift();
        j.setId(selectedId);
        Petugas p = (Petugas) cmbPetugas.getSelectedItem();
        j.setIdPetugas(p != null ? p.getId() : 0);
        j.setNamaPetugas(p != null ? p.getNama() : null);
        j.setHari((String) cmbHari.getSelectedItem());
        LocalTime mulai = null;
        LocalTime selesai = null;
        try {
            if (!txtJamMulai.getText().isBlank()) {
                mulai = JadwalShiftService.parseJam(txtJamMulai.getText());
            }
            if (!txtJamSelesai.getText().isBlank()) {
                selesai = JadwalShiftService.parseJam(txtJamSelesai.getText());
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        }
        j.setJamMulai(mulai);
        j.setJamSelesai(selesai);
        j.setKeterangan(txtKeterangan.getText().trim());
        j.setAktif("Aktif".equals(cmbStatus.getSelectedItem()));
        return j;
    }

    public void clearForm() {
        selectedId = 0;
        if (cmbPetugas.getItemCount() > 0) {
            cmbPetugas.setSelectedIndex(0);
        }
        cmbHari.setSelectedIndex(0);
        txtJamMulai.setText("");
        txtJamSelesai.setText("");
        txtKeterangan.setText("");
        cmbStatus.setSelectedIndex(0);
        tableJadwal.clearSelection();
        lblFormTitle.setText("Tambah Jadwal Shift");
        btnSimpan.setText("Simpan Jadwal");
    }

    public JadwalShift getJadwalAt(int row) {
        if (row >= 0 && row < currentData.size()) {
            return currentData.get(row);
        }
        return null;
    }

    public JadwalShift getSelectedJadwal() {
        return getJadwalAt(tableJadwal.getSelectedRow());
    }

    public int getSelectedId() {
        return selectedId;
    }

    public Integer getFilterPetugasId() {
        Object selected = cmbFilterPetugas.getSelectedItem();
        if (selected instanceof Petugas) {
            return ((Petugas) selected).getId();
        }
        return null;
    }

    public String getKeyword() {
        return txtCari.getText();
    }

    public JButton getBtnSimpan() { return btnSimpan; }
    public JButton getBtnReset() { return btnReset; }
    public JButton getBtnCari() { return btnCari; }
    public JButton getBtnHapus() { return btnHapus; }
    public JTextField getTxtCari() { return txtCari; }
    public JComboBox<Object> getCmbFilterPetugas() { return cmbFilterPetugas; }
    public JComboBox<Petugas> getCmbPetugas() { return cmbPetugas; }
    public JTable getTableJadwal() { return tableJadwal; }
}
