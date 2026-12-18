/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : GamePresenter.java
 * Deskripsi  : Package presenter pengelola penuh gameplay Eco Warrior (Fase 4B):
 *              12 petak tanah rapat, 3 spesies tanaman tumbuh & panen, 6 jurus
 *              (3 Koin [1-3] + 3 Panen [4-6]), HP kedua Bunker, cuaca mendung
 *              + gledeg, Boss Akhir Wave 6 (6 segmen HP + Victory), dan shortcut
 *              Demo Boss F10.
 ***************************************************/

package presenter;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import model.AchievementRepository;
import model.BossDestroyer;
import model.Bunker;
import model.Destroyer;
import model.EcoWarrior;
import model.FireEntity;
import model.ScoreOrb;
import model.SoilPlot;
import model.Targetable;
import model.WaterProjectile;
import util.Config;
import util.SoundManager;
import util.WordBank;

/**
 * Presenter permainan yang mengimplementasikan Runnable sebagai Game Loop Thread 60 FPS.
 * Tetap 0% meng-import komponen Swing/AWT; seluruh input diproses lewat ConcurrentLinkedQueue
 * dan seluruh hasil render dikirim melalui snapshot immutable GameRenderState.
 */
public class GamePresenter implements GameContract.Presenter, Runnable {

    /**
     * Model data internal untuk efek visual ledakan (misalnya saat penyamar meledak
     * atau Boss Akhir dikalahkan). Radius membesar sesuai rasio age / duration.
     */
    private static final class ExplosionEffect {
        final double x;        // Koordinat X pusat ledakan (piksel)
        final double y;        // Koordinat Y pusat ledakan (piksel)
        final double maxRadius;// Radius maksimum lingkaran ledakan
        double age;            // Umur animasi saat ini (detik)
        final double duration; // Total durasi tampil efek ledakan (detik)

        /**
         * Membuat efek ledakan baru pada posisi dan radius maksimum tertentu.
         */
        ExplosionEffect(double x, double y, double maxRadius) {
            this.x = x;
            this.y = y;
            this.maxRadius = maxRadius;
            this.age = 0.0;
            this.duration = 0.65;
        }
    }

    /**
     * Model data internal untuk teks melayang (floating text) sebagai umpan balik
     * cepat ke pemain (skor, koin, panen, penalti, aktivasi jurus, atau peringatan).
     */
    private static final class FloatingTextEffect {
        final double x;        // Koordinat X awal teks
        double y;              // Koordinat Y teks (bergerak naik setiap frame)
        final String text;     // Isi pesan yang ditampilkan
        final boolean positive;// true = warna positif (hijau/emas), false = negatif (merah)
        double age;            // Umur teks saat ini (detik)
        final double duration; // Total durasi teks sebelum dihapus (detik)

