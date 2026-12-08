package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Petugas;

public class PetugasDAO {
    private final Connection conn;

    public PetugasDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Petugas> search(String keyword, Boolean aktif) throws SQLException {
        List<Petugas> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id, username, password_hash, nama_petugas, shift, status_aktif "
                + "FROM petugas WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (nama_petugas LIKE ? OR username LIKE ? OR shift LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (aktif != null) {
            sql.append("AND status_aktif = ? ");
            params.add(aktif ? 1 : 0);
        }
        sql.append("ORDER BY nama_petugas ASC, id ASC");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPetugas(rs));
                }
            }
        }
        return list;
    }

    public Petugas findById(int id) throws SQLException {
        String sql = "SELECT id, username, password_hash, nama_petugas, shift, status_aktif "
                + "FROM petugas WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPetugas(rs);
                }
            }
        }
        return null;
    }

    public Petugas findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, nama_petugas, shift, status_aktif "
                + "FROM petugas WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPetugas(rs);
                }
            }
        }
        return null;
    }

    public boolean insert(Petugas p) throws SQLException {
        String sql = "INSERT INTO petugas "
                + "(username, password_hash, nama_petugas, shift, status_aktif) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getPasswordHash());
            ps.setString(3, p.getNama());
            ps.setString(4, p.getShift());
            ps.setInt(5, p.isAktif() ? 1 : 0);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setId(keys.getInt(1));
                    }
                }
            }
            return ok;
        }
    }

    public boolean update(Petugas p) throws SQLException {
        String sql = "UPDATE petugas SET username = ?, nama_petugas = ?, shift = ?, "
                + "status_aktif = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getShift());
            ps.setInt(4, p.isAktif() ? 1 : 0);
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int id, String passwordHash) throws SQLException {
        String sql = "UPDATE petugas SET password_hash = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM petugas WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsUsername(String username, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM petugas WHERE username = ? AND id <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean hasPeminjaman(int idPetugas) throws SQLException {
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE id_petugas = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPetugas);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Petugas mapPetugas(ResultSet rs) throws SQLException {
        return new Petugas(
                rs.getInt("id"),
                rs.getString("nama_petugas"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("shift"),
                rs.getInt("status_aktif") == 1
        );
    }
}
