/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : AchievementRepository.java
 * Deskripsi  : Package model (Repository/DAO) untuk seluruh operasi SQL
 *              terhadap tabel tachievement di database MySQL Laragon.
 ***************************************************/

package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola seluruh akses data (SELECT, cek eksistensi, INSERT, dan UPDATE akumulasi)
 * pada tabel 'tachievement'. Menggunakan PreparedStatement untuk mencegah SQL Injection
 * serta try-with-resources agar seluruh resource JDBC selalu tertutup dengan aman.
 */
public class AchievementRepository {

    /**
     * Mengambil seluruh baris data pada tabel tachievement, diurutkan berdasarkan
     * skor achievement tertinggi (papan peringkat), lalu abjad username.
     *
     * @return daftar seluruh AchievementModel dari database
     * @throws SQLException jika query gagal dieksekusi atau koneksi bermasalah
     */
    public List<AchievementModel> findAll() throws SQLException {
        List<AchievementModel> results = new ArrayList<>();

        // Menyebutkan nama kolom secara eksplisit (lebih aman dibanding SELECT *)
        // dan mengurutkan skor tertinggi di atas (DESC), seri diurutkan berdasarkan abjad (ASC)
        String sql = "SELECT username, destroyer, fire, achievement "
                   + "FROM tachievement "
                   + "ORDER BY achievement DESC, username ASC";

        // try-with-resources otomatis menutup ResultSet, PreparedStatement, dan Connection
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Membaca tiap baris hasil query lalu memetakannya ke objek AchievementModel
            while (rs.next()) {
                AchievementModel model = new AchievementModel(
                        rs.getString("username"),
                        rs.getInt("destroyer"),
                        rs.getInt("fire"),
                        rs.getInt("achievement")
                );
                results.add(model);
            }
        }

        return results;
    }

    /**
     * Mencari satu data pemain berdasarkan username.
     * Karena collation MySQL bersifat case-insensitive, pencarian ini juga
     * mengembalikan penulisan username kanonik yang tersimpan di database.
     *
     * @param username username yang dicari
     * @return objek AchievementModel jika ditemukan, atau null jika belum terdaftar
     * @throws SQLException jika terjadi kegagalan akses database
     */
    public AchievementModel findByUsername(String username) throws SQLException {
        // Query pencarian satu baris berdasarkan primary key username
        String sql = "SELECT username, destroyer, fire, achievement "
                   + "FROM tachievement "
                   + "WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Mengisi parameter '?' dengan aman lewat PreparedStatement
            ps.setString(1, username);

            // Kembalikan objek model jika baris pemain ditemukan
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AchievementModel(
                            rs.getString("username"),
                            rs.getInt("destroyer"),
                            rs.getInt("fire"),
                            rs.getInt("achievement")
                    );
                }
            }
        }

        // Mengembalikan null jika username belum ada di tabel tachievement
        return null;
    }

    /**
     * Mengecek secara cepat apakah suatu username sudah terdaftar di tabel tachievement.
     *
     * @param username username yang akan diperiksa
     * @return true jika sudah ada di database; false jika belum ada
     * @throws SQLException jika terjadi kegagalan akses database
     */
    public boolean existsByUsername(String username) throws SQLException {
        // SELECT 1 dengan LIMIT 1 lebih ringan karena tidak perlu mengambil seluruh kolom data
        String sql = "SELECT 1 FROM tachievement WHERE username = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Ikat parameter username ke placeholder pertama
            ps.setString(1, username);

            // rs.next() bernilai true jika minimal satu baris cocok ditemukan
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Menyimpan pemain baru ke tabel tachievement dengan nilai awal 0 untuk
     * destroyer, fire, dan achievement. Dipanggil hanya saat tombol Play diklik
     * untuk username yang belum ada di database.
     *
     * @param username username baru yang akan didaftarkan
     * @throws SQLException jika proses INSERT gagal
     */
    public void insertNewPlayer(String username) throws SQLException {
        // Inisialisasi baris pemain baru dengan seluruh kolom statistik bernilai 0
        String sql = "INSERT INTO tachievement (username, destroyer, fire, achievement) "
                   + "VALUES (?, 0, 0, 0)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Ikat parameter username lalu jalankan perintah DML INSERT
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }

    /**
     * Mengakumulasikan (menambahkan) hasil skor satu sesi permainan ke catatan
     * pemain yang sudah ada di tabel tachievement secara atomik di level SQL.
     *
     * @param username         username pemain yang skornya diperbarui
     * @param addedDestroyer   tambahan jumlah destroyer pada sesi ini
     * @param addedFire        tambahan jumlah titik api (fire) pada sesi ini
     * @param addedAchievement tambahan skor achievement pada sesi ini
     * @throws SQLException jika proses UPDATE gagal
     */
    public void accumulateScore(
            String username,
            int addedDestroyer,
            int addedFire,
            int addedAchievement
    ) throws SQLException {
        // Penambahan dilakukan langsung di sisi SQL (kolom = kolom + ?) agar aman dari race condition
        String sql = "UPDATE tachievement "
                   + "SET destroyer = destroyer + ?, "
                   + "    fire = fire + ?, "
                   + "    achievement = achievement + ? "
                   + "WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Urutan indeks parameter sesuai posisi tanda '?' pada query UPDATE di atas
            ps.setInt(1, addedDestroyer);
            ps.setInt(2, addedFire);
            ps.setInt(3, addedAchievement);
            ps.setString(4, username);
            ps.executeUpdate();
        }
    }
}
