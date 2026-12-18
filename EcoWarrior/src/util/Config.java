/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : Config.java
 * Deskripsi  : Kelas konfigurasi terpusat di package util untuk menyimpan
 *              konstanta aplikasi, koneksi database MySQL, parameter arena,
 *              gelombang, 12 petak tanah, 3 tanaman, 6 jurus (3 Koin + 3 Panen),
 *              Boss Akhir, serta seluruh path aset audio dan gambar.
 ***************************************************/

package util;

/**
 * Menyimpan seluruh konstanta konfigurasi aplikasi, database, gameplay, dan aset.
 * Pemisahan konfigurasi ini mengikuti materi file/kelas konfigurasi Java
 * agar nilai-nilai penting terpusat dan mudah disesuaikan.
 */
public final class Config {

    // Judul utama aplikasi pada jendela GUI
    public static final String APP_TITLE = "ECO WARRIOR";

    // --- KONFIGURASI DATABASE MYSQL (LARAGON) ---
    public static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    public static final String DB_HOST = "localhost";
    public static final int DB_PORT = 3306;
    public static final String DB_NAME = "db_ecowarrior";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "";

    // Parameter tambahan query JDBC (non-SSL lokal, izin public key MySQL 8+, zona waktu WIB)
    private static final String DB_PARAMS =
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    // --- KONFIGURASI ARENA & GAMEPLAY DASAR ---
    public static final int GAME_WIDTH = 900;   // Lebar kanvas arena permainan (piksel)
    public static final int GAME_HEIGHT = 600;  // Tinggi kanvas arena permainan (piksel)
    public static final int TARGET_FPS = 60;    // Target frame per detik untuk game loop

    // Aturan HP kedua Bunker (Eco Warrior & Destroyer) serta mekanik damage & overload api
    public static final int BUNKER_MAX_HP = 100;             // HP maksimum Bunker Eco (kiri)
    public static final int DESTROYER_BUNKER_MAX_HP = 100;   // HP maksimum Bunker Destroyer (kanan)
    public static final int DESTROYER_BUNKER_DAMAGE = 20;    // Damage ketika Destroyer mencapai Bunker Eco
    public static final int FIRE_OVERLOAD_THRESHOLD = 6;     // Ambang jumlah api aktif pemicu overload
    public static final int FIRE_OVERLOAD_DAMAGE = 5;        // Damage ke Bunker Eco akibat overload api

    // Poin achievement & penalti salah tembak tumbuhan asli belum matang
    public static final int SCORE_DESTROYER = 20;     // Poin per Destroyer yang dikalahkan
    public static final int SCORE_FIRE = 10;          // Poin per api yang dipadamkan
    public static final int SCORE_BOSS_VICTORY = 150; // Bonus poin saat mengalahkan Boss Akhir
    public static final int WRONG_PLANT_PENALTY = 15; // Pengurangan skor/penalti salah menembak tanaman

    // Kecepatan dasar proyektil air (piksel per detik)
    public static final double BASE_WATER_SPEED = 450.0;

    // --- KONFIGURASI PETAK TANAH, PENYAMARAN, & GLEDEG ---
    public static final double DISGUISE_DETONATE_SECONDS = 12.0; // Waktu penyamar sebelum meledak (detik)
    public static final double DISGUISE_WARNING_SECONDS = 2.8;   // Durasi peringatan sebelum meledak (detik)
    public static final double EXPLOSION_KILL_RADIUS = 135.0;    // Radius ledakan penyamar (piksel)
    public static final double LIGHTNING_INTERVAL_MIN = 8.0;     // Jeda minimum antar sambaran gledeg (detik)
    public static final double LIGHTNING_INTERVAL_MAX = 10.5;    // Jeda maksimum antar sambaran gledeg (detik)
    public static final double LIGHTNING_REVEAL_DURATION = 0.90; // Durasi penyamaran terbongkar oleh gledeg

    // --- KONFIGURASI EKONOMI KOIN, 6 JURUS (3 KOIN + 3 PANEN), & BOSS ---
    public static final int COIN_DESTROYER = 15;     // Koin per Destroyer yang dikalahkan
    public static final int COIN_FIRE = 8;           // Koin per api yang dipadamkan
    public static final int COIN_HARVEST_BONUS = 10; // Bonus koin saat memanen tanaman matang

