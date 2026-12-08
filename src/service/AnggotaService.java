package service;

import dao.AnggotaDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import model.Anggota;
import model.Peminjaman;

public class AnggotaService {
    public static final String DEFAULT_PASSWORD = "anggota123";

    private final AnggotaDAO anggotaDAO;

    public AnggotaService(AnggotaDAO anggotaDAO) {
        this.anggotaDAO = anggotaDAO;
    }

    public List<Anggota> cariAnggota(String keyword, Boolean aktif) throws SQLException {
        return anggotaDAO.search(keyword, aktif);
    }

    public Anggota getAnggota(int id) throws SQLException {
        return anggotaDAO.findById(id);
    }

    public boolean tambahAnggota(Anggota a, String password) throws SQLException {
        validasiAnggota(a, 0);
        if (anggotaDAO.existsNoAnggota(a.getNoAnggota(), 0)) {
            throw new IllegalArgumentException("Nomor anggota sudah digunakan.");
        }

        if (a.getEmail() == null || a.getEmail().isBlank()) {
            a.setEmail(buatEmailDefault(a.getNoAnggota()));
        }
        if (a.getTanggalDaftar() == null) {
            a.setTanggalDaftar(LocalDate.now());
        }

        String passwordBaru = (password == null || password.isBlank()) ? DEFAULT_PASSWORD : password;
        a.setPasswordHash(PasswordUtil.hash(passwordBaru));
        return anggotaDAO.insert(a);
    }

    public boolean ubahAnggota(Anggota a, String password) throws SQLException {
        if (a.getId() <= 0) {
            throw new IllegalArgumentException("ID anggota tidak valid.");
        }
        validasiAnggota(a, a.getId());
        if (anggotaDAO.existsNoAnggota(a.getNoAnggota(), a.getId())) {
            throw new IllegalArgumentException("Nomor anggota sudah digunakan.");
        }
        if (a.getEmail() == null || a.getEmail().isBlank()) {
            a.setEmail(buatEmailDefault(a.getNoAnggota()));
        }

        boolean berhasil = anggotaDAO.update(a);
        if (berhasil && password != null && !password.isBlank()) {
            anggotaDAO.updatePassword(a.getId(), PasswordUtil.hash(password));
        }
        return berhasil;
    }

    public boolean hapusAnggota(int id) throws SQLException {
        if (anggotaDAO.hasPeminjaman(id)) {
            throw new IllegalStateException(
                    "Anggota tidak dapat dihapus karena masih memiliki riwayat peminjaman. "
                    + "Ubah status menjadi Nonaktif jika anggota tidak lagi aktif."
            );
        }
        try {
            return anggotaDAO.delete(id);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalStateException(
                    "Anggota tidak dapat dihapus karena masih terhubung dengan data transaksi.", ex);
        }
    }

    public List<Peminjaman> getRiwayatPeminjaman(int idAnggota) throws SQLException {
        if (idAnggota <= 0) {
            throw new IllegalArgumentException("Pilih anggota terlebih dahulu.");
        }
        return anggotaDAO.findRiwayatPeminjaman(idAnggota);
    }

    private void validasiAnggota(Anggota a, int excludeId) {
        if (a == null) {
            throw new IllegalArgumentException("Data anggota tidak boleh kosong.");
        }
        if (a.getNoAnggota() == null || a.getNoAnggota().isBlank()) {
            throw new IllegalArgumentException("Nomor anggota wajib diisi.");
        }
        if (a.getNama() == null || a.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama anggota wajib diisi.");
        }
        if (a.getNoTelepon() == null || a.getNoTelepon().isBlank()) {
            throw new IllegalArgumentException("Nomor telepon wajib diisi.");
        }
        if (a.getAlamat() == null || a.getAlamat().isBlank()) {
            throw new IllegalArgumentException("Alamat wajib diisi.");
        }
        String email = a.getEmail();
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
    }

    private String buatEmailDefault(String noAnggota) {
        String dasar = noAnggota == null ? "anggota" : noAnggota.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
        if (dasar.isBlank()) {
            dasar = "anggota";
        }
        return dasar + "@perpus.local";
    }
}
