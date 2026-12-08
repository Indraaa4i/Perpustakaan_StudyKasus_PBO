package service;

import dao.PetugasDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import model.Petugas;

public class PetugasService {
    private final PetugasDAO petugasDAO;

    public PetugasService(PetugasDAO petugasDAO) {
        this.petugasDAO = petugasDAO;
    }

    public List<Petugas> cariPetugas(String keyword, Boolean aktif) throws SQLException {
        return petugasDAO.search(keyword, aktif);
    }

    public List<Petugas> getPetugasAktif() throws SQLException {
        return petugasDAO.search(null, true);
    }

    public Petugas getPetugas(int id) throws SQLException {
        return petugasDAO.findById(id);
    }

    public boolean tambahPetugas(Petugas p, String password) throws SQLException {
        validasiPetugas(p);
        if (petugasDAO.existsUsername(p.getUsername(), 0)) {
            throw new IllegalArgumentException("Username sudah digunakan.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi minimal 6 karakter.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }

        p.setPasswordHash(PasswordUtil.hash(password));
        return petugasDAO.insert(p);
    }

    public boolean ubahPetugas(Petugas p, String passwordBaru) throws SQLException {
        if (p.getId() <= 0) {
            throw new IllegalArgumentException("ID petugas tidak valid.");
        }
        validasiPetugas(p);
        if (petugasDAO.existsUsername(p.getUsername(), p.getId())) {
            throw new IllegalArgumentException("Username sudah digunakan.");
        }
        if (passwordBaru != null && !passwordBaru.isBlank() && passwordBaru.length() < 6) {
            throw new IllegalArgumentException("Password baru minimal 6 karakter.");
        }

        boolean berhasil = petugasDAO.update(p);
        if (berhasil && passwordBaru != null && !passwordBaru.isBlank()) {
            petugasDAO.updatePassword(p.getId(), PasswordUtil.hash(passwordBaru));
        }
        return berhasil;
    }

    public boolean hapusPetugas(int id) throws SQLException {
        if (petugasDAO.hasPeminjaman(id)) {
            throw new IllegalStateException(
                    "Petugas tidak dapat dihapus karena tercatat pada transaksi peminjaman. "
                    + "Nonaktifkan akun petugas jika tidak lagi bertugas."
            );
        }
        try {
            return petugasDAO.delete(id);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalStateException(
                    "Petugas tidak dapat dihapus karena masih terhubung dengan data transaksi.", ex);
        }
    }

    /**
     * Validasi akun petugas: username harus ada, akun aktif, dan password cocok dengan hash.
     */
    public Petugas validasiAkun(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }

        Petugas p = petugasDAO.findByUsername(username.trim());
        if (p == null) {
            throw new IllegalArgumentException("Username tidak ditemukan.");
        }
        if (!p.isAktif()) {
            throw new IllegalStateException("Akun petugas sedang nonaktif.");
        }
        if (!PasswordUtil.verify(password, p.getPasswordHash())) {
            throw new IllegalArgumentException("Password salah.");
        }
        return p;
    }

    public boolean isUsernameTersedia(String username, int excludeId) throws SQLException {
        return !petugasDAO.existsUsername(username, excludeId);
    }

    private void validasiPetugas(Petugas p) {
        if (p == null) {
            throw new IllegalArgumentException("Data petugas tidak boleh kosong.");
        }
        if (p.getNama() == null || p.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama petugas wajib diisi.");
        }
        if (p.getUsername() == null || p.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (!p.getUsername().matches("[A-Za-z0-9._-]{3,50}")) {
            throw new IllegalArgumentException(
                    "Username 3-50 karakter dan hanya boleh berisi huruf, angka, titik, garis bawah, atau strip.");
        }
        if (p.getShift() == null || p.getShift().isBlank()) {
            p.setShift("Pagi");
        }
    }
}
