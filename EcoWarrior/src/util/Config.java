/***************************************************
 * Filename   : Config.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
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

    private static final String DB_PARAMS =
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    // --- KONFIGURASI ARENA & GAMEPLAY DASAR ---
    public static final int GAME_WIDTH = 900;
    public static final int GAME_HEIGHT = 600;
    public static final int TARGET_FPS = 60;

    // Aturan HP kedua Bunker (Eco Warrior & Destroyer) serta skor dasar
    public static final int BUNKER_MAX_HP = 100;
    public static final int DESTROYER_BUNKER_MAX_HP = 100;
    public static final int DESTROYER_BUNKER_DAMAGE = 20;
    public static final int FIRE_OVERLOAD_THRESHOLD = 6;
    public static final int FIRE_OVERLOAD_DAMAGE = 5;

    // Poin achievement & penalti salah tembak tumbuhan asli belum matang
    public static final int SCORE_DESTROYER = 20;
    public static final int SCORE_FIRE = 10;
    public static final int SCORE_BOSS_VICTORY = 150;
    public static final int WRONG_PLANT_PENALTY = 15;

    // Kecepatan dasar proyektil air (piksel per detik)
    public static final double BASE_WATER_SPEED = 450.0;

    // --- KONFIGURASI PETAK TANAH, PENYAMARAN, & GLEDEG (FASE 4A) ---
    public static final double DISGUISE_DETONATE_SECONDS = 12.0;
    public static final double DISGUISE_WARNING_SECONDS = 2.8;
    public static final double EXPLOSION_KILL_RADIUS = 135.0;
    public static final double LIGHTNING_INTERVAL_MIN = 8.0;
    public static final double LIGHTNING_INTERVAL_MAX = 10.5;
    public static final double LIGHTNING_REVEAL_DURATION = 0.90;

    // --- KONFIGURASI EKONOMI KOIN, 6 JURUS (3 KOIN + 3 PANEN), & BOSS (FASE 4B) ---
    public static final int COIN_DESTROYER = 15;
    public static final int COIN_FIRE = 8;
    public static final int COIN_HARVEST_BONUS = 10;

    // Harga 3 Jurus Koin (Tombol 1, 2, 3)
    public static final int COST_SKILL_COLONY = 30;
    public static final int COST_SKILL_RAIN = 85;
    public static final int COST_SKILL_ROOTS = 55;

    // Parameter efek jurus
    public static final double COLONY_SYNC_DURATION = 2.6;
    public static final double RAIN_EFFECT_RADIUS = 175.0;
    public static final double RAIN_VISUAL_DURATION = 1.8;
    public static final double RAIN_EXTENDED_REVEAL_DURATION = 5.0;
    public static final double ROOTS_FREEZE_DURATION = 4.0;
    public static final double BARRIER_DURATION = 6.0;
    public static final double OVERDRIVE_DURATION = 6.0;

    // Parameter Gelombang & Boss Akhir (Wave 1..5 -> Wave 6 Boss Akhir)
    public static final int BOSS_WAVE_NUMBER = 6;
    public static final int BOSS_MAX_HP = 6;

    // --- KONFIGURASI ASET AUDIO BONUS (FASE 3, 4A, 4B) ---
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

    // --- KONFIGURASI ASET VISUAL SOLARPUNK BIOPUNK TERSTRUKTUR ---
    public static final String IMG_DIR_PLANTS = "assets/images/plants/";
    public static final String IMG_DIR_DESTROYER = "assets/images/enemies/destroyer/";
    public static final String IMG_MENU_BG = "assets/images/backgrounds/menu_bg.png";
    public static final String IMG_BG_ARENA = "assets/images/backgrounds/arena_bg.png";
    public static final String IMG_BUNKER_ECO = "assets/images/bunkers/eco_bunker.png";
    public static final String IMG_BUNKER_DESTROYER = "assets/images/bunkers/destroyer_bunker.png";
    public static final String IMG_BOSS_ROBOT = "assets/images/enemies/boss/boss_destroyer.png";
    public static final String IMG_FIRE = "assets/images/effects/fire.png";

    // Aset UI Biopunk (kartu menu, panel HUD, bingkai wave bar, kartu & 6 simbol jurus)
    public static final String IMG_UI_MENU_CARD = "assets/images/ui/menu_card_frame.png";
    public static final String IMG_UI_HUD_PANEL = "assets/images/ui/hud_panel.png";
    public static final String IMG_UI_WAVE_FRAME = "assets/images/ui/wave_bar_frame.png";
    public static final String IMG_UI_SKILL_CARD = "assets/images/ui/skill_card_bg.png";
    public static final String IMG_UI_SKILL_CARD_ACTIVE = "assets/images/ui/skill_card_active.png";

    public static final String IMG_SKILL_COLONY = "assets/images/ui/skills/icon_colony_sync.png";
    public static final String IMG_SKILL_RAIN = "assets/images/ui/skills/icon_rain.png";
    public static final String IMG_SKILL_ROOTS = "assets/images/ui/skills/icon_roots.png";
    public static final String IMG_SKILL_HYDRO = "assets/images/ui/skills/icon_hydro_pulse.png";
    public static final String IMG_SKILL_BARRIER = "assets/images/ui/skills/icon_eco_barrier.png";
    public static final String IMG_SKILL_OVERDRIVE = "assets/images/ui/skills/icon_spore_overdrive.png";

    // Aset Simbol HUD (achievement, destroyer, fire, koin) selaras sprite game
    public static final String IMG_HUD_ACHIEVEMENT = "assets/images/ui/hud/icon_achievement.png";
    public static final String IMG_HUD_DESTROYER = "assets/images/ui/hud/icon_destroyer.png";
    public static final String IMG_HUD_FIRE = "assets/images/ui/hud/icon_fire.png";
    public static final String IMG_HUD_COIN = "assets/images/ui/hud/icon_coin.png";
    public static final String IMG_HUD_WATER = "assets/images/ui/hud/icon_water.png";

    // Aset Tombol & Ikon Audio Menu Utama (2x HD)
    public static final String IMG_BTN_PLAY = "assets/images/ui/btn_play.png";
    public static final String IMG_BTN_PLAY_HOVER = "assets/images/ui/btn_play_hover.png";
    public static final String IMG_BTN_QUIT = "assets/images/ui/btn_quit.png";
    public static final String IMG_BTN_QUIT_HOVER = "assets/images/ui/btn_quit_hover.png";
    public static final String IMG_ICON_SOUND_ON = "assets/images/ui/icon_sound_on.png";
    public static final String IMG_ICON_SOUND_MUTED = "assets/images/ui/icon_sound_muted.png";
    public static final String IMG_INPUT_USERNAME = "assets/images/ui/input_username.png";
    public static final String IMG_INPUT_USERNAME_FOCUS = "assets/images/ui/input_username_focus.png";

    // Aset Efek Visual Jurus & Proyektil (VFX)
    public static final String IMG_FX_WATER_ORB = "assets/images/effects/water_orb.png";
    public static final String IMG_FX_ORB_DESTROYER = "assets/images/effects/score_orb_destroyer.png";
    public static final String IMG_FX_ORB_FIRE = "assets/images/effects/score_orb_fire.png";
    public static final String IMG_FX_RAIN_RING = "assets/images/effects/fx_rain_ring.png";
    public static final String IMG_FX_ROOTS_TRAP = "assets/images/effects/fx_roots_trap.png";
    public static final String IMG_FX_ECO_SHIELD = "assets/images/effects/fx_eco_shield.png";
    public static final String IMG_FX_EXPLOSION = "assets/images/effects/fx_explosion.png";
    public static final String IMG_FX_LIGHTNING = "assets/images/effects/fx_lightning.png";
    public static final String IMG_FX_CLOUD_SHADOW = "assets/images/effects/fx_cloud_shadow.png";

    // Aset Lingkungan (petak tanah menyatu alami dengan latar padang rumput)
    public static final String IMG_SOIL_EMPTY = "assets/images/environment/soil_plot_empty.png";
    public static final String IMG_SOIL_OCCUPIED = "assets/images/environment/soil_plot_occupied.png";
    public static final String IMG_SOIL_WARNING = "assets/images/environment/soil_plot_warning.png";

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
