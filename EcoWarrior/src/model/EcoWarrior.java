/***************************************************
 * Filename   : EcoWarrior.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package model merepresentasikan pion Eco Warrior yang memiliki
 *              3 jenis spesies tanaman (Lumivine, Dewpetal, Thornroot) dengan
 *              waktu tumbuh & output panen jurus eksklusif berbeda saat ditanam
 *              di 12 petak tanah tengah.
 ***************************************************/

package model;

/**
 * Pion penjaga ekosistem (Eco Warrior) dengan 3 karakter tanaman berbeda:
 * - LUMIVINE  (tumbuh ~11 dtk) -> Panen memberi Jurus [4] Gelombang Embun
 * - DEWPETAL  (tumbuh ~14 dtk) -> Panen memberi Jurus [5] Perisai Daun
 * - THORNROOT (tumbuh ~16 dtk) -> Panen memberi Jurus [6] Badai Spora
 */
public class EcoWarrior extends GameEntity implements Targetable {

    // Pengenal tipe target pada sistem pengetikan
    public static final String TYPE = "ECO_WARRIOR";

    /**
     * Tiga karakter spesies tanaman Eco Warrior beserta waktu tumbuh & indeks jurus panennya.
     */
    public enum PlantType {
        LUMIVINE("Lumivine", 11.0, 0),
        DEWPETAL("Dewpetal", 14.0, 1),
        THORNROOT("Thornroot", 16.0, 2);

        private final String displayName;
        private final double growSeconds;
        private final int harvestSkillIndex;

        PlantType(String displayName, double growSeconds, int harvestSkillIndex) {
            this.displayName = displayName;
            this.growSeconds = growSeconds;
            this.harvestSkillIndex = harvestSkillIndex;
        }

        public String getDisplayName() {
            return displayName;
        }

        public double getGrowSeconds() {
            return growSeconds;
        }

        public int getHarvestSkillIndex() {
            return harvestSkillIndex;
        }
    }

    // Spesies tanaman karakter ini
    private final PlantType plantType;

    // Titik tujuan pergerakan bebas saat ini
    private double targetX;
    private double targetY;
    private final double patrolSpeed;
    private final double collectSpeed;
    private boolean chasingOrb;
    private double speedMultiplier;

    // Petak tanah tengah yang sedang ditempati & progres pertumbuhan panen
    private SoilPlot occupiedPlot;
    private double growthTimer;

    // Fase gerak organik dan efek visual
    private double strafePhase;
    private double roamTimer;
    private double shootFlashTimer;
    private double growEffectTimer;

    // Atribut kontrak Targetable
    private String targetWord;
    private boolean targetedByWater;

    /**
     * Konstruktor EcoWarrior dengan jenis tanaman spesifik.
     *
     * @param plantType spesies tanaman (LUMIVINE / DEWPETAL / THORNROOT)
     * @param startX    koordinat X awal (Bunker Eco Warrior kanan bawah)
     * @param startY    koordinat Y awal
     * @param targetX   koordinat X tujuan awal
     * @param targetY   koordinat Y tujuan awal
     */
    public EcoWarrior(PlantType plantType, double startX, double startY, double targetX, double targetY) {
        super(startX, startY, 17.0);
        this.plantType = plantType;
        this.targetX = targetX;
        this.targetY = targetY;
        this.patrolSpeed = 90.0 + Math.random() * 20.0;
        this.collectSpeed = 165.0;
        this.chasingOrb = false;
        this.speedMultiplier = 1.0;
        this.occupiedPlot = null;
        this.growthTimer = 0.0;
        this.strafePhase = Math.random() * Math.PI * 2.0;
        this.roamTimer = 0.0;
        this.shootFlashTimer = 0.0;
        this.growEffectTimer = 0.0;
        this.targetWord = null;
        this.targetedByWater = false;
    }

