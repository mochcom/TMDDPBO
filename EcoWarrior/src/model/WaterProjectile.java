/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : WaterProjectile.java
 * Deskripsi  : Package model merepresentasikan proyektil semprotan/bom air
 *              yang ditembakkan Eco Warrior terdekat mengejar target terkunci.
 ***************************************************/

package model;

/**
 * Proyektil air yang meluncur mengejar (homing) target Destroyer, FireEntity,
 * BossDestroyer, maupun EcoWarrior setelah pemain mengetikkan kata target dengan benar.
 */
public class WaterProjectile extends GameEntity {

    // Referensi target yang sedang dikejar peluru air ini
    private final Targetable target;
    // Kecepatan gerak proyektil air (piksel per detik, mendapat boost dari achievement lama)
    private final double speed;
    // Penanda apakah peluru telah mengenai targetnya
    private boolean hitTarget;

    /**
     * Konstruktor WaterProjectile.
     *
     * @param startX koordinat X awal (posisi Eco Warrior penembak)
     * @param startY koordinat Y awal
     * @param target entitas target (Destroyer, FireEntity, BossDestroyer, atau EcoWarrior) yang dibidik
     * @param speed  kecepatan proyektil air dalam piksel per detik
     */
    public WaterProjectile(double startX, double startY, Targetable target, double speed) {
        super(startX, startY, 10.0);
        this.target = target;
        this.speed = speed;
        this.hitTarget = false;
    }

    /**
     * Menggerakkan proyektil air menuju posisi terbaru target hingga bertumbukan.
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (!active) {
            return;
        }

        // Jika target sudah lenyap lebih dulu (misal sempat mencapai bunker), nonaktifkan peluru
        if (target == null || !target.isActive()) {
            this.active = false;
            return;
        }

        // Hitung vektor arah, jarak Euclidean (Math.hypot), dan panjang langkah frame ini
        double dx = target.getX() - x;
        double dy = target.getY() - y;
        double dist = Math.hypot(dx, dy);
        double step = speed * dt;

        // Jika langkah frame ini sudah menyentuh area target, catat tumbukan berhasil
        if (dist <= step + target.getRadius()) {
            this.x = target.getX();
            this.y = target.getY();
            this.hitTarget = true;
            this.active = false;
        } else {
            // Normalisasi vektor arah (dx/dist, dy/dist) lalu maju sebesar step
            this.x += (dx / dist) * step;
            this.y += (dy / dist) * step;
        }
    }

    /**
     * Mengambil entitas target yang dituju proyektil ini.
     *
     * @return objek Targetable tujuan
     */
    public Targetable getTarget() {
        return this.target;
    }

    /**
     * Mengecek apakah proyektil air telah mengenai targetnya.
     *
     * @return true jika berhasil mengenai target
     */
    public boolean hasHitTarget() {
        return this.hitTarget;
    }
}
