package model;

public class DetailPeminjaman {
    private long id;
    private long idPeminjaman;
    private long idBuku;
    private String judulBuku;
    private int qty;
    private String kondisiPinjam;
    private String kondisiKembali;

    public DetailPeminjaman(
            long id,
            long idPeminjaman,
            long idBuku,
            String judulBuku,
            int qty,
            String kondisiPinjam,
            String kondisiKembali
    ) {
        this.id = id;
        this.idPeminjaman = idPeminjaman;
        this.idBuku = idBuku;
        this.judulBuku = judulBuku;
        this.qty = qty;
        this.kondisiPinjam = kondisiPinjam;
        this.kondisiKembali = kondisiKembali;
    }

    public long getId() {
        return id;
    }

    public long getIdPeminjaman() {
        return idPeminjaman;
    }

    public long getIdBuku() {
        return idBuku;
    }

    public String getJudulBuku() {
        return judulBuku;
    }

    public int getQty() {
        return qty;
    }

    public String getKondisiPinjam() {
        return kondisiPinjam;
    }

    public String getKondisiKembali() {
        return kondisiKembali;
    }
}