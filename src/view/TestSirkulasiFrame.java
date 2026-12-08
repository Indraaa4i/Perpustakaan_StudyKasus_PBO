// package view;

// import config.DatabaseConfig;
// import controller.SirkulasiController;
// import dao.SirkulasiDAO;
// import service.SirkulasiService;

// import javax.swing.JFrame;
// import javax.swing.JOptionPane;
// import javax.swing.SwingUtilities;
// import java.sql.Connection;

// public class TestSirkulasiFrame extends JFrame {

//     public TestSirkulasiFrame() {
//         setTitle("Transaksi Sirkulasi Perpustakaan Kwitang");
//         setSize(960, 640);
//         setLocationRelativeTo(null);
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

//         try {
//             Connection conn = DatabaseConfig.getConnection();
//             SirkulasiDAO dao = new SirkulasiDAO(conn);
//             SirkulasiService service = new SirkulasiService(conn, dao);
//             TransaksiSirkulasiPanel panel = new TransaksiSirkulasiPanel();
//             new SirkulasiController(service, panel);

//             setContentPane(panel);
//         } catch (Exception ex) {
//             JOptionPane.showMessageDialog(
//                 this,
//                 "Gagal menghubungkan ke database: " + ex.getMessage(),
//                 "Error Koneksi",
//                 JOptionPane.ERROR_MESSAGE
//             );
//         }
//     }

//     public static void main(String[] args) {
//         SwingUtilities.invokeLater(() -> new TestSirkulasiFrame().setVisible(true));
//     }
// }