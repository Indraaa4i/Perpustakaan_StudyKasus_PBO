package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.Kategori;

public class KategoriDAO {
    private final Connection conn;

    public KategoriDAO(Connection conn) {
        this.conn = Objects.requireNonNull(conn, "Koneksi database tidak boleh null.");
    }

    public List<Kategori> findAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id, kode_kategori, nama_kategori, rak_lokasi FROM kategori ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kategori(
                    rs.getInt("id"),
                    rs.getString("kode_kategori"),
                    rs.getString("nama_kategori"),
                    rs.getString("rak_lokasi")
                ));
            }
        }
        return list;
    }

    public boolean insert(Kategori k) throws SQLException {
        String sql = "INSERT INTO kategori (kode_kategori, nama_kategori, rak_lokasi) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindKategoriParams(ps, k);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Kategori k) throws SQLException {
        String sql = "UPDATE kategori SET kode_kategori = ?, nama_kategori = ?, rak_lokasi = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindKategoriParams(ps, k);
            ps.setInt(4, k.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindKategoriParams(PreparedStatement ps, Kategori k) throws SQLException {
        ps.setString(1, k.getKodeKategori());
        ps.setString(2, k.getNamaKategori());
        ps.setString(3, k.getRakLokasi());
    }
}
