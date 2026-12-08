package model;

public class Petugas {
    private int id;
    private String nama;
    private String username;
    private String passwordHash;
    private String shift;
    private boolean aktif;

    public Petugas() {
        this.aktif = true;
        this.shift = "Pagi";
    }

    public Petugas(int id, String nama, String username, String passwordHash, String shift, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.passwordHash = passwordHash;
        this.shift = shift;
        this.aktif = aktif;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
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

    @Override
    public String toString() {
        return nama + " (" + username + ")";
    }
}
