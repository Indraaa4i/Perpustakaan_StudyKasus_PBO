package service;

import dao.JadwalShiftDAO;
import dao.PetugasDAO;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;
import model.JadwalShift;
import model.Petugas;

public class JadwalShiftService {
    public static final String[] HARI = {
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    };

    private final JadwalShiftDAO jadwalDAO;
    private final PetugasDAO petugasDAO;

    public JadwalShiftService(JadwalShiftDAO jadwalDAO, PetugasDAO petugasDAO) {
        this.jadwalDAO = jadwalDAO;
        this.petugasDAO = petugasDAO;
    }

    public List<JadwalShift> cariJadwal(String keyword, Integer idPetugas) throws SQLException {
        return jadwalDAO.search(keyword, idPetugas);
    }

    public List<JadwalShift> getJadwalPetugas(int idPetugas) throws SQLException {
        return jadwalDAO.findByPetugas(idPetugas);
    }

    public List<Petugas> getDaftarPetugasAktif() throws SQLException {
        return petugasDAO.search(null, true);
    }

    public boolean tambahJadwal(JadwalShift j) throws SQLException {
        validasiJadwal(j, 0);
        return jadwalDAO.insert(j);
    }

    public boolean ubahJadwal(JadwalShift j) throws SQLException {
        if (j.getId() <= 0) {
            throw new IllegalArgumentException("ID jadwal tidak valid.");
        }
        validasiJadwal(j, j.getId());
        return jadwalDAO.update(j);
    }

    public boolean hapusJadwal(int id) throws SQLException {
        return jadwalDAO.delete(id);
    }

    private void validasiJadwal(JadwalShift j, int excludeId) throws SQLException {
        if (j == null) {
            throw new IllegalArgumentException("Data jadwal tidak boleh kosong.");
        }
        if (j.getIdPetugas() <= 0) {
            throw new IllegalArgumentException("Petugas wajib dipilih.");
        }
        Petugas petugas = petugasDAO.findById(j.getIdPetugas());
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas yang dipilih tidak ditemukan.");
        }
        if (!petugas.isAktif()) {
            throw new IllegalArgumentException("Petugas yang dipilih sedang nonaktif.");
        }
        if (j.getHari() == null || j.getHari().isBlank()) {
            throw new IllegalArgumentException("Hari wajib dipilih.");
        }
        boolean hariValid = false;
        for (String hari : HARI) {
            if (hari.equalsIgnoreCase(j.getHari())) {
                hariValid = true;
                j.setHari(hari);
                break;
            }
        }
        if (!hariValid) {
            throw new IllegalArgumentException("Hari tidak valid.");
        }
        if (j.getJamMulai() == null || j.getJamSelesai() == null) {
            throw new IllegalArgumentException("Jam mulai dan jam selesai wajib diisi (format HH:mm).");
        }
        if (!j.getJamSelesai().isAfter(j.getJamMulai())) {
            throw new IllegalArgumentException("Jam selesai harus lebih besar dari jam mulai.");
        }
        if (j.isAktif() && jadwalDAO.existsBentrok(
                j.getIdPetugas(), j.getHari(), j.getJamMulai(), j.getJamSelesai(), excludeId)) {
            throw new IllegalStateException(
                    "Jadwal bertabrakan dengan jadwal aktif lain milik petugas pada hari yang sama.");
        }
    }

    public static LocalTime parseJam(String teks) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException("Jam wajib diisi dengan format HH:mm.");
        }
        try {
            return LocalTime.parse(teks.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Format jam tidak valid. Gunakan format HH:mm, misal 08:00.");
        }
    }
}
