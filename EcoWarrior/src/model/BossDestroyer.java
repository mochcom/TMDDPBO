/***************************************************
 * Filename   : BossDestroyer.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package model merepresentasikan Boss Akhir pengendali seluruh
 *              robot Destroyer (Wave 4). Memiliki HP Bar (5 segmen / 5 kata
 *              panjang beruntun). Begitu Boss kalah, seluruh robot musuh musnah
 *              dan permainan langsung selesai (Victory).
 ***************************************************/

package model;

import util.Config;

/**
 * Entitas Boss Akhir ("Iron Overlord") yang muncul pada Wave 4.
 * Mengimplementasikan Targetable sehingga harus diserang menggunakan beberapa
 * kata panjang beruntun hingga HP-nya habis.
 */
public class BossDestroyer extends GameEntity implements Targetable {

    public static final String TYPE = "BOSS";

    private final double destinationX;
    private final double destinationY;
    private final double speed;

    private int hp;
    private final int maxHp;
    private boolean frozen;
    private double summonTimer;

    private String targetWord;
    private boolean targetedByWater;

    /**
     * Konstruktor BossDestroyer.
     *
     * @param startX       koordinat X awal (dekat Bunker Destroyer atas kiri)
     * @param startY       koordinat Y awal
     * @param destinationX koordinat X tujuan (Bunker Eco Warrior bawah kanan)
     * @param destinationY koordinat Y tujuan
     * @param initialWord  kata panjang pertama di atas kepala Boss
     */
    public BossDestroyer(
            double startX,
            double startY,
            double destinationX,
            double destinationY,
            String initialWord
    ) {
        super(startX, startY, 44.0);
        this.destinationX = destinationX;
        this.destinationY = destinationY;
        this.speed = 20.0; // Melangkah berat & lambat namun mematikan
        this.maxHp = Config.BOSS_MAX_HP;
        this.hp = this.maxHp;
        this.frozen = false;
        this.summonTimer = 0.0;
        this.targetWord = initialWord;
        this.targetedByWater = false;
    }

    /**
     * Menggerakkan Boss Akhir perlahan menuju Bunker Eco Warrior (berhenti jika
     * terikat oleh Jurus Akar Pelilit [3]).
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (!active || frozen) {
            recordMotion(0.0, 0.0, dt);
            return;
        }

        double dx = destinationX - x;
        double dy = destinationY - y;
        double dist = Math.sqrt((dx * dx) + (dy * dy));

        if (dist > 4.0) {
            double step = Math.min(dist, speed * dt);
            double stepX = (dx / dist) * step;
            double stepY = (dy / dist) * step;
            x += stepX;
            y += stepY;
            recordMotion(stepX, stepY, dt);
        } else {
            recordMotion(0.0, 0.0, dt);
        }

        summonTimer += dt;
    }

    /**
     * Mengurangi 1 segmen HP Boss akibat tembakan air atau jurus area.
     *
     * @return true jika HP Boss mencapai 0 (Boss hancur -> Victory!)
     */
    public boolean takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
        if (hp <= 0) {
            active = false;
            return true;
        }
        return false;
    }

    public boolean isReadyToIgnite() {
        return active && !frozen && summonTimer >= 5.5;
    }

    public void resetSummonTimer() {
        this.summonTimer = 0.0;
    }

    public int getHp() {
        return this.hp;
    }

    public int getMaxHp() {
        return this.maxHp;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public boolean isFrozen() {
        return this.frozen;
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
