/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : GameView.java
 * Deskripsi  : Package view (Passive View JFrame + JPanel) merender arena
 *              Solarpunk Biopunk lengkap: HP Bar kedua Bunker, 12 petak tanah
 *              rapat, 3 spesies tanaman + progres tumbuh/panen, 6 slot jurus RPG
 *              (3 Koin [1-3] + 3 Panen [4-6]), Boss Akhir, hujan area, akar
 *              pelilit, perisai bunker, cuaca mendung + gledeg, dan demo F10.
 ***************************************************/

package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import presenter.GameContract;
import presenter.GameRenderState;
import util.AssetManager;
import util.Config;
import util.ThemeFonts;

/**
 * Jendela arena permainan Eco Warrior berbasis Swing (Passive View, 0% import model).
 */
public class GameView extends JFrame implements GameContract.View {

    /** Referensi Presenter yang menangani seluruh logika input dan alur permainan (MVP). */
    private GameContract.Presenter presenter;
    /** Snapshot state render terbaru dari game loop; volatile agar aman dibaca thread EDT Swing. */
    private volatile GameRenderState currentState;
    /** Panel kanvas utama tempat seluruh elemen arena permainan digambar ulang per frame. */
    private final GameCanvas canvas;

    /**
     * Konstruktor GameView.
     * Menyiapkan jendela arena berukuran tetap (tidak dapat diubah ukurannya),
     * memasang panel GameCanvas sebagai konten utama, mendaftarkan listener input,
     * lalu memposisikan jendela di tengah layar.
     */
    public GameView() {
        setTitle(Config.APP_TITLE + " - Solarpunk Biopunk Arena");
        // Penutupan jendela ditangani oleh Presenter agar skor sesi bisa disimpan lebih dulu
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        canvas = new GameCanvas();
        setContentPane(canvas);
        initListeners();

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Mendaftarkan seluruh event listener (jendela, mouse, dan keyboard)
     * dan meneruskannya ke Presenter tanpa menjalankan logika bisnis di View.
     */
    private void initListeners() {
        // Listener siklus hidup jendela: minta fokus saat terbuka dan lapor saat tombol tutup ditekan
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                canvas.requestFocusInWindow();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                if (presenter != null) {
                    presenter.onWindowClosing();
                }
            }
        });

        // Klik mouse pada kanvas mengembalikan fokus keyboard agar pengetikan tetap terbaca
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                canvas.requestFocusInWindow();
            }
        });

        // Listener keyboard: A-Z (ketik target), 1-6 / Numpad 1-6 (6 jurus), Backspace, F9 (Mute), F10 (Demo Boss), Space
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (presenter == null) {
                    return;
                }
                int keyCode = e.getKeyCode();

                if (keyCode == KeyEvent.VK_SPACE) {
                    presenter.onSpacePressed();
                } else if (keyCode == KeyEvent.VK_BACK_SPACE) {
                    presenter.onBackspacePressed();
                } else if (keyCode == KeyEvent.VK_F9) {
                    presenter.onToggleMutePressed();
                } else if (keyCode == KeyEvent.VK_F10) {
                    presenter.onDemoBossPressed();
                } else if (keyCode >= KeyEvent.VK_1 && keyCode <= KeyEvent.VK_6) {
                    // Konversi kode tombol angka baris atas ke nomor slot jurus 1..6
                    presenter.onSkillPressed(keyCode - KeyEvent.VK_0);
                } else if (keyCode >= KeyEvent.VK_NUMPAD1 && keyCode <= KeyEvent.VK_NUMPAD6) {
                    // Konversi kode tombol numpad ke nomor slot jurus 1..6
                    presenter.onSkillPressed(keyCode - KeyEvent.VK_NUMPAD0);
                } else if (keyCode >= KeyEvent.VK_A && keyCode <= KeyEvent.VK_Z) {
                    // Normalisasi tombol huruf A-Z menjadi huruf kecil sebelum dikirim ke Presenter
                    char letter = (char) ('a' + (keyCode - KeyEvent.VK_A));
                    presenter.onLetterTyped(letter);
                }
            }
        });
    }

    /**
     * Menyuntikkan implementasi Presenter sesuai kontrak GameContract.View (Passive View).
     *
     * @param presenter objek Presenter pengendali sesi permainan
     */
    @Override
    public void setPresenter(GameContract.Presenter presenter) {
        this.presenter = presenter;
    }

    /**
     * Memperbarui snapshot state terbaru dan menjadwalkan gambar ulang kanvas secara asinkron.
     *
     * @param state data snapshot siap-render dari Presenter
     */
    @Override
    public void render(GameRenderState state) {
        this.currentState = state;
        canvas.repaint();
    }

    /**
     * Menampilkan dialog ringkasan sesi (menang/kalah/keluar) secara aman di Event Dispatch Thread (EDT).
     * Menggunakan invokeAndWait bila dipanggil dari thread game loop agar alur menunggu pemain menutup dialog.
     *
     * @param title   judul kotak dialog
     * @param message isi ringkasan hasil sesi permainan
     */
    @Override
    public void showSessionSummaryDialog(String title, String message) {
        Runnable showDialog = () -> JOptionPane.showMessageDialog(
                this, message, title, JOptionPane.INFORMATION_MESSAGE
        );

        if (SwingUtilities.isEventDispatchThread()) {
            showDialog.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(showDialog);
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Menampilkan dialog pesan kesalahan kepada pemain melalui EDT Swing.
     *
     * @param message teks pesan kesalahan
     */
    @Override
    public void showErrorMessage(String message) {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                this, message, "Kesalahan - " + Config.APP_TITLE, JOptionPane.ERROR_MESSAGE
        ));
    }

    /**
     * Menutup dan melepaskan sumber daya jendela arena permainan melalui EDT Swing.
     */
    @Override
    public void closeGameWindow() {
        SwingUtilities.invokeLater(this::dispose);
    }

    /**
     * Inner class kanvas 2D ber-double-buffering yang bertanggung jawab merender
     * seluruh lapisan arena permainan (latar, entitas, efek cuaca/partikel, lencana kata, dan HUD).
     */
    private class GameCanvas extends JPanel {

        /** Warna dasar latar HUD semi-transparan (cadangan untuk gaya panel lama). */
        private final Color hudBg = new Color(18, 30, 26, 218);
        /** Warna biru cadangan untuk proyektil air jika sprite gagal dimuat. */
        private final Color waterFill = new Color(41, 182, 246);

        /**
         * Konstruktor GameCanvas dengan double buffering aktif agar animasi 60 FPS tidak berkedip.
         */
        GameCanvas() {
            super(true);
            setPreferredSize(new Dimension(Config.GAME_WIDTH, Config.GAME_HEIGHT));
            setFocusable(true);
            // Nonaktifkan tombol fokus bawaan (seperti Tab) agar tidak memindahkan fokus keluar kanvas
            setFocusTraversalKeysEnabled(false);
        }

        /**
         * Merender satu frame penuh arena permainan secara berlapis dari belakang ke depan
         * (painter's algorithm) berdasarkan snapshot currentState.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            // Aktifkan anti-aliasing untuk bentuk/teks halus, tetapi pakai Nearest-Neighbor agar sprite pixel art tetap tajam
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            // Salin referensi volatile ke variabel lokal agar konsisten sepanjang 1 siklus render
            GameRenderState state = currentState;
            drawArenaBackground(g2, state != null && state.lightningActive, state != null && state.rainRevealActive);

            if (state == null) {
                g2.dispose();
                return;
            }

            // 1. 12 Petak tanah kosong rapat di zona tengah
            for (GameRenderState.SoilPlotSnapshot plot : state.soilPlots) {
                drawSoilPlot(g2, plot);
            }

            // 2. Kedua Bunker (keduanya menampilkan HP Bar + asap cerobong & aura hidup!)
            for (GameRenderState.BunkerSnapshot bunker : state.bunkers) {
                drawBunker(g2, bunker, state.worldTime);
            }

            // 3. ScoreOrb berkilau bekas musuh/api
            for (GameRenderState.EntitySnapshot orb : state.orbs) {
                drawScoreOrb(g2, orb);
            }

            // 4. Titik api (FireEntity + percikan bara naik)
            for (GameRenderState.EntitySnapshot fire : state.fires) {
                drawFire(g2, fire);
            }

            // 5. 3 Spesies Tanaman EcoWarrior (berjalan memantul / bergoyang ditiup angin)
            for (GameRenderState.EntitySnapshot warrior : state.ecoWarriors) {
                drawEcoWarrior(g2, warrior, state.overdriveActive, state.worldTime);
            }

            // 6. Destroyer (Reguler & Penyamar Swapped - terlihat berjalan melangkah)
            for (GameRenderState.EntitySnapshot destroyer : state.destroyers) {
                drawDestroyer(g2, destroyer, state.worldTime);
            }

            // 7. Boss Akhir (Wave 4 - melangkah berat menghentak)
            if (state.boss != null) {
                drawBoss(g2, state.boss, state.worldTime);
            }

            // 8. Proyektil air, Jurus Hujan Area, Ledakan, dan lapisan dunia hidup (awan & spora angin)
            for (GameRenderState.EntitySnapshot water : state.projectiles) {
                drawWaterProjectile(g2, water);
            }
            if (state.rainZone != null) {
                drawRainZone(g2, state.rainZone);
            }
            for (GameRenderState.ExplosionSnapshot ex : state.explosions) {
                drawExplosion(g2, ex);
            }
            drawLivingWorldAmbient(g2, state.worldTime);

            // 9. Kilatan petir / gledeg di cuaca mendung
            if (state.lightningActive) {
                drawLightningOverlay(g2);
            }

            // 10. Lencana kata target di lapisan paling atas
            for (GameRenderState.EntitySnapshot fire : state.fires) {
                drawWordBadge(g2, fire.x, fire.y, fire.radius, fire.word,
                        fire.matchedLength, fire.locked, fire.targetedByWater, false);
            }
            for (GameRenderState.EntitySnapshot warrior : state.ecoWarriors) {
                drawWordBadge(g2, warrior.x, warrior.y, warrior.radius, warrior.word,
                        warrior.matchedLength, warrior.locked, warrior.targetedByWater, warrior.readyToHarvest);
            }
            for (GameRenderState.EntitySnapshot destroyer : state.destroyers) {
                drawWordBadge(g2, destroyer.x, destroyer.y, destroyer.radius, destroyer.word,
                        destroyer.matchedLength, destroyer.locked, destroyer.targetedByWater, false);
            }
            if (state.boss != null) {
                drawWordBadge(g2, state.boss.x, state.boss.y, state.boss.radius + 6, state.boss.word,
                        state.boss.matchedLength, state.boss.locked, state.boss.targetedByWater, false);
            }

            // 11. Teks melayang umpan balik
            for (GameRenderState.FloatingTextSnapshot ft : state.floatingTexts) {
                drawFloatingText(g2, ft);
            }

            // 12. Wave/Boss Bar, HUD Kanan Atas, 6 Slot Jurus RPG (3 Koin + 3 Panen), dan Footer
            drawWaveBar(g2, state);
            drawHud(g2, state);
            drawSkillSlots(g2, state);
            drawFooterHint(g2, state);

            g2.dispose();
        }

        /**
         * Menggambar latar belakang arena (sprite arena_bg.png atau gradasi cadangan)
         * beserta lapisan tint suasana cuaca (mendung normal, biru hujan, atau kilatan petir).
         */
        private void drawArenaBackground(Graphics2D g2, boolean lightningActive, boolean rainRevealActive) {
            BufferedImage bg = AssetManager.getInstance().getImage(Config.IMG_BG_ARENA);
            if (bg != null) {
                g2.drawImage(bg, 0, 0, Config.GAME_WIDTH, Config.GAME_HEIGHT, null);
            } else {
                // Fallback gradasi hijau-abu apabila gambar latar tidak ditemukan
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(154, 174, 162),
                        0, Config.GAME_HEIGHT, new Color(128, 154, 136)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, Config.GAME_WIDTH, Config.GAME_HEIGHT);
            }

            // Nuansa cuaca mendung (berubah sedikit biru sejuk saat efek hujan/reveal aktif)
            if (lightningActive) {
                g2.setColor(new Color(215, 235, 255, 65));
            } else if (rainRevealActive) {
                g2.setColor(new Color(22, 62, 88, 62));
            } else {
                g2.setColor(new Color(26, 42, 46, 52));
            }
            g2.fillRect(0, 0, Config.GAME_WIDTH, Config.GAME_HEIGHT);

            // Denah 12 petak tanah menyatu langsung dengan padang rumput tanpa garis batas kotak UI
        }

        /**
         * Menggambar satu petak tanah pada zona tanam tengah.
         * Memilih sprite sesuai status petak: peringatan bahaya, terisi tanaman, atau kosong.
         */
        private void drawSoilPlot(Graphics2D g2, GameRenderState.SoilPlotSnapshot plot) {
            int r = (int) plot.radius;
            int cx = (int) plot.x;
            int cy = (int) plot.y;

            // Prioritas sprite: dangerWarning > occupied > empty
            String path = plot.dangerWarning ? Config.IMG_SOIL_WARNING
                    : (plot.occupied ? Config.IMG_SOIL_OCCUPIED : Config.IMG_SOIL_EMPTY);
            BufferedImage soilSprite = AssetManager.getInstance().getImage(path);

            if (soilSprite != null) {
                // Petak tanah kotak besar (80x74) rapi dalam grid 3x4 (jarak antar petak 90x86)
                int drawW = 80;
                int drawH = 74;
                g2.drawImage(soilSprite, cx - drawW / 2, cy - drawH / 2 + 2, drawW, drawH, null);
            } else {
                // Fallback gundukan oval cokelat jika sprite tanah gagal dimuat
                int d = r * 2;
                g2.setColor(new Color(88, 64, 44, 195));
                g2.fillOval(cx - r - 3, cy - r + 2, d + 6, d - 5);
                g2.setColor(new Color(122, 92, 60, 205));
                g2.fillOval(cx - r, cy - r + 4, d, d - 10);
            }
        }

        /**
         * Menggambar Bunker Destroyer (atas kiri, dengan asap cerobong naik terus-menerus)
         * & Bunker Eco Warrior (bawah kanan, dengan denyut cahaya Solarpunk + perisai),
         * keduanya dilengkapi HP Bar masing-masing.
         */
        private void drawBunker(Graphics2D g2, GameRenderState.BunkerSnapshot bunker, double worldTime) {
            boolean isEco = "ECO_WARRIOR".equals(bunker.side);
            int cx = (int) bunker.x;
            int cy = (int) bunker.y;
            int r = (int) bunker.radius;

            // Denyut lembut kehidupan pada Bunker Eco Warrior
            // Efek Perisai Daun [5] memakai sprite kubah daun bercahaya fx_eco_shield.png
            if (isEco && bunker.shielded) {
                int pulse = (int) (Math.sin(worldTime * 4.5) * 4.0);
                int shSize = r * 2 + 54 + pulse * 2;
                BufferedImage shieldFx = AssetManager.getInstance().getImage(Config.IMG_FX_ECO_SHIELD);
                if (shieldFx != null) {
                    g2.drawImage(shieldFx, cx - shSize / 2, cy - shSize / 2, shSize, shSize, null);
                } else {
                    g2.setColor(new Color(90, 248, 172, 85));
                    g2.fillOval(cx - r - 22 - pulse, cy - r - 22 - pulse,
                            (r + 22 + pulse) * 2, (r + 22 + pulse) * 2);
                }
            }

            BufferedImage sprite = AssetManager.getInstance().getImage(
                    isEco ? Config.IMG_BUNKER_ECO : Config.IMG_BUNKER_DESTROYER
            );

            if (sprite != null) {
                // Pilar lebar & kokoh berdiri tepat di tengah dudukan lingkaran batu/logam pada arena_bg.png
                int drawW = isEco ? 130 : 124;
                int drawH = isEco ? 142 : 136;
                int drawX = cx - drawW / 2;
                int drawY = Math.max(4, cy - drawH + 40);
                g2.drawImage(sprite, drawX, drawY, drawW, drawH, null);
            } else {
                int d = r * 2;
                g2.setColor(isEco ? new Color(116, 179, 108) : new Color(46, 36, 44));
                g2.fillArc(cx - r, cy - r, d, d, isEco ? 180 : 0, 270);
            }

            // Kepulan asap lembut naik dari pipa puncak Pilar Destroyer
            if (!isEco) {
                for (int i = 0; i < 4; i++) {
                    double t = (worldTime * 0.55 + i * 0.25) % 1.0;
                    int sx = cx + (i % 2 == 0 ? -18 : 18) + (int) (Math.sin(worldTime * 2.0 + i) * 5.0 + t * 12.0);
                    int sy = Math.max(4, cy - 136 + 40 + 18) - (int) (t * 28.0);
                    int sr = 4 + (int) (t * 8.0);
                    int alpha = Math.max(0, (int) ((1.0 - t) * 105));
                    g2.setColor(new Color(74, 80, 88, alpha));
                    g2.fillOval(sx - sr, sy - sr, sr * 2, sr * 2);
                }
            }

            // HP Bar untuk KEDUA Pilar (tepat di bawah kaki pilar agar tidak menutupi kristal/bara puncak)
            if (bunker.maxHp > 0) {
                int barW = 92;
                int barH = 10;
                int barX = cx - barW / 2;
                int barY = cy + r + 4;
                double ratio = (double) bunker.hp / bunker.maxHp;

                g2.setColor(new Color(18, 22, 20, 220));
                g2.fillRoundRect(barX, barY, barW, barH, 4, 4);
                Color barColor = isEco
                        ? (ratio > 0.4 ? new Color(46, 204, 113) : new Color(231, 76, 60))
                        : new Color(230, 82, 54);
                g2.setColor(barColor);
                g2.fillRoundRect(barX, barY, (int) (barW * ratio), barH, 4, 4);
                g2.setColor(new Color(255, 255, 255, 160));
                g2.drawRoundRect(barX, barY, barW, barH, 4, 4);

                g2.setFont(ThemeFonts.ui(Font.BOLD, 10));
                g2.setColor(Color.WHITE);
                String hpTxt = "HP " + bunker.hp + "/" + bunker.maxHp;
                FontMetrics hfm = g2.getFontMetrics();
                g2.drawString(hpTxt, cx - hfm.stringWidth(hpTxt) / 2, barY + 9);
            }

            // Label nama Bunker
            g2.setFont(ThemeFonts.ui(Font.BOLD, 11));
            String label = isEco ? "Bunker Eco Warrior" : "Bunker Destroyer";
            FontMetrics fm = g2.getFontMetrics();
            int lx = Math.max(8, Math.min(Config.GAME_WIDTH - fm.stringWidth(label) - 8, cx - fm.stringWidth(label) / 2));
            int ly = cy + r + 25;
            g2.setColor(new Color(15, 22, 18, 190));
            g2.fillRoundRect(lx - 4, ly - 10, fm.stringWidth(label) + 8, 14, 5, 5);
            g2.setColor(Color.WHITE);
            g2.drawString(label, lx, ly);
        }

        /**
         * Menggambar entitas tanaman EcoWarrior beserta aura status (siap panen, overdrive,
         * sedang tumbuh, tersorot), cincin target terkunci, sprite 4-arah, dan bar progres tumbuh.
         */
        private void drawEcoWarrior(
                Graphics2D g2,
                GameRenderState.EntitySnapshot warrior,
                boolean overdrive,
                double worldTime
        ) {
            int cx = (int) warrior.x;
            int cy = (int) warrior.y;
            int r = (int) warrior.radius;

            // Aura emas terang jika tanaman sudah MATANG & SIAP PANEN
            if (warrior.readyToHarvest) {
                int pulse = (int) (Math.sin(worldTime * 5.0) * 3.0);
                g2.setColor(new Color(255, 224, 66, 145));
                g2.fillOval(cx - r - 10 - pulse, cy - r - 10 - pulse,
                        (r + 10 + pulse) * 2, (r + 10 + pulse) * 2);
                g2.setColor(new Color(255, 245, 140));
                g2.setStroke(new BasicStroke(2.4f));
                g2.drawOval(cx - r - 8, cy - r - 8, (r + 8) * 2, (r + 8) * 2);
                g2.setStroke(new BasicStroke(1f));
            } else if (overdrive) {
                // Aura ungu saat jurus Spore Overdrive [6] aktif
                g2.setColor(new Color(195, 115, 255, 110));
                g2.fillOval(cx - r - 7, cy - r - 7, (r + 7) * 2, (r + 7) * 2);
            } else if (warrior.growingPlant) {
                // Aura hijau cerah menandakan tanaman baru tumbuh dari petak tanah
                g2.setColor(new Color(74, 245, 130, 140));
                g2.fillOval(cx - r - 9, cy - r - 9, (r + 9) * 2, (r + 9) * 2);
            } else if (warrior.highlighted) {
                // Aura biru muda saat tanaman disorot sebagai target potensial
                g2.setColor(new Color(52, 198, 255, 135));
                g2.fillOval(cx - r - 7, cy - r - 7, (r + 7) * 2, (r + 7) * 2);
            }

            // Cincin emas saat kata milik tanaman ini sedang dikunci/diketik pemain
            if (warrior.locked) {
                g2.setColor(new Color(255, 215, 0, 210));
                g2.setStroke(new BasicStroke(2.6f));
                g2.drawOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
                g2.setStroke(new BasicStroke(1f));
            }

            drawAnimatedPlantSprite(g2, warrior.plantVariant, cx, cy,
                    warrior.growingPlant ? r + 3 : r,
                    warrior.walkPhase, warrior.moving, warrior.facingDir,
                    warrior.readyToHarvest, worldTime);

            // Bar progres pertumbuhan tipis di bawah kaki tanaman saat sedang tumbuh di petak tanah
            if (warrior.growthProgress > 0.02 && !warrior.readyToHarvest) {
                int bw = 30;
                int bh = 4;
                int bx = cx - bw / 2;
                int by = cy + r + 5;
                g2.setColor(new Color(20, 26, 22, 190));
                g2.fillRect(bx, by, bw, bh);
                g2.setColor(new Color(120, 245, 145));
                g2.fillRect(bx, by, (int) (bw * warrior.growthProgress), bh);
            }
        }

        /**
         * Menggambar robot Destroyer (reguler maupun penyamar yang menyaru sebagai tanaman),
         * termasuk efek ayunan Colony Sync [1], getaran menjelang meledak, aura terbongkar,
         * dan lilitan akar pembeku dari Jurus Akar [3].
         */
        private void drawDestroyer(Graphics2D g2, GameRenderState.EntitySnapshot destroyer, double worldTime) {
            // Efek gerak serempak (Colony Sync [1]): seluruh penyamar berayun identik
            int syncOffsetX = destroyer.colonySynced ? (int) Math.round(Math.sin(destroyer.animPhase) * 9.0) : 0;
            int cx = (int) destroyer.x + syncOffsetX;
            int cy = (int) destroyer.y;
            int r = (int) destroyer.radius;

            // Cincin emas penanda target sedang dikunci oleh ketikan pemain
            if (destroyer.locked) {
                g2.setColor(new Color(255, 215, 0, 215));
                g2.setStroke(new BasicStroke(2.8f));
                g2.drawOval(cx - r - 5, cy - r - 5, (r + 5) * 2, (r + 5) * 2);
                g2.setStroke(new BasicStroke(1f));
            }

            // Tetap tampil sebagai tanaman hanya jika sedang menyamar dan belum terbongkar efek hujan/skill
            boolean showAsPlant = destroyer.disguisedAsPlant && !destroyer.revealedByEffect;

            if (showAsPlant) {
                // Beri getaran acak singkat ketika penyamar hampir meledak
                int jitter = destroyer.aboutToExplode ? (int) (Math.random() * 4 - 2) : 0;
                drawAnimatedPlantSprite(g2, destroyer.plantVariant, cx + jitter, cy + jitter, r,
                        destroyer.walkPhase, destroyer.moving, destroyer.facingDir,
                        false, worldTime);
            } else {
                // Tampilkan aura merah-kuning tegas saat penyamaran penyusup berhasil terbongkar
                if (destroyer.disguisedAsPlant && destroyer.revealedByEffect) {
                    g2.setColor(new Color(255, 55, 55, 150));
                    g2.fillOval(cx - r - 8, cy - r - 8, (r + 8) * 2, (r + 8) * 2);
                    g2.setColor(new Color(255, 240, 120));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);
                    g2.setStroke(new BasicStroke(1f));
                }
                drawAnimatedRobotSprite(g2, cx, cy, r,
                        destroyer.walkPhase, destroyer.moving, destroyer.facingDir, worldTime);
            }

            // Efek lilitan akar hijau memakai sprite fx_roots_trap.png saat dibekukan Jurus Akar [3]
            if (destroyer.frozenByRoots) {
                BufferedImage rootsFx = AssetManager.getInstance().getImage(Config.IMG_FX_ROOTS_TRAP);
                if (rootsFx != null) {
                    int fxSize = r * 2 + 22;
                    g2.drawImage(rootsFx, cx - fxSize / 2, cy - fxSize / 2 + 2, fxSize, fxSize, null);
                } else {
                    g2.setColor(new Color(58, 198, 92, 220));
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawOval(cx - r - 2, cy - r - 2, (r + 2) * 2, (r + 2) * 2);
                    g2.setStroke(new BasicStroke(1f));
                }
            }
        }

        /**
         * Menggambar Boss Akhir pada Wave 4 (atau mode demo F10) beserta aura merah,
         * cincin kunci target, sprite robot boss, efek lilitan akar, dan HP bar mini di bawah kaki.
         */
        private void drawBoss(Graphics2D g2, GameRenderState.BossSnapshot boss, double worldTime) {
            int cx = (int) boss.x;
            int cy = (int) boss.y;
            int r = (int) boss.radius;

            // Aura ancaman merah gelap di sekitar tubuh Boss
            g2.setColor(new Color(210, 38, 38, 110));
            g2.fillOval(cx - r - 10, cy - r - 10, (r + 10) * 2, (r + 10) * 2);

            if (boss.locked) {
                g2.setColor(new Color(255, 215, 0, 230));
                g2.setStroke(new BasicStroke(3.5f));
                g2.drawOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);
                g2.setStroke(new BasicStroke(1f));
            }

            BufferedImage sprite = AssetManager.getInstance().getImage(Config.IMG_BOSS_ROBOT);
            if (sprite != null) {
                drawAnimatedSprite(g2, sprite, cx, cy, r * 2 + 24,
                        boss.walkPhase, boss.moving, boss.facingLeft, worldTime, true, true);
            } else {
                g2.setColor(new Color(145, 28, 32));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }

            if (boss.frozenByRoots) {
                BufferedImage rootsFx = AssetManager.getInstance().getImage(Config.IMG_FX_ROOTS_TRAP);
                if (rootsFx != null) {
                    int fxSize = r * 2 + 34;
                    g2.drawImage(rootsFx, cx - fxSize / 2, cy - fxSize / 2 + 4, fxSize, fxSize, null);
                } else {
                    g2.setColor(new Color(58, 215, 98, 220));
                    g2.setStroke(new BasicStroke(4f));
                    g2.drawOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
                    g2.setStroke(new BasicStroke(1f));
                }
            }

            // Bar HP ringkas tepat di bawah kaki Boss
            int bw = 84;
            int bh = 8;
            int bx = cx - bw / 2;
            int by = cy + r + 8;
            g2.setColor(new Color(20, 16, 16, 220));
            g2.fillRoundRect(bx, by, bw, bh, 4, 4);
            g2.setColor(new Color(235, 58, 52));
            g2.fillRoundRect(bx, by, (int) (bw * ((double) boss.hp / boss.maxHp)), bh, 4, 4);
        }

        /**
         * Menggambar sprite tanaman menggunakan aset 4-arah (front/back/left/right)
         * dan menggantinya ke aset fase MEKAR (_bloom.png) saat sudah siap panen!
         */
        private void drawAnimatedPlantSprite(
                Graphics2D g2, String variant, int cx, int cy, int r,
                double walkPhase, boolean moving, String facingDir,
                boolean readyToHarvest, double worldTime
        ) {
            BufferedImage sprite = AssetManager.getInstance().getPlantSprite(variant, facingDir, readyToHarvest);
            if (sprite != null) {
                int drawSize = readyToHarvest ? (r * 2 + 20) : (r * 2 + 14);
                drawAnimatedSprite(g2, sprite, cx, cy, drawSize,
                        walkPhase, moving, "LEFT".equals(facingDir), worldTime, false, false);
            } else {
                Color fallback = "LUMIVINE".equals(variant) ? new Color(72, 204, 232)
                        : "THORNROOT".equals(variant) ? new Color(172, 102, 228)
                        : new Color(120, 216, 98);
                g2.setColor(fallback);
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }
        }

        /**
         * Menggambar sprite robot Destroyer menggunakan aset 4-arah (front/back/left/right).
         */
        private void drawAnimatedRobotSprite(
                Graphics2D g2, int cx, int cy, int r,
                double walkPhase, boolean moving, String facingDir, double worldTime
        ) {
            BufferedImage sprite = AssetManager.getInstance().getDestroyerSprite(facingDir);
            if (sprite != null) {
                drawAnimatedSprite(g2, sprite, cx, cy, r * 2 + 14,
                        walkPhase, moving, "LEFT".equals(facingDir), worldTime, false, false);
            } else {
                g2.setColor(new Color(214, 48, 49));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }
        }

        /**
         * Mesin animasi sprite 2D (60 FPS):
         * - Memakai sprite 4-arah asli (front/back/left/right) tanpa perlu flip paksa,
         *   dipadukan dengan loncatan langkah, goyangan waddle, bayangan kaki, dan debu jalan.
         */
        private void drawAnimatedSprite(
                Graphics2D g2,
                BufferedImage sprite,
                int cx,
                int cy,
                int size,
                double walkPhase,
                boolean moving,
                boolean facingLeft,
                double worldTime,
                boolean heavyBoss,
                boolean allowMirrorFlip
        ) {
            // Hitung transformasi squash-and-stretch, loncatan langkah (hop), dan kemiringan tubuh (tilt)
            double hop = moving ? Math.abs(Math.sin(walkPhase)) * (heavyBoss ? 4.5 : 5.5) : 0.0;
            double tilt = moving
                    ? Math.sin(walkPhase) * (heavyBoss ? 0.08 : 0.14)
                    : Math.sin(worldTime * 2.4 + cx * 0.04) * 0.06;
            double breathScaleY = moving
                    ? (1.0 - Math.abs(Math.sin(walkPhase)) * 0.05)
                    : (1.0 + Math.sin(worldTime * 3.0 + cy * 0.05) * 0.03);
            double breathScaleX = 2.0 - breathScaleY;

            // Bayangan oval di bawah kaki karakter
            int shadowW = (int) ((size * 0.56) * (1.0 - hop * 0.025));
            int shadowH = (int) (size * 0.22);
            g2.setColor(new Color(14, 24, 18, 95));
            g2.fillOval(cx - shadowW / 2, cy + size / 2 - shadowH / 2 - 4, shadowW, shadowH);

            // Debu langkah kecil di belakang kaki saat sedang berjalan
            if (moving && !heavyBoss) {
                int dustDir = facingLeft ? 1 : -1;
                int dustAlpha = (int) (Math.abs(Math.cos(walkPhase)) * 110);
                g2.setColor(new Color(235, 228, 200, dustAlpha));
                g2.fillOval(cx + dustDir * 10 - 3, cy + size / 2 - 9, 6, 5);
            }

            // Terapkan transformasi pada salinan Graphics2D agar tidak memengaruhi gambar berikutnya
            Graphics2D sg = (Graphics2D) g2.create();
            sg.translate(cx, cy - hop);
            sg.rotate(tilt);
            double sx = (allowMirrorFlip && facingLeft) ? -breathScaleX : breathScaleX;
            sg.scale(sx, breathScaleY);
            sg.drawImage(sprite, -size / 2, -size / 2, size, size, null);
            sg.dispose();
        }

        /**
         * Lapisan dunia hidup bergerak di seluruh arena: awan mendung melintas pelan
         * dan daun/spora Solarpunk bercahaya melayang terbawa angin.
         */
        private void drawLivingWorldAmbient(Graphics2D g2, double worldTime) {
            // 1. Bayangan awan pixel lembut (fx_cloud_shadow.png) melintas pelan dari kiri ke kanan
            // Opasitas diturunkan via AlphaComposite agar pola dither pixel tetap halus & tidak menggelapkan arena
            BufferedImage cloudSprite = AssetManager.getInstance().getImage(Config.IMG_FX_CLOUD_SHADOW);
            Composite oldComp = g2.getComposite();
            for (int i = 0; i < 3; i++) {
                int cloudW = 340 + i * 65;
                int cloudH = 148 + i * 28;
                int cx = (int) (((worldTime * (15.0 + i * 4.5)) + i * 380.0) % (Config.GAME_WIDTH + cloudW)) - cloudW;
                int cy = 40 + i * 165;
                if (cloudSprite != null) {
                    float alpha = 0.16f + i * 0.03f; // 0.16, 0.19, 0.22 - lembut & tetap terbaca
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    g2.drawImage(cloudSprite, cx, cy, cloudW, cloudH, null);
                } else {
                    g2.setComposite(oldComp);
                    g2.setColor(new Color(0x16, 0x23, 0x28, 22));
                    g2.fillRect(cx, cy, cloudW, cloudH / 2);
                }
            }
            g2.setComposite(oldComp);

            // 2. Partikel daun & spora pixel-art bercahaya yang melayang terbawa angin Solarpunk
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            for (int i = 0; i < 14; i++) {
                double speed = 22.0 + (i % 4) * 9.0;
                int px = (int) (((i * 89.0) + worldTime * speed) % (Config.GAME_WIDTH + 30)) - 15;
                int py = (int) (((i * 53.0) + Math.sin(worldTime * 1.8 + i * 1.3) * 20.0 + Config.GAME_HEIGHT)
                        % (Config.GAME_HEIGHT - 80)) + 20;
                // Snap ke grid 2px agar konsisten dengan gaya pixel art
                px = (px / 2) * 2;
                py = (py / 2) * 2;
                if (i % 3 == 0) {
                    // Daun kecil pixel terbawa angin
                    pg.setColor(new Color(0x6C, 0xB3, 0x48, 170));
                    pg.fillRect(px, py, 6, 4);
                    pg.setColor(new Color(0xC2, 0xE6, 0x50, 190));
                    pg.fillRect(px, py, 4, 2);
                } else {
                    // Spora cahaya hangat Solarpunk berbentuk blok pixel
                    pg.setColor(new Color(0xD4, 0xFC, 0xE0, 165));
                    pg.fillRect(px, py, 4, 4);
                    pg.setColor(new Color(0xFF, 0xFB, 0xE0, 200));
                    pg.fillRect(px, py, 2, 2);
                }
            }
            pg.dispose();
        }

        /**
         * Menggambar entitas titik api dengan efek kedipan ukuran (flicker),
         * cincin kunci target emas, serta poligon cadangan jika sprite api belum termuat.
         */
        private void drawFire(Graphics2D g2, GameRenderState.EntitySnapshot fire) {
            int cx = (int) fire.x;
            int cy = (int) fire.y;
            int r = (int) fire.radius;
            int flicker = (int) Math.round(Math.sin(fire.animPhase) * 2.5);

            if (fire.locked) {
                g2.setColor(new Color(255, 215, 0, 200));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
                g2.setStroke(new BasicStroke(1f));
            }

            BufferedImage sprite = AssetManager.getInstance().getImage(Config.IMG_FIRE);
            if (sprite != null) {
                int size = r * 2 + 12 + flicker;
                g2.drawImage(sprite, cx - size / 2, cy - size / 2 - 2, size, size, null);
            } else {
                Polygon flame = new Polygon(
                        new int[]{cx, cx - r, cx, cx + r},
                        new int[]{cy - r - 5 + flicker, cy + r / 2, cy + r, cy + r / 2}, 4
                );
                g2.setColor(new Color(242, 92, 25));
                g2.fillPolygon(flame);
            }
        }

        /**
         * Menggambar ScoreOrb hasil eliminasi Destroyer atau pemadaman api
         * dengan animasi mengambang naik-turun (bobbing) yang halus.
         */
        private void drawScoreOrb(Graphics2D g2, GameRenderState.EntitySnapshot orb) {
            int cx = (int) orb.x;
            int bobY = (int) Math.round(Math.sin(orb.animPhase) * 3.0);
            int cy = (int) orb.y + bobY;
            int r = (int) orb.radius;
            boolean fromDestroyer = "DESTROYER".equals(orb.type);

            BufferedImage sprite = AssetManager.getInstance().getImage(
                    fromDestroyer ? Config.IMG_FX_ORB_DESTROYER : Config.IMG_FX_ORB_FIRE
            );
            if (sprite != null) {
                int size = r * 2 + 12;
                g2.drawImage(sprite, cx - size / 2, cy - size / 2, size, size, null);
            } else {
                g2.setColor(fromDestroyer ? new Color(255, 204, 24) : new Color(56, 189, 248));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }
        }

        /**
         * Menggambar proyektil bola air yang meluncur menuju target terkunci.
         */
        private void drawWaterProjectile(Graphics2D g2, GameRenderState.EntitySnapshot water) {
            int cx = (int) water.x;
            int cy = (int) water.y;
            int r = (int) water.radius;

            BufferedImage sprite = AssetManager.getInstance().getImage(Config.IMG_FX_WATER_ORB);
            if (sprite != null) {
                int size = r * 2 + 12;
                g2.drawImage(sprite, cx - size / 2, cy - size / 2, size, size, null);
            } else {
                g2.setColor(waterFill);
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }
        }

        /**
         * Menggambar area lingkaran Jurus Hujan [2] memakai sprite fx_rain_ring.png
         * yang berputar lembut beserta tetesan hujan miring yang turun deras.
         */
        private void drawRainZone(Graphics2D g2, GameRenderState.RainZoneSnapshot rain) {
            int cx = (int) rain.x;
            int cy = (int) rain.y;
            int r = (int) rain.radius;
            float fade = (float) Math.max(0.0, Math.min(1.0, (1.0 - rain.progress) * 1.15));

            BufferedImage ringSprite = AssetManager.getInstance().getImage(Config.IMG_FX_RAIN_RING);
            if (ringSprite != null) {
                Graphics2D rg = (Graphics2D) g2.create();
                rg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade * 0.85f));
                rg.translate(cx, cy);
                rg.rotate(rain.progress * 1.4);
                rg.drawImage(ringSprite, -r, -r, r * 2, r * 2, null);
                rg.dispose();
            } else {
                int alpha = Math.max(0, (int) ((1.0 - rain.progress) * 145));
                g2.setColor(new Color(45, 168, 245, alpha));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }

            // Garis-garis hujan deras berkilau di dalam radius lingkaran
            int dropAlpha = Math.max(0, (int) (fade * 215));
            g2.setColor(new Color(185, 244, 255, dropAlpha));
            g2.setStroke(new BasicStroke(1.8f));
            for (int i = 0; i < 32; i++) {
                double angle = (i * 1.9 + rain.progress * 6.5);
                double dist = ((i * 37) % r) * 0.92;
                int rx = cx + (int) (Math.cos(angle) * dist);
                int ry = cy + (int) (Math.sin(angle) * dist);
                g2.drawLine(rx, ry - 13, rx - 5, ry + 8);
            }
            g2.setStroke(new BasicStroke(1f));
        }

        /**
         * Menggambar animasi ledakan yang membesar dan memudar secara bertahap
         * mengikuti nilai progress (0.0 -> 1.0).
         */
        private void drawExplosion(Graphics2D g2, GameRenderState.ExplosionSnapshot ex) {
            int r = Math.max(12, (int) (ex.maxRadius * (0.25 + ex.progress * 0.85)));
            float fade = (float) Math.max(0.0, Math.min(1.0, 1.0 - ex.progress));

            BufferedImage blast = AssetManager.getInstance().getImage(Config.IMG_FX_EXPLOSION);
            if (blast != null) {
                Composite oldComp = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fade));
                g2.drawImage(blast, (int) ex.x - r, (int) ex.y - r, r * 2, r * 2, null);
                g2.setComposite(oldComp);
            } else {
                int alpha = Math.max(0, (int) (fade * 210));
                g2.setColor(new Color(255, 92, 36, alpha / 2));
                g2.fillOval((int) ex.x - r, (int) ex.y - r, r * 2, r * 2);
            }
        }

        /**
         * Menggambar efek overlay kilatan petir dan sambaran halilintar saat cuaca mendung menyambar.
         */
        private void drawLightningOverlay(Graphics2D g2) {
            // Kilatan cahaya petir biru-emas lembut di seluruh arena
            g2.setColor(new Color(208, 240, 255, 78));
            g2.fillRect(0, 0, Config.GAME_WIDTH, Config.GAME_HEIGHT);

            BufferedImage bolt = AssetManager.getInstance().getImage(Config.IMG_FX_LIGHTNING);
            if (bolt != null) {
                g2.drawImage(bolt, (Config.GAME_WIDTH / 2) - 96, -8, 192, 340, null);
            } else {
                g2.setColor(new Color(255, 255, 225, 225));
                g2.setStroke(new BasicStroke(3.2f));
                int[] xs = {465, 442, 468, 435, 456};
                int[] ys = {0, 52, 92, 148, 200};
                g2.drawPolyline(xs, ys, xs.length);
                g2.setStroke(new BasicStroke(1f));
            }
        }

        /**
         * Menggambar lencana kata target di atas kepala entitas (api, tanaman, Destroyer, atau Boss).
         * Huruf yang sudah berhasil diketik diwarnai hijau terang, sedangkan sisanya putih.
         */
        private void drawWordBadge(
                Graphics2D g2,
                double ex,
                double ey,
                double radius,
                String word,
                int matchedLength,
                boolean locked,
                boolean targetedByWater,
                boolean readyToHarvest
        ) {
            if (word == null || word.isEmpty()) {
                return;
            }

            // Tanpa emoji bintang saat mekar (bunga mekar & bingkai emas sudah cukup jelas)
            String displayText = targetedByWater ? "AIR!" : word;
            g2.setFont(ThemeFonts.mono(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();

            int textWidth = fm.stringWidth(displayText);
            int padX = 6;
            int boxW = textWidth + padX * 2;
            int boxH = 19;
            int boxX = (int) ex - boxW / 2;
            int boxY = (int) ey - (int) radius - boxH - 8;

            // Pilih warna latar lencana sesuai prioritas status entitas
            if (targetedByWater) {
                g2.setColor(new Color(20, 128, 196, 225));
            } else if (readyToHarvest) {
                g2.setColor(new Color(145, 102, 12, 235));
            } else if (locked) {
                g2.setColor(new Color(22, 74, 46, 240));
            } else {
                g2.setColor(new Color(18, 24, 28, 215));
            }
            g2.fillRoundRect(boxX, boxY, boxW, boxH, 7, 7);

            g2.setColor(readyToHarvest ? new Color(255, 232, 95)
                    : (locked ? new Color(255, 215, 0) : new Color(255, 255, 255, 145)));
            g2.setStroke(new BasicStroke((locked || readyToHarvest) ? 1.8f : 1f));
            g2.drawRoundRect(boxX, boxY, boxW, boxH, 7, 7);
            g2.setStroke(new BasicStroke(1f));

            int textX = boxX + padX;
            int textY = boxY + 14;

            // Tampilkan label "AIR!" jika proyektil air sudah mengarah ke target, atau teks kata target per bagian
            if (targetedByWater) {
                g2.setColor(new Color(215, 248, 255));
                g2.drawString(displayText, textX, textY);
            } else {
                // Pisahkan kata menjadi bagian yang sudah cocok (hijau) dan sisa yang belum diketik (putih)
                int matched = Math.min(matchedLength, word.length());
                String donePart = word.substring(0, matched);
                String remainPart = word.substring(matched);

                int curX = textX;
                if (!donePart.isEmpty()) {
                    g2.setColor(new Color(110, 255, 145));
                    g2.drawString(donePart, curX, textY);
                    curX += fm.stringWidth(donePart);
                }
                g2.setColor(Color.WHITE);
                g2.drawString(remainPart, curX, textY);
            }
        }

        /**
         * Menggambar teks umpan balik melayang (seperti +skor, +koin, atau peringatan)
         * berwarna hijau untuk efek positif dan merah-oranye untuk efek negatif.
         */
        private void drawFloatingText(Graphics2D g2, GameRenderState.FloatingTextSnapshot ft) {
            g2.setFont(ThemeFonts.display(13));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (int) ft.x - fm.stringWidth(ft.text) / 2;
            int ty = (int) ft.y;

            g2.setColor(new Color(0, 0, 0, 185));
            g2.drawString(ft.text, tx + 1, ty + 1);
            g2.setColor(ft.positive ? new Color(130, 255, 155) : new Color(255, 115, 95));
            g2.drawString(ft.text, tx, ty);
        }

        /**
         * Menggambar panel progres Wave/Boss di bagian atas tengah beserta kotak masukan
         * kata (typing buffer) dan kursor blok pixel yang berkedip.
         */
        private void drawWaveBar(Graphics2D g2, GameRenderState state) {
            int frameW = 316;
            int frameH = 58;
            int frameX = (Config.GAME_WIDTH - frameW) / 2;
            int frameY = 5;

            int barW = 248;
            int barH = 10;
            int barX = (Config.GAME_WIDTH - barW) / 2;
            int barY = 39;

            boolean isBossWave = (state.boss != null);
            // Judul Wave bersih tanpa tambahan teks status cuaca "(Mendung)" dll.
            String waveTitle = isBossWave
                    ? "WAVE " + state.currentWave + " - BOSS AKHIR (" + state.boss.hp + "/" + state.boss.maxHp + ")"
                    : ("WAVE " + state.currentWave);

            // Bingkai Loading Wave bergaya 16-bit pixel art (sudut bertingkat, tanpa anti-aliasing)
            Color borderCol = isBossWave
                    ? new Color(0xFF, 0x52, 0x3B)
                    : (state.lightningActive ? new Color(0xFF, 0xD8, 0x62) : new Color(0x5D, 0xD6, 0x96));
            Color innerTrim = isBossWave ? new Color(0xF0, 0x98, 0x54) : new Color(0xFF, 0xD8, 0x62);
            drawPixelPanel(g2, frameX, frameY, frameW, frameH, 3,
                    new Color(0x16, 0x23, 0x28, 232),
                    new Color(0x1C, 0x4F, 0x43, 215),
                    borderCol,
                    innerTrim);

            // Ornamen daun pixel di sisi luar kiri & kanan serta permata mint tepat di tengah ruang samping bar
            drawPixelLeafAccent(g2, frameX - 10, frameY + 24, 2, false);
            drawPixelLeafAccent(g2, frameX + frameW, frameY + 24, 2, true);
            Color gemCol = isBossWave ? new Color(0xFF, 0x52, 0x3B) : new Color(0x9E, 0xF8, 0xF6);
            drawPixelGem(g2, frameX + 20, barY + barH / 2, gemCol);
            drawPixelGem(g2, frameX + frameW - 20, barY + barH / 2, gemCol);

            // Judul Wave diberi jarak lega di bawah garis trim emas atas (frameY + 9 = 14)
            g2.setFont(ThemeFonts.display(12));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(isBossWave ? new Color(0xFF, 0xA0, 0x8C)
                    : (state.lightningActive ? new Color(0xFF, 0xF0, 0xA6) : new Color(0xD4, 0xFC, 0xE0)));
            g2.drawString(waveTitle, (Config.GAME_WIDTH - fm.stringWidth(waveTitle)) / 2, 29);

            // Track & isi bar progres Wave/Boss bergaya pixel art (stepped blok 4px, tanpa gradasi halus)
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            // Outline luar track
            pg.setColor(new Color(0x1E, 0x33, 0x30));
            pg.fillRect(barX - 2, barY - 2, barW + 4, barH + 4);
            // Bagian dalam gelap
            pg.setColor(new Color(0x13, 0x36, 0x38));
            pg.fillRect(barX, barY, barW, barH);
            pg.setColor(new Color(0x16, 0x23, 0x28));
            pg.fillRect(barX, barY, barW, 2);

            int rawFill = (int) (barW * Math.max(0.0, Math.min(1.0, state.waveProgress)));
            // Snap lebar isi ke kelipatan 4px agar tampak seperti blok loading pixel
            int fillW = (rawFill / 4) * 4;
            if (rawFill > 0 && fillW == 0) {
                fillW = 4;
            }
            if (fillW > 0) {
                int seg = 4;
                for (int sx = 0; sx < fillW; sx += seg) {
                    double t = (double) sx / barW;
                    Color baseCol;
                    Color hiCol;
                    if (isBossWave) {
                        baseCol = (t < 0.35) ? new Color(0xF0, 0x98, 0x54)
                                : (t < 0.72 ? new Color(0xFF, 0x52, 0x3B) : new Color(0xD1, 0x24, 0x2B));
                        hiCol = (t < 0.35) ? new Color(0xFF, 0xD8, 0x62) : new Color(0xFF, 0xA0, 0x8C);
                    } else {
                        baseCol = (t < 0.35) ? new Color(0x6C, 0xB3, 0x48)
                                : (t < 0.70 ? new Color(0x97, 0xCF, 0x48)
                                : (t < 0.88 ? new Color(0xC2, 0xE6, 0x50) : new Color(0xFF, 0xD8, 0x62)));
                        hiCol = (t < 0.70) ? new Color(0xE4, 0xF5, 0x7A) : new Color(0xFF, 0xF0, 0xA6);
                    }
                    int wBlock = Math.min(seg, fillW - sx);
                    pg.setColor(baseCol);
                    pg.fillRect(barX + sx, barY, wBlock, barH);
                    pg.setColor(hiCol);
                    pg.fillRect(barX + sx, barY, wBlock, 3);
                    // Garis pemisah notch halus setiap 12px
                    if ((sx + wBlock) < fillW && ((sx + wBlock) % 12 == 0)) {
                        pg.setColor(new Color(0x1E, 0x33, 0x30, 95));
                        pg.fillRect(barX + sx + wBlock - 1, barY, 1, barH);
                    }
                }
            }
            pg.dispose();

            // Kotak masukan (card ngetik) bergaya 16-bit pixel art tanpa teks instruksi berlebih
            int typeW = 196;
            int typeH = 26;
            int typeX = (Config.GAME_WIDTH - typeW) / 2;
            int typeY = 67;

            Color typeBg = state.wrongKeyFlash ? new Color(0x6E, 0x2E, 0x18, 236) : new Color(0x13, 0x36, 0x38, 230);
            Color typeTop = state.wrongKeyFlash ? new Color(0xA3, 0x4A, 0x22, 220) : new Color(0x1C, 0x4F, 0x43, 210);
            Color typeBorder = state.wrongKeyFlash ? new Color(0xFF, 0x52, 0x3B) : new Color(0x5D, 0xD6, 0x96);
            drawPixelPanel(g2, typeX, typeY, typeW, typeH, 2, typeBg, typeTop, typeBorder, null);

            g2.setFont(ThemeFonts.mono(Font.BOLD, 13));
            FontMetrics tfm = g2.getFontMetrics();
            int textW = tfm.stringWidth(state.typedBuffer);
            int textX = typeX + (typeW - textW) / 2;
            int textY = typeY + 17;
            g2.setColor(state.wrongKeyFlash ? new Color(0xFF, 0xD4, 0xC8) : new Color(0xFF, 0xFB, 0xE0));
            if (!state.typedBuffer.isEmpty()) {
                g2.drawString(state.typedBuffer, textX, textY);
            }

            // Kursor blok pixel kedip agar teks tetap diam di tengah tanpa bergeser
            boolean showCaret = ((int) (state.worldTime * 2.4) % 2 == 0);
            if (showCaret) {
                Graphics2D cg = (Graphics2D) g2.create();
                cg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                cg.setColor(state.typedBuffer.isEmpty()
                        ? new Color(0x9A, 0xF0, 0xB8)
                        : new Color(0xFF, 0xD8, 0x62));
                int caretX = textX + textW + (state.typedBuffer.isEmpty() ? -2 : 2);
                cg.fillRect(caretX, typeY + 7, 4, 12);
                cg.dispose();
            }
        }

        /**
         * Menggambar kartu HUD pojok kanan atas bergaya 16-bit pixel art (sudut bertingkat,
         * border zamrud, aksen emas, permata sudut pixel):
         * - Baris 1: nama pemain (dengan strip header zamrud)
         * - Baris 2 (1 baris penuh): simbol piala achievement
         * - Baris 3: simbol koin & simbol tetes air (water boost)
         * - Baris 4: simbol destroyer & simbol api (fire)
         */
        private void drawHud(Graphics2D g2, GameRenderState state) {
            int w = 222;
            int h = 132;
            int x = Config.GAME_WIDTH - w - 10;
            int y = 6;

            // Panel Biopunk 16-bit pixel art tajam (selaras dengan loading wave & card ngetik)
            // Garis trim emas berada di x+9..x+w-10 dan y+9..y+h-10, seluruh isi ditempatkan rapi di dalamnya
            drawPixelPanel(g2, x, y, w, h, 3,
                    new Color(0x16, 0x23, 0x28, 234),
                    new Color(0x1C, 0x4F, 0x43, 225),
                    new Color(0x5D, 0xD6, 0x96),
                    new Color(0xFF, 0xD8, 0x62));

            // Strip header gelap di dalam garis trim emas (tidak menimpa garis emas) & garis pemisah pixel
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            pg.setColor(new Color(0x1C, 0x4F, 0x43, 185));
            pg.fillRect(x + 11, y + 11, w - 22, 22);
            pg.setColor(new Color(0x2F, 0xB0, 0x7E, 175));
            pg.fillRect(x + 11, y + 34, w - 22, 2);
            pg.setColor(new Color(0x1E, 0x33, 0x30));
            pg.fillRect(x + 11, y + 36, w - 22, 1);
            pg.dispose();

            // Permata/rivet sudut pixel tepat pada sudut garis trim emas (emas di atas, aqua-cyan di bawah)
            drawPixelGem(g2, x + 10, y + 10, new Color(0xFF, 0xD8, 0x62));
            drawPixelGem(g2, x + w - 11, y + 10, new Color(0xFF, 0xD8, 0x62));
            drawPixelGem(g2, x + 10, y + h - 11, new Color(0x52, 0xE6, 0xE2));
            drawPixelGem(g2, x + w - 11, y + h - 11, new Color(0x52, 0xE6, 0xE2));

            // Baris 1: Nama Player (terpusat vertikal di dalam strip header)
            g2.setFont(ThemeFonts.display(12));
            g2.setColor(new Color(0xD4, 0xFC, 0xE0));
            g2.drawString(state.username, x + 18, y + 26);

            AssetManager assets = AssetManager.getInstance();

            // Baris 2 (1 baris penuh khusus Piala Achievement agar lega)
            drawHudStatItem(g2, assets.getImage(Config.IMG_HUD_ACHIEVEMENT), x + 16, y + 41,
                    state.totalAchievement + " (+" + state.sessionAchievement + ")", new Color(0xFF, 0xFB, 0xE0));

            // Baris 3: [Simbol Koin]  |  [Simbol Air Water Boost]
            String coinTxt = state.coins + (state.overdriveActive ? " 2x" : "");
            drawHudStatItem(g2, assets.getImage(Config.IMG_HUD_COIN), x + 16, y + 68,
                    coinTxt, new Color(0xFF, 0xD8, 0x62));

            drawHudStatItem(g2, assets.getImage(Config.IMG_HUD_WATER), x + 118, y + 68,
                    "+" + state.waterBoostPercent + "%", new Color(0x9E, 0xF8, 0xF6));

            // Baris 4: [Simbol Destroyer]  |  [Simbol Fire] (jarak bawah lega 6px di atas trim emas)
            drawHudStatItem(g2, assets.getImage(Config.IMG_HUD_DESTROYER), x + 16, y + 95,
                    String.valueOf(state.sessionDestroyer), new Color(0xFF, 0xA0, 0x8C));

            drawHudStatItem(g2, assets.getImage(Config.IMG_HUD_FIRE), x + 118, y + 95,
                    String.valueOf(state.sessionFire), new Color(0xF0, 0x98, 0x54));
        }

        /**
         * Menggambar satu baris item statistik pada HUD berupa ikon pixel 20x20 dan teks nilainya.
         */
        private void drawHudStatItem(Graphics2D g2, BufferedImage icon, int x, int y, String value, Color textColor) {
            int iconSize = 20;
            if (icon != null) {
                g2.drawImage(icon, x, y, iconSize, iconSize, null);
            }
            g2.setFont(ThemeFonts.display(12));
            g2.setColor(textColor);
            g2.drawString(value, x + iconSize + 6, y + 14);
        }

        /**
         * Menggambar panel kotak bertingkat (chamfered) bergaya 16-bit pixel art tanpa anti-aliasing.
         *
         * @param p ukuran 1 blok pixel (misal 2 atau 3)
         * @param innerTrim warna garis aksen dalam opsional (boleh null untuk panel ringkas)
         */
        private void drawPixelPanel(
                Graphics2D g2, int x, int y, int w, int h, int p,
                Color bg, Color topBevel, Color border, Color innerTrim
        ) {
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            // Bayangan jatuh pixel lembut di bawah & kanan
            pg.setColor(new Color(0x16, 0x23, 0x28, 115));
            pg.fillRect(x + p, y + h, w - p * 2, p);
            pg.fillRect(x + w, y + p, p, h - p);

            // Lapisan outline luar gelap (#1E3330) dengan sudut bertingkat 1 blok pixel
            pg.setColor(new Color(0x1E, 0x33, 0x30));
            pg.fillRect(x + p, y, w - p * 2, h);
            pg.fillRect(x, y + p, w, h - p * 2);

            // Lapisan border utama (zamrud / emas / koral)
            pg.setColor(border);
            pg.fillRect(x + p, y + p, w - p * 2, h - p * 2);

            // Isi latar belakang panel
            int inX = x + p * 2;
            int inY = y + p * 2;
            int inW = w - p * 4;
            int inH = h - p * 4;
            if (inW > 0 && inH > 0) {
                pg.setColor(bg);
                pg.fillRect(inX, inY, inW, inH);
                // Bevel atas tipis agar panel terasa berdimensi 16-bit
                pg.setColor(topBevel);
                pg.fillRect(inX, inY, inW, p);
                // Garis aksen emas tipis di bagian dalam jika diminta
                if (innerTrim != null && inW > p * 2 && inH > p * 2) {
                    pg.setColor(new Color(innerTrim.getRed(), innerTrim.getGreen(), innerTrim.getBlue(), 150));
                    pg.fillRect(inX + p, inY + p, inW - p * 2, 1);
                    pg.fillRect(inX + p, inY + inH - p - 1, inW - p * 2, 1);
                    pg.fillRect(inX + p, inY + p, 1, inH - p * 2);
                    pg.fillRect(inX + inW - p - 1, inY + p, 1, inH - p * 2);
                }
            }
            pg.dispose();
        }

        /**
         * Ornamen daun pixel-art kecil (5x5 blok) di sisi kiri/kanan frame Wave Bar.
         */
        private void drawPixelLeafAccent(Graphics2D g2, int x, int y, int p, boolean flipRight) {
            // Bitmap ASCII daun 5x5 ('.'=kosong, 'o'=outline, 'L'=highlight lime, 'G'=hijau, 'D'=hijau gelap)
            final String[] rows = {
                    "..oo.",
                    ".oLGo",
                    "oLGG.",
                    ".oDGo",
                    "..oo."
            };
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            for (int r = 0; r < rows.length; r++) {
                String row = rows[r];
                for (int c = 0; c < row.length(); c++) {
                    char ch = row.charAt(flipRight ? (row.length() - 1 - c) : c);
                    if (ch == '.') {
                        continue;
                    }
                    if (ch == 'o') {
                        pg.setColor(new Color(0x1E, 0x33, 0x30));
                    } else if (ch == 'L') {
                        pg.setColor(new Color(0xC2, 0xE6, 0x50));
                    } else if (ch == 'G') {
                        pg.setColor(new Color(0x6C, 0xB3, 0x48));
                    } else {
                        pg.setColor(new Color(0x2B, 0x6E, 0x4A));
                    }
                    pg.fillRect(x + c * p, y + r * p, p, p);
                }
            }
            pg.dispose();
        }

        /**
         * Ornamen permata sudut pixel-art mungil (bentuk belah ketupat 3x3 blok).
         */
        private void drawPixelGem(Graphics2D g2, int cx, int cy, Color col) {
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int p = 2;
            pg.setColor(new Color(0x1E, 0x33, 0x30));
            pg.fillRect(cx - 1, cy - 1 - p, p, p);
            pg.fillRect(cx - 1 - p, cy - 1, p, p);
            pg.fillRect(cx - 1 + p, cy - 1, p, p);
            pg.fillRect(cx - 1, cy - 1 + p, p, p);
            pg.setColor(col);
            pg.fillRect(cx - 1, cy - 1, p, p);
            pg.setColor(new Color(0xFF, 0xFB, 0xE0));
            pg.fillRect(cx - 1, cy - 1, 1, 1);
            pg.dispose();
        }

        /**
         * Menggambar 6 Elemen Kartu Jurus Biopunk memakai aset kartu (skill_card_bg/active)
         * dan 6 medali ikon jurus pixel art 16-bit (assets/images_pixel/ui/skills/):
         * - Kiri (3 Jurus Koin): [1] Sync, [2] Hujan, [3] Akar
         * - Kanan (3 Jurus Panen): [4] Embun, [5] Perisai, [6] Spora
         */
        private void drawSkillSlots(Graphics2D g2, GameRenderState state) {
            int cardW = 108;
            int cardH = 52;
            int y = Config.GAME_HEIGHT - 80;

            // 3 Kartu Jurus Koin [1..3]
            drawBiopunkSkillCard(g2, 12, y, cardW, cardH, 1, "Sync", Config.COST_SKILL_COLONY + "c",
                    state.coins >= Config.COST_SKILL_COLONY, state.colonySyncActive, new Color(248, 198, 78));
            drawBiopunkSkillCard(g2, 123, y, cardW, cardH, 2, "Hujan", Config.COST_SKILL_RAIN + "c",
                    state.coins >= Config.COST_SKILL_RAIN, state.rainRevealActive, new Color(96, 224, 255));
            drawBiopunkSkillCard(g2, 234, y, cardW, cardH, 3, "Akar", Config.COST_SKILL_ROOTS + "c",
                    state.coins >= Config.COST_SKILL_ROOTS, state.rootsFreezeActive, new Color(118, 234, 126));

            // 3 Kartu Jurus Panen Eksklusif [4..6]
            drawBiopunkSkillCard(g2, 356, y, cardW, cardH, 4, "Embun", "x" + state.stockHydroPulse,
                    state.stockHydroPulse > 0, false, new Color(108, 246, 248));
            drawBiopunkSkillCard(g2, 467, y, cardW, cardH, 5, "Perisai", "x" + state.stockEcoBarrier,
                    state.stockEcoBarrier > 0, state.barrierActive, new Color(255, 226, 92));
            drawBiopunkSkillCard(g2, 578, y, cardW, cardH, 6, "Spora", "x" + state.stockSporeOverdrive,
                    state.stockSporeOverdrive > 0, state.overdriveActive, new Color(230, 146, 255));
        }

        /**
         * Menggambar satu kartu jurus Biopunk menggunakan aset kartu (skill_card_bg/active)
         * dan simbol medali pixel art 16-bit (icon_*.png) serta tipografi bertema Solarpunk.
         * Kartu diredupkan (opasitas 58%) apabila jurus belum dapat dipakai dan tidak sedang aktif.
         */
        private void drawBiopunkSkillCard(
                Graphics2D g2,
                int x,
                int y,
                int w,
                int h,
                int slotNum,
                String name,
                String badgeText,
                boolean available,
                boolean activeNow,
                Color accent
        ) {
            BufferedImage cardImg = AssetManager.getInstance().getImage(
                    activeNow ? Config.IMG_UI_SKILL_CARD_ACTIVE : Config.IMG_UI_SKILL_CARD
            );

            Composite oldComp = g2.getComposite();
            if (!available && !activeNow) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.58f));
            }
            if (cardImg != null) {
                g2.drawImage(cardImg, x, y, w, h, null);
            } else {
                g2.setColor(activeNow ? new Color(26, 66, 48, 240) : new Color(18, 36, 30, 232));
                g2.fillRoundRect(x, y, w, h, 10, 10);
                g2.setColor(accent);
                g2.drawRoundRect(x, y, w, h, 10, 10);
            }

            // Medali simbol jurus pixel art 16-bit di sisi kiri kartu
            BufferedImage iconImg = AssetManager.getInstance().getSkillIcon(slotNum);
            if (iconImg != null) {
                g2.drawImage(iconImg, x + 9, y + 8, 36, 36, null);
            }
            g2.setComposite(oldComp);

            // Lencana tombol angka [1..6] pixel tajam di pojok kiri atas medali
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            pg.setColor(new Color(0x1E, 0x33, 0x30));
            pg.fillRect(x + 4, y + 3, 17, 16);
            pg.setColor(available || activeNow ? accent : new Color(0x71, 0x80, 0x94));
            pg.fillRect(x + 5, y + 4, 15, 14);
            g2.setFont(ThemeFonts.display(10));
            g2.setColor(new Color(0x16, 0x23, 0x28));
            g2.drawString(String.valueOf(slotNum), x + 9, y + 14);

            // Nama jurus & kapsul biaya/stok pixel di sisi kanan medali
            g2.setFont(ThemeFonts.display(12));
            g2.setColor(available || activeNow ? new Color(0xFF, 0xFB, 0xE0) : new Color(0x9A, 0xA8, 0xB8));
            g2.drawString(name, x + 48, y + 21);

            String statusText = activeNow ? "AKTIF" : badgeText;
            g2.setFont(ThemeFonts.ui(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int pillW = Math.max(38, fm.stringWidth(statusText) + 10);
            pg.setColor(new Color(0x1E, 0x33, 0x30, 190));
            pg.fillRect(x + 47, y + 26, pillW + 2, 18);
            pg.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), available || activeNow ? 64 : 26));
            pg.fillRect(x + 48, y + 27, pillW, 16);
            pg.dispose();
            g2.setColor(available || activeNow ? accent : new Color(0x9A, 0xA8, 0xB8));
            g2.drawString(statusText, x + 53, y + 39);
        }

        /**
         * Menggambar pita petunjuk tombol pintas (shortcut) di bagian paling bawah layar arena.
         */
        private void drawFooterHint(Graphics2D g2, GameRenderState state) {
            g2.setColor(new Color(10, 26, 22, 224));
            g2.fillRect(0, Config.GAME_HEIGHT - 24, Config.GAME_WIDTH, 24);

            g2.setFont(ThemeFonts.ui(Font.BOLD, 12));
            g2.setColor(new Color(216, 248, 224));
            String audioLabel = state.audioMuted ? "MUTED" : "ON";
            String hint = "[A-Z] Tembak/Panen  |  [1-3] Jurus Koin  |  [4-6] Jurus Panen  |  [F9] Audio: "
                    + audioLabel + "  |  [F10] Demo Boss  |  [SPACE] Menu";
            FontMetrics hfm = g2.getFontMetrics();
            g2.drawString(hint, (Config.GAME_WIDTH - hfm.stringWidth(hint)) / 2, Config.GAME_HEIGHT - 8);
        }
    }
}
