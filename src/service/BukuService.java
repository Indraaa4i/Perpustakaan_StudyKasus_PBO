package service;

import dao.BukuDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import model.Buku;

public class BukuService {
    private static final int MAX_PAGE_SIZE = 500;
    private final BukuDAO bukuDAO;

    public BukuService(BukuDAO bukuDAO) {
        this.bukuDAO = Objects.requireNonNull(bukuDAO, "BukuDAO tidak boleh null.");
    }

    public List<Buku> cariBuku(String keyword, Integer idKategori, int page, int pageSize) throws SQLException {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(pageSize, MAX_PAGE_SIZE));
        int offset = (safePage - 1) * safeSize;
        return bukuDAO.searchAndPaginate(keyword, idKategori, safeSize, offset);
    }

    public boolean tambahBuku(Buku b) throws SQLException {
        validasiBuku(b);
        return bukuDAO.insert(b);
    }

    public boolean ubahBuku(Buku b) throws SQLException {
        if (b == null || b.getId() <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid.");
        }
        validasiBuku(b);
        return bukuDAO.update(b);
    }

    public boolean hapusBuku(long id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid.");
        }
        return bukuDAO.delete(id);
    }

    private void validasiBuku(Buku b) {
        if (b == null) {
            throw new IllegalArgumentException("Data buku tidak boleh kosong.");
        }
        if (b.getIdKategori() <= 0) {
            throw new IllegalArgumentException("Kategori buku wajib dipilih.");
        }
        if (b.getJudul() == null || b.getJudul().isBlank()) {
            throw new IllegalArgumentException("Judul buku tidak boleh kosong.");
        }
        if (b.getPenulis() == null || b.getPenulis().isBlank()) {
            throw new IllegalArgumentException("Penulis buku tidak boleh kosong.");
        }
        if (b.getTahunTerbit() <= 0) {
            throw new IllegalArgumentException("Tahun terbit tidak valid.");
        }
        if (b.getStok() < 0) {
            throw new IllegalArgumentException("Stok buku tidak boleh kurang dari 0.");
        }
    }
}
