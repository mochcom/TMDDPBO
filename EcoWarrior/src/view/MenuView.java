/*
 * Saya Moch Fadillah Pratama sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi Objek
 * untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah
 * dispesifikasikan. Aamiin.
 */

/***************************************************
 * Filename   : MenuView.java
 * Deskripsi  : Package view (GUI Swing JFrame - Passive View) untuk Menu Utama
 *              Eco Warrior bergaya Solarpunk Biopunk dengan latar bergerak
 *              partikel spora cahaya, tabel tachievement read-only, input
 *              Username, tombol Play & Quit, serta kontrol volume BGM.
 ***************************************************/

package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import presenter.MenuContract;
import util.AssetManager;
import util.Config;
import util.ThemeFonts;

/**
 * Tampilan Menu Utama Eco Warrior bertema Solarpunk Biopunk.
 * Menerapkan pola Passive View murni: 0% import paket model dan 0% akses SoundManager,
 * seluruh aksi diteruskan lewat kontrak MenuContract.Presenter.
 */
public class MenuView extends JFrame implements MenuContract.View {

    /**
     * Callback navigasi untuk langsung masuk ke arena permainan
     * yang disuntikkan oleh Main saat tombol Play diproses.
     */
    public interface GameLaunchListener {
        /**
         * Dipanggil saat sesi permainan siap dimulai dengan data pemain terpilih.
         *
         * @param username            nama pemain yang akan masuk arena
         * @param previousAchievement total achievement sebelumnya (0 jika pemain baru)
         * @param isNewPlayer         true jika username belum pernah tersimpan di database
         */
        void onLaunchGame(String username, int previousAchievement, boolean isNewPlayer);
    }

    /** Daftar judul kolom pada tabel riwayat pencapaian (tachievement). */
    private static final String[] TABLE_COLUMNS = {
            "Username", "Achievement", "Destroyer", "Fire"
    };

    // Palet Solarpunk Biopunk (zamrud gelap, mint bercahaya, emas surya, krem hangat)
    /** Warna hijau zamrud cadangan untuk tombol apabila sprite tombol gagal dimuat. */
    private static final Color COLOR_EMERALD_BTN = new Color(36, 138, 84);
    /** Warna merah bata palet tombol keluar (cadangan tema). */
    private static final Color COLOR_QUIT_BTN = new Color(172, 58, 52);
    /** Warna aksen emas surya untuk teks header tabel, label volume, dan bingkai cadangan. */
    private static final Color COLOR_GOLD_ACCENT = new Color(246, 212, 92);
    /** Warna teks hijau mint terang pada palet tema (cadangan). */
    private static final Color COLOR_MINT_TEXT = new Color(188, 250, 206);
    /** Warna latar belakang header kolom tabel tachievement. */
    private static final Color COLOR_TABLE_HEADER = new Color(28, 76, 54);
    /** Warna latar belakang baris tabel tachievement. */
    private static final Color COLOR_TABLE_BG = new Color(242, 250, 244);
    /** Warna sorotan hijau lembut ketika baris tabel dipilih pengguna. */
    private static final Color COLOR_TABLE_SELECT = new Color(184, 232, 198);

    /** Referensi Presenter pengendali logika Menu Utama sesuai pola MVP (Passive View). */
    private MenuContract.Presenter presenter;
    /** Listener eksternal dari Main untuk beralih dari Menu Utama ke arena permainan. */
    private GameLaunchListener gameLaunchListener;

    /** Kolom input teks untuk mengetikkan atau menampilkan Username terpilih. */
    private JTextField usernameField;
    /** Model data read-only penampung baris tabel tachievement. */
    private DefaultTableModel tableModel;
    /** Komponen tabel Swing penampil daftar skor pemain dari database. */
    private JTable achievementTable;
    /** Tombol utama untuk memulai sesi permainan langsung ke arena. */
    private JButton playButton;
    /** Tombol untuk keluar dari aplikasi. */
    private JButton quitButton;

    /** Slider pengaturan volume BGM (0-100%) dengan UI sulur dan bunga botani kustom. */
    private JSlider volumeSlider;
    /** Label persentase angka volume BGM di sisi kanan slider. */
    private JLabel volumeValueLabel;
    /** Tombol ikon speaker untuk mengaktifkan/mematikan mode bisu (mute/unmute). */
    private JButton muteButton;
    /** Implementasi UI kustom slider volume bertema sulur & bunga pixel art. */
    private BotanicalVolumeSliderUI volumeSliderUI;
    /** Status lokal apakah audio sedang dibisukan (disinkronkan oleh Presenter). */
    private boolean audioMutedState;
    /** Flag penjaga agar pembaruan UI audio dari Presenter tidak memicu event listener balik. */
    private boolean updatingAudioUi;

    // Timer animasi latar Solarpunk (partikel cahaya & daun melayang halus di menu)
    /** Panel latar utama berisi gambar menu, spora melayang, dan dedaunan pojok/bawah. */
    private SolarpunkBackdropPanel backdropPanel;
    /** Timer Swing (~25 FPS, interval 40 ms) penggerak animasi latar Menu Utama. */
    private Timer backdropTimer;

    /**
     * Konstruktor MenuView.
     * Menetapkan judul, ukuran minimum/awal jendela, membangun seluruh komponen GUI,
     * mendaftarkan event listener, lalu menjalankan animasi latar belakang.
     */
    public MenuView() {
        setTitle(Config.APP_TITLE + " - Main Menu (Solarpunk Biopunk)");
        // Penutupan jendela didelegasikan ke Presenter agar timer berhenti rapi
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(780, 560));
        setPreferredSize(new Dimension(980, 620));

        initComponents();
        initListeners();
        startBackdropAnimation();

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Membangun tampilan Menu Utama bertema Solarpunk Biopunk dengan latar gambar
     * dan kartu semi-transparan di bagian tengah.
     */
    private void initComponents() {
        backdropPanel = new SolarpunkBackdropPanel();
        // Gunakan GridBagLayout agar kartu tetap ramping di tengah sehingga kedua tower di kiri & kanan terlihat utuh
        backdropPanel.setLayout(new GridBagLayout());
        backdropPanel.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Kartu Biopunk Solarpunk bergaya 16-bit JRPG pixel art (sudut bertingkat, tanpa anti-aliasing)
        JPanel cardPanel = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int w = getWidth();
                int h = getHeight();
                int p = 4; // Ukuran 1 blok pixel bingkai utama
                int bx = 4;
                int by = 4;
                int bw = w - 12;
                int bh = h - 12;

                // Bayangan jatuh pixel di bawah & kanan kartu
                g2.setColor(new Color(0x16, 0x23, 0x28, 145));
                g2.fillRect(bx + p, by + bh, bw - p * 2, p);
                g2.fillRect(bx + bw, by + p, p, bh - p);

                // Outline luar gelap (#1E3330) dengan sudut bertingkat 1 blok pixel
                g2.setColor(new Color(0x1E, 0x33, 0x30));
                g2.fillRect(bx + p, by, bw - p * 2, bh);
                g2.fillRect(bx, by + p, bw, bh - p * 2);

                // Border utama zamrud (#5DD696) + highlight atas/kiri (#9AF0B8)
                g2.setColor(new Color(0x5D, 0xD6, 0x96));
                g2.fillRect(bx + p, by + p, bw - p * 2, bh - p * 2);
                g2.setColor(new Color(0x9A, 0xF0, 0xB8));
                g2.fillRect(bx + p, by + p, bw - p * 2, 2);
                g2.fillRect(bx + p, by + p, 2, bh - p * 2);

                // Isi kartu gelap (#162328) + pita bevel atas (#1C4F43)
                int inX = bx + p * 2;
                int inY = by + p * 2;
                int inW = bw - p * 4;
                int inH = bh - p * 4;
                g2.setColor(new Color(0x16, 0x23, 0x28, 236));
                g2.fillRect(inX, inY, inW, inH);
                g2.setColor(new Color(0x1C, 0x4F, 0x43, 185));
                g2.fillRect(inX, inY, inW, p * 2);
                g2.setColor(new Color(0x13, 0x36, 0x38, 130));
                g2.fillRect(inX, inY + p * 2, inW, 44);

                // Garis trim emas dalam (#FFD862) bertingkat khas kotak dialog JRPG
                int tx = inX + p;
                int ty = inY + p;
                int tw = inW - p * 2;
                int th = inH - p * 2;
                g2.setColor(new Color(0xFF, 0xD8, 0x62, 185));
                g2.fillRect(tx, ty, tw, 2);
                g2.fillRect(tx, ty + th - 2, tw, 2);
                g2.fillRect(tx, ty, 2, th);
                g2.fillRect(tx + tw - 2, ty, 2, th);

                // Ornamen daun pixel-art di sudut atas & permata rivet tepat pada 4 sudut garis trim emas
                drawCrispCornerLeaf(g2, bx + 2, by + 2, false);
                drawCrispCornerLeaf(g2, bx + bw - 20, by + 2, true);
                drawCrispCornerGem(g2, tx + 1, ty + 1, new Color(0xFF, 0xD8, 0x62));
                drawCrispCornerGem(g2, tx + tw - 1, ty + 1, new Color(0xFF, 0xD8, 0x62));
                drawCrispCornerGem(g2, tx + 1, ty + th - 1, new Color(0x52, 0xE6, 0xE2));
                drawCrispCornerGem(g2, tx + tw - 1, ty + th - 1, new Color(0x52, 0xE6, 0xE2));

                g2.dispose();
            }

