/***************************************************
 * Filename   : Targetable.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package model (Interface) kontrak bagi seluruh entitas yang
 *              dapat dibidik lewat ketikan keyboard dan ditembak proyektil air.
 ***************************************************/

package model;

/**
 * Kontrak perilaku untuk entitas yang menampilkan kata target di atas kepalanya
 * dan dapat dikunci oleh ketikan huruf A-Z (Destroyer, FireEntity, dan ke depannya
 * Boss Akhir serta unit penyamar pada Fase 4).
 */
public interface Targetable {

    /**
     * Mengambil kata target tanpa spasi yang ditampilkan di atas entitas.
     *
     * @return kata target huruf kecil
     */
    String getTargetWord();

    /**
     * Mengatur kata target baru pada entitas.
     *
     * @param word kata target baru
     */
    void setTargetWord(String word);

    /**
     * Mengecek apakah proyektil air sedang meluncur menuju target ini.
     * Jika true, target tidak dapat diketik ulang agar tidak terjadi tembakan ganda.
     *
     * @return true jika sedang dibidik peluru air
     */
    boolean isTargetedByWater();

    /**
     * Menandai bahwa target ini sedang dibidik oleh proyektil air.
     *
     * @param targeted status sedang dibidik
     */
    void setTargetedByWater(boolean targeted);

    /**
     * Mengecek apakah target masih aktif di arena.
     *
     * @return true jika aktif
     */
    boolean isActive();

    /**
     * Mengubah status keaktifan target.
     *
     * @param active status baru
     */
    void setActive(boolean active);

    /**
     * Mengambil koordinat X pusat target.
     *
     * @return koordinat X
     */
    double getX();

    /**
     * Mengambil koordinat Y pusat target.
     *
     * @return koordinat Y
     */
    double getY();

    /**
     * Mengambil jari-jari area tabrakan target.
     *
     * @return jari-jari target
     */
    double getRadius();

    /**
     * Mengembalikan pengenal tipe target (misalnya "DESTROYER" atau "FIRE")
     * untuk penentuan penambahan skor dan pemetaan kolom database.
     *
     * @return tipe target berupa String konstanta
     */
    String getTargetType();
}
