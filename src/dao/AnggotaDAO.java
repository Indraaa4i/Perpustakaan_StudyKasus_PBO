package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Anggota;
import model.DetailPeminjaman;
import model.Peminjaman;

public class AnggotaDAO {
    private final Connection conn;

    public AnggotaDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Anggota> search(String keyword, Boolean aktif) throws SQLException {
        List<Anggota> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, no_anggota, email, password_hash, nama_lengkap, no_telepon, "
                + "alamat, status_aktif, tanggal_daftar FROM anggota WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (no_anggota LIKE ? OR nama_lengkap LIKE ? OR no_telepon LIKE ? OR alamat LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (aktif != null) {
            sql.append("AND status_aktif = ? ");
            params.add(aktif ? 1 : 0);
        }
        sql.append("ORDER BY no_anggota ASC, id ASC");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAnggota(rs));
                }
            }
        }
        return list;
    }

    public Anggota findById(int id) throws SQLException {
        String sql = "SELECT id, no_anggota, email, password_hash, nama_lengkap, no_telepon, "
                + "alamat, status_aktif, tanggal_daftar FROM anggota WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAnggota(rs);
                }
            }
        }
        return null;
    }

    public boolean insert(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota "
                + "(no_anggota, email, password_hash, nama_lengkap, no_telepon, alamat, "
                + "status_aktif, tanggal_daftar) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNoAnggota());
            ps.setString(2, a.getEmail());
            ps.setString(3, a.getPasswordHash());
            ps.setString(4, a.getNama());
            ps.setString(5, a.getNoTelepon());
            ps.setString(6, a.getAlamat());
            ps.setInt(7, a.isAktif() ? 1 : 0);
            ps.setDate(8, Date.valueOf(a.getTanggalDaftar()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET no_anggota = ?, email = ?, nama_lengkap = ?, "
                + "no_telepon = ?, alamat = ?, status_aktif = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNoAnggota());
            ps.setString(2, a.getEmail());
            ps.setString(3, a.getNama());
            ps.setString(4, a.getNoTelepon());
            ps.setString(5, a.getAlamat());
            ps.setInt(6, a.isAktif() ? 1 : 0);
            ps.setInt(7, a.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int id, String passwordHash) throws SQLException {
        String sql = "UPDATE anggota SET password_hash = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsNoAnggota(String noAnggota, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE no_anggota = ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noAnggota);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean hasPeminjaman(int idAnggota) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE id_anggota = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Mengambil seluruh transaksi peminjaman seorang anggota beserta detail bukunya.
     */
    public List<Peminjaman> findRiwayatPeminjaman(int idAnggota) throws SQLException {
        Map<Long, Peminjaman> map = new LinkedHashMap<>();
        String sql = "SELECT p.id, p.no_peminjaman, p.id_anggota, p.id_petugas, "
                + "p.tanggal_pinjam, p.batas_kembali, p.tanggal_kembali, p.hari_terlambat, "
                + "p.total_denda, p.status, "
                + "d.id AS id_detail, d.id_buku, d.qty, d.kondisi_pinjam, d.kondisi_kembali, "
                + "b.judul "
                + "FROM peminjaman p "
                + "LEFT JOIN peminjaman_detail d ON d.id_peminjaman = p.id "
                + "LEFT JOIN buku b ON b.id = d.id_buku "
                + "WHERE p.id_anggota = ? "
                + "ORDER BY p.tanggal_pinjam DESC, p.id DESC, d.id ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long idPeminjaman = rs.getLong("id");
                    Peminjaman p = map.get(idPeminjaman);
                    if (p == null) {
                        Date tanggalKembali = rs.getDate("tanggal_kembali");
                        p = new Peminjaman(
                                idPeminjaman,
                                rs.getString("no_peminjaman"),
                                rs.getLong("id_anggota"),
                                rs.getLong("id_petugas"),
                                rs.getDate("tanggal_pinjam").toLocalDate(),
                                rs.getDate("batas_kembali").toLocalDate(),
                                tanggalKembali != null ? tanggalKembali.toLocalDate() : null,
                                rs.getInt("hari_terlambat"),
                                rs.getInt("total_denda"),
                                rs.getString("status")
                        );
                        map.put(idPeminjaman, p);
                    }

                    Object idDetail = rs.getObject("id_detail");
                    if (idDetail != null) {
                        p.getDetails().add(new DetailPeminjaman(
                                rs.getLong("id_detail"),
                                idPeminjaman,
                                rs.getLong("id_buku"),
                                rs.getString("judul"),
                                rs.getInt("qty"),
                                rs.getString("kondisi_pinjam"),
                                rs.getString("kondisi_kembali")
                        ));
                    }
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    private Anggota mapAnggota(ResultSet rs) throws SQLException {
        Date daftar = rs.getDate("tanggal_daftar");
        return new Anggota(
                rs.getInt("id"),
                rs.getString("no_anggota"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("nama_lengkap"),
                rs.getString("no_telepon"),
                rs.getString("alamat"),
                rs.getInt("status_aktif") == 1,
                daftar != null ? daftar.toLocalDate() : null
        );
    }
}
