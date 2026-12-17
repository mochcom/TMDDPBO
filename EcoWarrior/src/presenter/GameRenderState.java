/***************************************************
 * Filename   : GameRenderState.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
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
     * Snapshot visual satu entitas arena (EcoWarrior, Destroyer, Fire, Water, Orb).
     */
    public static final class EntitySnapshot {
        public final String type;
        public final String plantVariant;
        public final double x;
        public final double y;
        public final double radius;
        public final String word;
        public final int matchedLength;
        public final boolean locked;
        public final boolean targetedByWater;
        public final boolean highlighted;
        public final double animPhase;
        public final boolean disguisedAsPlant;
        public final boolean revealedByEffect;
        public final boolean aboutToExplode;
        public final boolean growingPlant;
        public final double growthProgress;
        public final boolean readyToHarvest;
        public final boolean frozenByRoots;
        public final boolean colonySynced;
        public final double walkPhase;
        public final boolean moving;
        public final String facingDir;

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
     * Snapshot visual Boss Akhir (Wave 4).
     */
    public static final class BossSnapshot {
        public final double x;
        public final double y;
        public final double radius;
        public final int hp;
        public final int maxHp;
        public final String word;
        public final int matchedLength;
        public final boolean locked;
        public final boolean targetedByWater;
        public final boolean frozenByRoots;
        public final double walkPhase;
        public final boolean moving;
        public final boolean facingLeft;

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
        public final String side;
        public final double x;
        public final double y;
        public final double radius;
        public final int hp;
        public final int maxHp;
        public final boolean shielded;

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
     * Snapshot visual satu petak tanah kosong di tengah arena.
     */
    public static final class SoilPlotSnapshot {
        public final double x;
        public final double y;
        public final double radius;
        public final boolean occupied;
        public final boolean dangerWarning;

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
        public final double x;
        public final double y;
        public final double radius;
        public final double progress;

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
        public final double x;
        public final double y;
        public final double maxRadius;
        public final double progress;

        public ExplosionSnapshot(double x, double y, double maxRadius, double progress) {
            this.x = x;
            this.y = y;
            this.maxRadius = maxRadius;
            this.progress = progress;
        }
    }

    /**
     * Snapshot teks umpan balik melayang singkat.
     */
    public static final class FloatingTextSnapshot {
        public final double x;
        public final double y;
        public final String text;
        public final boolean positive;

        public FloatingTextSnapshot(double x, double y, String text, boolean positive) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.positive = positive;
        }
    }

    // HUD skor, koin, dan stok 3 jurus panen
    public final String username;
    public final int totalAchievement;
    public final int sessionAchievement;
    public final int sessionDestroyer;
    public final int sessionFire;
    public final int coins;
    public final int waterBoostPercent;
    public final int stockHydroPulse;    // Slot [4] hasil panen Lumivine
    public final int stockEcoBarrier;    // Slot [5] hasil panen Dewpetal
    public final int stockSporeOverdrive;// Slot [6] hasil panen Thornroot

    // Status pertahanan kedua bunker, gelombang, cuaca, & buff aktif
    public final int ecoBunkerHp;
    public final int ecoBunkerMaxHp;
    public final int destroyerBunkerHp;
    public final int destroyerBunkerMaxHp;
    public final int activeFireCount;
    public final int currentWave;
    public final double waveProgress;
    public final String waveBannerText;
    public final boolean lightningActive;
    public final boolean colonySyncActive;
    public final boolean rainRevealActive;
    public final boolean rootsFreezeActive;
    public final boolean barrierActive;
    public final boolean overdriveActive;

    // Status ketikan keyboard, audio, waktu dunia (animasi awan/daun/asap), dan akhir sesi
    public final double worldTime;
    public final String typedBuffer;
    public final boolean wrongKeyFlash;
    public final boolean gameOver;
    public final boolean audioMuted;

    // Entitas & efek visual arena
    public final BossSnapshot boss;
    public final RainZoneSnapshot rainZone;
    public final List<BunkerSnapshot> bunkers;
    public final List<SoilPlotSnapshot> soilPlots;
    public final List<EntitySnapshot> ecoWarriors;
    public final List<EntitySnapshot> destroyers;
    public final List<EntitySnapshot> fires;
    public final List<EntitySnapshot> projectiles;
    public final List<EntitySnapshot> orbs;
    public final List<ExplosionSnapshot> explosions;
    public final List<FloatingTextSnapshot> floatingTexts;

    /**
     * Konstruktor lengkap GameRenderState.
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
