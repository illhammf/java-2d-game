package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

// OverlayPanel: lapisan setengah transparan di atas kanvas untuk keadaan jeda, kalah, dan menang
public class OverlayPanel extends JPanel {

    private static final Color SHADE = new Color(0, 0, 0, 150); // angka keempat = kepekatan, 0 sampai 255
    private static final int ICON_SIZE = 96;
    private static final int CONFETTI_COUNT = 90;
    private static final int FRAME_DELAY = 25; // milidetik, sekitar 40 gambar per detik

    private final JLabel iconLabel = new JLabel("", JLabel.CENTER);
    private final JLabel titleLabel = new JLabel("", JLabel.CENTER);
    private final JLabel resultLabel = new JLabel("", JLabel.CENTER); // nama dan nilai
    private final JLabel detailLabel = new JLabel("", JLabel.CENTER);
    private final JLabel noteLabel = new JLabel("", JLabel.CENTER);   // tersimpan di papan nilai atau tidak
    private final JButton nextButton;
    private final JButton resumeButton;

    // Ikon yang tampil di setiap keadaan
    private final EntityIcon pausedIcon = new EntityIcon(new SlimeEnemy(0, 0), ICON_SIZE);
    private final EntityIcon winIcon;
    private final EntityIcon loseIcon;
    private final EntityIcon timeUpIcon = new EntityIcon(Clock.createFinished(), ICON_SIZE); // jam yang waktunya sudah habis
    private EntityIcon currentIcon = pausedIcon;

    private final List<Confetti> confetti = new ArrayList<>(); // kosong = tidak ada confetti
    private final Timer animationTimer;

    // ActionListener = "apa yang dijalankan saat tombol diklik". Overlay tidak tahu cara melanjutkan game
    // atau membuka menu. Ia hanya menerima perintahnya dari GameScreen, lalu memasangnya ke tombol
    public OverlayPanel(ActionListener onNext, ActionListener onResume, ActionListener onRestart,
                        ActionListener onMenu) {
        // GRIDBAGLAYOUT tanpa pengaturan tambahan menaruh satu komponen tepat di tengah
        super(new GridBagLayout());
        setOpaque(false); // latarnya digambar sendiri di paintComponent, karena setengah transparan
        setVisible(false);

        Player player = new Player("Overlay", 0, 0, GamePanel.TILE_SIZE);
        winIcon = new EntityIcon(player, ICON_SIZE);
        loseIcon = new EntityIcon(new ChaserEnemy(0, 0, 0, 0, player), ICON_SIZE);

        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        resultLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        resultLabel.setForeground(Theme.TEXT);
        // JLabel menganggap teks yang diawali <html> sebagai kode HTML. Nama diketik pemain, jadi fitur itu dimatikan
        resultLabel.putClientProperty("html.disable", true);
        detailLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        detailLabel.setForeground(Theme.TEXT);
        // Ruang kosong di kiri dan kanan: pada layar berskala 125%, teks bisa sedikit lebih lebar dari perkiraan Swing
        detailLabel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        noteLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));

        nextButton = createButton("Peta Berikutnya", Theme.BUTTON_MAIN, onNext);
        resumeButton = createButton("Lanjut", Theme.BUTTON_MAIN, onResume);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(nextButton);
        buttons.add(resumeButton);
        buttons.add(createButton("Main Lagi", Theme.BUTTON, onRestart));
        buttons.add(createButton("Menu Utama", Theme.BUTTON, onMenu));

        JPanel texts = new JPanel(new BorderLayout(0, 8));
        texts.setOpaque(false);
        JPanel smallTexts = new JPanel(new GridLayout(2, 1, 0, 6));
        smallTexts.setOpaque(false);
        smallTexts.add(detailLabel);
        smallTexts.add(noteLabel);
        texts.add(titleLabel, BorderLayout.NORTH);
        texts.add(resultLabel, BorderLayout.CENTER);
        texts.add(smallTexts, BorderLayout.SOUTH);

        JPanel box = new RoundedPanel(new BorderLayout(0, 16), 28); // jarak antarbagian 16 piksel
        box.add(iconLabel, BorderLayout.NORTH);
        box.add(texts, BorderLayout.CENTER);
        box.add(buttons, BorderLayout.SOUTH);
        add(box);

        animationTimer = new Timer(FRAME_DELAY, e -> animate());
    }

    private static JButton createButton(String text, Color color, ActionListener listener) {
        JButton button = new GameButton(text, color);
        button.addActionListener(listener);
        // Tombol yang diklik biasanya mengambil FOKUS, lalu tombol keyboard dikirim kepadanya, bukan ke kanvas.
        // Dengan false, kanvas tetap menerima WASD, SPASI, dan P setelah tombol ini diklik
        button.setFocusable(false);
        return button;
    }

    // Menyesuaikan isi overlay dengan keadaan permainan. hasNext = masih ada peta setelah ini.
    // Peta dan level ikut ditampilkan di detail, supaya nilai 100 di level Mudah tidak tertukar dengan level lain
    public void showState(GameState state, String result, String detail, boolean hasNext) {
        resultLabel.setText(result);
        detailLabel.setText(detail);
        switch (state) {
            case PAUSED -> setContent(pausedIcon, "Jeda", Theme.TEXT);
            case GAME_OVER -> setContent(loseIcon, "Yah, tertangkap!", Theme.ERROR);
            case TIME_UP -> setContent(timeUpIcon, "WAKTU HABIS! STOP!", Theme.ERROR);
            case WON -> setContent(winIcon, "Semua koin terkumpul!", Theme.COIN);
            case PLAYING -> { } // overlay disembunyikan, isinya tidak perlu diganti
        }
        resumeButton.setVisible(state == GameState.PAUSED); // permainan yang sudah selesai tidak bisa dilanjutkan
        nextButton.setVisible(state == GameState.WON && hasNext);

        confetti.clear();
        if (state == GameState.WON) {
            Random random = new Random();
            for (int i = 0; i < CONFETTI_COUNT; i++) {
                confetti.add(new Confetti(GamePanel.WIDTH_PX, GamePanel.HEIGHT_PX, random));
            }
        }

        setVisible(state != GameState.PLAYING);
        if (state == GameState.PLAYING) {
            animationTimer.stop();
        } else {
            animationTimer.start();
        }
    }

    public void showNote(String text, Color color) {
        noteLabel.setText(text);
        noteLabel.setForeground(color);
    }

    // Dipanggil GameScreen sebelum layar dibuang, supaya Timer tidak tertinggal
    public void stopAnimation() {
        animationTimer.stop();
    }

    private void setContent(EntityIcon icon, String title, Color color) {
        currentIcon = icon;
        iconLabel.setIcon(icon);
        titleLabel.setText(title);
        titleLabel.setForeground(color);
    }

    // Berjalan di EDT karena dipanggil oleh Swing Timer, sama seperti paintComponent.
    // Karena itu daftar confetti aman memakai ArrayList biasa
    private void animate() {
        currentIcon.nextFrame();
        for (Confetti piece : confetti) {
            piece.update();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(SHADE);
        g.fillRect(0, 0, getWidth(), getHeight());
        for (Confetti piece : confetti) {
            piece.draw((Graphics2D) g);
        }
    }
}
