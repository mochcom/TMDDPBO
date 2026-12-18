/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : MenuPresenter.java
 * Deskripsi  : Package presenter sebagai penengah antara MenuView dan
 *              AchievementRepository tanpa bergantung pada komponen GUI Swing.
 ***************************************************/

package presenter;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.AchievementModel;
import model.AchievementRepository;
import util.Config;
import util.SoundManager;

/**
 * Mengelola seluruh logika bisnis Menu Utama sesuai pola MVP (Passive View):
 * mengambil data leaderboard, memvalidasi username, menyimpan pemain baru
 * hanya ketika tombol Play diklik, serta memicu transisi ke permainan.
 */
public class MenuPresenter implements MenuContract.Presenter {

    // Batas panjang maksimum username mengikuti definisi kolom VARCHAR(50) di MySQL
    private static final int MAX_USERNAME_LENGTH = 50;

    // Referensi ke View melalui interface kontrak (tidak bergantung pada kelas Swing konkret)
    private final MenuContract.View view;
    // Referensi ke Repository di layer Model untuk akses database
    private final AchievementRepository repository;

    /**
     * Konstruktor MenuPresenter dengan pola Dependency Injection.
     *
     * @param view       implementasi MenuContract.View
     * @param repository objek AchievementRepository untuk query tabel tachievement
     */
    public MenuPresenter(MenuContract.View view, AchievementRepository repository) {
        this.view = view;
        this.repository = repository;
        // Menghubungkan balik View ke Presenter ini
        this.view.setPresenter(this);
    }

    /**
     * Mengambil seluruh data tabel tachievement dari database, memformatnya
     * menjadi baris siap tampil [Username, Achievement, Destroyer, Fire], lalu
     * mengirimkannya ke MenuView.
     */
    @Override
    public void loadAchievements() {
        try {
            List<AchievementModel> achievements = repository.findAll();
            List<Object[]> tableRows = new ArrayList<>();

            // Urutan kolom diselaraskan dengan mockup PDF: Username | Achievement | Destroyer | Fire
            for (AchievementModel item : achievements) {
                tableRows.add(new Object[] {
                        item.getUsername(),
                        item.getAchievement(),
                        item.getDestroyer(),
                        item.getFire()
                });
            }

            // Memerintahkan View menampilkan data yang sudah siap
            view.showAchievements(tableRows);
        } catch (SQLException e) {
            view.showErrorMessage(
                    "Gagal memuat data dari tabel tachievement.\n"
                    + "Pastikan MySQL Laragon aktif dan database db_ecowarrior sudah dibuat.\n\n"
                    + "Detail: " + e.getMessage()
            );
        }
    }

    /**
     * Memvalidasi username saat tombol Play diklik.
     * Jika username belum ada di tachievement, sistem melakukan INSERT pemain baru.
     * Jika sudah ada, sistem tidak melakukan INSERT melainkan langsung memakai
     * data pemain lama agar skor sesi nanti terakumulasi.
     *
     * @param rawUsername teks username mentah dari kotak input View
     */
    @Override
    public void onPlayClicked(String rawUsername) {
        // 1. Normalisasi input dengan membuang spasi di awal dan akhir
        String username = (rawUsername == null) ? "" : rawUsername.trim();

        // 2. Validasi kasus non-standar: input kosong atau hanya berisi spasi
        if (username.isEmpty()) {
            view.showWarningMessage("Username tidak boleh kosong! Silakan isi username terlebih dahulu.");
            return;
        }

        // 3. Validasi kasus non-standar: panjang melebihi kapasitas kolom VARCHAR(50)
        if (username.length() > MAX_USERNAME_LENGTH) {
            view.showWarningMessage(
                    "Username terlalu panjang! Maksimal " + MAX_USERNAME_LENGTH + " karakter."
            );
            return;
        }

        // 4. Memeriksa keberadaan username di database
        try {
            AchievementModel existingPlayer = repository.findByUsername(username);

            if (existingPlayer == null) {
                // Pemain baru: simpan ke tabel tachievement HANYA saat tombol Play diklik
                repository.insertNewPlayer(username);
                // Segarkan tampilan tabel agar pemain baru langsung terlihat
                loadAchievements();
                // Lanjutkan ke layar permainan sebagai pemain baru (achievement awal = 0)
                view.openGameScreen(username, 0, true);
            } else {
                // Pemain lama: TIDAK melakukan insert baru; gunakan username kanonik dari DB
                String canonicalUsername = existingPlayer.getUsername();
                view.setUsernameInput(canonicalUsername);
                view.openGameScreen(canonicalUsername, existingPlayer.getAchievement(), false);
            }
        } catch (SQLException e) {
            view.showErrorMessage(
                    "Terjadi kesalahan saat memproses data pemain di database.\n\n"
                    + "Detail: " + e.getMessage()
            );
        }
    }

    /**
     * Memulai BGM bertema Solarpunk di Menu Utama dan menyinkronkan kontrol volume.
     */
    @Override
    public void startMenuAudio() {
        SoundManager sound = SoundManager.getInstance();
        sound.playBgm(Config.BGM_MAIN);
        syncAudioState();
    }

    /**
     * Menyinkronkan tampilan kontrol volume pada MenuView dengan status SoundManager.
     */
    @Override
    public void syncAudioState() {
        SoundManager sound = SoundManager.getInstance();
        view.updateAudioUI(sound.getVolumePercent(), sound.isMuted());
    }

    /**
     * Memperbarui tingkat volume BGM & SFX secara real-time saat slider digeser.
     *
     * @param volumePercent persentase volume baru (0..100)
     */
    @Override
    public void onVolumeChanged(int volumePercent) {
        SoundManager sound = SoundManager.getInstance();
        // Terapkan volume lalu sinkronkan ulang UI (menyesuaikan hasil clamping/auto-unmute)
        sound.setVolumePercent(volumePercent);
        view.updateAudioUI(sound.getVolumePercent(), sound.isMuted());
    }

    /**
     * Membalikkan status mute/unmute audio lalu memperbarui tombol di MenuView.
     */
    @Override
    public void onToggleMute() {
        SoundManager sound = SoundManager.getInstance();
        sound.toggleMute();
        view.updateAudioUI(sound.getVolumePercent(), sound.isMuted());
    }

    /**
     * Menutup aplikasi dengan menghentikan audio secara bersih tanpa menyimpan
     * teks apa pun yang ada pada input Username.
     */
    @Override
    public void onQuitClicked() {
        // Hentikan BGM & lepas resource audio terlebih dahulu sebelum menutup jendela
        SoundManager.getInstance().shutdown();
        view.closeWindow();
    }

    /**
     * Mengisi otomatis input Username di View ketika pemain mengklik salah satu
     * baris pada tabel leaderboard.
     *
     * @param selectedUsername username dari baris yang dipilih
     */
    @Override
    public void onRowSelected(String selectedUsername) {
        // Hindari menimpa kotak input dengan nilai null atau string kosong
        if (selectedUsername != null && !selectedUsername.trim().isEmpty()) {
            view.setUsernameInput(selectedUsername);
        }
    }
}
