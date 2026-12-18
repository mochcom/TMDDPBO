/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : DatabaseConnection.java
 * Deskripsi  : Package model untuk membuka dan memverifikasi koneksi
 *              JDBC ke database MySQL Laragon menggunakan pola Connection Factory.
 ***************************************************/

package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import util.Config;

/**
 * Kelas pabrik koneksi (Connection Factory) untuk mengakses database MySQL.
 * Setiap operasi database pada layer Repository akan meminta koneksi baru dari
 * kelas ini lalu menutupnya otomatis dengan try-with-resources agar aman untuk
 * multithreading (Game Loop Thread & Swing EDT) dan mencegah kebocoran koneksi.
 */
public final class DatabaseConnection {

    /**
     * Konstruktor private agar kelas ini hanya diakses melalui metode static.
     */
    private DatabaseConnection() {
        // Sengaja dikosongkan
    }

    /**
     * Membuka dan mengembalikan satu koneksi JDBC baru ke database db_ecowarrior.
     * Pemanggil wajib menutup objek Connection yang dikembalikan (misalnya via
     * blok try-with-resources).
     *
     * @return objek Connection yang aktif ke database MySQL
     * @throws SQLException jika driver JDBC tidak ditemukan atau koneksi gagal
     */
    public static Connection getConnection() throws SQLException {
        // 1. Memastikan kelas driver MySQL JDBC sudah dimuat di classpath (lib/)
        try {
            Class.forName(Config.DB_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver JDBC MySQL tidak ditemukan (" + Config.DB_DRIVER + "). "
                    + "Pastikan file mysql-connector-j-*.jar ada di folder lib/ dan disertakan pada -cp.",
                    e
            );
        }

        // 2. Membuka koneksi baru ke MySQL menggunakan konfigurasi dari util.Config
        return DriverManager.getConnection(
                Config.getDbUrl(),
                Config.DB_USER,
                Config.DB_PASSWORD
        );
    }

    /**
     * Melakukan uji cepat apakah aplikasi berhasil terhubung ke database MySQL.
     * Koneksi akan langsung ditutup kembali secara otomatis setelah pengecekan.
     *
     * @return true jika koneksi berhasil dan valid; false jika terjadi kegagalan
     */
    public static boolean testConnection() {
        // try-with-resources menjamin conn.close() selalu dipanggil otomatis
        try (Connection conn = getConnection()) {
            // isValid(2) mengecek keaktifan koneksi dengan batas tunggu 2 detik
            return conn != null && conn.isValid(2);
        } catch (SQLException e) {
            // Menampilkan detail error di stream error agar mudah didiagnosis saat pengujian
            System.err.println("[DB ERROR] Gagal terhubung ke MySQL: " + e.getMessage());
            return false;
        }
    }
}
