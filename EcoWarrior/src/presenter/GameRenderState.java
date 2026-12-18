/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : GameRenderState.java
 * Deskripsi  : Package presenter (Immutable DTO Snapshot) berisi seluruh data
 *              satu frame Eco Warrior: kedua Bunker ber-HP, 12 petak tanah,
 *              3 spesies tanaman + progres tumbuh/panen, 6 jurus (3 Koin + 3 Panen),
 *              Boss Akhir, hujan area, cuaca mendung + gledeg, ledakan, dan HUD.
 ***************************************************/

package presenter;

import java.util.Collections;
import java.util.List;

/**
 * Potret tak dapat diubah (immutable) seluruh keadaan arena untuk Swing EDT.
 * Menjaga GameView tetap 0% import paket model dan 100% thread-safe.
 */
public final class GameRenderState {

    /**
     * Snapshot visual satu entitas arena (EcoWarrior, Destroyer, Fire, Water, atau Orb).
     * Seluruh field bersifat {@code final} agar aman dibaca paralel dari Swing EDT.
     */
    public static final class EntitySnapshot {
        // Identitas tipe entitas ("ECO_WARRIOR", "DESTROYER", "FIRE", "WATER", "ORB", dll.)
        public final String type;
        // Varian spesies tanaman ("DEWPETAL", "LUMIVINE", "THORNROOT"); null jika bukan tanaman
        public final String plantVariant;

        // Posisi pusat (x, y) dan jari-jari hitbox/render dalam piksel arena
        public final double x;
        public final double y;
        public final double radius;

        // Data mekanik mengetik target A-Z
        public final String word;              // Kata target yang harus diketik pemain
        public final int matchedLength;        // Jumlah huruf awal yang sudah cocok diketik
        public final boolean locked;           // true jika entitas sedang dikunci oleh ketikan pemain
        public final boolean targetedByWater;  // true jika proyektil air sedang meluncur ke entitas ini
        public final boolean highlighted;      // true jika entitas sedang disorot secara visual

        // Status animasi umum dan mekanik penyamaran (disguise)
        public final double animPhase;         // Fase waktu animasi (detik/radian) untuk efek denyut/gerak
        public final boolean disguisedAsPlant; // true jika Destroyer sedang menyamar sebagai tanaman
        public final boolean revealedByEffect; // true jika penyamaran terbongkar (gledeg/hujan/jurus)
        public final boolean aboutToExplode;   // true jika penyamar memasuki peringatan sebelum meledak

        // Status siklus tumbuh & panen tanaman EcoWarrior
        public final boolean growingPlant;     // true jika tanaman sedang tumbuh di petak tanah
        public final double growthProgress;    // Progres pertumbuhan dalam rentang 0.0 sampai 1.0
        public final boolean readyToHarvest;   // true jika tanaman sudah matang/mekar dan siap dipanen

        // Status efek jurus (debuff/buff)
        public final boolean frozenByRoots;    // true jika musuh sedang terikat jurus Akar Pelilit [3]
        public final boolean colonySynced;     // true jika unit terpengaruh jurus Colony Sync [1]

        // Status pergerakan dan orientasi sprite 4 arah
        public final double walkPhase;         // Fase siklus langkah kaki untuk animasi berjalan
        public final boolean moving;           // true jika entitas sedang berpindah posisi
        public final String facingDir;         // Arah hadap sprite: "FRONT", "BACK", "LEFT", atau "RIGHT"

        /**
         * Membangun snapshot immutable untuk satu entitas arena pada satu frame.
         */
        public EntitySnapshot(
                String type,
                String plantVariant,
                double x,
                double y,
                double radius,
                String word,
                int matchedLength,
                boolean locked,
                boolean targetedByWater,
                boolean highlighted,
                double animPhase,
                boolean disguisedAsPlant,
                boolean revealedByEffect,
                boolean aboutToExplode,
                boolean growingPlant,
                double growthProgress,
                boolean readyToHarvest,
                boolean frozenByRoots,
                boolean colonySynced,
                double walkPhase,
                boolean moving,
                String facingDir
        ) {
            this.type = type;
            this.plantVariant = plantVariant;
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.word = word;
            this.matchedLength = matchedLength;
            this.locked = locked;
            this.targetedByWater = targetedByWater;
            this.highlighted = highlighted;
            this.animPhase = animPhase;
            this.disguisedAsPlant = disguisedAsPlant;
            this.revealedByEffect = revealedByEffect;
            this.aboutToExplode = aboutToExplode;
            this.growingPlant = growingPlant;
            this.growthProgress = growthProgress;
            this.readyToHarvest = readyToHarvest;
            this.frozenByRoots = frozenByRoots;
            this.colonySynced = colonySynced;
            this.walkPhase = walkPhase;
            this.moving = moving;
            this.facingDir = facingDir;
        }
    }

