/***************************************************
 * Filename   : MenuView.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package view (GUI Swing JFrame - Passive View) untuk Menu Utama
 *              Eco Warrior bergaya Solarpunk Biopunk dengan latar bergerak
 *              partikel spora cahaya, tabel tachievement read-only, input
 *              Username, tombol Play & Quit, serta kontrol volume BGM.
 ***************************************************/

package view;

import java.awt.BasicStroke;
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
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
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
     * Callback navigasi peluncur layar loading/permainan yang disuntikkan oleh Main.
     */
    public interface GameLaunchListener {
        void onLaunchGame(String username, int previousAchievement, boolean isNewPlayer);
    }

    private static final String[] TABLE_COLUMNS = {
            "Username", "Achievement", "Destroyer", "Fire"
    };

    // Palet Solarpunk Biopunk (zamrud gelap, mint bercahaya, emas surya, krem hangat)
    private static final Color COLOR_EMERALD_BTN = new Color(36, 138, 84);
    private static final Color COLOR_QUIT_BTN = new Color(172, 58, 52);
    private static final Color COLOR_GOLD_ACCENT = new Color(246, 212, 92);
    private static final Color COLOR_MINT_TEXT = new Color(188, 250, 206);
    private static final Color COLOR_TABLE_HEADER = new Color(28, 76, 54);
    private static final Color COLOR_TABLE_BG = new Color(242, 250, 244);
    private static final Color COLOR_TABLE_SELECT = new Color(184, 232, 198);

    private MenuContract.Presenter presenter;
    private GameLaunchListener gameLaunchListener;

    private JTextField usernameField;
    private DefaultTableModel tableModel;
    private JTable achievementTable;
    private JButton playButton;
    private JButton quitButton;

    private JSlider volumeSlider;
    private JLabel volumeValueLabel;
    private JButton muteButton;
    private BotanicalVolumeSliderUI volumeSliderUI;
    private boolean audioMutedState;
    private boolean updatingAudioUi;

    // Timer animasi latar Solarpunk (partikel cahaya & daun melayang halus di menu)
    private SolarpunkBackdropPanel backdropPanel;
    private Timer backdropTimer;

    /**
     * Konstruktor MenuView.
     */
    public MenuView() {
        setTitle(Config.APP_TITLE + " - Main Menu (Solarpunk Biopunk)");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(680, 560));
        setPreferredSize(new Dimension(740, 590));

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
        backdropPanel.setLayout(new BorderLayout());
        backdropPanel.setBorder(BorderFactory.createEmptyBorder(22, 32, 22, 32));

        // Kartu Biopunk Solarpunk HD berbasis vektor Java2D murni (tajam di segala DPI & ukuran layar)
        JPanel cardPanel = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                int w = getWidth();
                int h = getHeight();

                // Bayangan lembut luar kartu agar menyatu dengan latar Solarpunk HD
                g2.setColor(new Color(8, 20, 16, 110));
                g2.fill(new RoundRectangle2D.Double(6, 8, w - 12, h - 12, 26, 26));

                // Isi kartu kaca zamrud gelap semi-transparan dengan gradasi halus
                RoundRectangle2D.Double cardShape = new RoundRectangle2D.Double(8, 8, w - 16, h - 16, 24, 24);
                g2.setPaint(new GradientPaint(
                        0, 8, new Color(14, 42, 34, 224),
                        0, h - 8, new Color(9, 24, 22, 238)
                ));
                g2.fill(cardShape);

                // Pendaran kaca lembut di bagian atas kartu
                Shape oldClip = g2.getClip();
                g2.setClip(cardShape);
                g2.setPaint(new GradientPaint(
                        0, 8, new Color(138, 248, 186, 44),
                        0, 96, new Color(138, 248, 186, 0)
                ));
                g2.fillRect(8, 8, w - 16, 88);
                g2.setClip(oldClip);

                // Bingkai ganda Biopunk: garis tinta gelap, zamrud cerah, dan aksen emas tipis
                g2.setColor(new Color(18, 34, 28, 235));
                g2.setStroke(new BasicStroke(5.0f));
                g2.draw(cardShape);
                g2.setColor(new Color(98, 214, 148, 225));
                g2.setStroke(new BasicStroke(2.2f));
                g2.draw(cardShape);
                g2.setColor(new Color(246, 214, 102, 130));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(15, 15, w - 30, h - 30, 17, 17));

                // Ornamen daun organik tajam & permata sudut
                drawCrispCornerLeaf(g2, 22, 18, -0.78, 15);
                drawCrispCornerLeaf(g2, 17, 28, -1.32, 12);
                drawCrispCornerLeaf(g2, w - 22, 18, 0.78, 15);
                drawCrispCornerLeaf(g2, w - 17, 28, 1.32, 12);
                drawCrispCornerGem(g2, 22, 22, new Color(255, 226, 98));
                drawCrispCornerGem(g2, w - 22, 22, new Color(255, 226, 98));
                drawCrispCornerGem(g2, 22, h - 22, new Color(118, 248, 222));
                drawCrispCornerGem(g2, w - 22, h - 22, new Color(118, 248, 222));

                g2.dispose();
            }

            private void drawCrispCornerLeaf(Graphics2D g2, double x, double y, double rad, double len) {
                Graphics2D lg = (Graphics2D) g2.create();
                lg.translate(x, y);
                lg.rotate(rad);
                Path2D.Double leaf = new Path2D.Double();
                leaf.moveTo(0, 0);
                leaf.curveTo(-len * 0.45, -len * 0.3, -len * 0.3, -len * 0.85, 0, -len);
                leaf.curveTo(len * 0.3, -len * 0.85, len * 0.45, -len * 0.3, 0, 0);
                lg.setPaint(new GradientPaint(0, (float) -len, new Color(178, 244, 98), 0, 0, new Color(48, 156, 78)));
                lg.fill(leaf);
                lg.setColor(new Color(24, 46, 36));
                lg.setStroke(new BasicStroke(1.3f));
                lg.draw(leaf);
                lg.dispose();
            }

            private void drawCrispCornerGem(Graphics2D g2, int cx, int cy, Color col) {
                g2.setPaint(new GradientPaint(cx - 4, cy - 4, Color.WHITE, cx + 4, cy + 4, col));
                g2.fillOval(cx - 4, cy - 4, 8, 8);
                g2.setColor(new Color(24, 46, 36));
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawOval(cx - 4, cy - 4, 8, 8);
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(26, 32, 22, 32));

        // --- BAGIAN ATAS: Emblem Judul Solarpunk & Form Username ---
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 2, 0);

        JLabel titleLabel = new JLabel(Config.APP_TITLE, SwingConstants.CENTER);
        titleLabel.setFont(ThemeFonts.display(34));
        titleLabel.setForeground(COLOR_GOLD_ACCENT);
        topPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        JLabel subtitleLabel = new JLabel("SOLARPUNK BIOPUNK", SwingConstants.CENTER);
        subtitleLabel.setFont(ThemeFonts.ui(Font.BOLD, 12));
        subtitleLabel.setForeground(COLOR_MINT_TEXT);
        topPanel.add(subtitleLabel, gbc);

        gbc.gridy = 2;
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

        // Kotak masukan Username bertema Solarpunk 2x HD (input_username.png / focus)
        JPanel usernameWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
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
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(116, 206, 146), 2));
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        // --- BAGIAN BAWAH: Kontrol Audio Solarpunk & Tombol Play / Quit ---
        JPanel southContainer = new JPanel();
        southContainer.setLayout(new BoxLayout(southContainer, BoxLayout.Y_AXIS));
        southContainer.setOpaque(false);

        JPanel audioPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        audioPanel.setBackground(new Color(18, 46, 36, 225));
        audioPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(105, 194, 138), 1),
                BorderFactory.createEmptyBorder(2, 14, 2, 14)
        ));

        // Tombol ikon speaker mute/unmute 4x HD (digambar langsung via Graphics2D agar tajam di segala DPI)
        muteButton = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                if (getModel().isRollover()) {
                    g2.setColor(audioMutedState
                            ? new Color(255, 140, 120, 70)
                            : new Color(255, 228, 108, 75));
                    g2.fillOval(0, 0, w, h);
                }
                BufferedImage icon = AssetManager.getInstance().getImage(
                        audioMutedState ? Config.IMG_ICON_SOUND_MUTED : Config.IMG_ICON_SOUND_ON
                );
                if (icon != null) {
                    int pad = getModel().isPressed() ? 3 : 2;
                    g2.drawImage(icon, pad, pad, w - pad * 2, h - pad * 2, null);
                }
                g2.dispose();
            }
        };
        muteButton.setPreferredSize(new Dimension(38, 38));
        muteButton.setContentAreaFilled(false);
        muteButton.setBorderPainted(false);
        muteButton.setFocusPainted(false);
        muteButton.setOpaque(false);
        muteButton.setRolloverEnabled(true);
        muteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        muteButton.setToolTipText("Mute / Unmute");

        volumeSlider = new JSlider(0, 100, Config.DEFAULT_VOLUME_PERCENT);
        // Tinggi & lebar ruang slider ditambah agar bunga mekar penuh di 100% tidak terpotong
        volumeSlider.setPreferredSize(new Dimension(232, 46));
        volumeSlider.setOpaque(false);
        volumeSlider.setFocusable(false);
        volumeSlider.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        volumeSliderUI = new BotanicalVolumeSliderUI(volumeSlider);
        volumeSlider.setUI(volumeSliderUI);

        volumeValueLabel = new JLabel(Config.DEFAULT_VOLUME_PERCENT + "%");
        volumeValueLabel.setFont(ThemeFonts.ui(Font.BOLD, 13));
        volumeValueLabel.setForeground(COLOR_GOLD_ACCENT);
        volumeValueLabel.setPreferredSize(new Dimension(42, 20));

        audioPanel.add(muteButton);
        audioPanel.add(volumeSlider);
        audioPanel.add(volumeValueLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 26, 8));
        buttonPanel.setOpaque(false);

        playButton = createThemedButton("PLAY", Config.IMG_BTN_PLAY, Config.IMG_BTN_PLAY_HOVER);
        quitButton = createThemedButton("QUIT", Config.IMG_BTN_QUIT, Config.IMG_BTN_QUIT_HOVER);

        buttonPanel.add(playButton);
        buttonPanel.add(quitButton);

        southContainer.add(audioPanel);
        southContainer.add(buttonPanel);
        cardPanel.add(southContainer, BorderLayout.SOUTH);

        backdropPanel.add(cardPanel, BorderLayout.CENTER);
        setContentPane(backdropPanel);
    }

    private ImageIcon loadScaledIcon(String path, int w, int h) {
        BufferedImage img = AssetManager.getInstance().getImage(path);
        if (img == null) {
            return null;
        }
        BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(img, 0, 0, w, h, null);
        g2.dispose();
        return new ImageIcon(scaled);
    }

    /**
     * Membuat tombol Play / Quit bergaya Solarpunk Biopunk memakai aset 2x HD
     * lengkap dengan efek hover bercahaya dan bayangan teks tajam.
     */
    private JButton createThemedButton(String text, String normalPath, String hoverPath) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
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
            if (!updatingAudioUi && presenter != null) {
                presenter.onVolumeChanged(volumeSlider.getValue());
            }
        });

        muteButton.addActionListener(e -> {
            if (presenter != null) {
                presenter.onToggleMute();
            }
        });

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

    public void setGameLaunchListener(GameLaunchListener listener) {
        this.gameLaunchListener = listener;
    }

    @Override
    public void setPresenter(MenuContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void showAchievements(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    @Override
    public void setUsernameInput(String username) {
        usernameField.setText(username);
    }

    @Override
    public void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Peringatan - " + Config.APP_TITLE, JOptionPane.WARNING_MESSAGE
        );
    }

    @Override
    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Kesalahan - " + Config.APP_TITLE, JOptionPane.ERROR_MESSAGE
        );
    }

    @Override
    public void openGameScreen(String username, int previousAchievement, boolean isNewPlayer) {
        if (gameLaunchListener != null) {
            gameLaunchListener.onLaunchGame(username, previousAchievement, isNewPlayer);
            return;
        }
        showWarningMessage("Peluncur arena permainan belum terhubung.");
    }

    @Override
    public void updateAudioUI(int volumePercent, boolean muted) {
        updatingAudioUi = true;
        try {
            volumeSlider.setValue(volumePercent);
            volumeValueLabel.setText(muted ? "0%" : volumePercent + "%");
            audioMutedState = muted;
            if (volumeSliderUI != null) {
                volumeSliderUI.setMuted(muted);
            }
            muteButton.setToolTipText(muted ? "Unmute Audio" : "Mute Audio");
            muteButton.repaint();
            volumeSlider.repaint();
        } finally {
            updatingAudioUi = false;
        }
    }

    @Override
    public void closeWindow() {
        if (backdropTimer != null) {
            backdropTimer.stop();
        }
        dispose();
        System.exit(0);
    }

    /**
     * Panel latar Solarpunk Biopunk untuk Menu Utama dengan partikel spora emas
     * dan embun cahaya yang melayang halus secara terus-menerus.
     */
    private static class SolarpunkBackdropPanel extends JPanel {

        private double animTime = 0.0;

        void advanceAnimation(double dt) {
            animTime += dt;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int w = getWidth();
            int h = getHeight();

            BufferedImage menuBg = AssetManager.getInstance().getImage(Config.IMG_MENU_BG);
            if (menuBg != null) {
                g2.drawImage(menuBg, 0, 0, w, h, null);
            } else {
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(34, 82, 68),
                        0, h, new Color(18, 48, 38)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
            }

            // Partikel spora & cahaya Solarpunk yang melayang perlahan di latar menu
            for (int i = 0; i < 18; i++) {
                double speed = 14.0 + (i % 5) * 6.0;
                int px = (int) (((i * 97.0) + animTime * speed) % (w + 40)) - 20;
                int py = (int) (((i * 61.0) + Math.sin(animTime * 1.4 + i) * 24.0 + h) % h);
                int r = 3 + (i % 3);
                g2.setColor((i % 2 == 0)
                        ? new Color(165, 255, 200, 125)
                        : new Color(255, 232, 125, 125));
                g2.fillOval(px - r, py - r, r * 2, r * 2);
            }

            g2.dispose();
        }

        /**
         * Lapisan dedaunan & sulur bergerak lembut DI DEPAN kartu menu (tidak menghalangi klik),
         * diselaraskan dengan palet zamrud, chartreuse, dan spora emas dari menu_bg.png.
         */
        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            double swayA = Math.sin(animTime * 1.45) * 0.085;
            double swayB = Math.sin(animTime * 1.15 + 1.4) * 0.07;

            // Rumpun daun gantung lembut di pojok kiri-atas & kanan-atas (sedikit tumpang tindih tepi kartu)
            drawFoliageCluster(g2, -4, -4, 0.55 + swayA, 1.0, false);
            drawFoliageCluster(g2, w + 4, -4, 2.55 - swayB, 1.05, true);

            // Rumpun daun bawah kiri & kanan bergoyang pelan tertiup angin Solarpunk
            drawFoliageCluster(g2, -6, h + 6, -0.68 + swayB, 1.1, false);
            drawFoliageCluster(g2, w + 6, h + 6, -2.46 - swayA, 1.15, true);

            // Beberapa daun & spora kecil melintas halus di depan kartu
            for (int i = 0; i < 6; i++) {
                double speed = 20.0 + i * 7.5;
                int px = (int) (((i * 157.0) + animTime * speed) % (w + 60)) - 30;
                int py = (int) (((i * 93.0) + Math.sin(animTime * 1.7 + i * 1.2) * 28.0 + h) % h);
                if (i % 2 == 0) {
                    Graphics2D lg = (Graphics2D) g2.create();
                    lg.translate(px, py);
                    lg.rotate(animTime * 1.3 + i);
                    lg.setColor(new Color(146, 224, 96, 115));
                    lg.fillOval(-6, -3, 12, 6);
                    lg.dispose();
                } else {
                    g2.setColor(new Color(255, 240, 146, 130));
                    g2.fillOval(px - 2, py - 2, 5, 5);
                }
            }

            g2.dispose();
        }

        private void drawFoliageCluster(Graphics2D g2, double x, double y, double baseAngle, double scale, boolean mirror) {
            double dir = mirror ? -1.0 : 1.0;
            drawSwayLeaf(g2, x, y, baseAngle - 0.36 * dir, 18 * scale, 52 * scale,
                    new Color(52, 138, 78, 225), new Color(24, 72, 54, 235));
            drawSwayLeaf(g2, x, y, baseAngle + 0.34 * dir, 16 * scale, 46 * scale,
                    new Color(74, 164, 82, 225), new Color(28, 86, 58, 235));
            drawSwayLeaf(g2, x, y, baseAngle, 17 * scale, 58 * scale,
                    new Color(152, 224, 84, 235), new Color(46, 142, 74, 240));
            drawSwayLeaf(g2, x, y, baseAngle + 0.14 * dir, 10 * scale, 34 * scale,
                    new Color(192, 246, 108, 230), new Color(72, 174, 82, 235));
        }

        private void drawSwayLeaf(Graphics2D g2, double x, double y, double angleRad, double w, double len, Color cHi, Color cLo) {
            Graphics2D lg = (Graphics2D) g2.create();
            lg.translate(x, y);
            lg.rotate(angleRad);
            Path2D.Double leaf = new Path2D.Double();
            leaf.moveTo(0, 0);
            leaf.curveTo(len * 0.32, -w, len * 0.84, -w * 0.65, len, 0);
            leaf.curveTo(len * 0.84, w * 0.65, len * 0.32, w, 0, 0);
            lg.setPaint(new GradientPaint(0, 0, cLo, (float) len, 0, cHi));
            lg.fill(leaf);
            lg.setColor(new Color(22, 48, 36, 210));
            lg.setStroke(new BasicStroke(1.8f));
            lg.draw(leaf);
            lg.setColor(new Color(220, 255, 186, 115));
            lg.setStroke(new BasicStroke(1.2f));
            lg.drawLine(4, 0, (int) (len * 0.72), 0);
            lg.dispose();
        }
    }

    /**
     * Custom Slider UI bertema Solarpunk:
     * - Jalur (track) berupa tali sulur daun hijau organik yang menumbuhkan daun di sisi terisi.
     * - Tombol geser (thumb) berupa bunga emas-koral yang makin besar & makin mekar
     *   seiring bertambahnya persentase volume (0% kuncup -> 100% mekar penuh!).
     */
    private static class BotanicalVolumeSliderUI extends BasicSliderUI {

        private boolean muted;

        BotanicalVolumeSliderUI(JSlider slider) {
            super(slider);
        }

        void setMuted(boolean muted) {
            this.muted = muted;
        }

        @Override
        protected Dimension getThumbSize() {
            // Ukuran thumb diperbesar ke 44x44 agar kelopak bunga mekar penuh (100%) & pendarannya utuh
            return new Dimension(44, 44);
        }

        @Override
        public void paintFocus(Graphics g) {
            // Hilangkan garis fokus putus-putus bawaan Swing agar tetap rapi
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cy = trackRect.y + trackRect.height / 2;
            int startX = trackRect.x;
            int endX = trackRect.x + trackRect.width;
            int fillX = muted ? startX : xPositionForValue(slider.getValue());

            // 1. Tali ranting/sulur gelap (bagian belum terisi)
            g2.setColor(new Color(28, 48, 38));
            g2.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(startX, cy, endX, cy);
            g2.setColor(new Color(52, 82, 62));
            g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(startX, cy, endX, cy);

            // 2. Tali sulur hijau segar (bagian terisi) + daun-daun kecil bertunas berselang-seling!
            if (fillX > startX + 2) {
                g2.setColor(new Color(26, 56, 36));
                g2.setStroke(new BasicStroke(7.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(startX, cy, fillX, cy);
                g2.setPaint(new GradientPaint(startX, cy, new Color(68, 178, 86), fillX, cy, new Color(168, 238, 92)));
                g2.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(startX, cy, fillX, cy);

                int step = 20;
                int idx = 0;
                for (int lx = startX + 12; lx < fillX - 8; lx += step) {
                    boolean up = (idx % 2 == 0);
                    drawTinyVineLeaf(g2, lx, cy, up ? -0.95 : 0.95);
                    idx++;
                }
            }
            g2.dispose();
        }

        private void drawTinyVineLeaf(Graphics2D g2, int x, int y, double rad) {
            Graphics2D lg = (Graphics2D) g2.create();
            lg.translate(x, y);
            lg.rotate(rad);
            Path2D.Double leaf = new Path2D.Double();
            leaf.moveTo(0, 0);
            leaf.curveTo(3, -5, 8, -4, 11, 0);
            leaf.curveTo(8, 4, 3, 5, 0, 0);
            lg.setColor(new Color(156, 232, 86));
            lg.fill(leaf);
            lg.setColor(new Color(30, 62, 38));
            lg.setStroke(new BasicStroke(1.2f));
            lg.draw(leaf);
            lg.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = thumbRect.x + thumbRect.width / 2;
            int cy = thumbRect.y + thumbRect.height / 2;

            // Faktor mekar: 0.0 (kuncup rapat saat 0% / muted) -> 1.0 (mekar penuh saat 100%!)
            double ratio = muted ? 0.0 : (slider.getValue() - slider.getMinimum())
                    / (double) Math.max(1, slider.getMaximum() - slider.getMinimum());
            Color ink = new Color(58, 38, 28);

            // Pendaran cahaya hangat saat bunga makin mekar
            if (ratio > 0.15) {
                int glowR = (int) (9 + ratio * 10);
                int glowA = (int) (45 + ratio * 90);
                g2.setColor(new Color(255, 224, 92, glowA));
                g2.fillOval(cx - glowR, cy - glowR, glowR * 2, glowR * 2);
            }

            if (ratio < 0.14) {
                // Kuncup bunga kecil mungil (volume 0% / mute)
                g2.setColor(new Color(118, 206, 92));
                g2.fillOval(cx - 5, cy - 3, 10, 8);
                g2.setColor(ink);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(cx - 5, cy - 3, 10, 8);

                g2.setColor(new Color(248, 212, 92));
                g2.fillOval(cx - 3, cy - 7, 6, 8);
                g2.drawOval(cx - 3, cy - 7, 6, 8);
            } else {
                // Kelopak bunga mekar (jumlah 5 -> 8, ukuran & jarak makin lebar seiring volume!)
                int petals = (ratio < 0.45) ? 5 : (ratio < 0.78 ? 6 : 8);
                double petalDist = 3.2 + ratio * 5.6;
                double petalW = 4.2 + ratio * 3.8;
                double petalH = 5.6 + ratio * 5.4;

                // Warna kelopak bergradasi hangat dari kuning-emas (kecil) ke koral-peach cerah (mekar penuh!)
                Color petalOuter = new Color(
                        255,
                        (int) (206 - ratio * 84),
                        (int) (88 + ratio * 48)
                );
                Color petalInner = new Color(255, 238, 146);

                for (int i = 0; i < petals; i++) {
                    double ang = i * (Math.PI * 2.0 / petals) - Math.PI / 2.0 + ratio * 0.4;
                    Graphics2D pg = (Graphics2D) g2.create();
                    pg.translate(cx, cy);
                    pg.rotate(ang);
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(0, -1);
                    p.curveTo(-petalW, -petalDist * 0.6, -petalW * 0.8, -(petalDist + petalH), 0, -(petalDist + petalH));
                    p.curveTo(petalW * 0.8, -(petalDist + petalH), petalW, -petalDist * 0.6, 0, -1);
                    pg.setPaint(new GradientPaint(0, (float) -(petalDist + petalH), petalOuter, 0, 0, petalInner));
                    pg.fill(p);
                    pg.setColor(ink);
                    pg.setStroke(new BasicStroke(1.35f));
                    pg.draw(p);
                    pg.dispose();
                }

                // Inti serbuk sari emas bercahaya di tengah bunga
                int coreR = (int) (3.5 + ratio * 2.8);
                g2.setPaint(new GradientPaint(cx - coreR, cy - coreR, new Color(255, 252, 198),
                        cx + coreR, cy + coreR, new Color(246, 168, 42)));
                g2.fillOval(cx - coreR, cy - coreR, coreR * 2, coreR * 2);
                g2.setColor(ink);
                g2.setStroke(new BasicStroke(1.35f));
                g2.drawOval(cx - coreR, cy - coreR, coreR * 2, coreR * 2);
            }

            g2.dispose();
        }
    }
}
