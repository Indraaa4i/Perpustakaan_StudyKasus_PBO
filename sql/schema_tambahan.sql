-- =====================================================================
-- Skema tambahan Sistem Perpustakaan - Sub-Modul Anggota & Petugas
-- Database : db_perpustakaan_kwitang (MySQL 8+)
-- Jalankan sekali pada database yang sudah ada.
-- =====================================================================

USE db_perpustakaan_kwitang;

-- ---------------------------------------------------------------------
-- 1. Tambah kolom status akun pada tabel petugas (idempotent).
--    Kolom ini dibutuhkan oleh PetugasDAO/PetugasService.
-- ---------------------------------------------------------------------
SET @kolom_status_ada := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'petugas'
      AND COLUMN_NAME = 'status_aktif'
);
SET @sql_status := IF(
    @kolom_status_ada = 0,
    'ALTER TABLE petugas ADD COLUMN status_aktif TINYINT(1) NOT NULL DEFAULT 1 AFTER shift',
    'SELECT ''Kolom petugas.status_aktif sudah ada'' AS info'
);
PREPARE stmt_status FROM @sql_status;
EXECUTE stmt_status;
DEALLOCATE PREPARE stmt_status;

-- ---------------------------------------------------------------------
-- 2. Tabel jadwal shift petugas.
--    Satu petugas dapat memiliki beberapa jadwal (per hari).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS jadwal_shift (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_petugas INT UNSIGNED NOT NULL,
    hari VARCHAR(10) NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    keterangan VARCHAR(150) DEFAULT NULL,
    status_aktif TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_jadwal_petugas (id_petugas),
    KEY idx_jadwal_hari_jam (hari, jam_mulai, jam_selesai),
    CONSTRAINT fk_jadwal_shift_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------
-- 3. (Opsional) Index tambahan untuk pencarian anggota.
--    Aman dijalankan jika index belum ada.
-- ---------------------------------------------------------------------
SET @idx_anggota_ada := (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'anggota'
      AND INDEX_NAME = 'idx_anggota_nama'
);
SET @sql_idx := IF(
    @idx_anggota_ada = 0,
    'ALTER TABLE anggota ADD INDEX idx_anggota_nama (nama_lengkap)',
    'SELECT ''Index idx_anggota_nama sudah ada'' AS info'
);
PREPARE stmt_idx FROM @sql_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;

-- =====================================================================
-- Catatan:
-- - Tabel anggota dan petugas sudah ada pada skema awal dan tetap dipakai.
-- - Password anggota baru disimpan sebagai hash PBKDF2-HMAC-SHA256.
-- - Password default anggota baru: anggota123 (dapat diubah lewat form).
-- - Tabel peminjaman sudah memiliki kolom id_anggota dan id_petugas,
--   sehingga pencatatan ID petugas pada transaksi tidak perlu tabel baru.
-- =====================================================================
