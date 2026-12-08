package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Buku;

public class BukuDAO {
    private final Connection conn;

    public BukuDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Buku> searchAndPaginate(String keyword, Integer idKategori, int limit, int offset) throws SQLException {
        List<Buku> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT b.id, b.id_kategori, k.nama_kategori, b.isbn, b.judul, b.penulis, " +
            "b.penerbit, b.tahun_terbit, b.stok, b.active " +
            "FROM buku b LEFT JOIN kategori k ON b.id_kategori = k.id WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (b.judul LIKE ? OR b.penulis LIKE ? OR b.isbn LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (idKategori != null && idKategori > 0) {
            sql.append("AND b.id_kategori = ? ");
            params.add(idKategori);
        }

        sql.append("ORDER BY b.id ASC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Buku b = new Buku(
                        rs.getLong("id"),
                        rs.getInt("id_kategori"),
                        rs.getString("isbn"),
                        rs.getString("judul"),
                        rs.getString("penulis"),
                        rs.getString("penerbit"),
                        rs.getInt("tahun_terbit"),
                        rs.getInt("stok"),
                        rs.getInt("active") == 1
                    );
                    b.setNamaKategori(rs.getString("nama_kategori"));
                    list.add(b);
                }
            }
        }
        return list;
    }

    public boolean insert(Buku b) throws SQLException {
        String sql = "INSERT INTO buku (id_kategori, isbn, judul, penulis, penerbit, tahun_terbit, stok, active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getIdKategori());
            ps.setString(2, b.getIsbn());
            ps.setString(3, b.getJudul());
            ps.setString(4, b.getPenulis());
            ps.setString(5, b.getPenerbit());
            ps.setInt(6, b.getTahunTerbit());
            ps.setInt(7, b.getStok());
            ps.setInt(8, b.isAktif() ? 1 : 0);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Buku b) throws SQLException {
        String sql = "UPDATE buku SET id_kategori = ?, isbn = ?, judul = ?, penulis = ?, " +
                     "penerbit = ?, tahun_terbit = ?, stok = ?, active = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getIdKategori());
            ps.setString(2, b.getIsbn());
            ps.setString(3, b.getJudul());
            ps.setString(4, b.getPenulis());
            ps.setString(5, b.getPenerbit());
            ps.setInt(6, b.getTahunTerbit());
            ps.setInt(7, b.getStok());
            ps.setInt(8, b.isAktif() ? 1 : 0);
            ps.setLong(9, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM buku WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}