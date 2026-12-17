/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : Main.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Titik masuk utama program (Composition Root) Eco Warrior.
 *              Merakit layer Model, Presenter, dan View (MVP) untuk Menu Utama
 *              serta langsung memulai Arena Permainan saat tombol Play diklik.
 ***************************************************/

import javax.swing.SwingUtilities;
import model.AchievementRepository;
import presenter.GamePresenter;
import presenter.MenuPresenter;
import util.AssetManager;
import view.GameView;
import view.MenuView;

/**
 * Kelas Main sebagai titik masuk utama dan Composition Root aplikasi Eco Warrior.
 * Mengatur perakitan dependensi MVP antara Menu Utama dan Arena Permainan.
 */
public class Main {

    /**
     * Metode utama yang pertama kali dieksekusi oleh JVM.
     *
     * @param args argumen baris perintah (tidak digunakan)
     */
    public static void main(String[] args) {
        // Seluruh inisialisasi GUI Swing wajib dijalankan di Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            // Memuat awal cache seluruh aset gambar 2D agar transisi Play langsung instan
            AssetManager.getInstance();

            // 1. Membuat layer Model bersama (Repository akses tabel tachievement)
            AchievementRepository repository = new AchievementRepository();

            // 2. Merakit Menu Utama (MenuView <-> MenuPresenter)
            MenuView menuView = new MenuView();
            MenuPresenter menuPresenter = new MenuPresenter(menuView, repository);

            // 3. Klik tombol Play langsung membuka Arena Permainan tanpa tab loading
            menuView.setGameLaunchListener((username, previousAchievement, isNewPlayer) -> {
                menuView.setVisible(false);

                GameView gameView = new GameView();
                GamePresenter gamePresenter = new GamePresenter(
                        gameView,
                        repository,
                        username,
                        previousAchievement,
                        // Callback kembali ke Menu Utama setelah Space, Game Over, atau Victory
                        () -> SwingUtilities.invokeLater(() -> {
                            menuPresenter.loadAchievements();
                            menuPresenter.syncAudioState();
                            menuView.setVisible(true);
                        })
                );

                gameView.setVisible(true);
                gamePresenter.startGame();
            });

            // 4. Memuat seluruh isi tabel tachievement & memulai BGM di Menu Utama
            menuPresenter.loadAchievements();
            menuPresenter.startMenuAudio();

            // 5. Menampilkan jendela Menu Utama ke layar pengguna
            menuView.setVisible(true);
        });
    }
}
