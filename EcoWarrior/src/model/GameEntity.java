/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : GameEntity.java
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
        // Menghadap ke depan (bawah layar)
        FRONT,
        // Menghadap ke belakang (atas layar)
        BACK,
        // Menghadap ke sisi kiri layar
        LEFT,
        // Menghadap ke sisi kanan layar
        RIGHT
    }

    // Koordinat pusat entitas pada kanvas arena (satuan piksel)
    protected double x;
    protected double y;
    // Jari-jari entitas untuk perhitungan jarak & deteksi tabrakan lingkaran
    protected double radius;
    // Status keaktifan entitas; jika false akan dibersihkan pada akhir frame
    protected boolean active;

    // Fase siklus animasi langkah kaki (radian) yang diacak saat lahir
    protected double walkPhase;
    // Penanda apakah entitas sedang berpindah posisi pada frame ini
    protected boolean moving;
    // Penanda cepat apakah arah gerak horizontal terakhir menghadap ke kiri
    protected boolean facingLeft;
    // Arah hadap 4 penjuru aktif untuk pemilihan sprite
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
        // Acak fase awal agar animasi berjalan banyak entitas tidak seragam kaku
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
        // Hitung besar perpindahan (jarak Euclidean) pada frame ini
        double moved = Math.sqrt((stepX * stepX) + (stepY * stepY));
        // Abaikan pergeseran sangat kecil (<= 0,15 px) agar animasi tidak bergetar saat diam
        if (moved > 0.15) {
            this.moving = true;
            // Majukan fase langkah mengikuti kombinasi waktu minimum dan jarak tempuh
            this.walkPhase += Math.max(dt * 8.0, moved * 0.22);
            // Tentukan arah hadap berdasarkan sumbu perpindahan yang paling dominan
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
     *
     * @param other entitas pembanding
     * @return jarak dalam satuan piksel
     */
    public double distanceTo(GameEntity other) {
        return distanceTo(other.x, other.y);
    }

    /**
     * Menghitung jarak Euclidean secara matematis antara pusat entitas ini dan titik (tx, ty):
     * d = sqrt((tx - x)^2 + (ty - y)^2).
     *
     * @param tx koordinat X titik tujuan
     * @param ty koordinat Y titik tujuan
     * @return jarak dalam satuan piksel
     */
    public double distanceTo(double tx, double ty) {
        double dx = tx - this.x;
        double dy = ty - this.y;
        return Math.sqrt((dx * dx) + (dy * dy));
    }

    /**
     * Mengecek tabrakan berbasis lingkaran (circle-to-circle collision) dengan entitas lain.
     *
     * @param other entitas yang diuji tabrakannya
     * @return true jika jarak kedua pusat lebih kecil atau sama dengan jumlah jari-jarinya
     */
    public boolean collidesWith(GameEntity other) {
        return distanceTo(other) <= (this.radius + other.radius);
    }

    /**
     * Mengambil koordinat X pusat entitas.
     *
     * @return koordinat X dalam piksel
     */
    public double getX() {
        return this.x;
    }

    /**
     * Mengambil koordinat Y pusat entitas.
     *
     * @return koordinat Y dalam piksel
     */
    public double getY() {
        return this.y;
    }

    /**
     * Mengatur koordinat pusat entitas secara langsung.
     *
     * @param x koordinat X baru dalam piksel
     * @param y koordinat Y baru dalam piksel
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Mengambil jari-jari lingkaran entitas untuk kebutuhan tabrakan dan ukuran visual.
     *
     * @return jari-jari dalam piksel
     */
    public double getRadius() {
        return this.radius;
    }

    /**
     * Mengecek apakah entitas masih aktif di arena.
     *
     * @return true jika aktif, false jika siap dihapus
     */
    public boolean isActive() {
        return this.active;
    }

    /**
     * Mengubah status keaktifan entitas.
     *
     * @param active status aktif baru
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Mengambil nilai fase animasi berjalan saat ini.
     *
     * @return fase langkah dalam radian
     */
    public double getWalkPhase() {
        return this.walkPhase;
    }

    /**
     * Mengecek apakah entitas sedang bergerak pada frame terakhir.
     *
     * @return true jika sedang bergerak
     */
    public boolean isMoving() {
        return this.moving;
    }

    /**
     * Mengecek apakah entitas terakhir bergerak menghadap ke kiri.
     *
     * @return true jika menghadap kiri
     */
    public boolean isFacingLeft() {
        return this.facingLeft;
    }

    /**
     * Mengambil arah hadap 4 penjuru entitas saat ini.
     *
     * @return enum Facing (FRONT, BACK, LEFT, atau RIGHT)
     */
    public Facing getFacing() {
        return this.facing;
    }
}
