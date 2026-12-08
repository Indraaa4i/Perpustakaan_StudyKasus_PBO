package service;

import dao.KategoriDAO;
import java.sql.SQLException;
import java.util.List;
import model.Kategori;

public class KategoriService {
    private final KategoriDAO kategoriDAO;

    public KategoriService(KategoriDAO kategoriDAO) {
        this.kategoriDAO = kategoriDAO;
    }

    public List<Kategori> getAllKategori() throws SQLException {
        return kategoriDAO.findAll();
    }

    public boolean tambahKategori(Kategori k) throws SQLException {
        validasiKategori(k);
        return kategoriDAO.insert(k);
    }

    public boolean ubahKategori(Kategori k) throws SQLException {
        if (k.getId() <= 0) {
            throw new IllegalArgumentException("ID kategori tidak valid.");
        }
        validasiKategori(k);
        return kategoriDAO.update(k);
    }

    private void validasiKategori(Kategori k) {
        if (k.getKodeKategori() == null || k.getKodeKategori().isBlank()
                || k.getNamaKategori() == null || k.getNamaKategori().isBlank()
                || k.getRakLokasi() == null || k.getRakLokasi().isBlank()) {
            throw new IllegalArgumentException("Kode kategori, nama kategori, dan lokasi rak wajib diisi.");
        }
    }

    public boolean hapusKategori(int id) throws SQLException {
        return kategoriDAO.delete(id);
    }
}