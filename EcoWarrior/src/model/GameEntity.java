/***************************************************
 * Filename   : GameEntity.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package model (Abstract Class) sebagai kelas induk seluruh
 *              entitas di arena permainan Eco Warrior, dilengkapi pelacakan
 *              siklus animasi berjalan (walkPhase, moving, facingLeft) dan
 *              perhitungan jarak Euclidean secara matematis.
 ***************************************************/

package model;

/**
 * Kelas abstrak induk bagi seluruh entitas dalam arena Eco Warrior.
 * Menyediakan atribut posisi, radius tabrakan, status aktif, serta pelacakan
 * animasi berjalan (walkPhase, moving, facingLeft) yang diwarisi seluruh karakter.
 */
public abstract class GameEntity {

    /**
     * Arah hadap 4 penjuru untuk memilih aset gambar sprite (depan, belakang, kiri, kanan).
     */
    public enum Facing {
        FRONT,
        BACK,
        LEFT,
        RIGHT
    }

    // Koordinat pusat entitas pada kanvas arena (satuan piksel)
    protected double x;
    protected double y;
    // Jari-jari entitas untuk perhitungan jarak & deteksi tabrakan lingkaran
    protected double radius;
    // Status keaktifan entitas; jika false akan dibersihkan pada akhir frame
    protected boolean active;

    // Status animasi berjalan & arah hadap 4 penjuru
    protected double walkPhase;
    protected boolean moving;
    protected boolean facingLeft;
    protected Facing facing;

    /**
     * Konstruktor induk untuk menginisialisasi posisi, ukuran, dan fase jalan awal.
     *
     * @param x      koordinat X awal
     * @param y      koordinat Y awal
     * @param radius jari-jari lingkaran entitas
     */
    public GameEntity(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.active = true;
        this.walkPhase = Math.random() * Math.PI * 2.0;
        this.moving = false;
        this.facingLeft = false;
        this.facing = Facing.FRONT;
    }

    /**
     * Metode abstrak untuk memperbarui keadaan entitas pada setiap frame game loop.
     *
     * @param dt selisih waktu (delta time) sejak frame sebelumnya dalam detik
     */
    public abstract void update(double dt);

    /**
     * Mencatat perpindahan entitas pada frame ini untuk menggerakkan siklus animasi
     * berjalan (walkPhase) serta memperbarui arah hadap 4 penjuru (FRONT/BACK/LEFT/RIGHT).
     *
     * @param stepX perpindahan horizontal pada frame ini (piksel)
     * @param stepY perpindahan vertikal pada frame ini (piksel)
     * @param dt    delta time dalam detik
     */
    protected void recordMotion(double stepX, double stepY, double dt) {
        double moved = Math.sqrt((stepX * stepX) + (stepY * stepY));
        if (moved > 0.15) {
            this.moving = true;
            this.walkPhase += Math.max(dt * 8.0, moved * 0.22);
            if (Math.abs(stepX) >= Math.abs(stepY)) {
                this.facing = (stepX < 0.0) ? Facing.LEFT : Facing.RIGHT;
                this.facingLeft = (stepX < 0.0);
            } else {
                this.facing = (stepY < 0.0) ? Facing.BACK : Facing.FRONT;
            }
        } else {
            this.moving = false;
            // Saat berhenti tenang (misal duduk di petak tanah), hadapkan ke depan agar mudah dibaca
            this.facing = Facing.FRONT;
        }
    }

    /**
     * Menghitung jarak Euclidean secara matematis antara pusat entitas ini dan entitas lain:
     * d = sqrt((x2 - x1)^2 + (y2 - y1)^2).
     */
    public double distanceTo(GameEntity other) {
        return distanceTo(other.x, other.y);
    }

    /**
     * Menghitung jarak Euclidean secara matematis antara pusat entitas ini dan titik (tx, ty):
     * d = sqrt((tx - x)^2 + (ty - y)^2).
     */
    public double distanceTo(double tx, double ty) {
        double dx = tx - this.x;
        double dy = ty - this.y;
        return Math.sqrt((dx * dx) + (dy * dy));
    }

    public boolean collidesWith(GameEntity other) {
        return distanceTo(other) <= (this.radius + other.radius);
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getRadius() {
        return this.radius;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getWalkPhase() {
        return this.walkPhase;
    }

    public boolean isMoving() {
        return this.moving;
    }

    public boolean isFacingLeft() {
        return this.facingLeft;
    }

    public Facing getFacing() {
        return this.facing;
    }
}
