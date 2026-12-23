package service;

import dao.SirkulasiDAO;
import model.DetailPeminjaman;
import model.Peminjaman;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class SirkulasiService {

    public static final int MAKS_HARI_PINJAM = 7;
    public static final int DENDA_PER_HARI = 2000;

    private final Connection conn;
    private final SirkulasiDAO dao;

    public SirkulasiService(Connection conn, SirkulasiDAO dao) {
        this.conn = conn;
        this.dao = dao;
    }

    public Peminjaman pinjamBuku(
            String noPeminjaman,
            long idAnggota,
            long idPetugas,
            long idBuku,
            int qty,
            String kondisiPinjam,
            LocalDate tanggalPinjam
    ) throws Exception {
        if (noPeminjaman == null || noPeminjaman.isBlank()
                || idAnggota <= 0 || idPetugas <= 0 || idBuku <= 0
                || qty <= 0 || tanggalPinjam == null) {
            throw new IllegalArgumentException("Lengkapi seluruh data peminjaman dan pastikan jumlah buku lebih dari 0.");
        }

        String kondisi = (kondisiPinjam == null || kondisiPinjam.isBlank()) ? "Baik" : kondisiPinjam.trim();
        LocalDate batasKembali = tanggalPinjam.plusDays(MAKS_HARI_PINJAM);

        boolean autoCommitAwal = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            if (dao.findByNoPeminjaman(noPeminjaman.trim()) != null) {
                throw new IllegalStateException("Nomor peminjaman sudah dipakai.");
            }
            if (!dao.isAnggotaAktif(idAnggota)) {
                throw new IllegalStateException("Anggota tidak ditemukan atau tidak aktif.");
            }
            int stokSaatIni = dao.getStokBuku(idBuku);
            if (stokSaatIni < qty) {
                throw new IllegalStateException("Stok buku tidak mencukupi. Stok tersedia: " + stokSaatIni);
            }

            dao.kurangiStokBuku(idBuku, qty);

            Peminjaman header = new Peminjaman(
                0,
                noPeminjaman.trim(),
                idAnggota,
                idPetugas,
                tanggalPinjam,
                batasKembali,
                null,
                0,
                0,
                "Dipinjam"
            );

            long idPeminjamanBaru = dao.insertPeminjaman(header);
            header.setId(idPeminjamanBaru);

            DetailPeminjaman detail = new DetailPeminjaman(
                0,
                idPeminjamanBaru,
                idBuku,
                "",
                qty,
                kondisi,
                null
            );
            dao.insertDetailPeminjaman(detail);

            conn.commit();
            return header;
        } catch (Exception ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitAwal);
        }
    }

    public Peminjaman cariTransaksiUntukKembali(String noPeminjaman) throws Exception {
        if (noPeminjaman == null || noPeminjaman.isBlank()) {
            throw new IllegalArgumentException("Masukkan nomor peminjaman terlebih dahulu.");
        }
        Peminjaman p = dao.findByNoPeminjaman(noPeminjaman.trim());
        if (p == null) {
            throw new IllegalArgumentException("Data peminjaman dengan nomor tersebut tidak ditemukan.");
        }
        p.setDetails(dao.findDetailByIdPeminjaman(p.getId()));
        return p;
    }

    public Peminjaman prosesPengembalian(
            String noPeminjaman,
            LocalDate tanggalKembali,
            String kondisiKembali
    ) throws Exception {
        if (noPeminjaman == null || noPeminjaman.isBlank() || tanggalKembali == null) {
            throw new IllegalArgumentException("Nomor peminjaman dan tanggal pengembalian wajib diisi.");
        }

        boolean autoCommitAwal = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            Peminjaman p = dao.findByNoPeminjaman(noPeminjaman.trim());
            if (p == null) {
                throw new IllegalArgumentException("Data peminjaman tidak ditemukan.");
            }
            if ("Dikembalikan".equalsIgnoreCase(p.getStatus())) {
                throw new IllegalStateException("Transaksi peminjaman ini sudah berstatus Dikembalikan.");
            }

            if (tanggalKembali.isBefore(p.getTanggalPinjam())) {
                throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
            }

            long selisih = ChronoUnit.DAYS.between(p.getBatasKembali(), tanggalKembali);
            int hariTerlambat = (int) Math.max(0, selisih);
            int totalDenda = hariTerlambat * DENDA_PER_HARI;
            String kondisiFinal = (kondisiKembali == null || kondisiKembali.isBlank()) ? "Baik" : kondisiKembali.trim();

            List<DetailPeminjaman> details = dao.findDetailByIdPeminjaman(p.getId());
            for (DetailPeminjaman d : details) {
                dao.updateKondisiKembaliDetail(d.getId(), kondisiFinal);
                if (!"Hilang".equalsIgnoreCase(kondisiFinal)) {
                    dao.tambahStokBuku(d.getIdBuku(), d.getQty());
                }
            }

            dao.updatePengembalianHeader(p.getId(), tanggalKembali, hariTerlambat, totalDenda, "Dikembalikan");

            conn.commit();

            p.setTanggalKembali(tanggalKembali);
            p.setHariTerlambat(hariTerlambat);
            p.setTotalDenda(totalDenda);
            p.setStatus("Dikembalikan");
            p.setDetails(details);
            return p;
        } catch (Exception ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitAwal);
        }
    }

    public List<Peminjaman> getDaftarPeminjaman() throws Exception {
        return dao.findAll();
    }
}