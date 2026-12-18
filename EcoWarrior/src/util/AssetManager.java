/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : AssetManager.java
 * Deskripsi  : Package util (Singleton) untuk memuat dan menyimpan cache
 *              seluruh sprite pixel art 16-bit 4-arah (front, back, left, right),
 *              fase mekar (bloom), bunker, Boss, UI, VFX, serta latar arena & menu
 *              dari folder assets/images_pixel/ Eco Warrior.
 ***************************************************/

package util;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Pengelola aset gambar (pola Singleton) agar setiap sprite hanya dibaca dari disk
 * sekali saja lalu digunakan ulang pada 60 FPS, termasuk sprite 4 arah dan fase mekar.
 */
public final class AssetManager {

    // Daftar nama subfolder spesies tanaman, pose animasi tanaman, dan arah hadap 4 penjuru
    private static final String[] PLANT_VARIANTS = {"dewpetal", "lumivine", "thornroot"};
    private static final String[] PLANT_POSES = {"front", "back", "left", "right", "bloom"};
    private static final String[] DIRECTIONS = {"front", "back", "left", "right"};

    // Instansi tunggal Singleton
    private static AssetManager instance;
    // Cache gambar di memori dengan kunci berupa path file aset
    private final Map<String, BufferedImage> imageCache;

    /**
     * Konstruktor private (pola Singleton) yang langsung memuat seluruh aset gambar
     * ke dalam cache memori agar tidak ada jeda baca disk saat game berjalan.
     */
    private AssetManager() {
        this.imageCache = new HashMap<>();
        preloadAll();
    }

    /**
     * Mengembalikan instansi tunggal AssetManager (lazy initialization yang thread-safe).
     *
     * @return instansi Singleton AssetManager
     */
    public static synchronized AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    /**
     * Memuat seluruh aset latar, bunker, api, boss, UI, VFX, petak tanah,
     * serta sprite 4-arah & fase mekar ke dalam {@code imageCache}.
     */
    public void preloadAll() {
        // Latar belakang menu/arena, kedua bunker, api, dan Boss Akhir
        loadImage(Config.IMG_MENU_BG);
        loadImage(Config.IMG_BG_ARENA);
        loadImage(Config.IMG_BUNKER_ECO);
        loadImage(Config.IMG_BUNKER_DESTROYER);
        loadImage(Config.IMG_FIRE);
        loadImage(Config.IMG_BOSS_ROBOT);

        // Bingkai UI (kartu menu, panel HUD, bingkai wave bar, kartu jurus)
        loadImage(Config.IMG_UI_MENU_CARD);
        loadImage(Config.IMG_UI_HUD_PANEL);
        loadImage(Config.IMG_UI_WAVE_FRAME);
        loadImage(Config.IMG_UI_SKILL_CARD);
        loadImage(Config.IMG_UI_SKILL_CARD_ACTIVE);

        // 6 ikon medali jurus (3 Jurus Koin + 3 Jurus Panen)
        loadImage(Config.IMG_SKILL_COLONY);
        loadImage(Config.IMG_SKILL_RAIN);
        loadImage(Config.IMG_SKILL_ROOTS);
        loadImage(Config.IMG_SKILL_HYDRO);
        loadImage(Config.IMG_SKILL_BARRIER);
        loadImage(Config.IMG_SKILL_OVERDRIVE);

        // Ikon statistik HUD (achievement, destroyer, fire, koin, kecepatan air)
        loadImage(Config.IMG_HUD_ACHIEVEMENT);
        loadImage(Config.IMG_HUD_DESTROYER);
        loadImage(Config.IMG_HUD_FIRE);
        loadImage(Config.IMG_HUD_COIN);
        loadImage(Config.IMG_HUD_WATER);

        // Tombol, ikon audio, dan bingkai input username pada Menu Utama
        loadImage(Config.IMG_BTN_PLAY);
        loadImage(Config.IMG_BTN_PLAY_HOVER);
        loadImage(Config.IMG_BTN_QUIT);
        loadImage(Config.IMG_BTN_QUIT_HOVER);
        loadImage(Config.IMG_ICON_SOUND_ON);
        loadImage(Config.IMG_ICON_SOUND_MUTED);
        loadImage(Config.IMG_INPUT_USERNAME);
        loadImage(Config.IMG_INPUT_USERNAME_FOCUS);

        // 9 sprite efek visual (VFX), proyektil air, orb skor, dan cuaca
        loadImage(Config.IMG_FX_WATER_ORB);
        loadImage(Config.IMG_FX_ORB_DESTROYER);
        loadImage(Config.IMG_FX_ORB_FIRE);
        loadImage(Config.IMG_FX_RAIN_RING);
        loadImage(Config.IMG_FX_ROOTS_TRAP);
        loadImage(Config.IMG_FX_ECO_SHIELD);
        loadImage(Config.IMG_FX_EXPLOSION);
        loadImage(Config.IMG_FX_LIGHTNING);
        loadImage(Config.IMG_FX_CLOUD_SHADOW);

        // 3 sprite status petak tanah (kosong, terisi, peringatan bahaya)
        loadImage(Config.IMG_SOIL_EMPTY);
        loadImage(Config.IMG_SOIL_OCCUPIED);
        loadImage(Config.IMG_SOIL_WARNING);

        // Memuat 15 sprite tanaman (3 spesies x 4 arah + fase mekar) dari subfolder plants/<spesies>/
        for (String variant : PLANT_VARIANTS) {
            for (String pose : PLANT_POSES) {
                loadImage(Config.IMG_DIR_PLANTS + variant + "/" + pose + ".png");
            }
        }

        // Memuat 4 sprite arah untuk Destroyer robot dari subfolder enemies/destroyer/
        for (String dir : DIRECTIONS) {
            loadImage(Config.IMG_DIR_DESTROYER + dir + ".png");
        }
    }

