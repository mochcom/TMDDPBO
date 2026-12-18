/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : BossDestroyer.java
 * Deskripsi  : Package model merepresentasikan Boss Akhir pengendali seluruh
 *              robot Destroyer (Wave 6). Memiliki HP Bar (6 segmen / 6 kata
 *              panjang beruntun). Begitu Boss kalah, seluruh robot musuh musnah
 *              dan permainan langsung selesai (Victory).
 ***************************************************/

package model;

import util.Config;

/**
 * Entitas Boss Akhir ("Iron Overlord") yang muncul pada Wave 6.
 * Mengimplementasikan Targetable sehingga harus diserang menggunakan beberapa
 * kata panjang beruntun hingga HP-nya habis.
 */
public class BossDestroyer extends GameEntity implements Targetable {

    // Pengenal tipe target Boss pada sistem pengetikan dan penilaian
    public static final String TYPE = "BOSS";

    // Koordinat tujuan akhir pergerakan Boss (Bunker Eco Warrior)
    private final double destinationX;
    private final double destinationY;
    // Kecepatan langkah Boss dalam piksel per detik
    private final double speed;

    // Jumlah HP (segmen) tersisa dan batas HP maksimum Boss
    private int hp;
    private final int maxHp;
    // Penanda apakah Boss sedang dibekukan oleh Jurus Akar Pelilit [3]
    private boolean frozen;
    // Pengatur waktu akumulasi untuk interval memunculkan titik api
    private double summonTimer;

    // Atribut kontrak Targetable: kata target aktif & status sedang dibidik air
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
        // Radius tabrakan lebih besar (44 px) sesuai ukuran tubuh Boss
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
        // Hentikan seluruh pembaruan gerak dan timer jika Boss sudah nonaktif atau sedang beku
        if (!active || frozen) {
            recordMotion(0.0, 0.0, dt);
            return;
        }

        // Hitung vektor arah dan jarak Euclidean menuju Bunker Eco Warrior
        double dx = destinationX - x;
        double dy = destinationY - y;
        double dist = Math.sqrt((dx * dx) + (dy * dy));

        // Bergerak bertahap selama belum sangat dekat dengan titik tujuan (ambang 4 px)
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

        // Tambah waktu menuju kesempatan menyalakan api berikutnya
        summonTimer += dt;
    }

    /**
     * Mengurangi HP Boss sebesar nilai damage akibat tembakan air atau jurus area.
     * Jika HP habis (<= 0), Boss langsung dinonaktifkan.
     *
     * @param amount jumlah segmen HP yang dikurangi
     * @return true jika HP Boss mencapai 0 (Boss hancur -> Victory!)
     */
    public boolean takeDamage(int amount) {
        // Jaga agar HP tidak bernilai negatif
        hp = Math.max(0, hp - amount);
        if (hp <= 0) {
            active = false;
            return true;
        }
        return false;
    }

    /**
     * Mengecek apakah Boss sudah siap menyalakan titik api baru (setiap 5,5 detik).
     *
     * @return true jika Boss aktif, tidak beku, dan timer sudah mencapai batas
     */
    public boolean isReadyToIgnite() {
        return active && !frozen && summonTimer >= 5.5;
    }

    /**
     * Mengatur ulang timer penyalaan api setelah Boss memunculkan api.
     */
    public void resetSummonTimer() {
        this.summonTimer = 0.0;
    }

    /**
     * Mengambil jumlah HP Boss yang tersisa saat ini.
     *
     * @return sisa segmen HP Boss
     */
    public int getHp() {
        return this.hp;
    }

    /**
     * Mengambil batas HP maksimum Boss.
     *
     * @return jumlah segmen HP maksimum
     */
    public int getMaxHp() {
        return this.maxHp;
    }

    /**
     * Mengatur status pembekuan Boss (efek Jurus Akar Pelilit [3]).
     *
     * @param frozen true untuk membekukan Boss, false untuk mencairkan
     */
    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    /**
     * Mengecek apakah Boss sedang dalam kondisi dibekukan.
     *
     * @return true jika Boss sedang beku
     */
    public boolean isFrozen() {
        return this.frozen;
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
