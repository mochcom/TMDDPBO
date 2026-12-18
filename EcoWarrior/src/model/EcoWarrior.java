/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : EcoWarrior.java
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
        // Spesies cepat tumbuh (11 dtk), menghasilkan jurus panen indeks 0 ([4] Gelombang Embun)
        LUMIVINE("Lumivine", 11.0, 0),
        // Spesies sedang (14 dtk), menghasilkan jurus panen indeks 1 ([5] Perisai Daun)
        DEWPETAL("Dewpetal", 14.0, 1),
        // Spesies paling lama tumbuh (16 dtk), menghasilkan jurus panen indeks 2 ([6] Badai Spora)
        THORNROOT("Thornroot", 16.0, 2);

        // Nama tampilan spesies tanaman pada UI/sprite
        private final String displayName;
        // Durasi tumbuh penuh (detik) saat menetap di petak tanah
        private final double growSeconds;
        // Indeks slot jurus panen (0..2) yang diisi saat tanaman dipanen
        private final int harvestSkillIndex;

        /**
         * Konstruktor enum PlantType.
         *
         * @param displayName       nama tampilan spesies
         * @param growSeconds       waktu tumbuh penuh dalam detik
         * @param harvestSkillIndex indeks jurus panen yang dihasilkan
         */
        PlantType(String displayName, double growSeconds, int harvestSkillIndex) {
            this.displayName = displayName;
            this.growSeconds = growSeconds;
            this.harvestSkillIndex = harvestSkillIndex;
        }

        /**
         * Mengambil nama tampilan spesies tanaman.
         *
         * @return nama spesies (misal "Lumivine")
         */
        public String getDisplayName() {
            return displayName;
        }

        /**
         * Mengambil durasi tumbuh penuh spesies tanaman.
         *
         * @return waktu tumbuh dalam detik
         */
        public double getGrowSeconds() {
            return growSeconds;
        }

        /**
         * Mengambil indeks jurus panen yang terkait dengan spesies ini.
         *
         * @return indeks slot jurus panen (0, 1, atau 2)
         */
        public int getHarvestSkillIndex() {
            return harvestSkillIndex;
        }
    }

    // Spesies tanaman karakter ini
    private final PlantType plantType;

    // Titik tujuan pergerakan bebas saat ini
    private double targetX;
    private double targetY;
    // Kecepatan patroli normal & kecepatan berlari saat memungut ScoreOrb (piksel/detik)
    private final double patrolSpeed;
    private final double collectSpeed;
    // Penanda apakah unit sedang mengejar butiran poin (ScoreOrb)
    private boolean chasingOrb;
    // Faktor pengali kecepatan (misal meningkat saat jurus overdrive aktif)
    private double speedMultiplier;

    // Petak tanah tengah yang sedang ditempati & progres pertumbuhan panen (detik)
    private SoilPlot occupiedPlot;
    private double growthTimer;

    // Fase ayunan gerak organik saat patroli dan pencatat jeda pindah titik patroli
    private double strafePhase;
    private double roamTimer;
    // Sisa durasi efek kilau saat menembak air dan saat tumbuh/dipanen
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
        // Variasikan sedikit kecepatan patroli (90 - 110 px/dtk) agar gerakan pasukan tampak alami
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
        // Abaikan pembaruan jika entitas sudah tidak aktif
        if (!active) {
            return;
        }

        // Majukan fase goyangan organik dan timer patroli
        strafePhase += dt * 2.5;
        roamTimer += dt;

        // Saat mengejar orb atau menempati petak, bergerak lurus ke titik target;
        // saat patroli bebas, tambahkan offset melingkar kecil (radius 8 px) agar hidup
        double desiredX = (chasingOrb || occupiedPlot != null)
                ? targetX : targetX + Math.cos(strafePhase) * 8.0;
        double desiredY = (chasingOrb || occupiedPlot != null)
                ? targetY : targetY + Math.sin(strafePhase * 1.2) * 8.0;
        double activeSpeed = (chasingOrb ? collectSpeed : patrolSpeed) * speedMultiplier;

        // Hitung vektor arah dan jarak menuju posisi yang diinginkan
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

        // Pastikan koordinat tetap berada di dalam batas arena permainan
        clampToFullArena();

        // Kurangi sisa durasi efek visual tembak dan efek panen/tumbuh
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

    /**
     * Mengambil jenis spesies tanaman Eco Warrior ini.
     *
     * @return enum PlantType
     */
    public PlantType getPlantType() {
        return this.plantType;
    }

    /**
     * Mengatur faktor pengali kecepatan gerak (misalnya untuk efek buff jurus).
     *
     * @param multiplier faktor pengali kecepatan (1.0 = normal)
     */
    public void setSpeedMultiplier(double multiplier) {
        this.speedMultiplier = multiplier;
    }

    /**
     * Menetapkan titik tujuan pergerakan baru dan status apakah sedang mengejar orb.
     *
     * @param tx         koordinat X tujuan
     * @param ty         koordinat Y tujuan
     * @param chasingOrb true jika tujuan adalah ScoreOrb (menggunakan collectSpeed)
     */
    public void setMoveTarget(double tx, double ty, boolean chasingOrb) {
        this.targetX = tx;
        this.targetY = ty;
        this.chasingOrb = chasingOrb;
    }

    /**
     * Mengaitkan Eco Warrior dengan suatu petak tanah.
     * Jika sebelumnya menempati petak lain, petak lama otomatis dilepaskan.
     *
     * @param plot petak tanah baru, atau null untuk tidak menempati petak
     */
    public void setOccupiedPlot(SoilPlot plot) {
        // Lepaskan petak sebelumnya agar tidak terjadi klaim ganda
        if (this.occupiedPlot != null && this.occupiedPlot != plot) {
            this.occupiedPlot.release(this);
        }
        this.occupiedPlot = plot;
        // Reset progres pertumbuhan jika unit keluar dari petak
        if (plot == null) {
            this.growthTimer = 0.0;
        }
    }

    /**
     * Mengambil referensi petak tanah yang sedang ditempati.
     *
     * @return objek SoilPlot atau null jika sedang tidak di petak
     */
    public SoilPlot getOccupiedPlot() {
        return this.occupiedPlot;
    }

    /**
     * Melepaskan petak tanah yang sedang ditempati dan mengatur ulang progres tumbuh.
     */
    public void releasePlot() {
        if (this.occupiedPlot != null) {
            this.occupiedPlot.release(this);
            this.occupiedPlot = null;
            this.growthTimer = 0.0;
        }
    }

    /**
     * Menerapkan gaya dorong pemisah (separation) agar sesama Eco Warrior tidak saling menumpuk.
     *
     * @param pushX pergeseran horizontal (piksel)
     * @param pushY pergeseran vertikal (piksel)
     */
    public void applySeparation(double pushX, double pushY) {
        this.x += pushX;
        this.y += pushY;
        clampToFullArena();
    }

    /**
     * Mengecek apakah unit sudah siap memilih titik patroli acak baru.
     *
     * @param interval batas waktu tunggu maksimal antar patroli dalam detik
     * @return true jika sudah dekat target patroli (dan bebas tugas) atau interval tercapai
     */
    public boolean isReadyToRoam(double interval) {
        double distToTarget = distanceTo(targetX, targetY);
        return (!chasingOrb && occupiedPlot == null && distToTarget < 22.0) || roamTimer >= interval;
    }

    /**
     * Mengatur ulang pencatat waktu patroli setelah titik tujuan baru ditetapkan.
     */
    public void resetRoamTimer() {
        this.roamTimer = 0.0;
    }

    /**
     * Menjaga posisi Eco Warrior tetap berada di dalam margin aman arena
     * (X: 60..840, Y: 80..540) agar tidak keluar layar atau tertutup HUD.
     */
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

    /**
     * Memicu efek kilau singkat (0,30 detik) saat Eco Warrior menembakkan proyektil air.
     */
    public void triggerShootFlash() {
        this.shootFlashTimer = 0.30;
    }

    /**
     * Mengecek apakah efek visual menembak sedang berlangsung.
     *
     * @return true jika masih dalam durasi kilau tembak
     */
    public boolean isShooting() {
        return shootFlashTimer > 0.0;
    }

    /**
     * Memicu efek kilau pertumbuhan/panen (0,90 detik).
     */
    public void triggerGrowEffect() {
        this.growEffectTimer = 0.90;
    }

    /**
     * Mengecek apakah efek visual pertumbuhan/panen sedang berlangsung.
     *
     * @return true jika masih dalam durasi efek tumbuh
     */
    public boolean isGrowing() {
        return growEffectTimer > 0.0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTargetWord() {
        return this.targetWord;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTargetWord(String word) {
        this.targetWord = word;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isTargetedByWater() {
        return this.targetedByWater;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setTargetedByWater(boolean targeted) {
        this.targetedByWater = targeted;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTargetType() {
        return TYPE;
    }
}
