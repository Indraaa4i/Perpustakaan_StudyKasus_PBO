package model;

import java.time.LocalDate;

public class Anggota {
    private int id;
    private String noAnggota;
    private String email;
    private String passwordHash;
    private String nama;
    private String noTelepon;
    private String alamat;
    private boolean aktif;
    private LocalDate tanggalDaftar;

    public Anggota() {
        this.aktif = true;
        this.tanggalDaftar = LocalDate.now();
    }

    public Anggota(
            int id,
            String noAnggota,
            String email,
            String passwordHash,
            String nama,
            String noTelepon,
            String alamat,
            boolean aktif,
            LocalDate tanggalDaftar
    ) {
        this.id = id;
        this.noAnggota = noAnggota;
        this.email = email;
        this.passwordHash = passwordHash;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
        this.aktif = aktif;
        this.tanggalDaftar = tanggalDaftar;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoAnggota() {
        return noAnggota;
    }

    public void setNoAnggota(String noAnggota) {
        this.noAnggota = noAnggota;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public LocalDate getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(LocalDate tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getStatusText() {
        return aktif ? "Aktif" : "Nonaktif";
    }

    @Override
    public String toString() {
        return noAnggota + " - " + nama;
    }
}