        /**
         * Membuat teks melayang baru yang akan naik perlahan selama 1,2 detik.
         */
        FloatingTextEffect(double x, double y, String text, boolean positive) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.positive = positive;
            this.age = 0.0;
            this.duration = 1.2;
        }
    }

    // --- BATAS POPULASI ENTITAS DI ARENA ---
    private static final int MAX_ECO_WARRIORS = 8; // Maksimal pasukan tanaman aktif bersamaan
    private static final int MAX_DESTROYERS = 6;   // Batas keras robot musuh (reguler + penyamar)
    private static final int MAX_FIRES = 8;        // Maksimal titik api aktif di arena

    // --- AREA PATROLI (ROAMING) PASUKAN ECO WARRIOR ---
    private static final double ROAM_MIN_X = 95.0;
    private static final double ROAM_MAX_X = 805.0;
    private static final double ROAM_MIN_Y = 110.0;
    private static final double ROAM_MAX_Y = 475.0;

    // 12 petak tanah tengah lebih kecil & rapat (3 baris x 4 kolom) untuk tumbuh tanaman & penyamaran Swapped
    private static final double[][] SOIL_PLOT_COORDS = {
            {315.0, 200.0}, {405.0, 200.0}, {495.0, 200.0}, {585.0, 200.0},
            {315.0, 286.0}, {405.0, 286.0}, {495.0, 286.0}, {585.0, 286.0},
            {315.0, 372.0}, {405.0, 372.0}, {495.0, 372.0}, {585.0, 372.0}
    };

    // --- DEPENDENSI MVP, DATABASE, & NAVIGASI ---
    private final GameContract.View view;           // Kontrak View untuk render snapshot & dialog
    private final AchievementRepository repository; // Repositori JDBC untuk akumulasi skor ke MySQL
    private final Runnable onReturnToMenu;          // Callback kembali ke Menu Utama setelah sesi selesai

    // --- DATA PROFIL PEMAIN & BONUS KECEPATAN AIR ---
    private final String username;                  // Username pemain yang sedang bermain
    private final int historicalAchievement;        // Total skor achievement historis dari database
    private final int waterBoostPercent;            // Bonus kecepatan proyektil air (maksimal +50%)
    private final double baseWaterProjectileSpeed;  // Kecepatan dasar air setelah ditambah boost

    // --- KONTROL THREAD GAME LOOP & SINKRONISASI LIFECYCLE ---
    // volatile memastikan perubahan flag dari EDT/thread lain langsung terlihat oleh thread game loop
    private volatile boolean running;
    private Thread gameThread;                      // Thread khusus yang menjalankan loop ~60 FPS
    // AtomicBoolean menjamin finishSession() & penyimpanan DB hanya dieksekusi tepat 1 kali (idempotent)
    private final AtomicBoolean sessionEnded;

    // Antrean thread-safe (producer: Swing EDT / input, consumer: GameLoop thread)
    private final ConcurrentLinkedQueue<String> inputQueue;
    private final Random random;                    // Generator acak untuk spawn, cuaca, dan patroli

    // Entitas utama arena
    private Bunker ecoBunker;
    private Bunker destroyerBunker;
    private BossDestroyer boss;
    private final List<SoilPlot> soilPlots;
    private final List<EcoWarrior> ecoWarriors;
    private final List<Destroyer> destroyers;
    private final List<FireEntity> fires;
    private final List<WaterProjectile> projectiles;
    private final List<ScoreOrb> scoreOrbs;

    // Efek visual sementara yang umurnya dikelola oleh Presenter
    private final List<ExplosionEffect> explosions;
    private final List<FloatingTextEffect> floatingTexts;

    // --- STATUS GELOMBANG (Wave 1..5 -> Wave 6 Boss Akhir) ---
    private int currentWave;          // Nomor gelombang aktif saat ini (dimulai dari 1)
    private int waveKills;            // Jumlah musuh/api yang dilumpuhkan pada gelombang ini
    private int waveKillGoal;         // Target kill untuk naik ke gelombang berikutnya
    private double waveElapsed;       // Waktu berjalan (detik) pada gelombang saat ini
    private int spawnedInCurrentWave; // Penghitung kata yang sudah di-spawn (untuk kurva kesulitan)
    private int plantSpawnCursor;     // Indeks round-robin agar 3 spesies tanaman lahir bergantian
    private String waveBannerText;    // Teks banner pengumuman gelombang di bagian atas arena
    private double waveBannerTimer;   // Sisa durasi tampil banner gelombang (detik)

    // Cuaca mendung + gledeg berkala & jam dunia untuk animasi lingkungan bergerak
    private double worldTime;
    private double lightningCooldown;
    private double lightningTimer;

    // Ekonomi Koin & 3 Stok Jurus Panen Eksklusif ([0]=HydroPulse, [1]=Barrier, [2]=Overdrive)
    private int coins;
    private final int[] harvestStocks;

    // Timer aktif 6 jurus (bernilai > 0 selama efek jurus masih berlangsung)
    private double colonySyncTimer;         // [1] Colony Sync: paksa penyamar menari & tersingkap
    private double colonySyncPhase;         // Fase sinusoid untuk animasi goyangan Colony Sync
    private double rainVisualTimer;         // [2] Hujan Area: durasi tampilan cincin/efek hujan
    private double rainCenterX;             // [2] Koordinat X pusat zona hujan
    private double rainCenterY;             // [2] Koordinat Y pusat zona hujan
    private double rainExtendedRevealTimer; // [2] Durasi perpanjangan reveal penyamar di petak tengah
    private double rootsFreezeTimer;        // [3] Akar Pelilit: bekukan musuh, Boss, & spawn Destroyer
    private double barrierTimer;            // [5] Perisai Daun: lindungi Bunker Eco dari damage
    private double overdriveTimer;          // [6] Badai Spora: 2x kecepatan gerak/koin & air lebih cepat

    // Status ketikan keyboard A-Z (sistem target lock-on per kata)
    private Targetable lockedTarget;        // Entitas yang sedang dikunci oleh ketikan pemain
    private final StringBuilder typedBuffer;// Huruf-huruf yang sudah benar diketik untuk lockedTarget
    private double wrongKeyFlashTimer;      // Durasi kilatan merah saat tombol yang ditekan salah

    // Skor sesi yang akan diakumulasikan ke tabel tachievement saat sesi berakhir
    private int sessionDestroyer;           // Total robot Destroyer & Boss yang dilumpuhkan
    private int sessionFire;                // Total titik api yang dipadamkan
    private int sessionAchievement;         // Total poin achievement (orb + bonus Boss - penalti)

    // Timer mekanik bahaya api (overload damage & api ambien jika arena terlalu lama kosong api)
    private double fireOverloadTimer;
    private double ambientFireTimer;

    /**
     * Konstruktor GamePresenter.
     * Menginisialisasi seluruh state permainan, menghitung bonus kecepatan air
     * dari riwayat achievement pemain, mendaftarkan Presenter ke View, serta
     * menyiapkan entitas awal di arena.
     *
     * @param view                  implementasi kontrak View permainan
     * @param repository            repositori akses database MySQL (tachievement)
     * @param username              nama pemain aktif
     * @param historicalAchievement total achievement sebelumnya (untuk bonus speed air)
     * @param onReturnToMenu        aksi yang dijalankan untuk kembali ke Menu Utama
     */
    public GamePresenter(
            GameContract.View view,
            AchievementRepository repository,
            String username,
            int historicalAchievement,
            Runnable onReturnToMenu
    ) {
        this.view = view;
        this.repository = repository;
        this.username = username;
        this.historicalAchievement = Math.max(0, historicalAchievement);
        this.onReturnToMenu = onReturnToMenu;

        // Setiap 100 poin achievement historis memberi +1% kecepatan air (dibatasi maksimal +50%)
        this.waterBoostPercent = Math.min(50, this.historicalAchievement / 100);
        this.baseWaterProjectileSpeed = Config.BASE_WATER_SPEED * (1.0 + (this.waterBoostPercent / 100.0));

        this.running = false;
        this.sessionEnded = new AtomicBoolean(false);
        this.inputQueue = new ConcurrentLinkedQueue<>();
        this.random = new Random();

        this.soilPlots = new ArrayList<>();
        this.ecoWarriors = new ArrayList<>();
        this.destroyers = new ArrayList<>();
        this.fires = new ArrayList<>();
        this.projectiles = new ArrayList<>();
        this.scoreOrbs = new ArrayList<>();
        this.explosions = new ArrayList<>();
        this.floatingTexts = new ArrayList<>();
        this.typedBuffer = new StringBuilder();
        this.harvestStocks = new int[3];

        // Mulai di Wave 1 dengan durasi & target lebih panjang (10 -> 14 -> 18 -> 22 -> 26 -> Wave 6 Boss)
        this.currentWave = 1;
        this.waveKills = 0;
        this.waveKillGoal = 10;
        this.waveElapsed = 0.0;
        this.spawnedInCurrentWave = 0;
        this.plantSpawnCursor = 0;
        this.waveBannerText = "WAVE 1: PEMANASAN (1 HURUF)";
        this.waveBannerTimer = 3.0;
        this.lightningCooldown = nextLightningInterval();
        this.coins = 20; // Modal awal kecil agar pemain langsung melihat sistem koin

        this.view.setPresenter(this);
        initArenaEntities();
    }

    /**
     * Menempatkan seluruh entitas awal sebelum game loop dimulai:
     * 12 petak tanah tengah, kedua Bunker, 5 Eco Warrior awal, 1 Destroyer, dan 1 api awal.
     */
    private void initArenaEntities() {
        for (double[] pos : SOIL_PLOT_COORDS) {
            soilPlots.add(new SoilPlot(pos[0], pos[1]));
        }

        // Kedua Pilar (Bunker) diletakkan tepat di tengah dudukan lingkaran pada arena_bg.png
        destroyerBunker = new Bunker(
                Bunker.Side.DESTROYER, 156.0, 100.0, 42.0, Config.DESTROYER_BUNKER_MAX_HP, 3.3
        );
        ecoBunker = new Bunker(
                Bunker.Side.ECO_WARRIOR,
                744.0,
                442.0,
                42.0,
                Config.BUNKER_MAX_HP,
                3.8
        );

        // Melahirkan 5 Eco Warrior awal (bergantian Lumivine, Dewpetal, Thornroot)
        for (int i = 0; i < 5; i++) {
            spawnEcoWarrior();
        }

        spawnDestroyer();
        spawnFireAt(340.0 + random.nextDouble() * 200.0, 210.0 + random.nextDouble() * 160.0);
    }

    /**
     * Memulai sesi permainan dengan menerbitkan snapshot frame pertama lalu
     * menjalankan thread khusus GameLoop (~60 FPS).
     * Dijaga agar tidak pernah memicu dua thread berjalan bersamaan.
     */
    @Override
    public void startGame() {
        if (running || sessionEnded.get()) {
            return;
        }
        running = true;
        publishRenderState(false);

        gameThread = new Thread(this, "EcoWarrior-GameLoop");
        gameThread.start();
    }

    /**
     * Game loop utama berbasis Runnable yang dijalankan di thread "EcoWarrior-GameLoop".
     * Menggunakan delta time (dt) dalam detik yang dibatasi maksimal 0,05 detik (clamping)
     * agar lonjakan lag/jeda OS tidak membuat entitas "teleport" menembus batas arena.
     */
    @Override
    public void run() {
        final long targetFrameNanos = 1_000_000_000L / Config.TARGET_FPS; // ~16,67 ms per frame untuk 60 FPS
        long previousTime = System.nanoTime();

        while (running) {
            long frameStart = System.nanoTime();
            // Hitung selisih waktu antar-frame (detik) dan clamp ke max 50 ms demi stabilitas simulasi
            double dt = Math.min(0.05, (frameStart - previousTime) / 1_000_000_000.0);
            previousTime = frameStart;

            // 1. Proses seluruh input keyboard/tombol yang masuk dari EDT sejak frame sebelumnya
            processQueuedInputs();
            if (!running) {
                break;
            }

            // 2. Perbarui seluruh logika simulasi, AI, kolisi, wave, cuaca, dan efek visual
            updateGame(dt);
            if (!running) {
                break;
            }

            // 3. Kirim snapshot immutable terbaru ke View untuk dirender di Swing EDT
            publishRenderState(false);

            // 4. Istirahatkan thread selama sisa waktu frame agar laju mendekati TARGET_FPS
            long elapsedNanos = System.nanoTime() - frameStart;
            long sleepMillis = (targetFrameNanos - elapsedNanos) / 1_000_000L;
            if (sleepMillis > 1) {
                try {
                    Thread.sleep(sleepMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * Menerima input huruf A-Z dari keyboard (dipanggil dari Swing EDT).
     * Diteruskan melalui inputQueue agar seluruh modifikasi state tetap thread-safe.
     */
    @Override
    public void onLetterTyped(char letter) {
        if (!running || sessionEnded.get()) {
            return;
        }
        char lower = Character.toLowerCase(letter);
        if (lower >= 'a' && lower <= 'z') {
            inputQueue.offer("CHAR:" + lower);
        }
    }

    /**
     * Menerima tombol Backspace untuk membatalkan target yang sedang dikunci dan
     * mengosongkan buffer ketikan.
     */
    @Override
    public void onBackspacePressed() {
        if (!running || sessionEnded.get()) {
            return;
        }
        inputQueue.offer("BACKSPACE");
    }

    /**
     * Menerima tombol Space untuk mengakhiri sesi lebih awal (menyimpan skor lalu
     * kembali ke Menu Utama tanpa dialog Game Over).
     */
    @Override
    public void onSpacePressed() {
        if (sessionEnded.get()) {
            return;
        }
        inputQueue.offer("SPACE");
    }

    /**
     * Menerima tombol mute audio (misalnya tombol F9 / ikon suara di View).
     */
    @Override
    public void onToggleMutePressed() {
        SoundManager.getInstance().toggleMute();
    }

    /**
     * Menerima tombol angka 1-6 (atau klik kartu jurus di View) untuk mengaktifkan
     * salah satu dari 6 jurus (1-3 berbasis koin, 4-6 berbasis stok panen).
     */
    @Override
    public void onSkillPressed(int slotNumber) {
        if (!running || sessionEnded.get()) {
            return;
        }
        if (slotNumber >= 1 && slotNumber <= 6) {
            inputQueue.offer("SKILL:" + slotNumber);
        }
    }

    /**
     * Menerima shortcut tombol F10 untuk mengaktifkan mode demo Boss Akhir (Wave 6).
     */
    @Override
    public void onDemoBossPressed() {
        if (!running || sessionEnded.get()) {
            return;
        }
        inputQueue.offer("DEMO_BOSS");
    }

    /**
     * Dipanggil saat pengguna menutup jendela permainan (tombol X).
     * Jika loop sedang berjalan, antrekan event SPACE agar berhenti rapi;
     * jika belum/sudah tidak berjalan, langsung panggil finishSession.
     */
    @Override
    public void onWindowClosing() {
        if (sessionEnded.get()) {
            return;
        }
        if (running) {
            inputQueue.offer("SPACE");
        } else {
            finishSession(false, false);
        }
    }

    /**
     * Menguras seluruh event input dari ConcurrentLinkedQueue pada awal setiap frame.
     * Menjamin hanya thread GameLoop yang mengubah state permainan (bebas race condition).
     */
    private void processQueuedInputs() {
        String event;
        while ((event = inputQueue.poll()) != null) {
            if ("SPACE".equals(event)) {
                finishSession(false, false);
                return;
            } else if ("BACKSPACE".equals(event)) {
                clearTypingLock();
            } else if ("DEMO_BOSS".equals(event)) {
                triggerDemoBossMode();
            } else if (event.startsWith("SKILL:")) {
                int slot = Integer.parseInt(event.substring(6));
                activateSkill(slot);
            } else if (event.startsWith("CHAR:")) {
                processLetterInput(event.charAt(5));
            }
        }
    }

    /**
     * Shortcut demo F10: langsung melompat ke Wave 6 (Boss Akhir) dengan bekal
     * koin & 1 stok tiap jurus panen agar mudah didemonstrasikan saat presentasi video.
     */
    private void triggerDemoBossMode() {
        coins = Math.max(coins, 180);
        for (int i = 0; i < 3; i++) {
            harvestStocks[i] = Math.max(harvestStocks[i], 1);
        }

        if (boss == null || !boss.isActive()) {
            currentWave = Config.BOSS_WAVE_NUMBER;
            waveKills = 0;
            waveElapsed = 0.0;
            spawnBoss();
            // Turunkan HP Bunker Destroyer ke 25% untuk menyelaraskan fase Boss
            int drop = Math.max(0, destroyerBunker.getHp() - 25);
            destroyerBunker.takeDamage(drop);
            waveBannerText = "[DEMO MODE] WAVE " + Config.BOSS_WAVE_NUMBER + ": BOSS AKHIR MUNCUL!";
            waveBannerTimer = 3.5;
            SoundManager.getInstance().playSfx(Config.SFX_THUNDER);
        } else {
            floatingTexts.add(new FloatingTextEffect(450.0, 150.0, "Demo Koin & Stok Jurus Diisi!", true));
            SoundManager.getInstance().playSfx(Config.SFX_SKILL);
        }
    }

    /**
     * Mengaktifkan salah satu dari 6 jurus:
     * - [1] Colony Sync (30 Koin)
     * - [2] Jurus Hujan Area (85 Koin - radius kill + perpanjang reveal petak tengah 5 dtk)
     * - [3] Akar Pelilit (55 Koin - bekukan musuh & Boss + tunda ledakan 4 dtk)
     * - [4] Gelombang Embun (Stok Panen Lumivine)
     * - [5] Perisai Daun (Stok Panen Dewpetal)
     * - [6] Badai Spora Overdrive (Stok Panen Thornroot)
     */
    private void activateSkill(int slot) {
        switch (slot) {
            case 1:
                if (coins < Config.COST_SKILL_COLONY) {
                    floatingTexts.add(new FloatingTextEffect(150.0, 510.0, "Koin kurang (butuh 30)!", false));
                    return;
                }
                coins -= Config.COST_SKILL_COLONY;
                colonySyncTimer = Config.COLONY_SYNC_DURATION;
                colonySyncPhase = 0.0;
                SoundManager.getInstance().playSfx(Config.SFX_SKILL);
                floatingTexts.add(new FloatingTextEffect(450.0, 165.0, "COLONY SYNC AKTIF!", true));
                break;

            case 2:
                if (coins < Config.COST_SKILL_RAIN) {
                    floatingTexts.add(new FloatingTextEffect(250.0, 510.0, "Koin kurang (butuh 85)!", false));
                    return;
                }
                coins -= Config.COST_SKILL_RAIN;
                executeRainSkill();
                break;

            case 3:
                if (coins < Config.COST_SKILL_ROOTS) {
                    floatingTexts.add(new FloatingTextEffect(350.0, 510.0, "Koin kurang (butuh 55)!", false));
                    return;
                }
                coins -= Config.COST_SKILL_ROOTS;
                rootsFreezeTimer = Config.ROOTS_FREEZE_DURATION;
                SoundManager.getInstance().playSfx(Config.SFX_SKILL);
                floatingTexts.add(new FloatingTextEffect(450.0, 165.0, "AKAR PELILIT: MUSUH BEKU 4s!", true));
                break;

            case 4:
                if (harvestStocks[0] <= 0) {
                    floatingTexts.add(new FloatingTextEffect(550.0, 510.0, "Panen Lumivine untuk [4]!", false));
                    return;
                }
                harvestStocks[0]--;
                executeHydroPulseSkill();
                break;

            case 5:
                if (harvestStocks[1] <= 0) {
                    floatingTexts.add(new FloatingTextEffect(650.0, 510.0, "Panen Dewpetal untuk [5]!", false));
                    return;
                }
                harvestStocks[1]--;
                ecoBunker.heal(20);
                barrierTimer = Config.BARRIER_DURATION;
                SoundManager.getInstance().playSfx(Config.SFX_SKILL);
                floatingTexts.add(new FloatingTextEffect(
                        ecoBunker.getX(), ecoBunker.getY() - 55.0, "+20 HP & PERISAI 6s!", true
                ));
                break;

            case 6:
                if (harvestStocks[2] <= 0) {
                    floatingTexts.add(new FloatingTextEffect(740.0, 510.0, "Panen Thornroot untuk [6]!", false));
                    return;
                }
                harvestStocks[2]--;
                overdriveTimer = Config.OVERDRIVE_DURATION;
                // Sedot instan seluruh ScoreOrb yang sedang tergeletak di arena
                collectAllOrbsInstantly();
                SoundManager.getInstance().playSfx(Config.SFX_SKILL);
                floatingTexts.add(new FloatingTextEffect(450.0, 165.0, "BADAI SPORA: 2x SPEED & 2x KOIN!", true));
                break;

            default:
                break;
        }
    }

    /**
     * Eksekusi Jurus Hujan Area [2]:
     * - Menentukan titik pusat kerumunan musuh/penyamar terbanyak di arena.
     * - Membunuh semua robot/penyamar dan memadamkan api di dalam radius hujan.
     * - Menyuburkan tanaman (+10 HP Bunker) dan mengurangi 1 HP Boss jika ada.
     * - Memperlama durasi kelihatannya sisa penyamar di petak tengah selama 5 detik!
     */
    private void executeRainSkill() {
        double[] center = findBestRainCenter();
        rainCenterX = center[0];
        rainCenterY = center[1];
        rainVisualTimer = Config.RAIN_VISUAL_DURATION;
        rainExtendedRevealTimer = Config.RAIN_EXTENDED_REVEAL_DURATION;

        SoundManager.getInstance().playSfx(Config.SFX_RAIN);

        // Hitung & hancurkan seluruh Destroyer (reguler/penyamar) di dalam lingkaran hujan
        int destroyedInRain = 0;
        for (Destroyer d : destroyers) {
            if (d.isActive() && d.distanceTo(rainCenterX, rainCenterY) <= Config.RAIN_EFFECT_RADIUS) {
                d.setActive(false);
                d.releasePlot();
                if (d == lockedTarget) {
                    clearTypingLock();
                }
                sessionDestroyer++;
                waveKills++;
                destroyedInRain++;
                damageDestroyerBunkerFromKill(3);
                scoreOrbs.add(new ScoreOrb(d.getX(), d.getY(), Config.SCORE_DESTROYER, Config.COIN_DESTROYER, Destroyer.TYPE));
            }
        }

        // Padamkan seluruh titik api di dalam lingkaran hujan
        int firesOut = 0;
        for (FireEntity f : fires) {
            if (f.isActive() && f.distanceTo(rainCenterX, rainCenterY) <= Config.RAIN_EFFECT_RADIUS) {
                f.setActive(false);
                if (f == lockedTarget) {
                    clearTypingLock();
                }
                sessionFire++;
                waveKills++;
                firesOut++;
                scoreOrbs.add(new ScoreOrb(f.getX(), f.getY(), Config.SCORE_FIRE, Config.COIN_FIRE, FireEntity.TYPE));
            }
        }

        // Menyuburkan pasukan tanaman & memulihkan +10 HP Bunker tanpa penalti
        for (EcoWarrior w : ecoWarriors) {
            if (w.isActive() && w.distanceTo(rainCenterX, rainCenterY) <= Config.RAIN_EFFECT_RADIUS) {
                w.triggerGrowEffect();
            }
        }
        ecoBunker.heal(10);

        // Jika Boss aktif dan masuk radius hujan (atau di arena), kurangi 1 dari 6 segmen HP Boss
        if (boss != null && boss.isActive()
                && boss.distanceTo(rainCenterX, rainCenterY) <= Config.RAIN_EFFECT_RADIUS + boss.getRadius()) {
            applyBossHit();
        }

        floatingTexts.add(new FloatingTextEffect(
                rainCenterX, rainCenterY - 25.0,
                "HUJAN AREA! -" + destroyedInRain + " Bot, -" + firesOut + " Api (+5s Reveal)", true
        ));
    }

    /**
     * Mencari koordinat pusat radius hujan yang mencakup jumlah musuh/penyamar/api terbanyak.
     * Menggunakan pendekatan evaluasi kandidat (setiap ancaman menjadi calon pusat lingkaran)
     * dengan perhitungan jarak Euclidean terhadap ancaman lainnya.
     */
    private double[] findBestRainCenter() {
        List<double[]> candidates = new ArrayList<>();
        for (Destroyer d : destroyers) {
            if (d.isActive()) {
                candidates.add(new double[]{d.getX(), d.getY()});
            }
        }
        for (FireEntity f : fires) {
            if (f.isActive()) {
                candidates.add(new double[]{f.getX(), f.getY()});
            }
        }
        if (boss != null && boss.isActive()) {
            candidates.add(new double[]{boss.getX(), boss.getY()});
        }

        // Jika arena sedang kosong ancaman, jatuhkan hujan di tengah arena
        if (candidates.isEmpty()) {
            return new double[]{450.0, 290.0};
        }

        double[] best = candidates.get(0);
        int bestCount = -1;
        for (double[] c : candidates) {
            int count = 0;
            for (double[] other : candidates) {
                double dist = Math.sqrt(Math.pow(c[0] - other[0], 2) + Math.pow(c[1] - other[1], 2));
                if (dist <= Config.RAIN_EFFECT_RADIUS) {
                    count++;
                }
            }
            if (count > bestCount) {
                bestCount = count;
                best = c;
            }
        }
        return best;
    }

    /**
     * Eksekusi Jurus Panen Lumivine [4] - Gelombang Embun:
     * langsung menembakkan air serentak ke hingga 2 ancaman aktif terdekat dari Bunker Eco
     * (dan menembak Boss jika slot tembakan masih tersisa).
     */
    private void executeHydroPulseSkill() {
        SoundManager.getInstance().playSfx(Config.SFX_SKILL);

        List<Targetable> targets = new ArrayList<>();
        for (Destroyer d : destroyers) {
            if (d.isActive() && !d.isTargetedByWater()) {
                targets.add(d);
            }
        }
        for (FireEntity f : fires) {
            if (f.isActive() && !f.isTargetedByWater()) {
                targets.add(f);
            }
        }

        // Urutkan kandidat ancaman dari yang jaraknya paling dekat ke Bunker Eco Warrior
        targets.sort(Comparator.comparingDouble(t -> ecoBunker.distanceTo(t.getX(), t.getY())));

        int fired = 0;
        for (int i = 0; i < Math.min(2, targets.size()); i++) {
            Targetable t = targets.get(i);
            if (t == lockedTarget) {
                clearTypingLock();
            }
            fireWaterAt(t);
            fired++;
        }

        if (fired < 2 && boss != null && boss.isActive() && !boss.isTargetedByWater()) {
            fireWaterAt(boss);
            fired++;
        }

        floatingTexts.add(new FloatingTextEffect(
                450.0, 175.0, "GELOMBANG EMBUN (" + fired + " Tembakan Otomatis)!", true
        ));
    }

    /**
     * Mengumpulkan seluruh ScoreOrb yang masih aktif di arena secara instan.
     * Dipanggil saat mengaktifkan Jurus [6] Badai Spora Overdrive (dengan bonus 2x koin).
     */
    private void collectAllOrbsInstantly() {
        for (ScoreOrb orb : scoreOrbs) {
            if (orb.isActive()) {
                orb.setActive(false);
                sessionAchievement += orb.getPoints();
                coins += orb.getCoins() * 2;
            }
        }
    }

    /**
     * Mencocokkan ketikan A-Z dengan kata target aktif (Boss, Destroyer, FireEntity,
     * serta EcoWarrior di petak tengah baik yang sedang tumbuh maupun yang Siap Panen).
     */
    private void processLetterInput(char c) {
        // Lepaskan kunci jika target lama sudah nonaktif, sudah ditembak air, atau kehilangan kata
        if (lockedTarget != null && (!lockedTarget.isActive()
                || lockedTarget.isTargetedByWater()
                || lockedTarget.getTargetWord() == null)) {
            clearTypingLock();
        }

        if (lockedTarget == null) {
            // Belum ada target terkunci -> cari kandidat terbaik dengan huruf awal yang cocok
            Targetable candidate = findBestTargetStartingWith(c);
            if (candidate == null) {
                wrongKeyFlashTimer = 0.22;
                return;
            }

            lockedTarget = candidate;
            typedBuffer.setLength(0);
            typedBuffer.append(c);

            // Jika kata target hanya 1 huruf (Wave 1), langsung tembak tanpa menunggu input berikutnya
            if (typedBuffer.length() >= lockedTarget.getTargetWord().length()) {
                fireWaterAt(lockedTarget);
                clearTypingLock();
            }
        } else {
            // Sudah ada target terkunci -> cocokkan huruf pada indeks berikutnya dalam kata target
            String targetWord = lockedTarget.getTargetWord();
            int nextIndex = typedBuffer.length();

            if (nextIndex < targetWord.length() && targetWord.charAt(nextIndex) == c) {
                typedBuffer.append(c);
                if (typedBuffer.length() >= targetWord.length()) {
                    fireWaterAt(lockedTarget);
                    clearTypingLock();
                }
            } else {
                wrongKeyFlashTimer = 0.22;
            }
        }
    }

    /**
     * Memilih kandidat target terbaik yang kata targetnya diawali huruf initialChar.
     * Urutan prioritas: Boss Akhir terlebih dahulu, lalu entitas (Destroyer, FireEntity,
     * atau EcoWarrior berkunci kata) yang posisinya paling dekat ke Bunker Eco Warrior.
     */
    private Targetable findBestTargetStartingWith(char initialChar) {
        // Prioritaskan Boss jika huruf awal cocok dengan kata Boss
        if (boss != null && isSelectable(boss, initialChar)) {
            return boss;
        }

        Targetable best = null;
        double bestDistToBunker = Double.MAX_VALUE;

        for (Destroyer d : destroyers) {
            if (isSelectable(d, initialChar)) {
                double dist = d.distanceTo(ecoBunker);
                if (dist < bestDistToBunker) {
                    bestDistToBunker = dist;
                    best = d;
                }
            }
        }

        for (FireEntity f : fires) {
            if (isSelectable(f, initialChar)) {
                double dist = f.distanceTo(ecoBunker);
                if (dist < bestDistToBunker) {
                    bestDistToBunker = dist;
                    best = f;
                }
            }
        }

        // EcoWarrior bisa diketik kapan saja saat punya kata (Siap Panen di semua wave, atau belum matang di Wave 2+)
        for (EcoWarrior w : ecoWarriors) {
            if (isSelectable(w, initialChar)) {
                double dist = w.distanceTo(ecoBunker);
                if (dist < bestDistToBunker) {
                    bestDistToBunker = dist;
                    best = w;
                }
            }
        }

        return best;
    }

    /**
     * Memeriksa apakah suatu entitas boleh dipilih sebagai target ketikan:
     * harus aktif, belum sedang dibidik proyektil air, dan memiliki kata dengan huruf awal cocok.
     */
    private boolean isSelectable(Targetable target, char initialChar) {
        if (!target.isActive() || target.isTargetedByWater()) {
            return false;
        }
        String word = target.getTargetWord();
        return word != null && !word.isEmpty() && word.charAt(0) == initialChar;
    }

    /**
     * Mencari EcoWarrior aktif terdekat dari koordinat (tx, ty) untuk menentukan penembak air
     * atau pemungut ScoreOrb terdekat.
     * Menggunakan rumus jarak Euclidean: d = sqrt((tx - wx)^2 + (ty - wy)^2).
     *
     * @param tx       koordinat X target
     * @param ty       koordinat Y target
     * @param excluded himpunan EcoWarrior yang dikecualikan (boleh null)
     * @return EcoWarrior terdekat yang memenuhi syarat, atau null jika tidak ada
     */
    private EcoWarrior findNearestEcoWarrior(double tx, double ty, Set<EcoWarrior> excluded) {
        EcoWarrior nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (EcoWarrior warrior : ecoWarriors) {
            if (!warrior.isActive()) {
                continue;
            }
            if (excluded != null && excluded.contains(warrior)) {
                continue;
            }

            double dx = tx - warrior.getX();
            double dy = ty - warrior.getY();
            double distance = Math.sqrt((dx * dx) + (dy * dy));

            if (distance < minDistance) {
                minDistance = distance;
                nearest = warrior;
            }
        }

        return nearest;
    }

    /**
     * Meluncurkan proyektil air (homing) ke arah target yang kata targetnya selesai diketik.
     * Jika target adalah EcoWarrior (panen/salah tembak), ia dikecualikan agar tidak menembak
     * dirinya sendiri. Jika tidak ada EcoWarrior lain, tembakan berasal dari Bunker Eco.
     */
    private void fireWaterAt(Targetable target) {
        target.setTargetedByWater(true);

        Set<EcoWarrior> excluded = null;
        if (target instanceof EcoWarrior) {
            excluded = new HashSet<>();
            excluded.add((EcoWarrior) target);
        }

        EcoWarrior nearest = findNearestEcoWarrior(target.getX(), target.getY(), excluded);
        double startX = (nearest != null) ? nearest.getX() : ecoBunker.getX();
        double startY = (nearest != null) ? nearest.getY() : ecoBunker.getY();

        if (nearest != null) {
            nearest.triggerShootFlash();
        }

        // Jurus [6] Overdrive meningkatkan kecepatan proyektil air sebesar 1,85x
        double currentWaterSpeed = (overdriveTimer > 0.0)
                ? baseWaterProjectileSpeed * 1.85 : baseWaterProjectileSpeed;

        SoundManager.getInstance().playSfx(Config.SFX_WATER_SHOOT);
        projectiles.add(new WaterProjectile(startX, startY, target, currentWaterSpeed));
    }

    /**
     * Membatalkan target yang sedang dikunci dan mengosongkan buffer ketikan.
     */
    private void clearTypingLock() {
        lockedTarget = null;
        typedBuffer.setLength(0);
    }

    /**
     * Memperbarui seluruh state simulasi permainan untuk satu langkah waktu (dt detik):
     * timer jurus, progres wave, cuaca gledeg, petak tanah, spawn kedua Bunker,
     * pergerakan pasukan & penyamar Swapped, Boss Akhir, api, proyektil, efek visual,
     * pembersihan entitas mati, hingga pengecekan kondisi Game Over.
     */
    private void updateGame(double dt) {
        worldTime += dt;
        if (wrongKeyFlashTimer > 0.0) {
            wrongKeyFlashTimer = Math.max(0.0, wrongKeyFlashTimer - dt);
        }
        if (waveBannerTimer > 0.0) {
            waveBannerTimer = Math.max(0.0, waveBannerTimer - dt);
        }

        // Update timer seluruh jurus aktif
        if (colonySyncTimer > 0.0) {
            colonySyncTimer = Math.max(0.0, colonySyncTimer - dt);
            colonySyncPhase += dt * 11.0;
        }
        if (rainVisualTimer > 0.0) {
            rainVisualTimer = Math.max(0.0, rainVisualTimer - dt);
        }
        if (rainExtendedRevealTimer > 0.0) {
            rainExtendedRevealTimer = Math.max(0.0, rainExtendedRevealTimer - dt);
        }
        if (rootsFreezeTimer > 0.0) {
            rootsFreezeTimer = Math.max(0.0, rootsFreezeTimer - dt);
        }
        if (barrierTimer > 0.0) {
            barrierTimer = Math.max(0.0, barrierTimer - dt);
        }
        if (overdriveTimer > 0.0) {
            overdriveTimer = Math.max(0.0, overdriveTimer - dt);
        }

        updateWaveProgression(dt);
        updateWeatherLightning(dt);

        for (SoilPlot plot : soilPlots) {
            plot.update(dt);
        }

        // Perbarui timer spawn kedua Bunker (Bunker Destroyer berhenti mengisi saat dibekukan Akar Pelilit)
        ecoBunker.update(dt);
        if (rootsFreezeTimer <= 0.0) {
            destroyerBunker.update(dt);
        }

        if (ecoWarriors.size() < MAX_ECO_WARRIORS && ecoBunker.isReadyToSpawn()) {
            spawnEcoWarrior();
            ecoBunker.resetSpawnTimer();
        }

        // Batas Destroyer aktif disesuaikan: 4 saat Boss hadir, atau naik bertahap sesuai wave
        int maxDestroyersForWave = (boss != null && boss.isActive())
                ? 4 : Math.min(MAX_DESTROYERS, 3 + Math.min(currentWave, 4));
        if (destroyers.size() < maxDestroyersForWave && destroyerBunker.isReadyToSpawn()) {
            spawnDestroyer();
            destroyerBunker.resetSpawnTimer();
        }

        // Update ScoreOrb & gerakan pasukan Eco Warrior
        for (ScoreOrb orb : scoreOrbs) {
            orb.update(dt);
        }
        updateEcoWarriorsMovement(dt);
        syncEcoWarriorTargetWords();

        // Update Boss Akhir jika berada pada Wave 6 (atau dipanggil lewat Demo Boss F10)
        if (boss != null && boss.isActive()) {
            boss.setFrozen(rootsFreezeTimer > 0.0);
            boss.update(dt);

            if (boss.isReadyToIgnite() && fires.size() < MAX_FIRES) {
                spawnFireAt(boss.getX() + 30.0, boss.getY() + 25.0);
                boss.resetSummonTimer();
            }

            // Boss yang menabrak Bunker Eco langsung menghancurkan Bunker kecuali ditahan Perisai Daun
            if (boss.collidesWith(ecoBunker)) {
                if (barrierTimer <= 0.0) {
                    ecoBunker.takeDamage(Config.BUNKER_MAX_HP);
                } else {
                    boss.setPosition(boss.getX() - 45.0, boss.getY() - 35.0);
                    floatingTexts.add(new FloatingTextEffect(ecoBunker.getX(), ecoBunker.getY() - 50.0, "DITAHAN PERISAI!", true));
                }
            }
        }

        // Update Destroyer (reguler & penyamar Swapped di petak tanah)
        boolean freezeNow = (rootsFreezeTimer > 0.0);
        boolean syncNow = (colonySyncTimer > 0.0);
        // Tampung penyamar yang meledak dulu agar tidak memodifikasi list saat iterasi berlangsung
        List<Destroyer> explodedList = new ArrayList<>();

        for (Destroyer destroyer : destroyers) {
            destroyer.setFrozen(freezeNow);
            destroyer.setColonySynced(syncNow && destroyer.isDisguised(), colonySyncPhase);
            destroyer.update(dt);

            if (destroyer.hasExploded()) {
                explodedList.add(destroyer);
                continue;
            }

            // Destroyer menyulut api baru jika timer siap dan berada di area aman tengah arena
            if (destroyer.isReadyToIgnite()
                    && fires.size() < MAX_FIRES
                    && destroyer.getX() > 140.0
                    && destroyer.getX() < Config.GAME_WIDTH - 150.0) {
                spawnFireAt(destroyer.getX(), destroyer.getY());
                destroyer.resetFireTimer();
            }

            if (destroyer.isActive() && destroyer.collidesWith(ecoBunker)) {
                destroyer.setActive(false);
                destroyer.releasePlot();
                if (barrierTimer <= 0.0) {
                    ecoBunker.takeDamage(Config.DESTROYER_BUNKER_DAMAGE);
                    floatingTexts.add(new FloatingTextEffect(
                            ecoBunker.getX(), ecoBunker.getY() - 45.0,
                            "-" + Config.DESTROYER_BUNKER_DAMAGE + " HP", false
                    ));
                } else {
                    floatingTexts.add(new FloatingTextEffect(
                            ecoBunker.getX(), ecoBunker.getY() - 45.0, "PERISAI BLOK!", true
                    ));
                }
                if (destroyer == lockedTarget) {
                    clearTypingLock();
                }
            }
        }

        // Proses ledakan setiap penyamar Swapped yang gagal dideteksi sebelum waktu detonasinya habis
        for (Destroyer bomber : explodedList) {
            handleInfiltratorExplosion(bomber);
        }

        // Update FireEntity
        for (FireEntity fire : fires) {
            fire.update(dt);
        }

        // Mekanik api ambien: jika arena bebas api selama >= 7 detik, munculkan 1 api baru acak
        if (fires.isEmpty()) {
            ambientFireTimer += dt;
            if (ambientFireTimer >= 7.0) {
                spawnFireAt(210.0 + random.nextDouble() * 460.0, 140.0 + random.nextDouble() * 300.0);
                ambientFireTimer = 0.0;
            }
        } else {
            ambientFireTimer = 0.0;
        }

        // Mekanik fire overload: jika jumlah api mencapai ambang batas, kurangi HP Bunker berkala
        if (fires.size() >= Config.FIRE_OVERLOAD_THRESHOLD) {
            fireOverloadTimer += dt;
            if (fireOverloadTimer >= 1.2) {
                if (barrierTimer <= 0.0) {
                    ecoBunker.takeDamage(Config.FIRE_OVERLOAD_DAMAGE);
                }
                fireOverloadTimer = 0.0;
            }
        } else {
            fireOverloadTimer = 0.0;
        }

        // Update WaterProjectile
        for (WaterProjectile projectile : projectiles) {
            projectile.update(dt);
            if (projectile.hasHitTarget()) {
                handleProjectileHit(projectile.getTarget());
                if (!running) {
                    return; // Jika Boss baru saja kalah -> langsung berhenti
                }
            }
        }

        // Perbarui animasi ledakan dan geser teks melayang ke atas (28 piksel/detik)
        for (ExplosionEffect ex : explosions) {
            ex.age += dt;
        }
        for (FloatingTextEffect ft : floatingTexts) {
            ft.age += dt;
            ft.y -= 28.0 * dt;
        }

        // Hapus seluruh entitas nonaktif dan efek yang durasinya sudah habis
        ecoWarriors.removeIf(w -> !w.isActive());
        destroyers.removeIf(d -> !d.isActive());
        fires.removeIf(f -> !f.isActive());
        projectiles.removeIf(p -> !p.isActive());
        scoreOrbs.removeIf(o -> !o.isActive());
        explosions.removeIf(ex -> ex.age >= ex.duration);
        floatingTexts.removeIf(ft -> ft.age >= ft.duration);

        if (lockedTarget != null && !lockedTarget.isActive()) {
            clearTypingLock();
        }

        // Cek kondisi kalah (Game Over): HP Bunker Eco Warrior habis
        if (ecoBunker.isDestroyed()) {
            finishSession(true, false);
        }
    }

    /**
     * Mengatur kenaikan gelombang dari Wave 1 hingga Wave 6 (Boss Akhir).
     * Gelombang naik jika target kill tercapai ATAU batas waktu gelombang habis,
     * sambil mempercepat cooldown spawn Destroyer dan memunculkan Boss di Wave 6.
     */
    private void updateWaveProgression(double dt) {
        // Jika sudah di Wave Boss, progres mengikuti HP Boss
        if (currentWave >= Config.BOSS_WAVE_NUMBER) {
            return;
        }

        waveElapsed += dt;
        // Batas waktu tiap gelombang makin panjang (Wave 1: 75d, +10d tiap wave) agar pemain puas panen & bertarung
        double waveMaxSeconds = 65.0 + (currentWave * 10.0);
        if (waveKills >= waveKillGoal || waveElapsed >= waveMaxSeconds) {
            currentWave++;
            waveKills = 0;
            waveElapsed = 0.0;
            spawnedInCurrentWave = 0;

            if (currentWave == 2) {
                waveKillGoal = 14;
                destroyerBunker.setSpawnCooldown(2.9);
            } else if (currentWave == 3) {
                waveKillGoal = 18;
                destroyerBunker.setSpawnCooldown(2.6);
            } else if (currentWave == 4) {
                waveKillGoal = 22;
                destroyerBunker.setSpawnCooldown(2.35);
            } else if (currentWave == 5) {
                waveKillGoal = 26;
                destroyerBunker.setSpawnCooldown(2.15);
            } else if (currentWave >= Config.BOSS_WAVE_NUMBER) {
                destroyerBunker.setSpawnCooldown(3.0);
                spawnBoss();
                SoundManager.getInstance().playSfx(Config.SFX_THUNDER);
            }
        }
    }

    /**
     * Memunculkan Boss Akhir (6 segmen HP) di dekat Bunker Destroyer menuju Bunker Eco
     * dengan kata target unik baru.
     */
    private void spawnBoss() {
        String bossWord = generateUniqueTargetWord();
        boss = new BossDestroyer(
                destroyerBunker.getX() + 45.0,
                destroyerBunker.getY() + 40.0,
                ecoBunker.getX(),
                ecoBunker.getY(),
                bossWord
        );
    }

    /**
     * Mengatur siklus cuaca mendung dan sambaran gledeg berkala.
     * Selama lightningTimer aktif, seluruh penyamar Swapped tersingkap wujud aslinya.
     */
    private void updateWeatherLightning(double dt) {
        if (lightningTimer > 0.0) {
            lightningTimer = Math.max(0.0, lightningTimer - dt);
            return;
        }
        lightningCooldown -= dt;
        if (lightningCooldown <= 0.0) {
            lightningTimer = Config.LIGHTNING_REVEAL_DURATION;
            lightningCooldown = nextLightningInterval();
            SoundManager.getInstance().playSfx(Config.SFX_THUNDER);
        }
    }

    /**
     * Menghasilkan jeda acak (detik) menuju sambaran gledeg berikutnya sesuai batas di Config.
     */
    private double nextLightningInterval() {
        return Config.LIGHTNING_INTERVAL_MIN
                + random.nextDouble() * (Config.LIGHTNING_INTERVAL_MAX - Config.LIGHTNING_INTERVAL_MIN);
    }

    /**
     * Menangani ledakan penyamar Swapped (Destroyer) yang timer detonasinya habis.
     * Menimbulkan efek ledakan & SFX, menghancurkan seluruh EcoWarrior dalam radius
     * EXPLOSION_KILL_RADIUS (serta melepaskan petak tanahnya), dan memicu api baru di lokasi.
     */
    private void handleInfiltratorExplosion(Destroyer bomber) {
        double ex = bomber.getX();
        double ey = bomber.getY();

        SoundManager.getInstance().playSfx(Config.SFX_EXPLOSION);
        explosions.add(new ExplosionEffect(ex, ey, Config.EXPLOSION_KILL_RADIUS));
        floatingTexts.add(new FloatingTextEffect(ex, ey - 20.0, "PENYAMAR MELEDAK!", false));

        if (bomber == lockedTarget) {
            clearTypingLock();
        }

        int killedPlants = 0;
        for (EcoWarrior warrior : ecoWarriors) {
            if (warrior.isActive() && warrior.distanceTo(ex, ey) <= Config.EXPLOSION_KILL_RADIUS) {
                warrior.setActive(false);
                warrior.releasePlot();
                killedPlants++;
                if (warrior == lockedTarget) {
                    clearTypingLock();
                }
            }
        }

        if (killedPlants > 0) {
            floatingTexts.add(new FloatingTextEffect(
                    ex, ey + 10.0, "-" + killedPlants + " Tanaman Hancur!", false
            ));
        }

        if (fires.size() < MAX_FIRES) {
            spawnFireAt(ex, ey);
        }
    }

    /**
     * Mengatur AI dan pergerakan seluruh pasukan EcoWarrior dalam 4 tahap per frame:
     * 1. Penugasan EcoWarrior terdekat untuk memungut ScoreOrb (mengutamakan yang sedang patroli).
     * 2. Klaim petak tanah kosong (maksimal 5 tanaman menanam serentak) atau patroli acak.
     * 3. Gaya pemisah (separation steering) agar pasukan patroli tidak saling menumpuk.
     * 4. Deteksi pungut ScoreOrb (menambah achievement dan koin, 2x koin saat Overdrive).
     */
    private void updateEcoWarriorsMovement(double dt) {
        double speedMult = (overdriveTimer > 0.0) ? 2.0 : 1.0;
        Set<EcoWarrior> assignedCollectors = new HashSet<>();

        // 1. EcoWarrior yang sedang berpatroli (tidak sedang menanam matang) memungut ScoreOrb terdekat
        for (ScoreOrb orb : scoreOrbs) {
            if (!orb.isActive()) {
                continue;
            }
            // Utamakan pasukan yang tidak sedang menunggu panen di petak agar kebun tetap tumbuh
            Set<EcoWarrior> skipPlanters = new HashSet<>(assignedCollectors);
            for (EcoWarrior w : ecoWarriors) {
                if (w.getOccupiedPlot() != null) {
                    skipPlanters.add(w);
                }
            }
            EcoWarrior collector = findNearestEcoWarrior(orb.getX(), orb.getY(), skipPlanters);
            if (collector == null) {
                collector = findNearestEcoWarrior(orb.getX(), orb.getY(), assignedCollectors);
            }
            if (collector != null) {
                collector.releasePlot();
                collector.setMoveTarget(orb.getX(), orb.getY(), true);
                assignedCollectors.add(collector);
            }
        }

        // 2. Hingga 5 EcoWarrior menempati 12 petak tanah tengah untuk tumbuh & dipanen
        int occupiedByPlants = 0;
        for (EcoWarrior w : ecoWarriors) {
            if (w.getOccupiedPlot() != null) {
                occupiedByPlants++;
            }
        }

        for (EcoWarrior warrior : ecoWarriors) {
            warrior.setSpeedMultiplier(speedMult);
            if (assignedCollectors.contains(warrior)) {
                warrior.update(dt);
                continue;
            }

            // Tanaman yang sedang patroli berpeluang mengklaim petak kosong jika jumlah penanam < 5
            if (warrior.getOccupiedPlot() == null && occupiedByPlants < 5 && random.nextDouble() < 0.025) {
                SoilPlot freePlot = findEmptySoilPlot();
                if (freePlot != null && freePlot.claim(warrior)) {
                    warrior.setOccupiedPlot(freePlot);
                    warrior.setMoveTarget(freePlot.getX(), freePlot.getY(), false);
                    occupiedByPlants++;
                }
            }

            if (warrior.getOccupiedPlot() != null) {
                SoilPlot p = warrior.getOccupiedPlot();
                warrior.setMoveTarget(p.getX(), p.getY(), false);
            } else if (warrior.isReadyToRoam(3.0)) {
                double rx = ROAM_MIN_X + random.nextDouble() * (ROAM_MAX_X - ROAM_MIN_X);
                double ry = ROAM_MIN_Y + random.nextDouble() * (ROAM_MAX_Y - ROAM_MIN_Y);
                warrior.setMoveTarget(rx, ry, false);
                warrior.resetRoamTimer();
            }

            warrior.update(dt);
        }

        // 3. Gaya pemisah antar EcoWarrior patroli
        final double minSpacing = 95.0;
        for (int i = 0; i < ecoWarriors.size(); i++) {
            EcoWarrior a = ecoWarriors.get(i);
            if (a.getOccupiedPlot() != null) {
                continue;
            }
            for (int j = i + 1; j < ecoWarriors.size(); j++) {
                EcoWarrior b = ecoWarriors.get(j);
                if (b.getOccupiedPlot() != null) {
                    continue;
                }
                double dx = b.getX() - a.getX();
                double dy = b.getY() - a.getY();
                double dist = Math.sqrt((dx * dx) + (dy * dy));
                if (dist > 0.01 && dist < minSpacing) {
                    double strength = (assignedCollectors.contains(a) || assignedCollectors.contains(b)) ? 0.06 : 0.18;
                    double overlap = (minSpacing - dist) * strength * dt * 10.0;
                    a.applySeparation(-(dx / dist) * overlap, -(dy / dist) * overlap);
                    b.applySeparation((dx / dist) * overlap, (dy / dist) * overlap);
                }
            }
        }

        // 4. Pemungutan ScoreOrb (menambah achievement & Koin, 2x koin saat Overdrive!)
        int coinMult = (overdriveTimer > 0.0) ? 2 : 1;
        for (ScoreOrb orb : scoreOrbs) {
            if (!orb.isActive()) {
                continue;
            }
            for (EcoWarrior warrior : ecoWarriors) {
                if (warrior.isActive() && warrior.distanceTo(orb) <= warrior.getRadius() + orb.getRadius() + 7.0) {
                    orb.setActive(false);
                    int gainedCoins = orb.getCoins() * coinMult;
                    sessionAchievement += orb.getPoints();
                    coins += gainedCoins;
                    warrior.triggerShootFlash();
                    floatingTexts.add(new FloatingTextEffect(
                            orb.getX(), orb.getY() - 10.0,
                            "+" + orb.getPoints() + " | +" + gainedCoins + "c", true
                    ));
                    SoundManager.getInstance().playSfx(Config.SFX_ORB_COLLECT);
                    break;
                }
            }
        }
    }

    /**
     * Mengatur pemberian kata target pada EcoWarrior di petak tanah:
     * - Jika sudah Siap Panen -> SELALU diberi kata (di Wave 1 sekalipun!) agar bisa dipanen.
     * - Jika belum matang di Wave 2+ -> maksimal 4 tanaman di petak diberi kata agar
     *   menyatu dengan penyamar tanpa membuat layar terlalu sesak teks.
     */
    private void syncEcoWarriorTargetWords() {
        int unripeWordCount = 0;
        for (EcoWarrior w : ecoWarriors) {
            if (w.getTargetWord() != null && !w.isReadyToHarvest()) {
                unripeWordCount++;
            }
        }

        for (EcoWarrior w : ecoWarriors) {
            if (w.isReadyToHarvest()) {
                if (w.getTargetWord() == null && !w.isTargetedByWater()) {
                    w.setTargetWord(generateUniqueTargetWord());
                }
            } else if (currentWave >= 2 && w.getOccupiedPlot() != null) {
                if (w.getTargetWord() == null && !w.isTargetedByWater() && unripeWordCount < 4) {
                    w.setTargetWord(generateUniqueTargetWord());
                    unripeWordCount++;
                }
            } else {
                if (w != lockedTarget && !w.isTargetedByWater()) {
                    w.setTargetWord(null);
                }
            }
        }
    }

    /**
     * Menangani dampak saat proyektil air mengenai targetnya:
     * 1. EcoWarrior: jika Siap Panen -> tambah stok jurus eksklusif & bonus koin;
     *    jika belum matang -> penalti skor achievement (mentok 0) dan ganti kata baru.
     * 2. BossDestroyer -> kurangi 1 segmen HP Boss via applyBossHit().
     * 3. Destroyer / FireEntity -> nonaktifkan target, tambah kill, dan jatuhkan ScoreOrb.
     */
    private void handleProjectileHit(Targetable target) {
        if (target == null || !target.isActive()) {
            return;
        }

        // 1. Jika target adalah EcoWarrior: cek Siap Panen vs Salah Tembak!
        if (EcoWarrior.TYPE.equals(target.getTargetType())) {
            EcoWarrior plant = (EcoWarrior) target;
            plant.setTargetedByWater(false);

            if (plant.isReadyToHarvest()) {
                // PANEN BERHASIL -> dapatkan stok jurus eksklusif + koin, lalu tanaman menghilang & petak kosong kembali!
                int skillIdx = plant.getPlantType().getHarvestSkillIndex();
                harvestStocks[skillIdx]++;
                coins += Config.COIN_HARVEST_BONUS;
                double px = plant.getX();
                double py = plant.getY();
                plant.releasePlot();
                plant.setActive(false);

                String skillLabel = (skillIdx == 0) ? "[4] Embun"
                        : (skillIdx == 1) ? "[5] Perisai" : "[6] Spora";
                SoundManager.getInstance().playSfx(Config.SFX_SKILL);
                floatingTexts.add(new FloatingTextEffect(
                        px, py - 24.0,
                        "PANEN! +1 " + skillLabel + " & +" + Config.COIN_HARVEST_BONUS + "c", true
                ));
            } else {
                // Salah menembak tumbuhan asli yang belum matang -> penalti -15 (mentok 0)
                plant.triggerGrowEffect();
                plant.setTargetWord(generateUniqueTargetWord());
                sessionAchievement = Math.max(0, sessionAchievement - Config.WRONG_PLANT_PENALTY);
                SoundManager.getInstance().playSfx(Config.SFX_WRONG_PLANT);
                floatingTexts.add(new FloatingTextEffect(
                        plant.getX(), plant.getY() - 22.0,
                        "-" + Config.WRONG_PLANT_PENALTY + " Belum Matang!", false
                ));
            }
            return;
        }

        // 2. Jika target adalah Boss Akhir
        if (BossDestroyer.TYPE.equals(target.getTargetType())) {
            boss.setTargetedByWater(false);
            applyBossHit();
            return;
        }

        // 3. Jika target adalah Destroyer atau FireEntity
        target.setActive(false);
        waveKills++;

        if (Destroyer.TYPE.equals(target.getTargetType())) {
            Destroyer d = (Destroyer) target;
            d.releasePlot();
            sessionDestroyer++;
            damageDestroyerBunkerFromKill(4);
            SoundManager.getInstance().playSfx(Config.SFX_DESTROYER_HIT);
            scoreOrbs.add(new ScoreOrb(
                    d.getX(), d.getY(), Config.SCORE_DESTROYER, Config.COIN_DESTROYER, Destroyer.TYPE
            ));
        } else if (FireEntity.TYPE.equals(target.getTargetType())) {
            sessionFire++;
            SoundManager.getInstance().playSfx(Config.SFX_FIRE_EXTINGUISH);
            scoreOrbs.add(new ScoreOrb(
                    target.getX(), target.getY(), Config.SCORE_FIRE, Config.COIN_FIRE, FireEntity.TYPE
            ));
        }
    }

    /**
     * Mengurangi HP Bunker Destroyer saat Destroyer dilumpuhkan di Wave 1-5
     * (disisakan minimal 25 HP sampai Boss Akhir ditumbangkan di Wave 6).
     */
    private void damageDestroyerBunkerFromKill(int amount) {
        if (destroyerBunker.getHp() > 25) {
            int actual = Math.min(amount, destroyerBunker.getHp() - 25);
            destroyerBunker.takeDamage(actual);
        }
    }

    /**
     * Mengurangi 1 dari 6 segmen HP Boss Akhir; jika HP Boss mencapai 0, seluruh robot musuh
     * dan Bunker Destroyer langsung hancur -> VICTORY!
     */
    private void applyBossHit() {
        if (boss == null || !boss.isActive()) {
            return;
        }

        SoundManager.getInstance().playSfx(Config.SFX_DESTROYER_HIT);
        boolean defeated = boss.takeDamage(1);
        destroyerBunker.takeDamage(5);

        if (defeated) {
            // Boss Akhir kalah -> hancurkan semua robot bawahan & Bunker Destroyer serentak!
            destroyerBunker.takeDamage(destroyerBunker.getHp());
            for (Destroyer d : destroyers) {
                if (d.isActive()) {
                    d.setActive(false);
                    d.releasePlot();
                    sessionDestroyer++;
                }
            }
            sessionDestroyer++;
            sessionAchievement += Config.SCORE_BOSS_VICTORY;

            explosions.add(new ExplosionEffect(boss.getX(), boss.getY(), 190.0));
            SoundManager.getInstance().playSfx(Config.SFX_VICTORY);
            finishSession(false, true);
        } else {
            // Boss masih hidup -> ganti kata panjang berikutnya untuk serangan beruntun
            boss.setTargetWord(generateUniqueTargetWord());
            floatingTexts.add(new FloatingTextEffect(
                    boss.getX(), boss.getY() - 50.0,
                    "BOSS KENA! Sisa HP: " + boss.getHp() + "/" + boss.getMaxHp(), true
            ));
        }
    }

    /**
     * Memilih secara acak satu petak tanah tengah yang masih kosong (belum ditempati
     * tanaman maupun penyamar). Mengembalikan null jika seluruh 12 petak sedang terisi.
     */
    private SoilPlot findEmptySoilPlot() {
        List<SoilPlot> empty = new ArrayList<>();
        for (SoilPlot p : soilPlots) {
            if (p.isEmpty()) {
                empty.add(p);
            }
        }
        return empty.isEmpty() ? null : empty.get(random.nextInt(empty.size()));
    }

    /**
     * Melahirkan 1 EcoWarrior baru di dekat Bunker Eco dengan rotasi round-robin
     * pada 3 spesies tanaman (Lumivine, Dewpetal, Thornroot).
     * Jika jumlah tanaman yang sedang menanam di petak < 3, ia langsung diarahkan ke petak kosong.
     */
    private void spawnEcoWarrior() {
        EcoWarrior.PlantType[] types = EcoWarrior.PlantType.values();
        EcoWarrior.PlantType chosenType = types[plantSpawnCursor % types.length];
        plantSpawnCursor++;

        double targetX = ROAM_MIN_X + random.nextDouble() * (ROAM_MAX_X - ROAM_MIN_X);
        double targetY = ROAM_MIN_Y + random.nextDouble() * (ROAM_MAX_Y - ROAM_MIN_Y);
        EcoWarrior warrior = new EcoWarrior(
                chosenType, ecoBunker.getX() - 25.0, ecoBunker.getY() - 25.0, targetX, targetY
        );

        int plantPlotCount = 0;
        for (EcoWarrior w : ecoWarriors) {
            if (w.getOccupiedPlot() != null) {
                plantPlotCount++;
            }
        }
        if (plantPlotCount < 3) {
            SoilPlot freePlot = findEmptySoilPlot();
            if (freePlot != null && freePlot.claim(warrior)) {
                warrior.setOccupiedPlot(freePlot);
                warrior.setMoveTarget(freePlot.getX(), freePlot.getY(), false);
            }
        }

        ecoWarriors.add(warrior);
    }

    /**
     * Melahirkan 1 robot Destroyer di dekat Bunker Destroyer.
     * Mulai Wave 2 ke atas, jika tersedia petak tanah kosong, robot berpeluang lahir sebagai
     * penyamar Swapped (50% di Wave 2, 65% di Wave 3+) yang meniru salah satu spesies tanaman
     * dan mengklaim petak kosong untuk menyusup sebelum meledak.
     */
    private void spawnDestroyer() {
        String word = generateUniqueTargetWord();
        double speed = 42.0 + (Math.min(currentWave, 5) * 3.8) + random.nextDouble() * 14.0;

        SoilPlot emptyPlot = findEmptySoilPlot();
        boolean shouldSpawnInfiltrator = (currentWave >= 2)
                && (emptyPlot != null)
                && (random.nextDouble() < (currentWave == 2 ? 0.50 : 0.65));

        if (shouldSpawnInfiltrator) {
            // Penyamar meniru secara acak salah satu dari 3 spesies tanaman kita!
            EcoWarrior.PlantType[] types = EcoWarrior.PlantType.values();
            EcoWarrior.PlantType mimicType = types[random.nextInt(types.length)];

            Destroyer infiltrator = new Destroyer(
                    destroyerBunker.getX() + 30.0,
                    destroyerBunker.getY() + 26.0,
                    emptyPlot.getX(),
                    emptyPlot.getY(),
                    ecoBunker.getX(),
                    ecoBunker.getY(),
                    speed,
                    word,
                    true,
                    emptyPlot,
                    mimicType
            );
            emptyPlot.claim(infiltrator);
            destroyers.add(infiltrator);
        } else {
            // Destroyer reguler berjalan menuju Bunker Eco melalui satu titik waypoint acak
            double waypointX = 200.0 + random.nextDouble() * 400.0;
            double waypointY = 145.0 + random.nextDouble() * 300.0;
            destroyers.add(new Destroyer(
                    destroyerBunker.getX() + 30.0,
                    destroyerBunker.getY() + 26.0,
                    waypointX,
                    waypointY,
                    ecoBunker.getX(),
                    ecoBunker.getY(),
                    speed,
                    word
            ));
        }
    }

    /**
     * Memunculkan 1 titik api (FireEntity) baru pada koordinat (x, y) dengan kata target unik.
     */
    private void spawnFireAt(double x, double y) {
        String word = generateUniqueTargetWord();
        fires.add(new FireEntity(x, y, word));
    }

    /**
     * Memilih kata target unik dari WordBank sesuai wave dan progres spawn saat ini,
     * menghindari bentrokan kata maupun huruf awal dengan seluruh target aktif di arena.
     */
    private String generateUniqueTargetWord() {
        Set<String> activeWords = new HashSet<>();
        Set<Character> activeInitials = new HashSet<>();

        collectActiveWord(destroyers, activeWords, activeInitials);
        collectActiveWord(fires, activeWords, activeInitials);
        collectActiveWord(ecoWarriors, activeWords, activeInitials);
        if (boss != null && boss.isActive() && boss.getTargetWord() != null) {
            activeWords.add(boss.getTargetWord());
            activeInitials.add(boss.getTargetWord().charAt(0));
        }

        String chosen = WordBank.pickUniqueWordForWave(
                activeWords, activeInitials, currentWave, spawnedInCurrentWave
        );
        spawnedInCurrentWave++;
        return chosen;
    }

    /**
     * Mengumpulkan kata dan huruf awal dari daftar entitas aktif yang belum dibidik air
     * agar pemanggilan WordBank tidak menghasilkan duplikasi huruf awal.
     */
    private void collectActiveWord(
            List<? extends Targetable> list,
            Set<String> activeWords,
            Set<Character> activeInitials
    ) {
        for (Targetable t : list) {
            if (t.isActive() && !t.isTargetedByWater()) {
                String w = t.getTargetWord();
                if (w != null && !w.isEmpty()) {
                    activeWords.add(w);
                    activeInitials.add(w.charAt(0));
                }
            }
        }
    }

    /**
     * Membentuk snapshot immutable GameRenderState yang berisi seluruh data visual & HUD
     * (bunker, petak tanah, entitas, Boss, zona hujan, ledakan, teks melayang, dan timer jurus),
     * lalu mengirimkannya ke View agar dirender secara aman di Swing EDT tanpa race condition.
     */
    private void publishRenderState(boolean isGameOver) {
        // Penyamar tersingkap jika: gledeg menyambar, Colony Sync [1] aktif, ATAU efek reveal Hujan [2] aktif!
        boolean globalReveal = (lightningTimer > 0.0)
                || (colonySyncTimer > 0.0)
                || (rainExtendedRevealTimer > 0.0);

        List<GameRenderState.BunkerSnapshot> bunkerSnaps = new ArrayList<>();
        bunkerSnaps.add(new GameRenderState.BunkerSnapshot(
                destroyerBunker.getSide().name(),
                destroyerBunker.getX(), destroyerBunker.getY(), destroyerBunker.getRadius(),
                destroyerBunker.getHp(), destroyerBunker.getMaxHp(), false
        ));
        bunkerSnaps.add(new GameRenderState.BunkerSnapshot(
                ecoBunker.getSide().name(),
                ecoBunker.getX(), ecoBunker.getY(), ecoBunker.getRadius(),
                ecoBunker.getHp(), ecoBunker.getMaxHp(), barrierTimer > 0.0
        ));

        List<GameRenderState.SoilPlotSnapshot> plotSnaps = new ArrayList<>();
        for (SoilPlot p : soilPlots) {
            boolean warning = false;
            if (p.getOccupant() instanceof Destroyer) {
                warning = ((Destroyer) p.getOccupant()).isAboutToExplode();
            }
            plotSnaps.add(new GameRenderState.SoilPlotSnapshot(
                    p.getX(), p.getY(), p.getRadius(), !p.isEmpty(), warning
            ));
        }

        List<GameRenderState.EntitySnapshot> warriorSnaps = new ArrayList<>();
        for (EcoWarrior w : ecoWarriors) {
            boolean isLocked = (w == lockedTarget);
            warriorSnaps.add(new GameRenderState.EntitySnapshot(
                    EcoWarrior.TYPE, w.getPlantType().name(),
                    w.getX(), w.getY(), w.getRadius(),
                    w.getTargetWord(), isLocked ? typedBuffer.length() : 0,
                    isLocked, w.isTargetedByWater(), w.isShooting(), 0.0,
                    false, false, false, w.isGrowing(),
                    w.getGrowthProgress(), w.isReadyToHarvest(), false, false,
                    w.getWalkPhase(), w.isMoving(), w.getFacing().name()
            ));
        }

        List<GameRenderState.EntitySnapshot> destroyerSnaps = new ArrayList<>();
        for (Destroyer d : destroyers) {
            boolean isLocked = (d == lockedTarget);
            boolean revealed = globalReveal || d.isTargetedByWater();
            destroyerSnaps.add(new GameRenderState.EntitySnapshot(
                    Destroyer.TYPE, d.getDisguisedPlantType().name(),
                    d.getX(), d.getY(), d.getRadius(),
                    d.getTargetWord(), isLocked ? typedBuffer.length() : 0,
                    isLocked, d.isTargetedByWater(), false, d.getColonySyncPhase(),
                    d.isDisguised(), revealed, d.isAboutToExplode(), false,
                    0.0, false, d.isFrozen(), d.isColonySynced(),
                    d.getWalkPhase(), d.isMoving(), d.getFacing().name()
            ));
        }

        List<GameRenderState.EntitySnapshot> fireSnaps = new ArrayList<>();
        for (FireEntity f : fires) {
            boolean isLocked = (f == lockedTarget);
            fireSnaps.add(new GameRenderState.EntitySnapshot(
                    FireEntity.TYPE, null,
                    f.getX(), f.getY(), f.getRadius(),
                    f.getTargetWord(), isLocked ? typedBuffer.length() : 0,
                    isLocked, f.isTargetedByWater(), false, f.getFlickerPhase(),
                    false, false, false, false, 0.0, false, false, false,
                    0.0, false, "FRONT"
            ));
        }

        List<GameRenderState.EntitySnapshot> projectileSnaps = new ArrayList<>();
        for (WaterProjectile p : projectiles) {
            projectileSnaps.add(new GameRenderState.EntitySnapshot(
                    "WATER", null, p.getX(), p.getY(), p.getRadius(),
                    null, 0, false, false, false, 0.0,
                    false, false, false, false, 0.0, false, false, false,
                    0.0, true, "FRONT"
            ));
        }

        List<GameRenderState.EntitySnapshot> orbSnaps = new ArrayList<>();
        for (ScoreOrb orb : scoreOrbs) {
            orbSnaps.add(new GameRenderState.EntitySnapshot(
                    orb.getSourceType(), null, orb.getX(), orb.getY(), orb.getRadius(),
                    "+" + orb.getPoints(), 0, false, false, false, orb.getPulsePhase(),
                    false, false, false, false, 0.0, false, false, false,
                    0.0, false, "FRONT"
            ));
        }

        // Konversi efek ledakan aktif menjadi snapshot dengan progres normalisasi [0.0..1.0]
        List<GameRenderState.ExplosionSnapshot> explosionSnaps = new ArrayList<>();
        for (ExplosionEffect ex : explosions) {
            explosionSnaps.add(new GameRenderState.ExplosionSnapshot(
                    ex.x, ex.y, ex.maxRadius, Math.min(1.0, ex.age / ex.duration)
            ));
        }

        List<GameRenderState.FloatingTextSnapshot> floatSnaps = new ArrayList<>();
        for (FloatingTextEffect ft : floatingTexts) {
            floatSnaps.add(new GameRenderState.FloatingTextSnapshot(
                    ft.x, ft.y, ft.text, ft.positive
            ));
        }

        GameRenderState.BossSnapshot bossSnap = null;
        if (boss != null && boss.isActive()) {
            boolean bossLocked = (boss == lockedTarget);
            bossSnap = new GameRenderState.BossSnapshot(
                    boss.getX(), boss.getY(), boss.getRadius(),
                    boss.getHp(), boss.getMaxHp(),
                    boss.getTargetWord(), bossLocked ? typedBuffer.length() : 0,
                    bossLocked, boss.isTargetedByWater(), boss.isFrozen(),
                    boss.getWalkPhase(), boss.isMoving(), boss.isFacingLeft()
            );
        }

        GameRenderState.RainZoneSnapshot rainSnap = null;
        if (rainVisualTimer > 0.0) {
            double rainProgress = 1.0 - (rainVisualTimer / Config.RAIN_VISUAL_DURATION);
            rainSnap = new GameRenderState.RainZoneSnapshot(
                    rainCenterX, rainCenterY, Config.RAIN_EFFECT_RADIUS, rainProgress
            );
        }

        // Progres bar atas: rasio sisa HP Boss saat Wave Boss, atau rasio kill gelombang biasa
        double progress = (boss != null && boss.isActive())
                ? (double) boss.getHp() / boss.getMaxHp()
                : Math.min(1.0, (double) waveKills / Math.max(1, waveKillGoal));

        String activeBanner = (waveBannerTimer > 0.0) ? waveBannerText : "";

        GameRenderState state = new GameRenderState(
                username,
                historicalAchievement + sessionAchievement,
                sessionAchievement,
                sessionDestroyer,
                sessionFire,
                coins,
                waterBoostPercent,
                harvestStocks[0],
                harvestStocks[1],
                harvestStocks[2],
                ecoBunker.getHp(),
                ecoBunker.getMaxHp(),
                destroyerBunker.getHp(),
                destroyerBunker.getMaxHp(),
                fires.size(),
                currentWave,
                progress,
                activeBanner,
                lightningTimer > 0.0,
                colonySyncTimer > 0.0,
                rainExtendedRevealTimer > 0.0,
                rootsFreezeTimer > 0.0,
                barrierTimer > 0.0,
                overdriveTimer > 0.0,
                worldTime,
                typedBuffer.toString(),
                wrongKeyFlashTimer > 0.0,
                isGameOver,
                SoundManager.getInstance().isMuted(),
                bossSnap,
                rainSnap,
                bunkerSnaps,
                plotSnaps,
                warriorSnaps,
                destroyerSnaps,
                fireSnaps,
                projectileSnaps,
                orbSnaps,
                explosionSnaps,
                floatSnaps
        );

        view.render(state);
    }

    /**
     * Menghentikan game loop dengan aman, mengakumulasikan skor sesi ke MySQL tepat 1 kali,
     * menampilkan ringkasan saat Game Over atau Victory, lalu kembali ke Menu Utama.
     */
    private void finishSession(boolean isGameOver, boolean isVictory) {
        // compareAndSet memastikan blok penutupan & simpan DB hanya jalan tepat sekali (thread-safe)
        if (!sessionEnded.compareAndSet(false, true)) {
            return;
        }

        running = false;
        publishRenderState(isGameOver);

        boolean savedOk = true;
        try {
            repository.accumulateScore(username, sessionDestroyer, sessionFire, sessionAchievement);
        } catch (SQLException e) {
            savedOk = false;
            view.showErrorMessage(
                    "Gagal menyimpan akumulasi skor ke database MySQL.\n\nDetail: " + e.getMessage()
            );
        }

        if (isVictory) {
            String summary = "SELAMAT! BOSS AKHIR & SELURUH ROBOT TELAH DILUMPUHKAN!\n"
                    + "Ekosistem Solarpunk berhasil diselamatkan!\n\n"
                    + "Pemain             : " + username + "\n"
                    + "Destroyer Sesi Ini : +" + sessionDestroyer + "\n"
                    + "Fire Sesi Ini      : +" + sessionFire + "\n"
                    + "Achievement Sesi   : +" + sessionAchievement + " (termasuk Bonus Boss +"
                    + Config.SCORE_BOSS_VICTORY + ")\n"
                    + "Status Database    : "
                    + (savedOk ? "Tersimpan & diakumulasikan ke tachievement." : "Gagal menyimpan.");
            view.showSessionSummaryDialog("VICTORY! - " + Config.APP_TITLE, summary);
        } else if (isGameOver) {
            String summary = "Bunker Eco Warrior telah hancur di Wave " + currentWave + "!\n\n"
                    + "Pemain             : " + username + "\n"
                    + "Destroyer Sesi Ini : +" + sessionDestroyer + "\n"
                    + "Fire Sesi Ini      : +" + sessionFire + "\n"
                    + "Achievement Sesi   : +" + sessionAchievement + "\n"
                    + "Status Database    : "
                    + (savedOk ? "Tersimpan & diakumulasikan ke tachievement." : "Gagal menyimpan.");
            view.showSessionSummaryDialog("GAME OVER - " + Config.APP_TITLE, summary);
        }

        view.closeGameWindow();
        if (onReturnToMenu != null) {
            onReturnToMenu.run();
        }
    }
}