    // Harga 3 Jurus Koin (Tombol 1, 2, 3)
    public static final int COST_SKILL_COLONY = 30;  // Harga Jurus [1] Colony Sync
    public static final int COST_SKILL_RAIN = 85;    // Harga Jurus [2] Hujan Area
    public static final int COST_SKILL_ROOTS = 55;   // Harga Jurus [3] Akar Pelilit

    // Parameter durasi (detik) dan radius (piksel) efek jurus
    public static final double COLONY_SYNC_DURATION = 2.6;         // Durasi buff Colony Sync [1]
    public static final double RAIN_EFFECT_RADIUS = 175.0;         // Radius area Hujan [2] (piksel)
    public static final double RAIN_VISUAL_DURATION = 1.8;         // Durasi animasi turunnya hujan [2]
    public static final double RAIN_EXTENDED_REVEAL_DURATION = 5.0;// Durasi penyamaran terbongkar pasca hujan
    public static final double ROOTS_FREEZE_DURATION = 4.0;        // Durasi musuh terikat Akar Pelilit [3]
    public static final double BARRIER_DURATION = 6.0;             // Durasi perisai Eco Barrier [5]
    public static final double OVERDRIVE_DURATION = 6.0;           // Durasi buff Spore Overdrive [6]

    // Parameter Gelombang & Boss Akhir (Wave 1..5 -> Wave 6 Boss Akhir)
    public static final int BOSS_WAVE_NUMBER = 6; // Nomor gelombang kemunculan Boss Akhir
    public static final int BOSS_MAX_HP = 6;      // Jumlah HP (kata yang harus diselesaikan) Boss Akhir

    // --- KONFIGURASI ASET AUDIO BONUS (BGM & SFX .WAV) ---
    public static final int DEFAULT_VOLUME_PERCENT = 75;
    public static final String BGM_MAIN = "assets/audio/bgm_solarpunk.wav";
    public static final String SFX_WATER_SHOOT = "assets/audio/sfx_water_shoot.wav";
    public static final String SFX_FIRE_EXTINGUISH = "assets/audio/sfx_fire_extinguish.wav";
    public static final String SFX_DESTROYER_HIT = "assets/audio/sfx_destroyer_hit.wav";
    public static final String SFX_ORB_COLLECT = "assets/audio/sfx_orb_collect.wav";
    public static final String SFX_THUNDER = "assets/audio/sfx_thunder.wav";
    public static final String SFX_EXPLOSION = "assets/audio/sfx_explosion.wav";
    public static final String SFX_WRONG_PLANT = "assets/audio/sfx_wrong_plant.wav";
    public static final String SFX_RAIN = "assets/audio/sfx_rain.wav";
    public static final String SFX_SKILL = "assets/audio/sfx_skill.wav";
    public static final String SFX_VICTORY = "assets/audio/sfx_victory.wav";

    // --- KONFIGURASI ASET VISUAL PIXEL ART 16-BIT (assets/images_pixel/) ---
    public static final String IMG_DIR_PLANTS = "assets/images_pixel/plants/";
    public static final String IMG_DIR_DESTROYER = "assets/images_pixel/enemies/destroyer/";
    public static final String IMG_MENU_BG = "assets/images_pixel/backgrounds/menu_bg.png";
    public static final String IMG_BG_ARENA = "assets/images_pixel/backgrounds/arena_bg.png";
    public static final String IMG_BUNKER_ECO = "assets/images_pixel/bunkers/eco_bunker.png";
    public static final String IMG_BUNKER_DESTROYER = "assets/images_pixel/bunkers/destroyer_bunker.png";
    public static final String IMG_BOSS_ROBOT = "assets/images_pixel/enemies/boss/boss_destroyer.png";
    public static final String IMG_FIRE = "assets/images_pixel/effects/fire.png";

    // Aset UI Biopunk (kartu menu, panel HUD, bingkai wave bar, kartu & 6 simbol jurus)
    public static final String IMG_UI_MENU_CARD = "assets/images_pixel/ui/menu_card_frame.png";
    public static final String IMG_UI_HUD_PANEL = "assets/images_pixel/ui/hud_panel.png";
    public static final String IMG_UI_WAVE_FRAME = "assets/images_pixel/ui/wave_bar_frame.png";
    public static final String IMG_UI_SKILL_CARD = "assets/images_pixel/ui/skill_card_bg.png";
    public static final String IMG_UI_SKILL_CARD_ACTIVE = "assets/images_pixel/ui/skill_card_active.png";

