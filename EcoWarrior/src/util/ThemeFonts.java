/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : ThemeFonts.java
 * Deskripsi  : Package util penyedia font bertema Solarpunk Biopunk yang
 *              konsisten di seluruh Menu Utama dan Arena Permainan, dengan
 *              deteksi otomatis font sistem dan fallback portabel.
 ***************************************************/

package util;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Kelas utilitas penyedia hierarki tipografi bertema Solarpunk Biopunk:
 * - Display/Judul : Chubbo (bulat organik bergaya game indie Solarpunk)
 * - UI/HUD/Kartu  : Candara / Trebuchet MS (humanis organik yang mudah dibaca)
 * - Ketikan/Kata  : Cascadia Mono / Consolas (monospaced tajam untuk target A-Z)
 */
public final class ThemeFonts {

    // Nama keluarga font terpilih untuk tiap peran tipografi setelah deteksi sistem
    private static final String DISPLAY_FAMILY;
    private static final String UI_FAMILY;
    private static final String MONO_FAMILY;

    // Blok inisialisasi statis: memeriksa font terpasang di OS sekali saja saat kelas dimuat
    static {
        Set<String> installed = new HashSet<>(
                Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
        );

        DISPLAY_FAMILY = pickFirstAvailable(installed,
                "Chubbo", "Arial Rounded MT Bold", "Berlin Sans FB Demi", "Trebuchet MS", Font.SANS_SERIF);
        UI_FAMILY = pickFirstAvailable(installed,
                "Candara", "Trebuchet MS", "Segoe UI", Font.SANS_SERIF);
        MONO_FAMILY = pickFirstAvailable(installed,
                "Cascadia Mono", "Consolas", "Lucida Console", Font.MONOSPACED);
    }

    /**
     * Konstruktor private agar kelas utilitas font ini tidak diinstansiasi.
     */
    private ThemeFonts() {
        // Sengaja dikosongkan
    }

    /**
     * Memilih nama font pertama dari daftar kandidat yang tersedia pada sistem pengguna.
     * Jika tidak ada satu pun yang terpasang, mengembalikan {@link Font#SANS_SERIF}.
     *
     * @param installed  himpunan nama font yang tersedia di OS
     * @param candidates daftar nama font kandidat berurutan sesuai prioritas
     * @return nama font terpilih yang aman digunakan
     */
    private static String pickFirstAvailable(Set<String> installed, String... candidates) {
        for (String name : candidates) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }

    /**
     * Font judul/display organik Solarpunk untuk judul aplikasi, banner wave, dan tombol utama.
     *
     * @param size ukuran font dalam poin
     * @return objek Font display tebal
     */
    public static Font display(int size) {
        return new Font(DISPLAY_FAMILY, Font.BOLD, size);
    }

    /**
     * Font antarmuka Biopunk untuk HUD, kartu jurus, tabel, dan label menu.
     *
     * @param style Font.PLAIN atau Font.BOLD
     * @param size  ukuran font dalam poin
     * @return objek Font UI
     */
    public static Font ui(int style, int size) {
        return new Font(UI_FAMILY, style, size);
    }

    /**
     * Font monospaced tajam untuk kotak ketikan aktif dan kata target di atas karakter.
     *
     * @param style Font.PLAIN atau Font.BOLD
     * @param size  ukuran font dalam poin
     * @return objek Font monospaced
     */
    public static Font mono(int style, int size) {
        return new Font(MONO_FAMILY, style, size);
    }
}
