/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : Destroyer.java
 * Deskripsi  : Package model merepresentasikan musuh Destroyer (Reguler &
 *              Penyamar/Swapped). Penyamar meniru salah satu dari 3 spesies
 *              tanaman Eco Warrior saat masuk petak tanah tengah, dapat dibekukan
 *              oleh Jurus Akar Pelilit [3], dan dipaksa gerak serempak oleh
 *              Potion Colony Sync [1].
 ***************************************************/

package model;

import util.Config;

/**
 * Pion musuh Destroyer (Reguler maupun Penyamar/Swapped).
 */
public class Destroyer extends GameEntity implements Targetable {

    // Pengenal tipe target pada sistem pengetikan dan pemetaan skor 'destroyer'
    public static final String TYPE = "DESTROYER";

    // Batas minimum koordinat (X, Y) agar Destroyer penyamar mulai mengaktifkan kamuflase
    private static final double CAMOUFLAGE_ZONE_MIN_X = 245.0;
    private static final double CAMOUFLAGE_ZONE_MIN_Y = 120.0;

    // Titik belok antara (waypoint) dan tujuan akhir (Bunker Eco Warrior) untuk mode Reguler
    private final double waypointX;
    private final double waypointY;
    private boolean waypointReached;
    private final double destinationX;
    private final double destinationY;

    // Atribut Penyamaran (Swapped) meniru salah satu dari 3 spesies tanaman EcoWarrior
    private final boolean infiltrator;
    // Spesies tanaman yang ditiru saat menyamar
    private final EcoWarrior.PlantType disguisedPlantType;
    // Status apakah wujud kamuflase tanaman sedang aktif
    private boolean disguised;
    // Referensi petak tanah tengah yang diincar penyamar
    private SoilPlot targetPlot;
    // Penanda apakah penyamar sudah menetap di dalam petak tanah
    private boolean settledInPlot;
    // Akumulator waktu (detik) sejak menetap di petak menuju ledakan
    private double detonateTimer;
    // Penanda apakah penyamar telah meledak
    private boolean exploded;

    // Status efek jurus: beku oleh Akar Pelilit [3] & gerak serempak Colony Sync [1]
    private boolean frozen;
    private boolean colonySynced;
    // Fase osilasi bersama saat terkena efek Colony Sync
    private double colonySyncPhase;

    // Kecepatan dasar (piksel/detik) dan parameter gerak bergelombang sinusoidal
    private final double speed;
    private double wavePhase;
    private final double waveAmplitude;
    // Timer akumulasi dan interval acak untuk menyalakan titik api (mode Reguler)
    private double fireTimer;
    private final double fireInterval;

    // Atribut kontrak Targetable: kata target aktif & status sedang dibidik air
    private String targetWord;
    private boolean targetedByWater;

    /**
     * Konstruktor Destroyer Reguler (non-penyamar).
     *
     * @param startX       koordinat X awal
     * @param startY       koordinat Y awal
     * @param waypointX    koordinat X titik belok antara
     * @param waypointY    koordinat Y titik belok antara
     * @param destinationX koordinat X tujuan akhir (Bunker Eco Warrior)
     * @param destinationY koordinat Y tujuan akhir
     * @param speed        kecepatan gerak dasar dalam piksel per detik
     * @param targetWord   kata target tanpa spasi di atas kepala musuh
     */
    public Destroyer(
            double startX,
            double startY,
            double waypointX,
            double waypointY,
            double destinationX,
            double destinationY,
            double speed,
            String targetWord
    ) {
        this(startX, startY, waypointX, waypointY, destinationX, destinationY,
                speed, targetWord, false, null, EcoWarrior.PlantType.DEWPETAL);
    }

