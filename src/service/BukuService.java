package service;

import dao.BukuDAO;
import java.sql.SQLException;
import java.util.List;
import model.Buku;

public class BukuService {
    private final BukuDAO bukuDAO;

    public BukuService(BukuDAO bukuDAO) {
        this.bukuDAO = bukuDAO;
    }

    public List<Buku> cariBuku(String keyword, Integer idKategori, int page, int pageSize) throws SQLException {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, pageSize);
        int offset = (safePage - 1) * safeSize;
        return bukuDAO.searchAndPaginate(keyword, idKategori, safeSize, offset);
    }

    public boolean tambahBuku(Buku b) throws SQLException {
        validasiBuku(b);
        return bukuDAO.insert(b);
    }

    public boolean ubahBuku(Buku b) throws SQLException {
        if (b.getId() <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid.");
        }
        validasiBuku(b);
        return bukuDAO.update(b);
    }

    public boolean hapusBuku(long id) throws SQLException {
        return bukuDAO.delete(id);
    }

    private void validasiBuku(Buku b) {
        if (b.getJudul() == null || b.getJudul().isBlank()) {
            throw new IllegalArgumentException("Judul buku tidak boleh kosong.");
        }
        if (b.getPenulis() == null || b.getPenulis().isBlank()) {
            throw new IllegalArgumentException("Penulis buku tidak boleh kosong.");
        }
        if (b.getStok() < 0) {
            throw new IllegalArgumentException("Stok buku tidak boleh kurang dari 0.");
        }
    }
}