    /**
     * Memperbarui gerakan bebas Eco Warrior, pertumbuhan panen saat menempati
     * petak tanah tengah, serta efek kilau visual.
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (!active) {
            return;
        }

        strafePhase += dt * 2.5;
        roamTimer += dt;

        double desiredX = (chasingOrb || occupiedPlot != null)
                ? targetX : targetX + Math.cos(strafePhase) * 8.0;
        double desiredY = (chasingOrb || occupiedPlot != null)
                ? targetY : targetY + Math.sin(strafePhase * 1.2) * 8.0;
        double activeSpeed = (chasingOrb ? collectSpeed : patrolSpeed) * speedMultiplier;

        double dx = desiredX - x;
        double dy = desiredY - y;
        double dist = Math.sqrt((dx * dx) + (dy * dy));

        if (dist > 3.0) {
            double step = Math.min(dist, activeSpeed * dt);
            double stepX = (dx / dist) * step;
            double stepY = (dy / dist) * step;
            x += stepX;
            y += stepY;
            recordMotion(stepX, stepY, dt);
        } else {
            recordMotion(0.0, 0.0, dt);
            if (occupiedPlot != null) {
                // Sudah duduk tenang di petak tanah tengah -> mulai bertumbuh menuju fase Siap Panen
                growthTimer = Math.min(plantType.getGrowSeconds(), growthTimer + dt);
            }
        }

        clampToFullArena();

        if (shootFlashTimer > 0.0) {
            shootFlashTimer = Math.max(0.0, shootFlashTimer - dt);
        }
        if (growEffectTimer > 0.0) {
            growEffectTimer = Math.max(0.0, growEffectTimer - dt);
        }
    }

    /**
     * Mengecek apakah tanaman ini sudah matang dan siap dipanen dengan mengetik katanya.
     *
     * @return true jika sedang di petak tanah dan waktu tumbuh sudah penuh
     */
    public boolean isReadyToHarvest() {
        return active && occupiedPlot != null && growthTimer >= plantType.getGrowSeconds();
    }

    /**
     * Mengambil rasio progres pertumbuhan tanaman (0.0 sampai 1.0).
     *
     * @return progres pertumbuhan
     */
    public double getGrowthProgress() {
        if (occupiedPlot == null) {
            return 0.0;
        }
        return Math.min(1.0, growthTimer / plantType.getGrowSeconds());
    }

    /**
     * Mengatur ulang progres pertumbuhan setelah berhasil dipanen pemain.
     */
    public void resetGrowthAfterHarvest() {
        this.growthTimer = 0.0;
        this.growEffectTimer = 0.90;
    }

    public PlantType getPlantType() {
        return this.plantType;
    }

    public void setSpeedMultiplier(double multiplier) {
        this.speedMultiplier = multiplier;
    }

    public void setMoveTarget(double tx, double ty, boolean chasingOrb) {
        this.targetX = tx;
        this.targetY = ty;
        this.chasingOrb = chasingOrb;
    }

    public void setOccupiedPlot(SoilPlot plot) {
        if (this.occupiedPlot != null && this.occupiedPlot != plot) {
            this.occupiedPlot.release(this);
        }
        this.occupiedPlot = plot;
        if (plot == null) {
            this.growthTimer = 0.0;
        }
    }

    public SoilPlot getOccupiedPlot() {
        return this.occupiedPlot;
    }

    public void releasePlot() {
        if (this.occupiedPlot != null) {
            this.occupiedPlot.release(this);
            this.occupiedPlot = null;
            this.growthTimer = 0.0;
        }
    }

    public void applySeparation(double pushX, double pushY) {
        this.x += pushX;
        this.y += pushY;
        clampToFullArena();
    }

    public boolean isReadyToRoam(double interval) {
        double distToTarget = distanceTo(targetX, targetY);
        return (!chasingOrb && occupiedPlot == null && distToTarget < 22.0) || roamTimer >= interval;
    }

    public void resetRoamTimer() {
        this.roamTimer = 0.0;
    }

    private void clampToFullArena() {
        if (x < 60.0) {
            x = 60.0;
        } else if (x > 840.0) {
            x = 840.0;
        }
        if (y < 80.0) {
            y = 80.0;
        } else if (y > 540.0) {
            y = 540.0;
        }
    }

    public void triggerShootFlash() {
        this.shootFlashTimer = 0.30;
    }

    public boolean isShooting() {
        return shootFlashTimer > 0.0;
    }

    public void triggerGrowEffect() {
        this.growEffectTimer = 0.90;
    }

    public boolean isGrowing() {
        return growEffectTimer > 0.0;
    }

    @Override
    public String getTargetWord() {
        return this.targetWord;
    }

    @Override
    public void setTargetWord(String word) {
        this.targetWord = word;
    }

    @Override
    public boolean isTargetedByWater() {
        return this.targetedByWater;
    }

    @Override
    public void setTargetedByWater(boolean targeted) {
        this.targetedByWater = targeted;
    }

    @Override
    public String getTargetType() {
        return TYPE;
    }
}