    /**
     * Snapshot visual Boss Akhir yang muncul pada Wave 6.
     */
    public static final class BossSnapshot {
        // Posisi pusat (x, y) dan jari-jari hitbox Boss
        public final double x;
        public final double y;
        public final double radius;

        // Ketahanan (HP) Boss saat ini dan kapasitas maksimumnya
        public final int hp;
        public final int maxHp;

        // Status kata target dan kunci tembakan air
        public final String word;
        public final int matchedLength;
        public final boolean locked;
        public final boolean targetedByWater;

        // Status efek Akar Pelilit [3] dan animasi gerakan Boss
        public final boolean frozenByRoots;
        public final double walkPhase;
        public final boolean moving;
        public final boolean facingLeft; // true jika sprite Boss menghadap ke kiri (menuju Bunker Eco)

        /**
         * Membangun snapshot immutable untuk kondisi Boss Akhir pada satu frame.
         */
        public BossSnapshot(
                double x,
                double y,
                double radius,
                int hp,
                int maxHp,
                String word,
                int matchedLength,
                boolean locked,
                boolean targetedByWater,
                boolean frozenByRoots,
                double walkPhase,
                boolean moving,
                boolean facingLeft
        ) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.hp = hp;
            this.maxHp = maxHp;
            this.word = word;
            this.matchedLength = matchedLength;
            this.locked = locked;
            this.targetedByWater = targetedByWater;
            this.frozenByRoots = frozenByRoots;
            this.walkPhase = walkPhase;
            this.moving = moving;
            this.facingLeft = facingLeft;
        }
    }

    /**
     * Snapshot visual satu Bunker (keduanya kini menampilkan HP Bar masing-masing).
     */
    public static final class BunkerSnapshot {
        // Pihak pemilik bunker (mis. "ECO" di kiri atau "DESTROYER" di kanan)
        public final String side;
        // Posisi pusat dan jari-jari visual/hitbox bunker
        public final double x;
        public final double y;
        public final double radius;
        // HP saat ini, HP maksimum, dan status perisai jurus Eco Barrier [5]
        public final int hp;
        public final int maxHp;
        public final boolean shielded;

        /**
         * Membangun snapshot immutable untuk satu bunker pada arena.
         */
        public BunkerSnapshot(String side, double x, double y, double radius, int hp, int maxHp, boolean shielded) {
            this.side = side;
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.hp = hp;
            this.maxHp = maxHp;
            this.shielded = shielded;
        }
    }

    /**
     * Snapshot visual satu petak tanah (soil plot) di tengah arena.
     */
    public static final class SoilPlotSnapshot {
        // Posisi pusat dan jari-jari petak tanah
        public final double x;
        public final double y;
        public final double radius;
        // Status hunian dan peringatan bahaya (mis. penyamar yang akan meledak)
        public final boolean occupied;
        public final boolean dangerWarning;

        /**
         * Membangun snapshot immutable untuk satu petak tanah.
         */
        public SoilPlotSnapshot(double x, double y, double radius, boolean occupied, boolean dangerWarning) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.occupied = occupied;
            this.dangerWarning = dangerWarning;
        }
    }

    /**
     * Snapshot area Jurus Hujan [2] yang sedang turun di radius tertentu.
     */
    public static final class RainZoneSnapshot {
        // Titik pusat area hujan dan jari-jari jangkauan efek (piksel)
        public final double x;
        public final double y;
        public final double radius;
        // Progres durasi visual hujan dalam rentang 0.0 (mulai) hingga 1.0 (selesai)
        public final double progress;

        /**
         * Membangun snapshot immutable untuk efek area hujan aktif.
         */
        public RainZoneSnapshot(double x, double y, double radius, double progress) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.progress = progress;
        }
    }

    /**
     * Snapshot efek cincin ledakan penyamar.
     */
    public static final class ExplosionSnapshot {
        // Titik pusat ledakan dan jari-jari maksimum ledakan (piksel)
        public final double x;
        public final double y;
        public final double maxRadius;
        // Progres animasi ekspansi ledakan dalam rentang 0.0 hingga 1.0
        public final double progress;

        /**
         * Membangun snapshot immutable untuk satu efek ledakan aktif.
         */
        public ExplosionSnapshot(double x, double y, double maxRadius, double progress) {
            this.x = x;
            this.y = y;
            this.maxRadius = maxRadius;
            this.progress = progress;
        }
    }

    /**
     * Snapshot teks umpan balik melayang singkat (mis. tambahan skor/koin atau penalti).
     */
    public static final class FloatingTextSnapshot {
        // Posisi render teks di arena
        public final double x;
        public final double y;
        // Isi teks yang ditampilkan dan penanda warna (true = positif/hijau, false = negatif/merah)
        public final String text;
        public final boolean positive;

        /**
         * Membangun snapshot immutable untuk satu teks melayang.
         */
        public FloatingTextSnapshot(double x, double y, String text, boolean positive) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.positive = positive;
        }
    }

    // HUD identitas pemain, skor, koin, kecepatan air, dan stok 3 jurus panen
    public final String username;          // Username kanonik pemain aktif
    public final int totalAchievement;     // Total akumulasi achievement (historis + sesi ini)
    public final int sessionAchievement;   // Skor achievement yang diperoleh pada sesi ini
    public final int sessionDestroyer;     // Jumlah Destroyer yang dikalahkan pada sesi ini
    public final int sessionFire;          // Jumlah api yang dipadamkan pada sesi ini
    public final int coins;                // Jumlah koin aktif untuk membeli jurus [1..3]
    public final int waterBoostPercent;    // Persentase bonus kecepatan proyektil air
    public final int stockHydroPulse;      // Slot [4] hasil panen Lumivine
    public final int stockEcoBarrier;      // Slot [5] hasil panen Dewpetal
    public final int stockSporeOverdrive;  // Slot [6] hasil panen Thornroot

    // Status pertahanan kedua bunker, gelombang, cuaca, & buff aktif
    public final int ecoBunkerHp;          // HP Bunker Eco Warrior (kiri) saat ini
    public final int ecoBunkerMaxHp;       // HP maksimum Bunker Eco Warrior
    public final int destroyerBunkerHp;    // HP Bunker Destroyer (kanan) saat ini
    public final int destroyerBunkerMaxHp; // HP maksimum Bunker Destroyer
    public final int activeFireCount;      // Jumlah api aktif di arena (memicu overload jika melebihi batas)
    public final int currentWave;          // Nomor gelombang saat ini (1..6)
    public final double waveProgress;      // Progres gelombang saat ini (0.0 sampai 1.0)
    public final String waveBannerText;    // Teks pengumuman banner wave; null/kosong jika tidak tampil
    public final boolean lightningActive;  // true saat kilatan gledeg sedang menyala
    public final boolean colonySyncActive; // true saat jurus Colony Sync [1] sedang aktif
    public final boolean rainRevealActive; // true saat efek bongkar penyamaran dari Hujan [2] aktif
    public final boolean rootsFreezeActive;// true saat jurus Akar Pelilit [3] sedang aktif
    public final boolean barrierActive;    // true saat jurus Eco Barrier [5] sedang aktif
    public final boolean overdriveActive;  // true saat jurus Spore Overdrive [6] sedang aktif

    // Status ketikan keyboard, audio, waktu dunia (animasi awan/daun/asap), dan akhir sesi
    public final double worldTime;         // Akumulasi waktu berjalan arena dalam detik
    public final String typedBuffer;       // Huruf-huruf yang sedang diketik pemain
    public final boolean wrongKeyFlash;    // true sesaat setelah pemain menekan huruf yang salah
    public final boolean gameOver;         // true jika sesi telah berakhir (kalah/menang)
    public final boolean audioMuted;       // true jika audio sedang dalam kondisi mute

    // Entitas & efek visual arena (seluruh List dibungkus unmodifiable di konstruktor)
    public final BossSnapshot boss;                     // Snapshot Boss Akhir (null jika belum muncul/sudah kalah)
    public final RainZoneSnapshot rainZone;             // Snapshot area hujan aktif (null jika tidak hujan)
    public final List<BunkerSnapshot> bunkers;          // Daftar bunker (Eco & Destroyer)
    public final List<SoilPlotSnapshot> soilPlots;      // Daftar petak tanah di tengah arena
    public final List<EntitySnapshot> ecoWarriors;      // Daftar tanaman/unit Eco Warrior
    public final List<EntitySnapshot> destroyers;       // Daftar musuh robot Destroyer
    public final List<EntitySnapshot> fires;            // Daftar titik api aktif
    public final List<EntitySnapshot> projectiles;      // Daftar proyektil air yang sedang meluncur
    public final List<EntitySnapshot> orbs;             // Daftar orb skor yang menuju bunker
    public final List<ExplosionSnapshot> explosions;    // Daftar efek cincin ledakan aktif
    public final List<FloatingTextSnapshot> floatingTexts; // Daftar teks umpan balik melayang

    /**
     * Konstruktor lengkap GameRenderState.
     * Setiap parameter koleksi dibungkus dengan {@link Collections#unmodifiableList(List)}
     * agar View tidak dapat memodifikasi isi snapshot saat merender di Swing EDT.
     */
    public GameRenderState(
            String username,
            int totalAchievement,
            int sessionAchievement,
            int sessionDestroyer,
            int sessionFire,
            int coins,
            int waterBoostPercent,
            int stockHydroPulse,
            int stockEcoBarrier,
            int stockSporeOverdrive,
            int ecoBunkerHp,
            int ecoBunkerMaxHp,
            int destroyerBunkerHp,
            int destroyerBunkerMaxHp,
            int activeFireCount,
            int currentWave,
            double waveProgress,
            String waveBannerText,
            boolean lightningActive,
            boolean colonySyncActive,
            boolean rainRevealActive,
            boolean rootsFreezeActive,
            boolean barrierActive,
            boolean overdriveActive,
            double worldTime,
            String typedBuffer,
            boolean wrongKeyFlash,
            boolean gameOver,
            boolean audioMuted,
            BossSnapshot boss,
            RainZoneSnapshot rainZone,
            List<BunkerSnapshot> bunkers,
            List<SoilPlotSnapshot> soilPlots,
            List<EntitySnapshot> ecoWarriors,
            List<EntitySnapshot> destroyers,
            List<EntitySnapshot> fires,
            List<EntitySnapshot> projectiles,
            List<EntitySnapshot> orbs,
            List<ExplosionSnapshot> explosions,
            List<FloatingTextSnapshot> floatingTexts
    ) {
        this.username = username;
        this.totalAchievement = totalAchievement;
        this.sessionAchievement = sessionAchievement;
        this.sessionDestroyer = sessionDestroyer;
        this.sessionFire = sessionFire;
        this.coins = coins;
        this.waterBoostPercent = waterBoostPercent;
        this.stockHydroPulse = stockHydroPulse;
        this.stockEcoBarrier = stockEcoBarrier;
        this.stockSporeOverdrive = stockSporeOverdrive;
        this.ecoBunkerHp = ecoBunkerHp;
        this.ecoBunkerMaxHp = ecoBunkerMaxHp;
        this.destroyerBunkerHp = destroyerBunkerHp;
        this.destroyerBunkerMaxHp = destroyerBunkerMaxHp;
        this.activeFireCount = activeFireCount;
        this.currentWave = currentWave;
        this.waveProgress = waveProgress;
        this.waveBannerText = waveBannerText;
        this.lightningActive = lightningActive;
        this.colonySyncActive = colonySyncActive;
        this.rainRevealActive = rainRevealActive;
        this.rootsFreezeActive = rootsFreezeActive;
        this.barrierActive = barrierActive;
        this.overdriveActive = overdriveActive;
        this.worldTime = worldTime;
        this.typedBuffer = typedBuffer;
        this.wrongKeyFlash = wrongKeyFlash;
        this.gameOver = gameOver;
        this.audioMuted = audioMuted;
        this.boss = boss;
        this.rainZone = rainZone;
        // Membungkus seluruh daftar menjadi read-only agar kontrak immutability terjaga
        this.bunkers = Collections.unmodifiableList(bunkers);
        this.soilPlots = Collections.unmodifiableList(soilPlots);
        this.ecoWarriors = Collections.unmodifiableList(ecoWarriors);
        this.destroyers = Collections.unmodifiableList(destroyers);
        this.fires = Collections.unmodifiableList(fires);
        this.projectiles = Collections.unmodifiableList(projectiles);
        this.orbs = Collections.unmodifiableList(orbs);
        this.explosions = Collections.unmodifiableList(explosions);
        this.floatingTexts = Collections.unmodifiableList(floatingTexts);
    }
}
