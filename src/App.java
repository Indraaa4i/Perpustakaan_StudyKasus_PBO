import com.formdev.flatlaf.FlatLightLaf;
import config.DatabaseConfig;
import controller.BukuController;
import controller.KategoriController;
import dao.BukuDAO;
import dao.KategoriDAO;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.BukuService;
import service.KategoriService;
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

                KategoriService kategoriService = new KategoriService(kategoriDAO);
                BukuService bukuService = new BukuService(bukuDAO);

                new KategoriController(kategoriService, frame.getKategoriPanel());
                new BukuController(bukuService, kategoriService, frame.getBukuPanel());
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
