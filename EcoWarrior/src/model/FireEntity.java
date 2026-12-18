/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : FireEntity.java
 * Deskripsi  : Package model merepresentasikan titik api (Fire) yang dihasilkan
 *              Destroyer saat membakar lahan. Dipetakan langsung ke kolom 'fire'
 *              pada tabel tachievement di database MySQL.
 ***************************************************/

package model;

/**
 * Entitas titik api (FireEntity) yang menyala di hutan dan harus dipadamkan
 * oleh tembakan air Eco Warrior. Mengimplementasikan Targetable agar dapat
 * dipadamkan melalui ketikan keyboard A-Z.
 */
public class FireEntity extends GameEntity implements Targetable {

    // Pengenal tipe target untuk pemetaan skor & kolom 'fire' di database
    public static final String TYPE = "FIRE";

    // Kata target tanpa spasi di atas titik api
    private String targetWord;
    // Status sedang dibidik peluru air
    private boolean targetedByWater;
    // Fase animasi lidah api yang berkedip
    private double flickerPhase;

    /**
     * Konstruktor FireEntity.
     *
     * @param x          koordinat X titik api
     * @param y          koordinat Y titik api
     * @param targetWord kata target singkat tanpa spasi
     */
    public FireEntity(double x, double y, String targetWord) {
        super(x, y, 17.0);
        this.targetWord = targetWord;
        this.targetedByWater = false;
        // Acak fase awal (0..2*PI) agar kedipan beberapa titik api tidak seragam
        this.flickerPhase = Math.random() * Math.PI * 2.0;
    }

    /**
     * Memperbarui fase animasi kedipan nyala api pada setiap frame.
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (!active) {
            return;
        }
        // Majukan fase kedipan (8,5 rad/detik) untuk animasi lidah api yang dinamis
        flickerPhase += dt * 8.5;
    }

    /**
     * Mengambil nilai fase kedipan untuk membantu animasi lidah api pada GameView.
     *
     * @return nilai fase animasi
     */
    public double getFlickerPhase() {
        return this.flickerPhase;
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
