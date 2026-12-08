package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import model.JadwalShift;

public class JadwalShiftDAO {
    private final Connection conn;

    public JadwalShiftDAO(Connection conn) {
        this.conn = conn;
    }

    public List<JadwalShift> search(String keyword, Integer idPetugas) throws SQLException {
        List<JadwalShift> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT j.id, j.id_petugas, p.nama_petugas, j.hari, j.jam_mulai, "
                + "j.jam_selesai, j.keterangan, j.status_aktif "
                + "FROM jadwal_shift j "
                + "JOIN petugas p ON p.id = j.id_petugas WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (p.nama_petugas LIKE ? OR j.hari LIKE ? OR j.keterangan LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (idPetugas != null && idPetugas > 0) {
            sql.append("AND j.id_petugas = ? ");
            params.add(idPetugas);
        }
        sql.append("ORDER BY FIELD(j.hari, 'Senin','Selasa','Rabu','Kamis','Jumat','Sabtu','Minggu'), "
                + "j.jam_mulai ASC, p.nama_petugas ASC");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJadwal(rs));
                }
            }
        }
        return list;
    }

    public List<JadwalShift> findByPetugas(int idPetugas) throws SQLException {
        return search(null, idPetugas);
    }

    public boolean insert(JadwalShift j) throws SQLException {
        String sql = "INSERT INTO jadwal_shift "
                + "(id_petugas, hari, jam_mulai, jam_selesai, keterangan, status_aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, j.getIdPetugas());
            ps.setString(2, j.getHari());
            ps.setTime(3, Time.valueOf(j.getJamMulai()));
            ps.setTime(4, Time.valueOf(j.getJamSelesai()));
            ps.setString(5, j.getKeterangan());
            ps.setInt(6, j.isAktif() ? 1 : 0);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(JadwalShift j) throws SQLException {
        String sql = "UPDATE jadwal_shift SET id_petugas = ?, hari = ?, jam_mulai = ?, "
                + "jam_selesai = ?, keterangan = ?, status_aktif = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, j.getIdPetugas());
            ps.setString(2, j.getHari());
            ps.setTime(3, Time.valueOf(j.getJamMulai()));
            ps.setTime(4, Time.valueOf(j.getJamSelesai()));
            ps.setString(5, j.getKeterangan());
            ps.setInt(6, j.isAktif() ? 1 : 0);
            ps.setInt(7, j.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM jadwal_shift WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Mengecek apakah jadwal baru bertabrakan dengan jadwal lain pada petugas dan hari yang sama.
     */
    public boolean existsBentrok(int idPetugas, String hari, java.time.LocalTime mulai,
                                 java.time.LocalTime selesai, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM jadwal_shift "
                + "WHERE id_petugas = ? AND hari = ? AND status_aktif = 1 AND id <> ? "
                + "AND (? < jam_selesai AND ? > jam_mulai)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPetugas);
            ps.setString(2, hari);
            ps.setInt(3, excludeId);
            ps.setTime(4, Time.valueOf(mulai));
            ps.setTime(5, Time.valueOf(selesai));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private JadwalShift mapJadwal(ResultSet rs) throws SQLException {
        Time mulai = rs.getTime("jam_mulai");
        Time selesai = rs.getTime("jam_selesai");
        return new JadwalShift(
                rs.getInt("id"),
                rs.getInt("id_petugas"),
                rs.getString("nama_petugas"),
                rs.getString("hari"),
                mulai != null ? mulai.toLocalTime() : null,
                selesai != null ? selesai.toLocalTime() : null,
                rs.getString("keterangan"),
                rs.getInt("status_aktif") == 1
        );
    }
}
