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

## Setup Database

1. Pastikan MySQL aktif dan database `db_perpustakaan_kwitang` sudah ada.
2. Sesuaikan koneksi pada `src/config/DatabaseConfig.java` jika perlu.
3. Jalankan skrip tambahan:

```bash
mysql -u root -p db_perpustakaan_kwitang < sql/schema_tambahan.sql
```

Skrip tersebut:

- Menambahkan kolom `petugas.status_aktif` jika belum ada.
- Membuat tabel `jadwal_shift`.
- Menambahkan index pencarian anggota.

> Tabel `anggota`, `petugas`, `buku`, `kategori`, `peminjaman`, dan `peminjaman_detail`
> dari skema awal tetap digunakan dan tidak dihapus.

## Kompilasi dan Menjalankan

Dari root proyek:

```bash
javac --release 21 -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin;lib/*" App
```

Di PowerShell:

```powershell
$files = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -cp "lib/*" -d bin $files
java -cp "bin;lib/*" App
```

Atau buka proyek melalui VS Code dan jalankan `src/App.java`.

## Catatan Keamanan dan Aturan Bisnis

- Password petugas dan anggota disimpan sebagai hash **PBKDF2-HMAC-SHA256** dengan salt acak.
- Anggota baru yang tidak mengisi password akan memakai password default `anggota123`.
- Password hanya diubah jika field password diisi saat edit.
- Anggota/petugas yang sudah memiliki transaksi tidak dapat dihapus; gunakan status
  **Nonaktif** agar riwayat transaksi tetap utuh.
- Jadwal shift aktif tidak boleh bertabrakan dengan jadwal aktif lain milik petugas
  yang sama pada hari yang sama.
