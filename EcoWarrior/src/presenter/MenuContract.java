/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : MenuContract.java
 * Deskripsi  : Package presenter berisi kontrak komunikasi dua arah (MVP)
 *              antara MenuView (Passive View) dan MenuPresenter.
 ***************************************************/

package presenter;

import java.util.List;

/**
 * Mendefinisikan kontrak kerja antara layar Menu Utama (View) dan logika bisnisnya (Presenter).
 * Melalui kontrak ini, MenuView tidak perlu mengenal kelas Model maupun SQL secara langsung.
 */
public interface MenuContract {

    /**
     * Kontrak untuk layer View (perintah yang dikirim Presenter ke MenuView).
     */
    interface View {

        /**
         * Mendaftarkan referensi Presenter ke View agar View dapat meneruskan
         * aksi pengguna (klik tombol, pemilihan baris tabel).
         *
         * @param presenter objek Presenter yang menangani logika Menu Utama
         */
        void setPresenter(Presenter presenter);

        /**
         * Menampilkan daftar baris data achievement pada komponen JTable.
         * Setiap elemen Object[] berisi 4 nilai berurutan:
         * [username, achievement, destroyer, fire].
         *
         * @param rows daftar baris data siap tampil untuk JTable
         */
        void showAchievements(List<Object[]> rows);

        /**
         * Mengisi teks pada kotak input Username (misalnya saat pemain mengklik
         * salah satu baris pada tabel leaderboard).
         *
         * @param username teks username yang ditampilkan di input field
         */
        void setUsernameInput(String username);

        /**
         * Menampilkan dialog peringatan validasi input kepada pengguna.
         *
         * @param message isi pesan peringatan
         */
        void showWarningMessage(String message);

        /**
         * Menampilkan dialog kesalahan sistem/database kepada pengguna.
         *
         * @param message isi pesan kesalahan
         */
        void showErrorMessage(String message);

        /**
         * Membuka layar permainan untuk pemain yang telah tervalidasi.
         *
         * @param username            username kanonik pemain yang aktif
         * @param previousAchievement skor achievement historis sebelum sesi dimulai
         * @param isNewPlayer         true jika pemain baru saja didaftarkan saat klik Play
         */
        void openGameScreen(String username, int previousAchievement, boolean isNewPlayer);

        /**
         * Memperbarui tampilan kontrol volume dan tombol Mute pada Menu Utama.
         *
         * @param volumePercent persentase volume saat ini (0..100)
         * @param muted         true jika audio sedang dalam keadaan senyap (muted)
         */
        void updateAudioUI(int volumePercent, boolean muted);

        /**
         * Menutup jendela Menu Utama dan mengakhiri aplikasi dengan bersih.
         */
        void closeWindow();
    }

    /**
     * Kontrak untuk layer Presenter (kejadian yang dilaporkan MenuView ke MenuPresenter).
     */
    interface Presenter {

        /**
         * Memuat seluruh data dari tabel tachievement dan menampilkannya ke View.
         */
        void loadAchievements();

        /**
         * Memulai pemutaran musik latar (BGM) di Menu Utama dan menyinkronkan UI volume.
         */
        void startMenuAudio();

        /**
         * Menyinkronkan tampilan slider volume & tombol Mute dengan status SoundManager terkini.
         */
        void syncAudioState();

        /**
         * Menangani perubahan nilai slider volume dari pengguna (0..100%).
         *
         * @param volumePercent nilai volume baru
         */
        void onVolumeChanged(int volumePercent);

        /**
         * Menangani klik tombol Mute/Unmute di Menu Utama.
         */
        void onToggleMute();

        /**
         * Menangani aksi saat tombol Play diklik oleh pengguna.
         *
         * @param rawUsername teks mentah yang diketik pada kolom Username
         */
        void onPlayClicked(String rawUsername);

        /**
         * Menangani aksi saat tombol Quit diklik oleh pengguna.
         */
        void onQuitClicked();

        /**
         * Menangani aksi saat pengguna memilih salah satu baris di tabel achievement.
         *
         * @param selectedUsername username dari baris yang dipilih
         */
        void onRowSelected(String selectedUsername);
    }
}