    /**
     * Konstruktor lengkap Destroyer (mendukung mode Reguler maupun Penyamar/Swapped).
     *
     * @param startX             koordinat X awal
     * @param startY             koordinat Y awal
     * @param waypointX          koordinat X titik belok antara
     * @param waypointY          koordinat Y titik belok antara
     * @param destinationX       koordinat X tujuan akhir
     * @param destinationY       koordinat Y tujuan akhir
     * @param speed              kecepatan gerak dasar dalam piksel per detik
     * @param targetWord         kata target tanpa spasi di atas kepala musuh
     * @param infiltrator        true jika bertipe penyamar (Swapped), false jika reguler
     * @param targetPlot         petak tanah tengah yang diincar penyamar (null jika reguler)
     * @param disguisedPlantType spesies tanaman Eco Warrior yang ditiru saat menyamar
     */
    public Destroyer(
            double startX,
            double startY,
            double waypointX,
            double waypointY,
            double destinationX,
            double destinationY,
            double speed,
            String targetWord,
            boolean infiltrator,
            SoilPlot targetPlot,
            EcoWarrior.PlantType disguisedPlantType
    ) {
        super(startX, startY, 18.0);
        this.waypointX = waypointX;
        this.waypointY = waypointY;
        this.waypointReached = false;
        this.destinationX = destinationX;
        this.destinationY = destinationY;
        this.speed = speed;
        this.targetWord = targetWord;
        this.targetedByWater = false;

        this.infiltrator = infiltrator;
        this.disguisedPlantType = disguisedPlantType;
        this.disguised = false;
        this.targetPlot = targetPlot;
        this.settledInPlot = false;
        this.detonateTimer = 0.0;
        this.exploded = false;
        this.frozen = false;
        this.colonySynced = false;
        this.colonySyncPhase = 0.0;

        // Acak fase gelombang awal; penyamar punya amplitudo lebih kecil agar tampak tenang
        this.wavePhase = Math.random() * Math.PI * 2.0;
        this.waveAmplitude = infiltrator ? 8.0 : 20.0;
        // Mulai timer api di 1,5 detik dengan jeda acak 4,2 - 6,5 detik
        this.fireTimer = 1.5;
        this.fireInterval = 4.2 + Math.random() * 2.3;
    }

    /**
     * Memperbarui gerakan Destroyer, hitung mundur ledakan penyamar, serta efek
     * pembekuan Akar Pelilit [3] dan gerak serempak Colony Sync [1].
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        // Abaikan pembaruan jika entitas sudah tidak aktif
        if (!active) {
            return;
        }

        // Jika Colony Sync aktif, majukan fase gerak serempak identik untuk seluruh penyamar
        if (colonySynced) {
            colonySyncPhase += dt * 11.0;
        }

        // Jika dibekukan oleh Jurus Akar Pelilit [3], gerak & hitung mundur ledakan berhenti sementara
        if (frozen) {
            recordMotion(0.0, 0.0, dt);
            return;
        }

        // Pisahkan perilaku gerak antara penyamar yang mengincar petak dan Destroyer reguler
        if (infiltrator && targetPlot != null) {
            updateInfiltrator(dt);
        } else {
            updateRegular(dt);
        }
    }

    /**
     * Memperbarui logika Destroyer penyamar: menyamar saat memasuki zona tengah,
     * bergerak menuju petak tanah incaran, lalu menghitung mundur hingga meledak.
     *
     * @param dt delta time dalam detik
     */
    private void updateInfiltrator(double dt) {
        // Aktifkan wujud kamuflase tanaman begitu melewati batas zona penyamaran
        if (!disguised && x >= CAMOUFLAGE_ZONE_MIN_X && y >= CAMOUFLAGE_ZONE_MIN_Y) {
            disguised = true;
        }

        if (!settledInPlot) {
            // Hitung vektor arah dan jarak menuju pusat petak tanah incaran
            double dx = targetPlot.getX() - x;
            double dy = targetPlot.getY() - y;
            double dist = Math.sqrt((dx * dx) + (dy * dy));

            if (dist <= 6.0) {
                // Sudah tiba di petak: kunci posisi di tengah dan pastikan status menyamar aktif
                x = targetPlot.getX();
                y = targetPlot.getY();
                settledInPlot = true;
                disguised = true;
                recordMotion(0.0, 0.0, dt);
            } else {
                // Bergerak 15% lebih cepat menuju petak agar segera membaur
                double step = Math.min(dist, speed * 1.15 * dt);
                double stepX = (dx / dist) * step;
                double stepY = (dy / dist) * step;
                x += stepX;
                y += stepY;
                recordMotion(stepX, stepY, dt);
            }
        } else {
            // Diam di dalam petak sambil mengakumulasi timer menuju ledakan
            recordMotion(0.0, 0.0, dt);
            detonateTimer += dt;
            if (detonateTimer >= Config.DISGUISE_DETONATE_SECONDS) {
                // Timer habis: tandai meledak, nonaktifkan musuh, dan kosongkan petak
                exploded = true;
                active = false;
                releasePlot();
            }
        }
    }