            private void drawCrispCornerLeaf(Graphics2D g2, int x, int y, boolean mirror) {
                // Daun sudut pixel-art 6x5 (skala 3x = 18x15 px) tanpa anti-aliasing
                final String[] pattern = {
                        ".ooo..",
                        "oLGGoo",
                        "oGGDDo",
                        ".oDDo.",
                        "..oo.."
                };
                Graphics2D pg = (Graphics2D) g2.create();
                pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int p = 3;
                for (int r = 0; r < pattern.length; r++) {
                    String row = pattern[r];
                    for (int c = 0; c < row.length(); c++) {
                        char ch = row.charAt(mirror ? (row.length() - 1 - c) : c);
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

            private void drawCrispCornerGem(Graphics2D g2, int cx, int cy, Color col) {
                // Permata sudut pixel-art 3x3 blok (skala 3x = 9x9 px)
                Graphics2D pg = (Graphics2D) g2.create();
                pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int p = 3;
                int ox = cx - p * 2 + 1;
                int oy = cy - p * 2 + 1;
                pg.setColor(new Color(0x1E, 0x33, 0x30));
                pg.fillRect(ox + p, oy, p, p);
                pg.fillRect(ox, oy + p, p, p);
                pg.fillRect(ox + p * 2, oy + p, p, p);
                pg.fillRect(ox + p, oy + p * 2, p, p);
                pg.setColor(col);
                pg.fillRect(ox + p, oy + p, p, p);
                pg.setColor(new Color(0xFF, 0xFB, 0xE0));
                pg.fillRect(ox + p, oy + p, 2, 2);
                pg.dispose();
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setPreferredSize(new Dimension(560, 550));
        cardPanel.setMinimumSize(new Dimension(520, 500));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        // --- BAGIAN ATAS: Logo Judul Pixel JRPG & Form Username ---
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 12, 0);

        PixelTitleLogo titleLogo = new PixelTitleLogo();
        topPanel.add(titleLogo, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 0, 0, 10);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(ThemeFonts.ui(Font.BOLD, 15));
        usernameLabel.setForeground(Color.WHITE);
        topPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.anchor = GridBagConstraints.WEST;

        // Kotak masukan Username bergaya pixel art 16-bit Solarpunk (input_username.png / focus)
        JPanel usernameWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                boolean focused = (usernameField != null && usernameField.isFocusOwner());
                BufferedImage img = AssetManager.getInstance().getImage(
                        focused ? Config.IMG_INPUT_USERNAME_FOCUS : Config.IMG_INPUT_USERNAME
                );
                if (img != null) {
                    g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
                } else {
                    g2.setColor(new Color(242, 252, 245));
                    g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 18, 18);
                    g2.setColor(COLOR_GOLD_ACCENT);
                    g2.drawRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 18, 18);
                }
                g2.dispose();
            }
        };
        usernameWrapper.setOpaque(false);
        usernameWrapper.setPreferredSize(new Dimension(286, 50));
        usernameWrapper.setBorder(BorderFactory.createEmptyBorder(8, 28, 8, 28));

        usernameField = new JTextField(20);
        usernameField.setFont(ThemeFonts.ui(Font.BOLD, 16));
        usernameField.setOpaque(false);
        usernameField.setForeground(new Color(20, 44, 30));
        usernameField.setCaretColor(new Color(32, 118, 68));
        usernameField.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        // Paksa wrapper menggambar ulang bingkai fokus ketika kolom username mendapat/kehilangan fokus
        usernameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                usernameWrapper.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                usernameWrapper.repaint();
            }
        });
        usernameWrapper.add(usernameField, BorderLayout.CENTER);
        topPanel.add(usernameWrapper, gbc);

        cardPanel.add(topPanel, BorderLayout.NORTH);

        // --- BAGIAN TENGAH: JTable tachievement (Read-Only) + JScrollPane Vertikal ---
        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        achievementTable = new JTable(tableModel);
        achievementTable.setFont(ThemeFonts.ui(Font.PLAIN, 14));
        achievementTable.setRowHeight(27);
        achievementTable.setBackground(COLOR_TABLE_BG);
        achievementTable.setForeground(new Color(22, 40, 30));
        achievementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        achievementTable.setSelectionBackground(COLOR_TABLE_SELECT);
        achievementTable.setSelectionForeground(new Color(14, 38, 22));
        achievementTable.setGridColor(new Color(195, 218, 200));
        achievementTable.getTableHeader().setReorderingAllowed(false);
        achievementTable.getTableHeader().setFont(ThemeFonts.ui(Font.BOLD, 14));
        achievementTable.getTableHeader().setBackground(COLOR_TABLE_HEADER);
        achievementTable.getTableHeader().setForeground(COLOR_GOLD_ACCENT);

        // Ratakan kanan seluruh kolom numerik (Achievement, Destroyer, Fire) agar mudah dibaca
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        achievementTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        achievementTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        achievementTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        JScrollPane scrollPane = new JScrollPane(
                achievementTable,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x1E, 0x33, 0x30), 2),
                BorderFactory.createLineBorder(new Color(0x5D, 0xD6, 0x96), 2)
        ));
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // --- BAGIAN BAWAH: Kontrol Audio Solarpunk & Tombol Play / Quit ---
        JPanel southContainer = new JPanel();
        southContainer.setLayout(new BoxLayout(southContainer, BoxLayout.Y_AXIS));
        southContainer.setOpaque(false);

        JPanel audioPanel = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int w = getWidth();
                int h = getHeight();
                int p = 3;
                g2.setColor(new Color(0x1E, 0x33, 0x30));
                g2.fillRect(p, 0, w - p * 2, h);
                g2.fillRect(0, p, w, h - p * 2);
                g2.setColor(new Color(0x2F, 0xB0, 0x7E));
                g2.fillRect(p, p, w - p * 2, h - p * 2);
                g2.setColor(new Color(0x13, 0x36, 0x38, 232));
                g2.fillRect(p * 2, p * 2, w - p * 4, h - p * 4);
                g2.setColor(new Color(0x1C, 0x4F, 0x43));
                g2.fillRect(p * 2, p * 2, w - p * 4, p);
                g2.dispose();
            }
        };
        audioPanel.setOpaque(false);
        audioPanel.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        audioPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        // Tombol ikon speaker mute/unmute 16-bit pixel art (skala integer 32x32 px bebas mixel)
        muteButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int w = getWidth();
                int h = getHeight();
                if (getModel().isRollover()) {
                    g2.setColor(audioMutedState
                            ? new Color(0xF2, 0x6C, 0x78, 85)
                            : new Color(0xFF, 0xD8, 0x62, 85));
                    g2.fillRect(2, 0, w - 4, h);
                    g2.fillRect(0, 2, w, h - 4);
                }
                BufferedImage icon = AssetManager.getInstance().getImage(
                        audioMutedState ? Config.IMG_ICON_SOUND_MUTED : Config.IMG_ICON_SOUND_ON
                );
                if (icon != null) {
                    int iconSize = 32;
                    int ix = (w - iconSize) / 2;
                    int iy = (h - iconSize) / 2 + (getModel().isPressed() ? 1 : 0);
                    g2.drawImage(icon, ix, iy, iconSize, iconSize, null);
                }
                g2.dispose();
            }
        };
        muteButton.setPreferredSize(new Dimension(36, 36));
        muteButton.setContentAreaFilled(false);
        muteButton.setBorderPainted(false);
        muteButton.setFocusPainted(false);
        muteButton.setOpaque(false);
        muteButton.setRolloverEnabled(true);
        muteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        muteButton.setToolTipText("Mute / Unmute");

        JPanel muteWrap = new JPanel(new GridBagLayout());
        muteWrap.setOpaque(false);
        muteWrap.add(muteButton);

        volumeSlider = new JSlider(0, 100, Config.DEFAULT_VOLUME_PERCENT);
        // Slider melar penuh di BorderLayout.CENTER; tinggi 48px agar bunga 45x45px di 100% tidak terpotong
        volumeSlider.setPreferredSize(new Dimension(300, 48));
        volumeSlider.setOpaque(false);
        volumeSlider.setFocusable(false);
        volumeSlider.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        volumeSliderUI = new BotanicalVolumeSliderUI(volumeSlider);
        volumeSlider.setUI(volumeSliderUI);

        volumeValueLabel = new JLabel(Config.DEFAULT_VOLUME_PERCENT + "%", SwingConstants.RIGHT);
        volumeValueLabel.setFont(ThemeFonts.ui(Font.BOLD, 13));
        volumeValueLabel.setForeground(COLOR_GOLD_ACCENT);
        volumeValueLabel.setPreferredSize(new Dimension(44, 20));

        audioPanel.add(muteWrap, BorderLayout.WEST);
        audioPanel.add(volumeSlider, BorderLayout.CENTER);
        audioPanel.add(volumeValueLabel, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 26, 8));
        buttonPanel.setOpaque(false);

        playButton = createThemedButton("PLAY", Config.IMG_BTN_PLAY, Config.IMG_BTN_PLAY_HOVER);
        quitButton = createThemedButton("QUIT", Config.IMG_BTN_QUIT, Config.IMG_BTN_QUIT_HOVER);

        buttonPanel.add(playButton);
        buttonPanel.add(quitButton);

        southContainer.add(audioPanel);
        southContainer.add(buttonPanel);
        cardPanel.add(southContainer, BorderLayout.SOUTH);

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.gridx = 0;
        cardGbc.gridy = 0;
        cardGbc.weightx = 1.0;
        cardGbc.weighty = 1.0;
        cardGbc.anchor = GridBagConstraints.CENTER;
        cardGbc.fill = GridBagConstraints.VERTICAL;
        backdropPanel.add(cardPanel, cardGbc);
        setContentPane(backdropPanel);
    }

    /**
     * Memuat gambar ikon dari AssetManager dan menskalakannya dengan Nearest-Neighbor
     * agar ketajaman piksel tetap terjaga.
     *
     * @param path jalur aset gambar relatif
     * @param w    lebar ikon tujuan dalam piksel
     * @param h    tinggi ikon tujuan dalam piksel
     * @return ImageIcon hasil skala, atau null jika gambar tidak ditemukan
     */
    private ImageIcon loadScaledIcon(String path, int w, int h) {
        BufferedImage img = AssetManager.getInstance().getImage(path);
        if (img == null) {
            return null;
        }
        BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(img, 0, 0, w, h, null);
        g2.dispose();
        return new ImageIcon(scaled);
    }

    /**
     * Membuat tombol Play / Quit bergaya Solarpunk Biopunk memakai aset pixel art 16-bit
     * lengkap dengan efek hover bercahaya dan bayangan teks tajam.
     */
    private JButton createThemedButton(String text, String normalPath, String hoverPath) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean hover = getModel().isRollover() || getModel().isPressed();
                BufferedImage bg = AssetManager.getInstance().getImage(hover ? hoverPath : normalPath);
                if (bg != null) {
                    g2.drawImage(bg, 0, 0, w, h, null);
                } else {
                    g2.setColor(COLOR_EMERALD_BTN);
                    g2.fillRoundRect(2, 2, w - 4, h - 4, 14, 14);
                }

                // Teks tombol tajam dengan bayangan lembut di tengah
                g2.setFont(getFont());
                java.awt.FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2 + (getModel().isPressed() ? 1 : 0);
                g2.setColor(new Color(14, 24, 18, 175));
                g2.drawString(getText(), tx + 1, ty + 2);
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        button.setFont(ThemeFonts.display(18));
        button.setPreferredSize(new Dimension(164, 49));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Menjalankan animasi lembut partikel cahaya Solarpunk pada latar Menu Utama.
     */
    private void startBackdropAnimation() {
        backdropTimer = new Timer(40, e -> {
            if (isVisible()) {
                backdropPanel.advanceAnimation(0.04);
                backdropPanel.repaint();
            }
        });
        backdropTimer.start();
    }

    /**
     * Mendaftarkan seluruh listener interaksi UI (tombol Play/Quit, Enter pada username,
     * tutup jendela, slider volume, tombol mute, dan seleksi baris tabel) lalu
     * meneruskannya ke MenuContract.Presenter.
     */
    private void initListeners() {
        playButton.addActionListener(e -> {
            if (presenter != null) {
                presenter.onPlayClicked(usernameField.getText());
            }
        });

        usernameField.addActionListener(e -> {
            if (presenter != null) {
                presenter.onPlayClicked(usernameField.getText());
            }
        });

        quitButton.addActionListener(e -> {
            if (presenter != null) {
                presenter.onQuitClicked();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (presenter != null) {
                    presenter.onQuitClicked();
                }
            }
        });

        volumeSlider.addChangeListener(e -> {
            if (backdropPanel != null) {
                backdropPanel.setBloomStage(BotanicalVolumeSliderUI.stageForVolume(volumeSlider.getValue(), audioMutedState));
            }
            if (!updatingAudioUi && presenter != null) {
                presenter.onVolumeChanged(volumeSlider.getValue());
            }
        });

        muteButton.addActionListener(e -> {
            if (presenter != null) {
                presenter.onToggleMute();
            }
        });

        // Klik baris tabel mengirim username terpilih ke Presenter untuk mengisi kolom input
        achievementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && presenter != null) {
                int selectedRow = achievementTable.getSelectedRow();
                if (selectedRow >= 0) {
                    Object value = tableModel.getValueAt(selectedRow, 0);
                    if (value != null) {
                        presenter.onRowSelected(value.toString());
                    }
                }
            }
        });
    }

    /**
     * Menyuntikkan listener peluncur arena permainan dari kelas Main.
     *
     * @param listener callback yang dipanggil saat game siap dimulai
     */
    public void setGameLaunchListener(GameLaunchListener listener) {
        this.gameLaunchListener = listener;
    }

    /**
     * Menyuntikkan implementasi Presenter sesuai kontrak MenuContract.View.
     *
     * @param presenter objek Presenter pengendali Menu Utama
     */
    @Override
    public void setPresenter(MenuContract.Presenter presenter) {
        this.presenter = presenter;
    }

    /**
     * Mengosongkan lalu mengisi ulang tabel tachievement dengan daftar baris terbaru dari Presenter.
     *
     * @param rows daftar array objek kolom (Username, Achievement, Destroyer, Fire)
     */
    @Override
    public void showAchievements(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    /**
     * Mengisi teks pada kolom input Username (misalnya setelah pengguna memilih baris tabel).
     *
     * @param username teks nama pemain
     */
    @Override
    public void setUsernameInput(String username) {
        usernameField.setText(username);
    }

    /**
     * Menampilkan dialog peringatan (misalnya validasi username kosong).
     *
     * @param message teks pesan peringatan
     */
    @Override
    public void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Peringatan - " + Config.APP_TITLE, JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * Menampilkan dialog kesalahan (misalnya kegagalan koneksi atau kueri database).
     *
     * @param message teks pesan kesalahan
     */
    @Override
    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Kesalahan - " + Config.APP_TITLE, JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Meneruskan permintaan masuk langsung ke arena permainan melalui GameLaunchListener.
     *
     * @param username            nama pemain
     * @param previousAchievement skor achievement sebelumnya
     * @param isNewPlayer         penanda pemain baru atau lama
     */
    @Override
    public void openGameScreen(String username, int previousAchievement, boolean isNewPlayer) {
        if (gameLaunchListener != null) {
            gameLaunchListener.onLaunchGame(username, previousAchievement, isNewPlayer);
            return;
        }
        showWarningMessage("Peluncur arena permainan belum terhubung.");
    }

    /**
     * Memperbarui tampilan kontrol audio (slider, label persen, ikon speaker, dan tahap mekar
     * bunga pada latar) tanpa memicu ChangeListener balik ke Presenter.
     *
     * @param volumePercent tingkat volume BGM (0..100)
     * @param muted         true jika audio dalam keadaan bisu
     */
    @Override
    public void updateAudioUI(int volumePercent, boolean muted) {
        // Aktifkan guard agar setValue() tidak memicu onVolumeChanged() secara rekursif
        updatingAudioUi = true;
        try {
            volumeSlider.setValue(volumePercent);
            volumeValueLabel.setText(muted ? "0%" : volumePercent + "%");
            audioMutedState = muted;
            if (volumeSliderUI != null) {
                volumeSliderUI.setMuted(muted);
            }
            if (backdropPanel != null) {
                backdropPanel.setBloomStage(BotanicalVolumeSliderUI.stageForVolume(volumePercent, muted));
                backdropPanel.repaint();
            }
            muteButton.setToolTipText(muted ? "Unmute Audio" : "Mute Audio");
            muteButton.repaint();
            volumeSlider.repaint();
        } finally {
            updatingAudioUi = false;
        }
    }

    /**
     * Menghentikan timer animasi latar, menutup jendela Menu Utama, dan mengakhiri proses JVM.
     */
    @Override
    public void closeWindow() {
        if (backdropTimer != null) {
            backdropTimer.stop();
        }
        dispose();
        System.exit(0);
    }

    /**
     * Panel latar Solarpunk Biopunk bergaya 16-bit pixel art untuk Menu Utama:
     * - Latar menu_bg.png dirender dengan Nearest-Neighbor.
     * - Partikel spora cahaya berbentuk blok pixel tajam yang melayang perlahan.
     * - Lapisan dedaunan pojok (kiri/kanan atas & bawah) di depan kartu berupa sprite
     *   pixel art 28x28 (skala integer 3x = 84x84 px) berbingkai outline #1E3330 yang
     *   bergoyang lewat 3 frame diskrit agar bebas mixel & tidak menghalangi klik.
     */
    private static class SolarpunkBackdropPanel extends JPanel {

        // Skala integer blok pixel untuk dedaunan pojok & daun melayang (bebas mixel)
        private static final int FOLIAGE_SCALE = 3;
        /** Ukuran grid virtual (28x28) untuk satu rumpun daun pojok. */
        private static final int CLUSTER_GRID = 28;

        // 3 frame animasi goyang untuk rumpun daun pojok kiri-atas (di-mirror untuk 3 pojok lain)
        private static final BufferedImage[] CORNER_FRAMES = {
                buildCornerCluster(-1),
                buildCornerCluster(0),
                buildCornerCluster(1)
        };

        // 2 frame daun kecil melayang (6x4) bergaya pixel art
        private static final BufferedImage[] FLOAT_LEAF_FRAMES = {
                buildFloatLeaf(false),
                buildFloatLeaf(true)
        };

        // 3 frame animasi goyang untuk gundukan semak pixel-art bawah (32x14 -> 96x42 px)
        private static final int BUSH_W = 32;
        private static final int BUSH_H = 14;
        private static final BufferedImage[] BUSH_MOUND_FRAMES = {
                buildBushMound(-1),
                buildBushMound(0),
                buildBushMound(1)
        };

        /** Akumulator waktu animasi (dalam detik) untuk menggerakkan spora dan goyangan daun. */
        private double animTime = 0.0;
        /** Tahap kemekaran bunga semak bawah (0 = kuncup hingga 4 = mekar penuh), sinkron dengan volume BGM. */
        private int bloomStage = BotanicalVolumeSliderUI.stageForVolume(Config.DEFAULT_VOLUME_PERCENT, false);

        /** Menambahkan selisih waktu dt (detik) untuk memajukan fase animasi latar. */
        void advanceAnimation(double dt) {
            animTime += dt;
        }

        /** Mengatur tahap kemekaran bunga latar dengan pembatasan aman pada rentang 0..4. */
        void setBloomStage(int stage) {
            this.bloomStage = Math.max(0, Math.min(4, stage));
        }

        /**
         * Menggambar lapisan latar belakang (gambar menu_bg.png atau gradasi cadangan)
         * serta 18 partikel spora cahaya Solarpunk di belakang kartu menu.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            int w = getWidth();
            int h = getHeight();

            BufferedImage menuBg = AssetManager.getInstance().getImage(Config.IMG_MENU_BG);
            if (menuBg != null) {
                g2.drawImage(menuBg, 0, 0, w, h, null);
            } else {
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0x1C, 0x4F, 0x43),
                        0, h, new Color(0x13, 0x36, 0x38)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
            }

            // Partikel spora & cahaya pixel-art Solarpunk yang melayang perlahan (snapped ke grid 3px)
            for (int i = 0; i < 18; i++) {
                double speed = 14.0 + (i % 5) * 6.0;
                int px = snap(((i * 97.0) + animTime * speed) % (w + 40) - 20, FOLIAGE_SCALE);
                int py = snap(((i * 61.0) + Math.sin(animTime * 1.4 + i) * 24.0 + h) % h, FOLIAGE_SCALE);
                int sz = (i % 3 == 0) ? 6 : 3;
                if (i % 3 == 0) {
                    g2.setColor(new Color(0x9E, 0xF8, 0xF6, 175));
                } else if (i % 2 == 0) {
                    g2.setColor(new Color(0x9A, 0xF0, 0xB8, 180));
                } else {
                    g2.setColor(new Color(0xFF, 0xD8, 0x62, 180));
                }
                g2.fillRect(px, py, sz, sz);
                if (sz == 6) {
                    g2.setColor(new Color(0xFF, 0xFB, 0xE0, 210));
                    g2.fillRect(px, py, 3, 3);
                }
            }

            g2.dispose();
        }

        /**
         * Lapisan dedaunan pixel-art bergerak lembut DI DEPAN kartu menu (tidak menghalangi klik),
         * diselaraskan dengan palet 64-warna Solarpunk-Biopunk (outline #1E3330, hijau zamrud-lime).
         */
        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            int w = getWidth();
            int h = getHeight();
            int drawSize = CLUSTER_GRID * FOLIAGE_SCALE; // 84x84 px

            // Pilih frame goyang diskrit (0, 1, 2) agar setiap piksel tetap lurus tajam tanpa mixel
            int frameA = swayFrame(animTime * 1.45);
            int frameB = swayFrame(animTime * 1.15 + 1.4);

            // Pojok kiri-atas (normal) & kanan-atas (mirror horizontal)
            g2.drawImage(CORNER_FRAMES[frameA], 0, 0, drawSize, drawSize, null);
            g2.drawImage(CORNER_FRAMES[frameB], w, 0, -drawSize, drawSize, null);

            // Semak-semak pixel bergerak di sepanjang bagian bawah (menutupi tepi bawah kartu,
            // tetapi tetap aman di bawah tombol PLAY & QUIT) lengkap dengan bunga yang mekar sesuai volume!
            drawBottomShrubbery(g2, w, h);

            // Pojok kiri-bawah (mirror vertikal) & kanan-bawah (mirror horizontal + vertikal)
            g2.drawImage(CORNER_FRAMES[frameB], 0, h, drawSize, -drawSize, null);
            g2.drawImage(CORNER_FRAMES[frameA], w, h, -drawSize, -drawSize, null);

            // Beberapa daun pixel & spora kecil melintas halus di depan kartu
            for (int i = 0; i < 6; i++) {
                double speed = 20.0 + i * 7.5;
                int px = snap(((i * 157.0) + animTime * speed) % (w + 60) - 30, FOLIAGE_SCALE);
                int py = snap(((i * 93.0) + Math.sin(animTime * 1.7 + i * 1.2) * 28.0 + h) % h, FOLIAGE_SCALE);
                if (i % 2 == 0) {
                    int lf = ((int) (animTime * 2.4) + i) & 1;
                    g2.drawImage(FLOAT_LEAF_FRAMES[lf], px, py, 6 * FOLIAGE_SCALE, 4 * FOLIAGE_SCALE, null);
                } else {
                    g2.setColor(new Color(0xFF, 0xF0, 0xA6, 195));
                    g2.fillRect(px, py, 3, 3);
                }
            }

            g2.dispose();
        }

        /**
         * Menggambar barisan semak-semak pixel-art bergerak di bagian bawah jendela:
         * - Di zona tengah (bawah tombol PLAY & QUIT), semak dibuat rendah (h-38..h) sehingga
         *   menutupi bingkai bawah kartu & trim emas tanpa pernah menutupi tombol PLAY/QUIT (~h-56).
         * - Di sisi kiri & kanan luar tombol, semak sedikit lebih tinggi agar tampak rimbun natural.
         * - 7 bunga pixel tersebar di atas semak dengan tahap mekar identik dengan slider volume.
         */
        private void drawBottomShrubbery(Graphics2D g2, int w, int h) {
            int moundW = BUSH_W * FOLIAGE_SCALE; // 96 px
            int moundH = BUSH_H * FOLIAGE_SCALE; // 42 px
            int cardW = 560;
            int cardLeft = (w - cardW) / 2;
            int cardRight = cardLeft + cardW;
            int btnSafeLeft = cardLeft + 52;
            int btnSafeRight = cardRight - 52;

            // Pita dasar gelap agar semak kiri-kanan yang lebih tinggi tidak menyisakan celah di tepi bawah
            g2.setColor(new Color(0x1C, 0x4F, 0x43));
            g2.fillRect(0, h - 18, w, 18);

            // 1. Barisan gundukan semak pixel (skala integer 3x = 96x42 px, bebas mixel)
            int step = 72;
            int idx = 0;
            for (int bx = -24; bx < w + 24; bx += step) {
                int centerX = bx + moundW / 2;
                boolean underButtons = (centerX > btnSafeLeft && centerX < btnSafeRight);
                int f = swayFrame(animTime * 1.35 + idx * 0.85);
                int topY = underButtons ? (h - 36) : (h - 48 - (idx % 2) * 6);
                g2.drawImage(BUSH_MOUND_FRAMES[f], bx, topY, moundW, moundH, null);
                idx++;
            }

            // 2. Bunga-bunga pixel yang kemekarannya mengikuti slider volume (0 = kuncup -> 4 = mekar penuh)
            BufferedImage flowerImg = BotanicalVolumeSliderUI.getFlowerStage(bloomStage);
            if (flowerImg != null) {
                // 4 bunga samping (di kiri/kanan luar tombol) + 3 bunga tengah rendah (aman di bawah tombol)
                int[][] flowerSpots = {
                        { cardLeft - 66, h - 30, 0 },
                        { cardLeft + 18, h - 28, 1 },
                        { cardLeft + 148, h - 18, 2 },
                        { w / 2,          h - 17, 3 },
                        { cardRight - 148, h - 18, 4 },
                        { cardRight - 18, h - 28, 5 },
                        { cardRight + 66, h - 30, 6 }
                };
                int fSize = 15 * 2; // 30x30 px (skala integer 2x dari 15x15)
                for (int[] spot : flowerSpots) {
                    int fx = spot[0];
                    int fy = spot[1];
                    int seed = spot[2];
                    if (fx < 12 || fx > w - 12) {
                        continue;
                    }
                    int swayDx = (swayFrame(animTime * 1.35 + seed * 0.95) - 1) * 2;
                    int bobDy = (swayFrame(animTime * 1.7 + seed * 1.3) == 2) ? -2 : 0;
                    g2.drawImage(flowerImg, fx - fSize / 2 + swayDx, fy - fSize / 2 + bobDy, fSize, fSize, null);
                }
            }
        }

        /**
         * Membangun 1 frame sprite gundukan semak pixel-art (32x14 virtual pixel) berlapis daun
         * membulat dengan highlight chartreuse-lime & outline selektif 1px #1E3330.
         */
        private static BufferedImage buildBushMound(int swayOffset) {
            Color[][] grid = new Color[BUSH_H][BUSH_W];
            Color darkTeal = new Color(0x1C, 0x4F, 0x43);
            Color deepGreen = new Color(0x2B, 0x6E, 0x4A);
            Color midGreen = new Color(0x45, 0x92, 0x4C);
            Color brightGreen = new Color(0x6C, 0xB3, 0x48);
            Color lime = new Color(0x97, 0xCF, 0x48);
            Color chartreuse = new Color(0xC2, 0xE6, 0x50);
            Color outline = new Color(0x1E, 0x33, 0x30);

            // 5 kubah daun membulat (3 kubah utama kiri/kanan/tengah + 2 pengisi bawah) dengan goyangan halus
            double shift = swayOffset * 0.65;
            double[][] puffs = {
                    { 7.5 + shift * 0.6,  11.0, 6.8, 5.4 },
                    { 24.5 + shift * 0.6, 11.2, 6.8, 5.2 },
                    { 16.0 + shift,       9.5,  8.6, 6.6 },
                    { 12.0 + shift * 0.8, 12.0, 6.5, 4.8 },
                    { 20.5 + shift * 0.8, 12.0, 6.5, 4.8 }
            };

            for (double[] pf : puffs) {
                double cx = pf[0], cy = pf[1], rx = pf[2], ry = pf[3];
                for (int y = 1; y < BUSH_H; y++) {
                    for (int x = 1; x < BUSH_W - 1; x++) {
                        double nx = (x - cx) / rx;
                        double ny = (y - cy) / ry;
                        double d = nx * nx + ny * ny;
                        if (d <= 1.0) {
                            if (ny < -0.58 && d > 0.35) {
                                grid[y][x] = chartreuse;
                            } else if (ny < -0.25) {
                                grid[y][x] = lime;
                            } else if (ny < 0.08) {
                                grid[y][x] = brightGreen;
                            } else if (ny < 0.42) {
                                grid[y][x] = midGreen;
                            } else if (ny < 0.72) {
                                grid[y][x] = deepGreen;
                            } else {
                                grid[y][x] = darkTeal;
                            }
                        }
                    }
                }
            }

            // Tutup rapat baris paling bawah agar tidak ada celah di dasar jendela
            for (int y = BUSH_H - 3; y < BUSH_H; y++) {
                for (int x = 2; x < BUSH_W - 2; x++) {
                    if (grid[y][x] == null) {
                        grid[y][x] = darkTeal;
                    }
                }
            }

            BufferedImage img = new BufferedImage(BUSH_W, BUSH_H, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < BUSH_H; y++) {
                for (int x = 0; x < BUSH_W; x++) {
                    if (grid[y][x] != null) {
                        img.setRGB(x, y, grid[y][x].getRGB());
                    } else if (y < BUSH_H - 1 && hasSolidNeighbor(grid, x, y)) {
                        img.setRGB(x, y, outline.getRGB());
                    }
                }
            }
            return img;
        }

        /** Membulatkan koordinat ke kelipatan step terdekat agar piksel tetap sejajar grid (bebas mixel). */
        private static int snap(double v, int step) {
            return ((int) Math.round(v / step)) * step;
        }

        /** Mengubah nilai fase sinus menjadi 1 dari 3 indeks frame goyang diskrit (0, 1, atau 2). */
        private static int swayFrame(double phase) {
            double s = Math.sin(phase);
            if (s < -0.35) {
                return 0;
            }
            if (s > 0.35) {
                return 2;
            }
            return 1;
        }

        /**
         * Membangun 1 frame sprite rumpun daun pojok kiri-atas (28x28 virtual pixel)
         * dengan 5 helai daun berlapis, tulang daun cerah, dan outline selektif 1px #1E3330.
         *
         * @param swayOffset pergeseran goyang diskrit (-1, 0, atau +1)
         */
        private static BufferedImage buildCornerCluster(int swayOffset) {
            final int size = CLUSTER_GRID;
            // Matriks warna per sel (null = transparan, objek Color = warna solid)
            Color[][] grid = new Color[size][size];

            Color darkTeal = new Color(0x1C, 0x4F, 0x43);
            Color deepGreen = new Color(0x2B, 0x6E, 0x4A);
            Color midGreen = new Color(0x45, 0x92, 0x4C);
            Color brightGreen = new Color(0x6C, 0xB3, 0x48);
            Color lime = new Color(0x97, 0xCF, 0x48);
            Color chartreuse = new Color(0xC2, 0xE6, 0x50);
            Color sunlit = new Color(0xE4, 0xF5, 0x7A);
            Color outline = new Color(0x1E, 0x33, 0x30);

            double swayRad = swayOffset * 0.055;

            // Daun belakang gelap (mengisi tepi atas & tepi kiri agar menyatu ke sudut jendela)
            rasterPixelLeaf(grid, -1, 1, 0.20 + swayRad * 0.8, 22.0, 5.2, deepGreen, midGreen, darkTeal);
            rasterPixelLeaf(grid, 1, -1, 1.32 - swayRad * 0.8, 21.0, 5.0, deepGreen, brightGreen, darkTeal);

            // Daun utama diagonal panjang (segar emerald -> lime)
            rasterPixelLeaf(grid, 0, 0, 0.78 + swayRad, 23.0, 5.8, midGreen, lime, sunlit);

            // Daun tunas kecil teratas (aksen chartreuse-kuning surya)
            rasterPixelLeaf(grid, 1, 1, 0.50 + swayRad * 1.1, 14.5, 3.6, brightGreen, chartreuse, sunlit);
            rasterPixelLeaf(grid, 1, 1, 1.06 - swayRad * 1.1, 13.5, 3.4, brightGreen, lime, sunlit);

            // Titik pangkal sudut agar tidak pernah bocor celah transparan di (0,0)
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 5; x++) {
                    if (x + y <= 5) {
                        grid[y][x] = darkTeal;
                    }
                }
            }

            // Salin ke BufferedImage & tambahkan outline selektif 1px di sekeliling piksel solid
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    if (grid[y][x] != null) {
                        img.setRGB(x, y, grid[y][x].getRGB());
                    } else if (hasSolidNeighbor(grid, x, y)) {
                        img.setRGB(x, y, outline.getRGB());
                    }
                }
            }
            return img;
        }

        /**
         * Merasterisasi satu helai daun prosedural ke dalam grid warna dengan proyeksi
         * koordinat lokal (u = panjang, v = lebar), lengkap dengan tulang daun (cVein).
         */
        private static void rasterPixelLeaf(
                Color[][] grid, double ox, double oy, double angle,
                double len, double halfW, Color cBase, Color cTip, Color cVein) {
            int size = grid.length;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    double dx = x - ox;
                    double dy = y - oy;
                    // Proyeksikan ke koordinat lokal daun (u = sepanjang daun, v = lebar)
                    double u = dx * cos + dy * sin;
                    double v = -dx * sin + dy * cos;
                    if (u < 0.0 || u > len) {
                        continue;
                    }
                    double t = u / len;
                    // Bentuk daun organik meruncing di pangkal & ujung
                    double widthAtT = Math.sin(Math.pow(t, 0.78) * Math.PI) * halfW;
                    if (Math.abs(v) <= widthAtT) {
                        if (Math.abs(v) < 0.55 && t > 0.14 && t < 0.76) {
                            grid[y][x] = cVein;
                        } else if (t > 0.55 || v < -widthAtT * 0.28) {
                            grid[y][x] = cTip;
                        } else {
                            grid[y][x] = cBase;
                        }
                    }
                }
            }
        }

        /** Mengecek apakah sel (x, y) memiliki tetangga 4-arah (atas/bawah/kiri/kanan) yang terisi warna. */
        private static boolean hasSolidNeighbor(Color[][] grid, int x, int y) {
            int h = grid.length;
            int w = grid[0].length;
            return (x > 0 && grid[y][x - 1] != null)
                    || (x + 1 < w && grid[y][x + 1] != null)
                    || (y > 0 && grid[y - 1][x] != null)
                    || (y + 1 < h && grid[y + 1][x] != null);
        }

        /** Membangun sprite daun kecil melayang 6x4 piksel dari bitmap ASCII (2 variasi kemiringan). */
        private static BufferedImage buildFloatLeaf(boolean tilted) {
            final String[] rows = tilted ? new String[] {
                    ".ooo..",
                    "oLLGo.",
                    ".oGGo.",
                    "..oo.."
            } : new String[] {
                    "..ooo.",
                    ".oGLLo",
                    ".oGGo.",
                    "..oo.."
            };
            BufferedImage img = new BufferedImage(6, 4, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 6; x++) {
                    char ch = rows[y].charAt(x);
                    if (ch == 'o') {
                        img.setRGB(x, y, new Color(0x1E, 0x33, 0x30, 210).getRGB());
                    } else if (ch == 'L') {
                        img.setRGB(x, y, new Color(0xC2, 0xE6, 0x50, 220).getRGB());
                    } else if (ch == 'G') {
                        img.setRGB(x, y, new Color(0x6C, 0xB3, 0x48, 220).getRGB());
                    }
                }
            }
            return img;
        }
    }

    /**
     * Custom Slider UI bertema Solarpunk 16-bit Pixel Art:
     * - Jalur (track) berupa tali sulur daun hijau pixel-art (blok 3x3 px, outline #1E3330)
     *   yang menumbuhkan daun-daun kecil pixel berselang-seling di sisi terisi.
     * - Tombol geser (thumb) berupa sprite bunga pixel 15x15 (skala integer 3x = 45x45 px)
     *   dengan 5 tahap pertumbuhan: kuncup rapat (0% / mute) -> kuncup mekar -> sedang ->
     *   besar -> lotus emas-koral-magenta mekar penuh (100%) tanpa terpotong!
     */
    private static class BotanicalVolumeSliderUI extends BasicSliderUI {

        /** Skala pembesaran integer (3x) untuk mengubah grid bunga 15x15 menjadi 45x45 piksel. */
        private static final int PX = 3;
        /** Ukuran grid virtual (15x15) sprite bunga thumb slider. */
        private static final int FLOWER_GRID = 15;

        // 5 tahap sprite bunga pixel (15x15), disusun simetris sempurna dengan outline #36261E
        private static final BufferedImage[] FLOWER_STAGES = {
                buildFlowerStage(0),
                buildFlowerStage(1),
                buildFlowerStage(2),
                buildFlowerStage(3),
                buildFlowerStage(4)
        };

        // Sprite daun kecil (5x4) untuk tali sulur hijau di atas & bawah track
        private static final BufferedImage VINE_LEAF_UP = buildVineLeaf(true);
        private static final BufferedImage VINE_LEAF_DOWN = buildVineLeaf(false);

        /** Penanda status bisu agar track dikosongkan dan bunga kembali ke tahap kuncup. */
        private boolean muted;

        /** Konstruktor BotanicalVolumeSliderUI yang membungkus JSlider target. */
        BotanicalVolumeSliderUI(JSlider slider) {
            super(slider);
        }

        /** Memperbarui status bisu pada renderer slider volume. */
        void setMuted(boolean muted) {
            this.muted = muted;
        }

        /** Mengambil sprite bunga pixel untuk indeks tahap 0..4 (dibatasi aman agar tidak out-of-bounds). */
        static BufferedImage getFlowerStage(int stage) {
            return FLOWER_STAGES[Math.max(0, Math.min(FLOWER_STAGES.length - 1, stage))];
        }

        /** Memetakan persentase volume (0..100) dan status mute ke tahap kemekaran bunga 0..4. */
        static int stageForVolume(int percent, boolean muted) {
            double ratio = muted ? 0.0 : Math.max(0, Math.min(100, percent)) / 100.0;
            if (ratio <= 0.01) {
                return 0;
            }
            if (ratio < 0.30) {
                return 1;
            }
            if (ratio < 0.60) {
                return 2;
            }
            if (ratio < 0.85) {
                return 3;
            }
            return 4;
        }

        @Override
        protected Dimension getThumbSize() {
            // 46x46 px memberi ruang aman penuh untuk sprite bunga 15x15 x 3 = 45x45 px
            return new Dimension(46, 46);
        }

        @Override
        public void paintFocus(Graphics g) {
            // Hilangkan garis fokus putus-putus bawaan Swing agar tetap rapi
        }

        /**
         * Menggambar jalur slider (track) berupa ranting gelap pada sisi kosong
         * dan sulur hijau bertingkat 3-warna beserta daun-daun kecil pada sisi terisi.
         */
        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            int cy = trackRect.y + trackRect.height / 2;
            int startX = trackRect.x;
            int endX = trackRect.x + trackRect.width;
            int fillX = muted ? startX : xPositionForValue(slider.getValue());

            // 1. Tali ranting pixel gelap (bagian belum terisi)
            int trackTop = cy - 4;
            int totalW = Math.max(0, endX - startX);
            g2.setColor(new Color(0x1E, 0x33, 0x30));
            g2.fillRect(startX, trackTop, totalW, 9);
            if (totalW > 4) {
                g2.setColor(new Color(0x1C, 0x4F, 0x43));
                g2.fillRect(startX + 2, trackTop + 3, totalW - 4, 3);
            }

            // 2. Tali sulur hijau pixel segar (bagian terisi) + daun kecil bertunas berselang-seling
            int fillW = Math.max(0, fillX - startX);
            if (fillW > 3) {
                g2.setColor(new Color(0x1E, 0x33, 0x30));
                g2.fillRect(startX, trackTop - 1, fillW, 11);

                int innerW = Math.max(1, fillW - 2);
                int third = Math.max(1, innerW / 3);
                // Gradasi stepped 3-warna khas 16-bit (tanpa blur)
                g2.setColor(new Color(0x45, 0x92, 0x4C));
                g2.fillRect(startX + 1, trackTop + 2, innerW, 5);
                if (innerW > third) {
                    g2.setColor(new Color(0x6C, 0xB3, 0x48));
                    g2.fillRect(startX + 1 + third, trackTop + 2, innerW - third, 5);
                }
                if (innerW > third * 2) {
                    g2.setColor(new Color(0x97, 0xCF, 0x48));
                    g2.fillRect(startX + 1 + third * 2, trackTop + 2, innerW - third * 2, 5);
                }
                // Highlight tipis di sisi atas sulur
                g2.setColor(new Color(0xC2, 0xE6, 0x50));
                g2.fillRect(startX + 2, trackTop + 2, Math.max(1, innerW - 2), 2);

                int step = 21;
                int idx = 0;
                for (int lx = startX + 10; lx < fillX - 10; lx += step) {
                    boolean up = (idx % 2 == 0);
                    if (up) {
                        g2.drawImage(VINE_LEAF_UP, lx, trackTop - 8, 5 * 2, 4 * 2, null);
                    } else {
                        g2.drawImage(VINE_LEAF_DOWN, lx, trackTop + 9, 5 * 2, 4 * 2, null);
                    }
                    idx++;
                }
            }
            g2.dispose();
        }

        /**
         * Menggambar tombol geser (thumb) berupa sprite bunga pixel 45x45 piksel
         * yang tahap kemekarannya menyesuaikan nilai volume saat ini.
         */
        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            int cx = thumbRect.x + thumbRect.width / 2;
            int cy = thumbRect.y + thumbRect.height / 2;

            // Faktor mekar: 0.0 (kuncup rapat) -> 1.0 (mekar penuh)
            double ratio = muted ? 0.0 : (slider.getValue() - slider.getMinimum())
                    / (double) Math.max(1, slider.getMaximum() - slider.getMinimum());

            int stage;
            if (ratio <= 0.01) {
                stage = 0;
            } else if (ratio < 0.30) {
                stage = 1;
            } else if (ratio < 0.60) {
                stage = 2;
            } else if (ratio < 0.85) {
                stage = 3;
            } else {
                stage = 4;
            }

            int drawSize = FLOWER_GRID * PX; // 45x45 px
            g2.drawImage(FLOWER_STAGES[stage], cx - drawSize / 2, cy - drawSize / 2, drawSize, drawSize, null);
            g2.dispose();
        }

        /** Membangun sprite daun sulur mungil 5x4 piksel (menghadap ke atas atau ke bawah) dari bitmap ASCII. */
        private static BufferedImage buildVineLeaf(boolean up) {
            final String[] rows = up ? new String[] {
                    "..oo.",
                    ".oLLo",
                    "oGGo.",
                    "oo..."
            } : new String[] {
                    "oo...",
                    "oGGo.",
                    ".oLLo",
                    "..oo."
            };
            BufferedImage img = new BufferedImage(5, 4, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 5; x++) {
                    char ch = rows[y].charAt(x);
                    if (ch == 'o') {
                        img.setRGB(x, y, new Color(0x1E, 0x33, 0x30).getRGB());
                    } else if (ch == 'L') {
                        img.setRGB(x, y, new Color(0xC2, 0xE6, 0x50).getRGB());
                    } else if (ch == 'G') {
                        img.setRGB(x, y, new Color(0x6C, 0xB3, 0x48).getRGB());
                    }
                }
            }
            return img;
        }

        /**
         * Membangun sprite bunga pixel-art 15x15 untuk 5 tahap volume (0 = kuncup -> 4 = mekar penuh).
         * Legenda karakter (menggunakan warna resmi MASTER_PALETTE 64-warna):
         *   '.' transparan, 'o' outline hangat #36261E, 'k' outline daun #1E3330,
         *   'g' hijau #6CB348, 'd' hijau tua #2B6E4A,
         *   'w' putih krem #FFFBE0, 'y' kuning muda #FFF0A6, 'Y' emas #FFD862, 'a' amber #F7B538, 'O' oranye #DB8B24,
         *   'p' peach #FFA08C, 'P' peach terang #FFD4C8, 'c' koral #F26C78, 'm' berry magenta #D6426C.
         */
        private static BufferedImage buildFlowerStage(int stage) {
            final String[] rows;
            switch (stage) {
                case 0:
                    // 0% / Mute: kuncup kecil rapat
                    rows = new String[] {
                            "...............",
                            "...............",
                            "...............",
                            "......ooo......",
                            ".....oYYYo.....",
                            ".....oYwYo.....",
                            ".....koYok.....",
                            "....kggYggk....",
                            "....kgdddgk....",
                            ".....kdddk.....",
                            "......kkk......",
                            "...............",
                            "...............",
                            "...............",
                            "..............."
                    };
                    break;
                case 1:
                    // 1-29%: tunas 4 kelopak kuning emas kecil
                    rows = new String[] {
                            "...............",
                            "...............",
                            "...............",
                            "......ooo......",
                            ".....oYyYo.....",
                            "....ooYYYoo....",
                            "...oYyYaYyYo...",
                            "...oYYwOaYYo...",
                            "...oYyYaYyYo...",
                            "....ooYYYoo....",
                            ".....oYyYo.....",
                            "......ooo......",
                            "...............",
                            "...............",
                            "..............."
                    };
                    break;
                case 2:
                    // 30-59%: bunga mekar sedang emas-peach
                    rows = new String[] {
                            "...............",
                            "...............",
                            ".....ooooo.....",
                            "....opPPppo....",
                            "...oopYYYpoo...",
                            "..opYYyYyYYpo..",
                            "..oPYyaaayYPo..",
                            "..oPYyawOaYPo..",
                            "..oPYyaOOyYPo..",
                            "..opYYyyyYYpo..",
                            "...oopYYYpoo...",
                            "....oppppPo....",
                            ".....ooooo.....",
                            "...............",
                            "..............."
                    };
                    break;
                case 3:
                    // 60-84%: bunga besar 8 kelopak emas-koral-peach
                    rows = new String[] {
                            "...............",
                            ".....ooooo.....",
                            "....ocPPPco....",
                            "..ooocpPpcooo..",
                            ".ocPppYYYppPco.",
                            ".oPppYYyYYppPo.",
                            ".opPYyaaayYPpo.",
                            ".oPPYawOwaYPPo.",
                            ".opPYyaOOyYPpo.",
                            ".oPppYYyYYppPo.",
                            ".ocpppYYYpppco.",
                            "..ooocpppcooo..",
                            "....occccco....",
                            ".....ooooo.....",
                            "..............."
                    };
                    break;
                default:
                    // 85-100%: mekar penuh lotus koral-magenta-emas + kilau bintang pixel (tanpa terpotong!)
                    rows = new String[] {
                            ".w...ooooo...w.",
                            "....omPPpmo....",
                            "..ooocpPpcooo..",
                            ".omPppYYYppPmo.",
                            ".oPppPYyYPppPo.",
                            "omPppYYyYYppPmo",
                            "oPPpYyaaayYpPPo",
                            "opPpYawOwaYpPpo",
                            "oPPpYyaOOyYpPPo",
                            "omPppYYyYYppPmo",
                            ".oPppPYYYPppPo.",
                            ".ompppYYYpppmo.",
                            "..ooocpppcooo..",
                            "....omcccmo....",
                            ".w...ooooo...w."
                    };
                    break;
            }

            BufferedImage img = new BufferedImage(FLOWER_GRID, FLOWER_GRID, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < FLOWER_GRID; y++) {
                String row = rows[y];
                for (int x = 0; x < FLOWER_GRID; x++) {
                    Color c = flowerColor(row.charAt(x));
                    if (c != null) {
                        img.setRGB(x, y, c.getRGB());
                    }
                }
            }
            return img;
        }

        /** Memetakan karakter legenda bitmap ASCII bunga ke warna resmi palet 64-warna. */
        private static Color flowerColor(char ch) {
            switch (ch) {
                case 'o': return new Color(0x36, 0x26, 0x1E);
                case 'k': return new Color(0x1E, 0x33, 0x30);
                case 'g': return new Color(0x6C, 0xB3, 0x48);
                case 'd': return new Color(0x2B, 0x6E, 0x4A);
                case 'w': return new Color(0xFF, 0xFB, 0xE0);
                case 'y': return new Color(0xFF, 0xF0, 0xA6);
                case 'Y': return new Color(0xFF, 0xD8, 0x62);
                case 'a': return new Color(0xF7, 0xB5, 0x38);
                case 'O': return new Color(0xDB, 0x8B, 0x24);
                case 'P': return new Color(0xFF, 0xD4, 0xC8);
                case 'p': return new Color(0xFF, 0xA0, 0x8C);
                case 'c': return new Color(0xF2, 0x6C, 0x78);
                case 'm': return new Color(0xD6, 0x42, 0x6C);
                default:  return null;
            }
        }
    }

    /**
     * Logo judul "ECO WARRIOR" bergaya Japanese 16-bit RPG (JRPG pixel font serif kustom):
     * - Dirender ke kanvas virtual 95x18 lalu diperbesar integer 4x (380x72 px) Nearest-Neighbor
     *   sehingga 100% tajam, bebas mixel, dan portabel tanpa perlu memasang font OS tambahan.
     * - Duo-tone khas Solarpunk JRPG: "ECO" (mint-lime-zamrud) & "WARRIOR" (krem-emas-amber),
     *   lengkap dengan extrude 3D 2-baris, outline 8-arah #162328, tunas daun di atas 'E',
     *   kilau bintang 4-arah, dan garis ornamen permata aqua-cyan di bawah judul.
     */
    private static class PixelTitleLogo extends JPanel {

        /** Lebar kanvas virtual logo judul dalam piksel. */
        private static final int GW = 95;
        /** Tinggi kanvas virtual logo judul dalam piksel. */
        private static final int GH = 18;
        /** Faktor pembesaran integer Nearest-Neighbor (4x -> 380x72 piksel). */
        private static final int SCALE = 4;
        /** Gambar logo "ECO WARRIOR" yang dibangkitkan sekali secara statis agar hemat CPU saat repaint. */
        private static final BufferedImage LOGO_IMG = buildLogoImage();

        /** Konstruktor PixelTitleLogo yang menetapkan panel transparan berukuran pas 380x72 piksel. */
        PixelTitleLogo() {
            setOpaque(false);
            Dimension size = new Dimension(GW * SCALE, GH * SCALE);
            setPreferredSize(size);
            setMinimumSize(size);
        }

        /** Menggambar sprite logo statis di tengah panel dengan interpolasi Nearest-Neighbor. */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int drawW = GW * SCALE;
            int drawH = GH * SCALE;
            g2.drawImage(LOGO_IMG, (getWidth() - drawW) / 2, (getHeight() - drawH) / 2, drawW, drawH, null);
            g2.dispose();
        }

        /**
         * Membangun gambar logo "ECO WARRIOR" secara prosedural: menyusun glyph bitmap,
         * menambahkan extrude 3D 2-baris, outline 8-arah, gradasi duo-tone, tunas daun,
         * pita permata bawah, dan 3 kilau bintang.
         */
        private static BufferedImage buildLogoImage() {
            // 0 = kosong, 1 = huruf ECO, 2 = huruf WARRIOR, 3 = extrude ECO, 4 = extrude WARRIOR
            int[][] mask = new int[GH][GW];
            int[][] rowIdx = new int[GH][GW];

            final String text = "ECO WARRIOR";
            int cursorX = 6;
            int startY = 3;

            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);
                if (ch == ' ') {
                    cursorX += 3; // Ditambah 1 spasi huruf sebelumnya = 4px antar kata
                    continue;
                }
                String[] glyph = glyphFor(ch);
                int kind = (i < 3) ? 1 : 2;
                for (int r = 0; r < glyph.length; r++) {
                    String line = glyph[r];
                    for (int c = 0; c < line.length(); c++) {
                        if (line.charAt(c) == '#') {
                            int gx = cursorX + c;
                            int gy = startY + r;
                            if (gx >= 0 && gx < GW && gy >= 0 && gy < GH) {
                                mask[gy][gx] = kind;
                                rowIdx[gy][gx] = r;
                            }
                        }
                    }
                }
                cursorX += glyph[0].length() + 1;
            }

            // Tambahkan efek extrude 3D 2-baris ke bawah khas judul JRPG 16-bit
            for (int y = GH - 1; y >= 0; y--) {
                for (int x = 0; x < GW; x++) {
                    if (mask[y][x] == 1 || mask[y][x] == 2) {
                        int extKind = (mask[y][x] == 1) ? 3 : 4;
                        if (y + 1 < GH && mask[y + 1][x] == 0) {
                            mask[y + 1][x] = extKind;
                        }
                        if (y + 2 < GH && mask[y + 2][x] == 0) {
                            mask[y + 2][x] = extKind;
                        }
                    }
                }
            }

            BufferedImage img = new BufferedImage(GW, GH, BufferedImage.TYPE_INT_ARGB);

            // Warna gradasi bertingkat ECO (mint-lime-zamrud) & WARRIOR (krem-emas-amber)
            Color[] ecoRamp = {
                    new Color(0xFF, 0xFB, 0xE0), new Color(0xE4, 0xF5, 0x7A), new Color(0xC2, 0xE6, 0x50),
                    new Color(0x97, 0xCF, 0x48), new Color(0x9A, 0xF0, 0xB8), new Color(0x5D, 0xD6, 0x96),
                    new Color(0x5D, 0xD6, 0x96), new Color(0x2F, 0xB0, 0x7E), new Color(0x1B, 0x82, 0x6B)
            };
            Color[] warRamp = {
                    new Color(0xFF, 0xFB, 0xE0), new Color(0xFF, 0xF0, 0xA6), new Color(0xFF, 0xF0, 0xA6),
                    new Color(0xFF, 0xD8, 0x62), new Color(0xFF, 0xD8, 0x62), new Color(0xF7, 0xB5, 0x38),
                    new Color(0xF7, 0xB5, 0x38), new Color(0xDB, 0x8B, 0x24), new Color(0xA8, 0x5E, 0x1B)
            };
            Color ecoExtrude = new Color(0x14, 0x5B, 0x56);
            Color warExtrude = new Color(0x6E, 0x2E, 0x18);
            Color outline = new Color(0x16, 0x23, 0x28);

            // 1. Gambar outline 8-arah gelap di sekeliling seluruh huruf & extrude
            for (int y = 0; y < GH; y++) {
                for (int x = 0; x < GW; x++) {
                    if (mask[y][x] != 0) {
                        continue;
                    }
                    if (hasMaskNeighbor8(mask, x, y)) {
                        img.setRGB(x, y, outline.getRGB());
                    }
                }
            }

            // 2. Warnai huruf utama & extrude
            for (int y = 0; y < GH; y++) {
                for (int x = 0; x < GW; x++) {
                    int m = mask[y][x];
                    if (m == 1) {
                        img.setRGB(x, y, ecoRamp[Math.min(ecoRamp.length - 1, rowIdx[y][x])].getRGB());
                    } else if (m == 2) {
                        img.setRGB(x, y, warRamp[Math.min(warRamp.length - 1, rowIdx[y][x])].getRGB());
                    } else if (m == 3) {
                        img.setRGB(x, y, ecoExtrude.getRGB());
                    } else if (m == 4) {
                        img.setRGB(x, y, warExtrude.getRGB());
                    }
                }
            }

            // 3. Tunas daun Solarpunk mungil bertengger di atas huruf 'E'
            Color leafDark = new Color(0x2B, 0x6E, 0x4A);
            Color leafMid = new Color(0x6C, 0xB3, 0x48);
            Color leafHi = new Color(0xE4, 0xF5, 0x7A);
            put(img, 7, 1, leafHi);
            put(img, 8, 1, leafMid);
            put(img, 8, 2, leafDark);
            put(img, 10, 1, leafHi);
            put(img, 9, 2, leafMid);

            // 4. Garis ornamen pedang/pita tipis bergaya JRPG + permata aqua-cyan di tengah bawah
            int midX = GW / 2;
            Color goldDim = new Color(0xA8, 0x5E, 0x1B);
            Color goldBright = new Color(0xFF, 0xD8, 0x62);
            for (int x = 14; x < GW - 14; x++) {
                int dist = Math.abs(x - midX);
                if (dist > 3) {
                    put(img, x, 16, (dist > 24) ? goldDim : goldBright);
                }
            }
            put(img, midX, 15, new Color(0xE6, 0xFF, 0xFF));
            put(img, midX - 1, 16, new Color(0x52, 0xE6, 0xE2));
            put(img, midX, 16, new Color(0x9E, 0xF8, 0xF6));
            put(img, midX + 1, 16, new Color(0x24, 0xB8, 0xC4));
            put(img, midX, 17, new Color(0x1A, 0x82, 0x9C));

            // 5. Kilau bintang 4-arah pixel di 3 titik aksen
            drawSparkle(img, 2, 2, new Color(0xE6, 0xFF, 0xFF), new Color(0x9E, 0xF8, 0xF6));
            drawSparkle(img, 30, 1, new Color(0xFF, 0xFB, 0xE0), new Color(0xFF, 0xD8, 0x62));
            drawSparkle(img, 91, 2, new Color(0xFF, 0xFB, 0xE0), new Color(0xFF, 0xD8, 0x62));

            return img;
        }

        /** Menggambar kilau bintang 4-arah kecil (tanda plus 3x3 piksel) pada koordinat (cx, cy). */
        private static void drawSparkle(BufferedImage img, int cx, int cy, Color core, Color ray) {
            put(img, cx, cy, core);
            put(img, cx - 1, cy, ray);
            put(img, cx + 1, cy, ray);
            put(img, cx, cy - 1, ray);
            put(img, cx, cy + 1, ray);
        }

        /** Menulis satu piksel warna ke BufferedImage dengan pengecekan batas dimensi aman. */
        private static void put(BufferedImage img, int x, int y, Color c) {
            if (x >= 0 && x < img.getWidth() && y >= 0 && y < img.getHeight()) {
                img.setRGB(x, y, c.getRGB());
            }
        }

        /** Mengecek apakah sel (x, y) pada mask memiliki minimal satu tetangga 8-arah yang terisi. */
        private static boolean hasMaskNeighbor8(int[][] mask, int x, int y) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }
                    int nx = x + dx;
                    int ny = y + dy;
                    if (nx >= 0 && nx < GW && ny >= 0 && ny < GH && mask[ny][nx] != 0) {
                        return true;
                    }
                }
            }
            return false;
        }

        /**
         * Mengembalikan bitmap ASCII font pixel serif kustom (tinggi 9 baris) untuk setiap
         * huruf penyusun judul "ECO WARRIOR" ('#' = piksel terisi, '.' = transparan).
         */
        private static String[] glyphFor(char ch) {
            switch (ch) {
                case 'E':
                    return new String[] {
                            "#######",
                            ".##...#",
                            ".##....",
                            ".##..#.",
                            ".#####.",
                            ".##..#.",
                            ".##....",
                            ".##...#",
                            "#######"
                    };
                case 'C':
                    return new String[] {
                            "..####.",
                            ".##..##",
                            "##....#",
                            "##.....",
                            "##.....",
                            "##.....",
                            "##....#",
                            ".##..##",
                            "..####."
                    };
                case 'O':
                    return new String[] {
                            "..###..",
                            ".##.##.",
                            "##...##",
                            "##...##",
                            "##...##",
                            "##...##",
                            "##...##",
                            ".##.##.",
                            "..###.."
                    };
                case 'W':
                    return new String[] {
                            "###...###",
                            ".##...##.",
                            ".##.#.##.",
                            ".##.#.##.",
                            ".##.#.##.",
                            ".#######.",
                            ".###.###.",
                            "..##.##..",
                            "..#...#.."
                    };
                case 'A':
                    return new String[] {
                            "...#...",
                            "..###..",
                            ".##.##.",
                            "##...##",
                            "##...##",
                            "#######",
                            "##...##",
                            "##...##",
                            "###.###"
                    };
                case 'R':
                    return new String[] {
                            "######.",
                            ".##..##",
                            ".##..##",
                            ".##..##",
                            ".#####.",
                            ".##.##.",
                            ".##..##",
                            ".##..##",
                            "###..##"
                    };
                case 'I':
                default:
                    return new String[] {
                            "######",
                            "..##..",
                            "..##..",
                            "..##..",
                            "..##..",
                            "..##..",
                            "..##..",
                            "..##..",
                            "######"
                    };
            }
        }
    }
}
