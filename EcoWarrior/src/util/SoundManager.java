/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : SoundManager.java
 * Deskripsi  : Package util (Singleton) pengelola BGM & SFX berformat .wav
 *              menggunakan javax.sound.sampled.Clip dan FloatControl (MASTER_GAIN)
 *              dengan konversi desibel logaritmik dan auto-close anti resource leak.
 ***************************************************/

package util;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Pengelola audio terpusat (pola Singleton) untuk fitur bonus suara Eco Warrior.
 * - BGM: diputar secara loop kontinu mulai dari Menu Utama hingga arena permainan.
 * - SFX: disimpan di cache memori (PCM byte array) dan tiap Clip otomatis ditutup
 *   lewat LineListener setelah selesai diputar agar bebas kebocoran audio line.
 * - Volume: diatur melalui FloatControl.Type.MASTER_GAIN dalam skala desibel logaritmik.
 */
public final class SoundManager {

    /**
     * Struktur internal penyimpan data audio PCM ter-cache untuk pemutaran SFX cepat.
     */
    private static final class CachedSound {
        // Format audio PCM (sample rate, bit depth, channel, frame size)
        final AudioFormat format;
        // Data byte PCM mentah agar SFX dapat diputar berulang tanpa membaca disk lagi
        final byte[] pcmBytes;

        /**
         * Menyimpan pasangan format dan data byte PCM hasil pembacaan file .wav.
         */
        CachedSound(AudioFormat format, byte[] pcmBytes) {
            this.format = format;
            this.pcmBytes = pcmBytes;
        }
    }

    // Batas maksimum SFX bersamaan agar tidak membebani mixer OS Windows
    private static final int MAX_CONCURRENT_SFX = 10;

    // Instansi tunggal Singleton
    private static SoundManager instance;

    // Klip BGM utama yang berputar kontinu
    private Clip bgmClip;
    // Cache data PCM untuk seluruh efek suara (SFX)
    private final Map<String, CachedSound> sfxCache;
    // Penghitung jumlah Clip SFX yang sedang aktif diputar
    private final AtomicInteger activeSfxCount;

    // Status volume saat ini (0..100%) dan status mute
    private int volumePercent;
    private boolean muted;

    /**
     * Konstruktor private (pola Singleton): menginisialisasi status volume awal
     * dan memuat cache efek suara dari folder assets/audio/.
     */
    private SoundManager() {
        this.sfxCache = new HashMap<>();
        this.activeSfxCount = new AtomicInteger(0);
        this.volumePercent = Config.DEFAULT_VOLUME_PERCENT;
        this.muted = false;

        // Memuat awal seluruh SFX utama agar saat bermain tidak ada jeda baca disk
        preloadSfx(Config.SFX_WATER_SHOOT);
        preloadSfx(Config.SFX_FIRE_EXTINGUISH);
        preloadSfx(Config.SFX_DESTROYER_HIT);
        preloadSfx(Config.SFX_ORB_COLLECT);
        preloadSfx(Config.SFX_THUNDER);
        preloadSfx(Config.SFX_EXPLOSION);
        preloadSfx(Config.SFX_WRONG_PLANT);
        preloadSfx(Config.SFX_RAIN);
        preloadSfx(Config.SFX_SKILL);
        preloadSfx(Config.SFX_VICTORY);
    }

    /**
     * Mengembalikan instansi tunggal SoundManager (thread-safe synchronized).
     *
     * @return instansi Singleton SoundManager
     */
    public static synchronized SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Memulai pemutaran musik latar (BGM) secara berulang (loop) jika belum berputar.
     *
     * @param filePath path relatif/absolut menuju file BGM berformat .wav
     */
    public synchronized void playBgm(String filePath) {
        // Jika BGM sudah aktif berjalan, cukup sinkronkan volumenya tanpa restart
        if (bgmClip != null && bgmClip.isOpen()) {
            applyVolumeToClip(bgmClip);
            if (!bgmClip.isRunning()) {
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
            return;
        }

        File audioFile = new File(filePath);
        if (!audioFile.exists()) {
            System.err.println("[AUDIO] File BGM tidak ditemukan: " + audioFile.getAbsolutePath());
            return;
        }

        // Membuka stream file .wav dengan try-with-resources lalu memutarnya secara loop kontinu
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(audioFile)) {
            bgmClip = AudioSystem.getClip();
            bgmClip.open(ais);
            applyVolumeToClip(bgmClip);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("[AUDIO] Gagal memutar BGM (" + filePath + "): " + e.getMessage());
        }
    }

