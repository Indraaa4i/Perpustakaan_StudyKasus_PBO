import api.ApiClient;
import api.KoleksiRealtimeClient;
import com.formdev.flatlaf.FlatLightLaf;
import config.DatabaseConfig;
import controller.AnggotaController;
import controller.BukuController;
import controller.JadwalShiftController;
import controller.KategoriController;
import controller.PetugasController;
import dao.AnggotaDAO;
import dao.JadwalShiftDAO;
import dao.PetugasDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.AnggotaService;
import service.BukuService;
import service.JadwalShiftService;
import service.KategoriService;
import service.PetugasService;
import view.MainFrame;

public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Gagal memuat FlatLaf: " + ex.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            // Modul Koleksi Buku (Data Buku & Kategori): 3-Tier REST API + WebSocket Realtime
            String clientId = UUID.randomUUID().toString();
            ApiClient koleksiApi = new ApiClient(clientId);
            KoleksiRealtimeClient koleksiRealtime = new KoleksiRealtimeClient();

            KategoriService kategoriService = new KategoriService(koleksiApi);
            BukuService bukuService = new BukuService(koleksiApi);

            BukuController bukuController = new BukuController(
                bukuService,
                kategoriService,
                frame.getBukuPanel(),
                koleksiRealtime,
                clientId
            );
            new KategoriController(
                kategoriService,
                frame.getKategoriPanel(),
                () -> {
                    bukuController.muatFilterKategori();
                    bukuController.muatData(bukuController.getCurrentPage());
                },
                koleksiRealtime,
                clientId
            );

            // Modul lain yang masih 2-Tier JDBC langsung (Anggota & Petugas)
            try {
                Connection conn = DatabaseConfig.getConnection();
                AnggotaDAO anggotaDAO = new AnggotaDAO(conn);
                PetugasDAO petugasDAO = new PetugasDAO(conn);
                JadwalShiftDAO jadwalShiftDAO = new JadwalShiftDAO(conn);

                AnggotaService anggotaService = new AnggotaService(anggotaDAO);
                PetugasService petugasService = new PetugasService(petugasDAO);
                JadwalShiftService jadwalShiftService = new JadwalShiftService(jadwalShiftDAO, petugasDAO);

                new AnggotaController(anggotaService, frame.getAnggotaPanel());
                new PetugasController(petugasService, frame.getPetugasPanel());
                new JadwalShiftController(jadwalShiftService, frame.getJadwalShiftPanel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Koneksi database langsung gagal (untuk modul 2-tier): " + ex.getMessage() +
                    "\nPastikan MySQL aktif dan database db_perpustakaan_kwitang sudah tersedia.",
                    "Peringatan Koneksi",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }
}
