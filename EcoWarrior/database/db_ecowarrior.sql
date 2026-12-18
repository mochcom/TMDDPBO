-- Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
-- Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
-- untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
-- dispesifikasikan. Aamiin.

-- ============================================================================
-- Filename   : db_ecowarrior.sql
-- Deskripsi  : Skrip SQL untuk membuat database db_ecowarrior dan tabel
--              tachievement sesuai spesifikasi TMD DPBO 2026 (Laragon MySQL).
-- ============================================================================

-- 1. Membuat database db_ecowarrior jika belum tersedia
CREATE DATABASE IF NOT EXISTS db_ecowarrior
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- 2. Mengaktifkan database db_ecowarrior sebagai target operasi SQL berikutnya
USE db_ecowarrior;

-- 3. Membuat tabel tachievement dengan nama tabel & kolom persis sesuai spesifikasi
CREATE TABLE IF NOT EXISTS tachievement (
    -- Identitas unik pemain (Primary Key); disimpan saat tombol Play diklik
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    -- Total akumulasi Destroyer yang berhasil dilumpuhkan
    destroyer INT NOT NULL DEFAULT 0,
    -- Total akumulasi titik api (Fire) yang berhasil dipadamkan
    fire INT NOT NULL DEFAULT 0,
    -- Total akumulasi skor achievement pemain dari seluruh sesi permainan
    achievement INT NOT NULL DEFAULT 0
);

-- 4. Data awal (seed data) opsional mirip contoh pada spesifikasi PDF
--    Menggunakan INSERT IGNORE agar aman jika skrip dijalankan lebih dari sekali
INSERT IGNORE INTO tachievement (username, destroyer, fire, achievement) VALUES
    ('SaveTheTree', 3000, 100, 1000),
    ('SaveTheCountry', 1000, 80, 800),
    ('SaveTheEcosystem', 7000, 40, 700);
