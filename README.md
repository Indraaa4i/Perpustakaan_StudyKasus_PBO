# Sistem Manajemen Perpustakaan — Kawasan Kwitang

Aplikasi desktop Java Swing dengan arsitektur MVC untuk pengelolaan perpustakaan.
Proyek ini menggunakan:

- Java Swing + FlatLaf
- MigLayout
- MySQL (`mysql-connector-j`)
- Pola MVC: `model`, `dao`, `service`, `controller`, `view`

## Modul yang Tersedia

1. **Dashboard**
2. **Koleksi Buku**
   - Data Buku
   - Kategori Koleksi
3. **Data Anggota**
   - CRUD anggota
   - Status keanggotaan Aktif / Nonaktif
   - Riwayat peminjaman per anggota (buku, tanggal pinjam, tanggal kembali, status, denda)
   - Cetak laporan riwayat peminjaman
4. **Manajemen Petugas**
   - Data Petugas (CRUD)
   - Username unik, password ter-hash PBKDF2-HMAC-SHA256
   - Validasi akun petugas
   - Jadwal Shift (CRUD, validasi bentrok jam)
5. **Transaksi Sirkulasi**
   - Peminjaman (maksimal 7 hari)
   - Pengembalian + denda Rp2.000/hari
   - ID petugas tercatat pada tabel `peminjaman`

## Struktur Folder

```text
src/
├── App.java
├── config/
│   └── DatabaseConfig.java
├── model/
│   ├── Anggota.java
│   ├── Buku.java
│   ├── DetailPeminjaman.java
│   ├── JadwalShift.java
│   ├── Kategori.java
│   ├── MenuItem.java
│   ├── Peminjaman.java
│   └── Petugas.java
├── dao/
│   ├── AnggotaDAO.java
│   ├── BukuDAO.java
│   ├── JadwalShiftDAO.java
│   ├── KategoriDAO.java
│   ├── PetugasDAO.java
│   └── SirkulasiDAO.java
├── service/
│   ├── AnggotaService.java
│   ├── BukuService.java
│   ├── JadwalShiftService.java
│   ├── KategoriService.java
│   ├── PasswordUtil.java
│   ├── PetugasService.java
│   └── SirkulasiService.java
├── controller/
│   ├── AnggotaController.java
│   ├── BukuController.java
│   ├── JadwalShiftController.java
│   ├── KategoriController.java
│   ├── PetugasController.java
│   └── SirkulasiController.java
└── view/
    ├── MainFrame.java
    ├── DashboardPanel.java
    ├── TransaksiSirkulasiPanel.java
    ├── anggota/
    │   ├── PanelAnggota.java
    │   └── RiwayatPeminjamanPanel.java
    ├── buku/
    │   ├── BukuFormDialog.java
    │   ├── BukuPanel.java
    │   └── KategoriPanel.java
    ├── menu/
    │   ├── PanelMenu.java
    │   └── PanelMenuItem.java
    └── petugas/
        ├── PanelPetugas.java
        └── PanelJadwalShift.java
```