    /**
     * Memuat satu file SFX berformat .wav ke cache memori (PCM byte array).
     *
     * @param filePath path file .wav yang akan di-cache
     */
    public void preloadSfx(String filePath) {
        File audioFile = new File(filePath);
        if (!audioFile.exists()) {
            System.err.println("[AUDIO] File SFX tidak ditemukan: " + audioFile.getAbsolutePath());
            return;
        }

        // Membaca seluruh byte PCM ke RAM sekali saja agar pemutaran SFX selanjutnya instan
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(audioFile)) {
            AudioFormat format = ais.getFormat();
            byte[] bytes = ais.readAllBytes();
            sfxCache.put(filePath, new CachedSound(format, bytes));
        } catch (UnsupportedAudioFileException | IOException e) {
            System.err.println("[AUDIO] Gagal memuat cache SFX (" + filePath + "): " + e.getMessage());
        }
    }

    /**
     * Memutar satu efek suara (SFX) secara non-blocking dari cache memori.
     * Klip yang selesai diputar langsung ditutup otomatis melalui LineListener
     * agar tidak terjadi kebocoran audio line.
     *
     * @param filePath kunci path file SFX yang terdaftar
     */
    public void playSfx(String filePath) {
        if (muted || volumePercent <= 0) {
            return;
        }
        // Menjaga batas SFX serentak agar sistem audio tidak kelebihan beban
        if (activeSfxCount.get() >= MAX_CONCURRENT_SFX) {
            return;
        }

        CachedSound cached = sfxCache.get(filePath);
        if (cached == null) {
            return;
        }

        try {
            Clip clip = AudioSystem.getClip();
            // Membungkus byte PCM di memori menjadi AudioInputStream dengan panjang frame yang tepat
            try (AudioInputStream ais = new AudioInputStream(
                    new ByteArrayInputStream(cached.pcmBytes),
                    cached.format,
                    cached.pcmBytes.length / cached.format.getFrameSize()
            )) {
                clip.open(ais);
            }

            applyVolumeToClip(clip);
            activeSfxCount.incrementAndGet();

            // Menutup Clip secara otomatis begitu pemutaran SFX selesai
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    activeSfxCount.decrementAndGet();
                }
            });

            clip.start();
        } catch (LineUnavailableException | IOException e) {
            System.err.println("[AUDIO] Gagal memutar SFX (" + filePath + "): " + e.getMessage());
        }
    }

    /**
     * Mengatur volume global BGM dan SFX dalam rentang 0..100%.
     *
     * @param percent nilai persentase volume (0 sampai 100)
     */
    public synchronized void setVolumePercent(int percent) {
        // Membatasi (clamp) persentase ke rentang 0..100 dan otomatis unmute jika volume dinaikkan
        this.volumePercent = Math.max(0, Math.min(100, percent));
        if (this.volumePercent > 0 && this.muted) {
            this.muted = false;
        }
        applyVolumeToClip(bgmClip);
    }

    /**
     * Mengambil nilai volume global saat ini (0..100%).
     *
     * @return persentase volume
     */
    public synchronized int getVolumePercent() {
        return this.volumePercent;
    }

    /**
     * Membalikkan status mute / unmute secara instan dan menerapkannya ke BGM aktif.
     *
     * @return status mute terbaru (true jika sedang senyap/muted)
     */
    public synchronized boolean toggleMute() {
        this.muted = !this.muted;
        applyVolumeToClip(bgmClip);
        return this.muted;
    }

    /**
     * Mengecek apakah audio sedang dalam kondisi mute.
     *
     * @return true jika muted
     */
    public synchronized boolean isMuted() {
        return this.muted;
    }

    /**
     * Menghentikan BGM dan melepas seluruh resource audio saat aplikasi ditutup.
     */
    public synchronized void shutdown() {
        if (bgmClip != null) {
            try {
                bgmClip.stop();
                bgmClip.close();
            } catch (Exception ignored) {
                // Abaikan error minor saat proses shutdown
            }
            bgmClip = null;
        }
    }

    /**
     * Menerapkan nilai volume global saat ini ke suatu Clip melalui FloatControl
     * (MASTER_GAIN) menggunakan rumus konversi logaritmik: dB = 20 * log10(linear).
     *
     * @param clip objek Clip yang akan diatur volumenya
     */
    private void applyVolumeToClip(Clip clip) {
        if (clip == null || !clip.isOpen()) {
            return;
        }
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }

        FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float minDb = gainControl.getMinimum();
        float maxDb = gainControl.getMaximum();

        if (muted || volumePercent <= 0) {
            // Set ke batas dB terendah agar benar-benar senyap
            gainControl.setValue(minDb);
        } else {
            // Konversi linear (0.01 .. 1.0) ke skala desibel logaritmik agar halus di telinga
            float linear = volumePercent / 100.0f;
            float dB = (float) (20.0 * Math.log10(linear));
            // Menjaga nilai dB tetap di dalam rentang aman [minDb, maxDb]
            float clampedDb = Math.max(minDb, Math.min(maxDb, dB));
            gainControl.setValue(clampedDb);
        }
    }
}