    /**
     * Membaca satu file gambar dari disk menggunakan {@link ImageIO} lalu menyimpannya ke cache.
     * Jika file tidak ditemukan, pemuatan dilewati tanpa melempar exception agar View
     * tetap dapat menggambar fallback secara aman.
     *
     * @param filePath path relatif/absolut file gambar
     */
    private void loadImage(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try {
            BufferedImage img = ImageIO.read(file);
            if (img != null) {
                imageCache.put(filePath, img);
            }
        } catch (IOException e) {
            System.err.println("[ASSET] Gagal memuat gambar (" + filePath + "): " + e.getMessage());
        }
    }

    /**
     * Mengambil gambar yang sudah tersimpan di cache berdasarkan path file-nya.
     *
     * @param filePath kunci path file aset
     * @return objek BufferedImage jika ada di cache, atau null jika belum/gagal dimuat
     */
    public BufferedImage getImage(String filePath) {
        return imageCache.get(filePath);
    }

    /**
     * Mengambil sprite tanaman sesuai spesies (DEWPETAL/LUMIVINE/THORNROOT),
     * arah hadap 4 penjuru (FRONT/BACK/LEFT/RIGHT), dan fase pertumbuhan mekar.
     *
     * @param variant        nama spesies huruf besar/kecil
     * @param facingDir      "FRONT", "BACK", "LEFT", atau "RIGHT"
     * @param readyToHarvest true jika tanaman sudah matang dan mekar
     * @return BufferedImage sprite yang tepat
     */
    public BufferedImage getPlantSprite(String variant, String facingDir, boolean readyToHarvest) {
        String v = (variant == null) ? "dewpetal" : variant.toLowerCase();
        String pose = readyToHarvest ? "bloom" : normalizeDir(facingDir);
        BufferedImage img = imageCache.get(Config.IMG_DIR_PLANTS + v + "/" + pose + ".png");
        if (img != null) {
            return img;
        }
        // Fallback ke sprite default dewpetal hadap depan jika pose/varian tidak ditemukan
        return imageCache.get(Config.IMG_DIR_PLANTS + "dewpetal/front.png");
    }

    /**
     * Mengambil sprite robot Destroyer sesuai arah hadap 4 penjuru (FRONT/BACK/LEFT/RIGHT).
     *
     * @param facingDir "FRONT", "BACK", "LEFT", atau "RIGHT"
     * @return BufferedImage sprite Destroyer yang tepat
     */
    public BufferedImage getDestroyerSprite(String facingDir) {
        String dir = normalizeDir(facingDir);
        BufferedImage img = imageCache.get(Config.IMG_DIR_DESTROYER + dir + ".png");
        if (img != null) {
            return img;
        }
        // Fallback ke sprite Destroyer hadap depan jika arah yang diminta tidak tersedia
        return imageCache.get(Config.IMG_DIR_DESTROYER + "front.png");
    }

    /**
     * Mengambil simbol medali jurus Biopunk sesuai nomor slot tombol [1..6].
     *
     * @param slotNum nomor slot jurus 1 sampai 6
     * @return BufferedImage ikon jurus yang sesuai
     */
    public BufferedImage getSkillIcon(int slotNum) {
        switch (slotNum) {
            case 1: return imageCache.get(Config.IMG_SKILL_COLONY);
            case 2: return imageCache.get(Config.IMG_SKILL_RAIN);
            case 3: return imageCache.get(Config.IMG_SKILL_ROOTS);
            case 4: return imageCache.get(Config.IMG_SKILL_HYDRO);
            case 5: return imageCache.get(Config.IMG_SKILL_BARRIER);
            case 6: return imageCache.get(Config.IMG_SKILL_OVERDRIVE);
            default: return null;
        }
    }

    /**
     * Menormalisasi string arah hadap menjadi huruf kecil yang valid
     * ("front", "back", "left", atau "right") dengan nilai default "front".
     *
     * @param facingDir string arah hadap mentah (boleh null atau huruf besar)
     * @return nama arah hadap huruf kecil yang sesuai dengan nama file sprite
     */
    private String normalizeDir(String facingDir) {
        if (facingDir == null) {
            return "front";
        }
        String lower = facingDir.toLowerCase();
        if ("back".equals(lower) || "left".equals(lower) || "right".equals(lower)) {
            return lower;
        }
        return "front";
    }
}
