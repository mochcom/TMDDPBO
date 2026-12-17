/***************************************************
 * Filename   : ScoreOrb.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package model merepresentasikan butiran poin (ScoreOrb) yang
 *              jatuh di posisi bekas Destroyer kalah atau Fire padam, untuk
 *              dipungut oleh pasukan Eco Warrior yang bergerak bebas di arena.
 ***************************************************/

package model;

/**
 * Entitas butiran poin bekas musuh/api yang jatuh di medan tempur.
 * Pasukan Eco Warrior terdekat akan berlari memungut orb ini untuk memasukkan
 * poin achievement (dan kelak Koin di Fase 4B) ke skor pemain.
 */
public class ScoreOrb extends GameEntity {

    // Pengenal tipe visual untuk snapshot render
    public static final String TYPE = "SCORE_ORB";

    // Nilai poin achievement & koin yang terkandung di dalam orb ini
    private final int points;
    private final int coins;
    // Asal jatuhnya orb ("DESTROYER" atau "FIRE") untuk variasi warna visual
    private final String sourceType;
    // Fase animasi mengambang & berkilau
    private double pulsePhase;

    /**
     * Konstruktor ScoreOrb.
     *
     * @param x          koordinat X titik jatuhnya orb
     * @param y          koordinat Y titik jatuhnya orb
     * @param points     nilai poin achievement yang didapat saat dipungut
     * @param coins      nilai koin yang didapat saat dipungut
     * @param sourceType asal target ("DESTROYER" atau "FIRE")
     */
    public ScoreOrb(double x, double y, int points, int coins, String sourceType) {
        super(x, y, 11.0);
        this.points = points;
        this.coins = coins;
        this.sourceType = sourceType;
        this.pulsePhase = Math.random() * Math.PI * 2.0;
    }

    /**
     * Memperbarui fase animasi mengambang & kilau pada setiap frame.
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (!active) {
            return;
        }
        pulsePhase += dt * 5.5;
    }

    /**
     * Mengambil nilai poin achievement dari orb ini.
     *
     * @return jumlah poin
     */
    public int getPoints() {
        return this.points;
    }

    /**
     * Mengambil nilai koin dari orb ini.
     *
     * @return jumlah koin
     */
    public int getCoins() {
        return this.coins;
    }

    /**
     * Mengambil tipe asal target ("DESTROYER" atau "FIRE").
     *
     * @return tipe asal orb
     */
    public String getSourceType() {
        return this.sourceType;
    }

    /**
     * Mengambil fase animasi kilau orb untuk kebutuhan rendering di GameView.
     *
     * @return fase animasi
     */
    public double getPulsePhase() {
        return this.pulsePhase;
    }
}
