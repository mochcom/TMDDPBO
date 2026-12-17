/***************************************************
 * Filename   : Destroyer.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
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

    public static final String TYPE = "DESTROYER";

    private static final double CAMOUFLAGE_ZONE_MIN_X = 245.0;
    private static final double CAMOUFLAGE_ZONE_MIN_Y = 120.0;

    private final double waypointX;
    private final double waypointY;
    private boolean waypointReached;
    private final double destinationX;
    private final double destinationY;

    // Atribut Penyamaran (Swapped) meniru salah satu dari 3 spesies tanaman EcoWarrior
    private final boolean infiltrator;
    private final EcoWarrior.PlantType disguisedPlantType;
    private boolean disguised;
    private SoilPlot targetPlot;
    private boolean settledInPlot;
    private double detonateTimer;
    private boolean exploded;

    // Status efek jurus: beku oleh Akar Pelilit [3] & gerak serempak Colony Sync [1]
    private boolean frozen;
    private boolean colonySynced;
    private double colonySyncPhase;

    private final double speed;
    private double wavePhase;
    private final double waveAmplitude;
    private double fireTimer;
    private final double fireInterval;

    private String targetWord;
    private boolean targetedByWater;

    /**
     * Konstruktor Destroyer Reguler (non-penyamar).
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

        this.wavePhase = Math.random() * Math.PI * 2.0;
        this.waveAmplitude = infiltrator ? 8.0 : 20.0;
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

        if (infiltrator && targetPlot != null) {
            updateInfiltrator(dt);
        } else {
            updateRegular(dt);
        }
    }

    private void updateInfiltrator(double dt) {
        if (!disguised && x >= CAMOUFLAGE_ZONE_MIN_X && y >= CAMOUFLAGE_ZONE_MIN_Y) {
            disguised = true;
        }

        if (!settledInPlot) {
            double dx = targetPlot.getX() - x;
            double dy = targetPlot.getY() - y;
            double dist = Math.sqrt((dx * dx) + (dy * dy));

            if (dist <= 6.0) {
                x = targetPlot.getX();
                y = targetPlot.getY();
                settledInPlot = true;
                disguised = true;
                recordMotion(0.0, 0.0, dt);
            } else {
                double step = Math.min(dist, speed * 1.15 * dt);
                double stepX = (dx / dist) * step;
                double stepY = (dy / dist) * step;
                x += stepX;
                y += stepY;
                recordMotion(stepX, stepY, dt);
            }
        } else {
            recordMotion(0.0, 0.0, dt);
            detonateTimer += dt;
            if (detonateTimer >= Config.DISGUISE_DETONATE_SECONDS) {
                exploded = true;
                active = false;
                releasePlot();
            }
        }
    }

    private void updateRegular(double dt) {
        double targetX = waypointReached ? destinationX : waypointX;
        double targetY = waypointReached ? destinationY : waypointY;

        double dx = targetX - x;
        double dy = targetY - y;
        double dist = Math.sqrt((dx * dx) + (dy * dy));

        if (!waypointReached && dist < 24.0) {
            waypointReached = true;
        }

        if (dist > 1.0) {
            wavePhase += dt * 2.4;
            double vx = (dx / dist) * speed;
            double vy = (dy / dist) * speed + Math.cos(wavePhase) * waveAmplitude;
            double stepX = vx * dt;
            double stepY = vy * dt;

            x += stepX;
            y += stepY;
            recordMotion(stepX, stepY, dt);

            if (y < 95.0) {
                y = 95.0;
            } else if (y > 540.0) {
                y = 540.0;
            }
        } else {
            recordMotion(0.0, 0.0, dt);
        }

        fireTimer += dt;
    }

    public void releasePlot() {
        if (targetPlot != null) {
            targetPlot.release(this);
            targetPlot = null;
        }
    }

    public boolean isReadyToIgnite() {
        return active && !frozen && !infiltrator && !targetedByWater && fireTimer >= fireInterval;
    }

    public void resetFireTimer() {
        this.fireTimer = 0.0;
    }

    public boolean isInfiltrator() {
        return this.infiltrator;
    }

    public boolean isDisguised() {
        return this.disguised;
    }

    public EcoWarrior.PlantType getDisguisedPlantType() {
        return this.disguisedPlantType;
    }

    public boolean isAboutToExplode() {
        if (!settledInPlot || !active || frozen) {
            return false;
        }
        return (Config.DISGUISE_DETONATE_SECONDS - detonateTimer) <= Config.DISGUISE_WARNING_SECONDS;
    }

    public boolean hasExploded() {
        return this.exploded;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public boolean isFrozen() {
        return this.frozen;
    }

    public void setColonySynced(boolean synced, double sharedPhase) {
        this.colonySynced = synced;
        if (synced) {
            this.colonySyncPhase = sharedPhase;
        }
    }

    public boolean isColonySynced() {
        return this.colonySynced;
    }

    public double getColonySyncPhase() {
        return this.colonySyncPhase;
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