    /**
     * Memperbarui logika Destroyer reguler: menuju waypoint lalu ke Bunker Eco Warrior
     * dengan sedikit goyangan sinusoidal vertikal serta menambah timer penyalaan api.
     *
     * @param dt delta time dalam detik
     */
    private void updateRegular(double dt) {
        // Tentukan titik incaran: waypoint dahulu, baru tujuan akhir setelah waypoint tercapai
        double targetX = waypointReached ? destinationX : waypointX;
        double targetY = waypointReached ? destinationY : waypointY;

        double dx = targetX - x;
        double dy = targetY - y;
        double dist = Math.sqrt((dx * dx) + (dy * dy));

        // Beralih ke tujuan akhir saat jarak ke waypoint kurang dari 24 px
        if (!waypointReached && dist < 24.0) {
            waypointReached = true;
        }

        if (dist > 1.0) {
            // Tambahkan osilasi kosinus pada sumbu Y agar lintasan tidak lurus kaku
            wavePhase += dt * 2.4;
            double vx = (dx / dist) * speed;
            double vy = (dy / dist) * speed + Math.cos(wavePhase) * waveAmplitude;
            double stepX = vx * dt;
            double stepY = vy * dt;

            x += stepX;
            y += stepY;
            recordMotion(stepX, stepY, dt);

            // Batasi posisi Y agar musuh tetap berada di dalam area vertikal arena
            if (y < 95.0) {
                y = 95.0;
            } else if (y > 540.0) {
                y = 540.0;
            }
        } else {
            recordMotion(0.0, 0.0, dt);
        }

        // Tambah waktu akumulasi untuk memicu kemunculan titik api baru
        fireTimer += dt;
    }

    /**
     * Melepaskan klaim petak tanah yang sedang ditempati atau diincar penyamar ini.
     */
    public void releasePlot() {
        if (targetPlot != null) {
            targetPlot.release(this);
            targetPlot = null;
        }
    }

    /**
     * Mengecek apakah Destroyer reguler sudah siap menyalakan titik api baru.
     *
     * @return true jika aktif, tidak beku, bukan penyamar, tidak dibidik air, dan timer penuh
     */
    public boolean isReadyToIgnite() {
        return active && !frozen && !infiltrator && !targetedByWater && fireTimer >= fireInterval;
    }

    /**
     * Mengatur ulang timer penyalaan api setelah titik api baru diciptakan.
     */
    public void resetFireTimer() {
        this.fireTimer = 0.0;
    }

    /**
     * Mengecek apakah Destroyer ini bertipe penyamar (Swapped/infiltrator).
     *
     * @return true jika penyamar
     */
    public boolean isInfiltrator() {
        return this.infiltrator;
    }

    /**
     * Mengecek apakah wujud kamuflase tanaman penyamar sedang aktif.
     *
     * @return true jika sedang menyamar
     */
    public boolean isDisguised() {
        return this.disguised;
    }

    /**
     * Mengambil jenis spesies tanaman Eco Warrior yang ditiru oleh penyamar ini.
     *
     * @return enum PlantType yang ditiru
     */
    public EcoWarrior.PlantType getDisguisedPlantType() {
        return this.disguisedPlantType;
    }

    /**
     * Mengecek apakah penyamar berada dalam jendela peringatan sebelum meledak.
     *
     * @return true jika sisa waktu ledakan <= batas DISGUISE_WARNING_SECONDS
     */
    public boolean isAboutToExplode() {
        if (!settledInPlot || !active || frozen) {
            return false;
        }
        return (Config.DISGUISE_DETONATE_SECONDS - detonateTimer) <= Config.DISGUISE_WARNING_SECONDS;
    }

    /**
     * Mengecek apakah penyamar ini sudah meledak di dalam petak tanah.
     *
     * @return true jika sudah meledak
     */
    public boolean hasExploded() {
        return this.exploded;
    }

    /**
     * Mengatur status pembekuan akibat Jurus Akar Pelilit [3].
     *
     * @param frozen true untuk membekukan, false untuk membebaskan
     */
    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    /**
     * Mengecek apakah Destroyer sedang dibekukan.
     *
     * @return true jika sedang beku
     */
    public boolean isFrozen() {
        return this.frozen;
    }

    /**
     * Mengatur status efek Potion Colony Sync [1] beserta fase gerak bersama.
     *
     * @param synced      true jika efek gerak serempak diaktifkan
     * @param sharedPhase nilai fase bersama agar seluruh penyamar bergerak kompak
     */
    public void setColonySynced(boolean synced, double sharedPhase) {
        this.colonySynced = synced;
        if (synced) {
            this.colonySyncPhase = sharedPhase;
        }
    }

    /**
     * Mengecek apakah Destroyer sedang terpengaruh efek Colony Sync.
     *
     * @return true jika sedang bergerak serempak
     */
    public boolean isColonySynced() {
        return this.colonySynced;
    }

    /**
     * Mengambil nilai fase osilasi bersama untuk efek visual Colony Sync.
     *
     * @return fase Colony Sync dalam radian
     */
    public double getColonySyncPhase() {
        return this.colonySyncPhase;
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
