package model;

import java.time.LocalTime;

public class JadwalShift {
    private int id;
    private int idPetugas;
    private String namaPetugas;
    private String hari;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private String keterangan;
    private boolean aktif;

    public JadwalShift() {
        this.aktif = true;
    }

    public JadwalShift(
            int id,
            int idPetugas,
            String namaPetugas,
            String hari,
            LocalTime jamMulai,
            LocalTime jamSelesai,
            String keterangan,
            boolean aktif
    ) {
        this.id = id;
        this.idPetugas = idPetugas;
        this.namaPetugas = namaPetugas;
        this.hari = hari;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.keterangan = keterangan;
        this.aktif = aktif;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(int idPetugas) {
        this.idPetugas = idPetugas;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public void setNamaPetugas(String namaPetugas) {
        this.namaPetugas = namaPetugas;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(LocalTime jamMulai) {
        this.jamMulai = jamMulai;
    }

    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(LocalTime jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public String getStatusText() {
        return aktif ? "Aktif" : "Nonaktif";
    }
}
