/***************************************************
 * Filename   : SoilPlot.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package model merepresentasikan satu petak tanah kosong di zona
 *              tengah arena yang dapat ditempati oleh pasukan tanaman (EcoWarrior)
 *              maupun robot penyamar (Destroyer infiltrator).
 ***************************************************/

package model;

/**
 * Entitas petak tanah kosong di tengah arena Solarpunk.
 * Menjadi titik rebutan strategis antara Eco Warrior asli dan Destroyer penyamar
 * (yang dapat meledak jika dibiarkan terlalu lama menempati petak ini).
 */
public class SoilPlot extends GameEntity {

    // Referensi entitas (EcoWarrior atau Destroyer penyamar) yang sedang menempati petak
    private GameEntity occupant;

    /**
     * Konstruktor SoilPlot.
     *
     * @param x koordinat X pusat petak tanah
     * @param y koordinat Y pusat petak tanah
     */
    public SoilPlot(double x, double y) {
        // Radius lebih ringkas (21 px) agar 12 petak tanah rapat tertata rapi di tengah
        super(x, y, 21.0);
        this.occupant = null;
    }

    /**
     * Memastikan status petak tetap bersih jika penghuninya sudah tidak aktif lagi.
     *
     * @param dt delta time dalam detik
     */
    @Override
    public void update(double dt) {
        if (occupant != null && !occupant.isActive()) {
            occupant = null;
        }
    }

    /**
     * Mengecek apakah petak tanah sedang kosong dan siap ditempati.
     *
     * @return true jika kosong
     */
    public boolean isEmpty() {
        return occupant == null || !occupant.isActive();
    }

    /**
     * Mengklaim petak tanah ini untuk suatu entitas jika sedang kosong.
     *
     * @param entity EcoWarrior atau Destroyer penyamar yang akan menempati petak
     * @return true jika berhasil diklaim; false jika sudah terisi
     */
    public boolean claim(GameEntity entity) {
        if (isEmpty() && entity != null && entity.isActive()) {
            this.occupant = entity;
            return true;
        }
        return false;
    }

    /**
     * Melepaskan petak tanah jika sedang ditempati oleh entitas tertentu.
     *
     * @param entity entitas yang meninggalkan petak
     */
    public void release(GameEntity entity) {
        if (this.occupant == entity) {
            this.occupant = null;
        }
    }

    /**
     * Mengambil referensi penghuni petak saat ini.
     *
     * @return entitas penghuni atau null jika kosong
     */
    public GameEntity getOccupant() {
        return isEmpty() ? null : occupant;
    }
}
