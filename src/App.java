import com.formdev.flatlaf.FlatLightLaf;
import config.DatabaseConfig;
import controller.AnggotaController;
import controller.BukuController;
import controller.JadwalShiftController;
import controller.KategoriController;
import controller.PetugasController;
import dao.AnggotaDAO;
import dao.BukuDAO;
import dao.JadwalShiftDAO;
import dao.KategoriDAO;
import dao.PetugasDAO;
import java.sql.Connection;
import java.sql.SQLException;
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

            try {
                Connection conn = DatabaseConfig.getConnection();
                KategoriDAO kategoriDAO = new KategoriDAO(conn);
                BukuDAO bukuDAO = new BukuDAO(conn);
                AnggotaDAO anggotaDAO = new AnggotaDAO(conn);   
                PetugasDAO petugasDAO = new PetugasDAO(conn);
                JadwalShiftDAO jadwalShiftDAO = new JadwalShiftDAO(conn);

                KategoriService kategoriService = new KategoriService(kategoriDAO);
                BukuService bukuService = new BukuService(bukuDAO);
                AnggotaService anggotaService = new AnggotaService(anggotaDAO);
                PetugasService petugasService = new PetugasService(petugasDAO);
                JadwalShiftService jadwalShiftService = new JadwalShiftService(jadwalShiftDAO, petugasDAO);

                BukuController bukuController = new BukuController(bukuService, kategoriService, frame.getBukuPanel());
                new KategoriController(kategoriService, frame.getKategoriPanel(), () -> {
                    bukuController.muatFilterKategori();
                    bukuController.muatData(bukuController.getCurrentPage());
                });
                new AnggotaController(anggotaService, frame.getAnggotaPanel());
                new PetugasController(petugasService, frame.getPetugasPanel());
                new JadwalShiftController(jadwalShiftService, frame.getJadwalShiftPanel());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Koneksi database gagal: " + ex.getMessage() +
                    "\nPastikan MySQL aktif dan database db_perpustakaan_kwitang sudah tersedia.",
                    "Peringatan Koneksi",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }
}