/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : AchievementModel.java
 * Deskripsi  : Package model (POJO/Entity) untuk menampung satu baris data
 *              dari tabel tachievement (username, destroyer, fire, achievement).
 ***************************************************/

package model;

/**
 * Merepresentasikan data pencapaian (achievement) seorang pemain Eco Warrior.
 * Setiap atribut dipetakan langsung ke kolom pada tabel MySQL 'tachievement'.
 */
public class AchievementModel {

    // Identitas unik pemain (Primary Key di tabel tachievement)
    private String username;
    // Total akumulasi Destroyer yang berhasil dilumpuhkan
    private int destroyer;
    // Total akumulasi titik api (Fire) yang berhasil dipadamkan
    private int fire;
    // Total akumulasi skor achievement pemain
    private int achievement;

    /**
     * Konstruktor default (kosong) untuk inisialisasi objek awal.
     */
    public AchievementModel() {
        this.username = "";
        this.destroyer = 0;
        this.fire = 0;
        this.achievement = 0;
    }

    /**
     * Konstruktor berparameter untuk langsung mengisi seluruh atribut pemain.
     *
     * @param username    nama unik pemain
     * @param destroyer   akumulasi destroyer yang dilumpuhkan
     * @param fire        akumulasi titik api yang dipadamkan
     * @param achievement akumulasi skor achievement
     */
    public AchievementModel(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    /**
     * Mengambil username pemain.
     *
     * @return username pemain
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Mengatur username pemain.
     *
     * @param username username baru
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengambil jumlah akumulasi destroyer yang berhasil dilumpuhkan.
     *
     * @return jumlah destroyer
     */
    public int getDestroyer() {
        return this.destroyer;
    }

    /**
     * Mengatur jumlah akumulasi destroyer.
     *
     * @param destroyer jumlah destroyer baru
     */
    public void setDestroyer(int destroyer) {
        this.destroyer = destroyer;
    }

    /**
     * Mengambil jumlah akumulasi titik api (fire) yang berhasil dipadamkan.
     *
     * @return jumlah fire
     */
    public int getFire() {
        return this.fire;
    }

    /**
     * Mengatur jumlah akumulasi titik api (fire).
     *
     * @param fire jumlah fire baru
     */
    public void setFire(int fire) {
        this.fire = fire;
    }

    /**
     * Mengambil total skor achievement pemain.
     *
     * @return skor achievement
     */
    public int getAchievement() {
        return this.achievement;
    }

    /**
     * Mengatur total skor achievement pemain.
     *
     * @param achievement skor achievement baru
     */
    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }
}
