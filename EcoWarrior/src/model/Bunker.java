/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : Bunker.java
 * Deskripsi  : Package model merepresentasikan Bunker Eco Warrior (kanan bawah)
 *              dan Bunker Destroyer (kiri atas) beserta HP dan timer auto-spawn.
 ***************************************************/

package model;

/**
 * Entitas Bunker yang bertugas melahirkan pion secara otomatis (auto-spawn).
 * Bunker Eco Warrior juga memiliki nyawa (HP) sebagai kondisi dasar Game Over.
 */
public class Bunker extends GameEntity {

    /**
     * Pihak pemilik bunker (kubu Eco Warrior atau kubu Destroyer).
     */
    public enum Side {
        // Bunker milik pemain (Eco Warrior) di sudut kanan bawah arena
        ECO_WARRIOR,
        // Bunker milik musuh (Destroyer) di sudut kiri atas arena
        DESTROYER
    }

    // Kubu pemilik bunker
    private final Side side;
    // Nyawa bunker saat ini dan batas maksimumnya
    private int hp;
    private final int maxHp;
    // Jeda waktu antar auto-spawn (detik) dan pencatat waktu berjalan
    private double spawnCooldown;
    private double spawnTimer;

    /**
     * Konstruktor Bunker.
     *
     * @param side          kubu pemilik bunker (ECO_WARRIOR / DESTROYER)
     * @param x             koordinat X bunker
     * @param y             koordinat Y bunker
     * @param radius        jari-jari visual & tabrakan bunker
     * @param maxHp         nilai HP maksimum bunker
     * @param spawnCooldown jeda waktu antar auto-spawn dalam detik
     */
    public Bunker(Side side, double x, double y, double radius, int maxHp, double spawnCooldown) {
        super(x, y, radius);
        this.side = side;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.spawnCooldown = spawnCooldown;
        this.spawnTimer = 0.0;
    }

    /**
     * Menambah pencatat waktu auto-spawn pada setiap tick game loop.
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (!active) {
            return;
        }
        spawnTimer += dt;
    }

    /**
     * Mengecek apakah bunker sudah siap melahirkan pion baru.
     *
     * @return true jika waktu tunggu auto-spawn telah tercapai
     */
    public boolean isReadyToSpawn() {
        return active && spawnTimer >= spawnCooldown;
    }

    /**
     * Mengatur ulang timer auto-spawn setelah satu pion dilahirkan.
     */
    public void resetSpawnTimer() {
        this.spawnTimer = 0.0;
    }

    /**
     * Mengurangi HP bunker akibat serangan musuh atau kebakaran hebat.
     * HP dijaga tidak turun di bawah 0.
     *
     * @param amount besar damage yang diterima
     */
    public void takeDamage(int amount) {
        // Abaikan nilai damage nol atau negatif
        if (amount <= 0) {
            return;
        }
        // Kurangi HP dan tahan di batas minimum 0
        this.hp = Math.max(0, this.hp - amount);
    }

    /**
     * Memulihkan HP bunker (misalnya dari efek penyuburan tumbuhan/Jurus Hujan).
     * HP dijaga tidak melebihi batas maxHp.
     *
     * @param amount besar pemulihan HP
     */
    public void heal(int amount) {
        // Abaikan nilai pemulihan nol atau negatif
        if (amount <= 0) {
            return;
        }
        // Tambah HP dan tahan di batas maksimum maxHp
        this.hp = Math.min(this.maxHp, this.hp + amount);
    }

    /**
     * Mengecek apakah bunker telah hancur (HP habis).
     *
     * @return true jika hp <= 0
     */
    public boolean isDestroyed() {
        return this.hp <= 0;
    }

    /**
     * Mengambil kubu pemilik bunker.
     *
     * @return Side bunker
     */
    public Side getSide() {
        return this.side;
    }

    /**
     * Mengambil HP bunker saat ini.
     *
     * @return HP saat ini
     */
    public int getHp() {
        return this.hp;
    }

    /**
     * Mengambil batas HP maksimum bunker.
     *
     * @return HP maksimum
     */
    public int getMaxHp() {
        return this.maxHp;
    }

    /**
     * Mengubah jeda waktu auto-spawn (digunakan untuk mempercepat laju spawn seiring naiknya gelombang).
     *
     * @param spawnCooldown jeda baru dalam detik
     */
    public void setSpawnCooldown(double spawnCooldown) {
        this.spawnCooldown = spawnCooldown;
    }
}
