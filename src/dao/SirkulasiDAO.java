package dao;

import model.DetailPeminjaman;
import model.Peminjaman;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SirkulasiDAO {

    private final Connection conn;

    public SirkulasiDAO(Connection conn) {
        this.conn = conn;
    }

    public int getStokBuku(long idBuku) throws SQLException {
        String sql = "SELECT stok FROM buku WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idBuku);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stok");
                }
            }
        }
        throw new SQLException("Buku dengan ID " + idBuku + " tidak ditemukan.");
    }

    public void kurangiStokBuku(long idBuku, int qty) throws SQLException {
        String sql = "UPDATE buku SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setLong(2, idBuku);
            ps.setInt(3, qty);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Stok buku tidak mencukupi untuk dikurangi.");
            }
        }
    }

    public void tambahStokBuku(long idBuku, int qty) throws SQLException {
        String sql = "UPDATE buku SET stok = stok + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setLong(2, idBuku);
            ps.executeUpdate();
        }
    }

    public long insertPeminjaman(Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman "
                + "(no_peminjaman, id_anggota, id_petugas, tanggal_pinjam, batas_kembali, "
                + "tanggal_kembali, hari_terlambat, total_denda, status) "
                + "VALUES (?, ?, ?, ?, ?, NULL, 0, 0, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNoPeminjaman());
            ps.setLong(2, p.getIdAnggota());
            ps.setLong(3, p.getIdPetugas());
            ps.setDate(4, Date.valueOf(p.getTanggalPinjam()));
            ps.setDate(5, Date.valueOf(p.getBatasKembali()));
            ps.setString(6, p.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("Gagal mendapatkan ID peminjaman baru.");
    }

    public void insertDetailPeminjaman(DetailPeminjaman d) throws SQLException {
        String sql = "INSERT INTO peminjaman_detail "
                + "(id_peminjaman, id_buku, qty, kondisi_pinjam, kondisi_kembali) "
                + "VALUES (?, ?, ?, ?, NULL)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, d.getIdPeminjaman());
            ps.setLong(2, d.getIdBuku());
            ps.setInt(3, d.getQty());
            ps.setString(4, d.getKondisiPinjam());
            ps.executeUpdate();
        }
    }

    public Peminjaman findByNoPeminjaman(String noPeminjaman) throws SQLException {
        String sql = "SELECT * FROM peminjaman WHERE no_peminjaman = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPeminjaman(rs);
                }
            }
        }
        return null;
    }

    public List<DetailPeminjaman> findDetailByIdPeminjaman(long idPeminjaman) throws SQLException {
        List<DetailPeminjaman> list = new ArrayList<>();
        String sql = "SELECT pd.id, pd.id_peminjaman, pd.id_buku, b.judul, "
                + "pd.qty, pd.kondisi_pinjam, pd.kondisi_kembali "
                + "FROM peminjaman_detail pd "
                + "JOIN buku b ON pd.id_buku = b.id "
                + "WHERE pd.id_peminjaman = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DetailPeminjaman(
                        rs.getLong("id"),
                        rs.getLong("id_peminjaman"),
                        rs.getLong("id_buku"),
                        rs.getString("judul"),
                        rs.getInt("qty"),
                        rs.getString("kondisi_pinjam"),
                        rs.getString("kondisi_kembali")
                    ));
                }
            }
        }
        return list;
    }

    public void updatePengembalianHeader(
            long idPeminjaman,
            LocalDate tanggalKembali,
            int hariTerlambat,
            int totalDenda,
            String status
    ) throws SQLException {
        String sql = "UPDATE peminjaman "
                + "SET tanggal_kembali = ?, hari_terlambat = ?, total_denda = ?, status = ? "
                + "WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tanggalKembali));
            ps.setInt(2, hariTerlambat);
            ps.setInt(3, totalDenda);
            ps.setString(4, status);
            ps.setLong(5, idPeminjaman);
            ps.executeUpdate();
        }
    }

    public void updateKondisiKembaliDetail(long idDetail, String kondisiKembali) throws SQLException {
        String sql = "UPDATE peminjaman_detail SET kondisi_kembali = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kondisiKembali);
            ps.setLong(2, idDetail);
            ps.executeUpdate();
        }
    }

    public List<Peminjaman> findAll() throws SQLException {
        List<Peminjaman> list = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman ORDER BY id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPeminjaman(rs));
            }
        }
        return list;
    }

    public boolean isAnggotaAktif(long idAnggota) throws SQLException {
        String sql = "SELECT 1 FROM anggota WHERE id = ? AND status_aktif = 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Peminjaman> findPage(int limit, int offset) throws SQLException {
        List<Peminjaman> list = new ArrayList<>();
        String sql = "SELECT * FROM peminjaman ORDER BY id DESC LIMIT ? OFFSET ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPeminjaman(rs));
                }
            }
        }
        return list;
    }

    private Peminjaman mapPeminjaman(ResultSet rs) throws SQLException {
        Date tglKembaliSql = rs.getDate("tanggal_kembali");
        return new Peminjaman(
            rs.getLong("id"),
            rs.getString("no_peminjaman"),
            rs.getLong("id_anggota"),
            rs.getLong("id_petugas"),
            rs.getDate("tanggal_pinjam").toLocalDate(),
            rs.getDate("batas_kembali").toLocalDate(),
            tglKembaliSql != null ? tglKembaliSql.toLocalDate() : null,
            rs.getInt("hari_terlambat"),
            rs.getInt("total_denda"),
            rs.getString("status")
        );
    }
}