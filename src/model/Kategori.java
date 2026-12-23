package model;

public class Kategori {
    private int id;
    private String kodeKategori;
    private String namaKategori;
    private String rakLokasi;

    public Kategori() {
    }

    public Kategori(int id, String kodeKategori, String namaKategori, String rakLokasi) {
        this.id = id;
        this.kodeKategori = kodeKategori;
        this.namaKategori = namaKategori;
        this.rakLokasi = rakLokasi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeKategori() {
        return kodeKategori;
    }

    public void setKodeKategori(String kodeKategori) {
        this.kodeKategori = kodeKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getRakLokasi() {
        return rakLokasi;
    }

    public void setRakLokasi(String rakLokasi) {
        this.rakLokasi = rakLokasi;
    }

    @Override
    public String toString() {
        if (rakLokasi != null && !rakLokasi.isBlank()) {
            return namaKategori + " (" + rakLokasi + ")";
        }
        return namaKategori != null ? namaKategori : "";
    }
}