    public static final String IMG_SKILL_COLONY = "assets/images_pixel/ui/skills/icon_colony_sync.png";
    public static final String IMG_SKILL_RAIN = "assets/images_pixel/ui/skills/icon_rain.png";
    public static final String IMG_SKILL_ROOTS = "assets/images_pixel/ui/skills/icon_roots.png";
    public static final String IMG_SKILL_HYDRO = "assets/images_pixel/ui/skills/icon_hydro_pulse.png";
    public static final String IMG_SKILL_BARRIER = "assets/images_pixel/ui/skills/icon_eco_barrier.png";
    public static final String IMG_SKILL_OVERDRIVE = "assets/images_pixel/ui/skills/icon_spore_overdrive.png";

    // Aset Simbol HUD (achievement, destroyer, fire, koin, kecepatan air) selaras sprite game
    public static final String IMG_HUD_ACHIEVEMENT = "assets/images_pixel/ui/hud/icon_achievement.png";
    public static final String IMG_HUD_DESTROYER = "assets/images_pixel/ui/hud/icon_destroyer.png";
    public static final String IMG_HUD_FIRE = "assets/images_pixel/ui/hud/icon_fire.png";
    public static final String IMG_HUD_COIN = "assets/images_pixel/ui/hud/icon_coin.png";
    public static final String IMG_HUD_WATER = "assets/images_pixel/ui/hud/icon_water.png";

    // Aset Tombol, Ikon Audio, & Input Username Menu Utama
    public static final String IMG_BTN_PLAY = "assets/images_pixel/ui/btn_play.png";
    public static final String IMG_BTN_PLAY_HOVER = "assets/images_pixel/ui/btn_play_hover.png";
    public static final String IMG_BTN_QUIT = "assets/images_pixel/ui/btn_quit.png";
    public static final String IMG_BTN_QUIT_HOVER = "assets/images_pixel/ui/btn_quit_hover.png";
    public static final String IMG_ICON_SOUND_ON = "assets/images_pixel/ui/icon_sound_on.png";
    public static final String IMG_ICON_SOUND_MUTED = "assets/images_pixel/ui/icon_sound_muted.png";
    public static final String IMG_INPUT_USERNAME = "assets/images_pixel/ui/input_username.png";
    public static final String IMG_INPUT_USERNAME_FOCUS = "assets/images_pixel/ui/input_username_focus.png";

    // Aset Efek Visual Jurus & Proyektil (VFX)
    public static final String IMG_FX_WATER_ORB = "assets/images_pixel/effects/water_orb.png";
    public static final String IMG_FX_ORB_DESTROYER = "assets/images_pixel/effects/score_orb_destroyer.png";
    public static final String IMG_FX_ORB_FIRE = "assets/images_pixel/effects/score_orb_fire.png";
    public static final String IMG_FX_RAIN_RING = "assets/images_pixel/effects/fx_rain_ring.png";
    public static final String IMG_FX_ROOTS_TRAP = "assets/images_pixel/effects/fx_roots_trap.png";
    public static final String IMG_FX_ECO_SHIELD = "assets/images_pixel/effects/fx_eco_shield.png";
    public static final String IMG_FX_EXPLOSION = "assets/images_pixel/effects/fx_explosion.png";
    public static final String IMG_FX_LIGHTNING = "assets/images_pixel/effects/fx_lightning.png";
    public static final String IMG_FX_CLOUD_SHADOW = "assets/images_pixel/effects/fx_cloud_shadow.png";

    // Aset Lingkungan (petak tanah menyatu alami dengan latar padang rumput)
    public static final String IMG_SOIL_EMPTY = "assets/images_pixel/environment/soil_plot_empty.png";
    public static final String IMG_SOIL_OCCUPIED = "assets/images_pixel/environment/soil_plot_occupied.png";
    public static final String IMG_SOIL_WARNING = "assets/images_pixel/environment/soil_plot_warning.png";

    /**
     * Konstruktor private agar kelas utilitas konstanta ini tidak dapat diinstansiasi.
     */
    private Config() {
        // Sengaja dikosongkan
    }

    /**
     * Menyusun string URL koneksi JDBC lengkap berdasarkan konstanta konfigurasi.
     *
     * @return URL koneksi JDBC MySQL lengkap menuju database db_ecowarrior
     */
    public static String getDbUrl() {
        return "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME + "?" + DB_PARAMS;
    }
}
