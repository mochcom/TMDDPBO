/***************************************************
 * Filename   : AssetManager.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package util (Singleton) untuk memuat dan menyimpan cache
 *              seluruh sprite 4-arah (front, back, left, right), fase mekar
 *              (bloom), bunker, Boss, serta latar arena & menu Eco Warrior.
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

    private static final String[] PLANT_VARIANTS = {"dewpetal", "lumivine", "thornroot"};
    private static final String[] PLANT_POSES = {"front", "back", "left", "right", "bloom"};
    private static final String[] DIRECTIONS = {"front", "back", "left", "right"};

    private static AssetManager instance;
    private final Map<String, BufferedImage> imageCache;

    private AssetManager() {
        this.imageCache = new HashMap<>();
        preloadAll();
    }

    public static synchronized AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    /**
     * Memuat seluruh aset latar, bunker, api, boss, serta sprite 4-arah & fase mekar.
     */
    public void preloadAll() {
        loadImage(Config.IMG_MENU_BG);
        loadImage(Config.IMG_BG_ARENA);
        loadImage(Config.IMG_BUNKER_ECO);
        loadImage(Config.IMG_BUNKER_DESTROYER);
        loadImage(Config.IMG_FIRE);
        loadImage(Config.IMG_BOSS_ROBOT);

        // Memuat bingkai UI Biopunk, 6 simbol jurus, dan 7 sprite VFX jurus/proyektil
        loadImage(Config.IMG_UI_MENU_CARD);
        loadImage(Config.IMG_UI_HUD_PANEL);
        loadImage(Config.IMG_UI_WAVE_FRAME);
        loadImage(Config.IMG_UI_SKILL_CARD);
        loadImage(Config.IMG_UI_SKILL_CARD_ACTIVE);
        loadImage(Config.IMG_SKILL_COLONY);
        loadImage(Config.IMG_SKILL_RAIN);
        loadImage(Config.IMG_SKILL_ROOTS);
        loadImage(Config.IMG_SKILL_HYDRO);
        loadImage(Config.IMG_SKILL_BARRIER);
        loadImage(Config.IMG_SKILL_OVERDRIVE);
        loadImage(Config.IMG_HUD_ACHIEVEMENT);
        loadImage(Config.IMG_HUD_DESTROYER);
        loadImage(Config.IMG_HUD_FIRE);
        loadImage(Config.IMG_HUD_COIN);
        loadImage(Config.IMG_HUD_WATER);
        loadImage(Config.IMG_BTN_PLAY);
        loadImage(Config.IMG_BTN_PLAY_HOVER);
        loadImage(Config.IMG_BTN_QUIT);
        loadImage(Config.IMG_BTN_QUIT_HOVER);
        loadImage(Config.IMG_ICON_SOUND_ON);
        loadImage(Config.IMG_ICON_SOUND_MUTED);
        loadImage(Config.IMG_INPUT_USERNAME);
        loadImage(Config.IMG_INPUT_USERNAME_FOCUS);
        loadImage(Config.IMG_FX_WATER_ORB);
        loadImage(Config.IMG_FX_ORB_DESTROYER);
        loadImage(Config.IMG_FX_ORB_FIRE);
        loadImage(Config.IMG_FX_RAIN_RING);
        loadImage(Config.IMG_FX_ROOTS_TRAP);
        loadImage(Config.IMG_FX_ECO_SHIELD);
        loadImage(Config.IMG_FX_EXPLOSION);
        loadImage(Config.IMG_FX_LIGHTNING);
        loadImage(Config.IMG_FX_CLOUD_SHADOW);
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
