package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Peminjaman {
    private long id;
    private String noPeminjaman;
    private long idAnggota;
    private long idPetugas;
    private LocalDate tanggalPinjam;
    private LocalDate batasKembali;
    private LocalDate tanggalKembali;
    private int hariTerlambat;
    private int totalDenda;
    private String status;
    private List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman(
            long id,
            String noPeminjaman,
            long idAnggota,
            long idPetugas,
            LocalDate tanggalPinjam,
            LocalDate batasKembali,
            LocalDate tanggalKembali,
            int hariTerlambat,
            int totalDenda,
            String status
    ) {
        this.id = id;
        this.noPeminjaman = noPeminjaman;
        this.idAnggota = idAnggota;
        this.idPetugas = idPetugas;
        this.tanggalPinjam = tanggalPinjam;
        this.batasKembali = batasKembali;
        this.tanggalKembali = tanggalKembali;
        this.hariTerlambat = hariTerlambat;
        this.totalDenda = totalDenda;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNoPeminjaman() {
        return noPeminjaman;
    }

    public long getIdAnggota() {
        return idAnggota;
    }

    public long getIdPetugas() {
        return idPetugas;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public LocalDate getBatasKembali() {
        return batasKembali;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public void setHariTerlambat(int hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public int getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(int totalDenda) {
        this.totalDenda = totalDenda;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<DetailPeminjaman> getDetails() {
        return details;
    }

    public void setDetails(List<DetailPeminjaman> details) {
        this.details = details;
    }
}