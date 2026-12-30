package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

// GameScreen: kartu "game". Menyatukan HUD, kanvas, overlay, dan bilah status.
//
// BORDERLAYOUT membagi panel menjadi lima daerah. Yang dipakai di sini:
//   NORTH  = HudPanel
//   CENTER = GamePanel (kanvas)
//   SOUTH  = bilah status
public class GameScreen extends JPanel {

    private static final int STATUS_HEIGHT = 44;
    static final int WIDTH_PX = GamePanel.WIDTH_PX;
    static final int HEIGHT_PX = HudPanel.HEIGHT_PX + GamePanel.HEIGHT_PX + STATUS_HEIGHT;
    private static final int HUD_DELAY = 100; // milidetik antara dua penyegaran HUD

    private final GameSettings settings;
    private final GamePanel gamePanel;
    private final HudPanel hudPanel;
    private final OverlayPanel overlay;
    private final Timer hudTimer;
    private final boolean hasNext; // masih ada peta setelah ini

    public GameScreen(GameSettings settings, ActionListener onNext, ActionListener onRestart,
                      ActionListener onMenu) {
        super(new BorderLayout());
        this.settings = settings;
        gamePanel = new GamePanel(settings);
        hudPanel = new HudPanel(gamePanel);
        hasNext = MapList.getNext(settings.getMapPath()) != null;

        // Komponen di dalam komponen: overlay dipasang DI DALAM kanvas. Swing menggambar induk dulu,
        // baru anaknya, sehingga overlay selalu tampil di atas gambar game
        overlay = new OverlayPanel(onNext, e -> gamePanel.resumeGame(), onRestart, onMenu);
        gamePanel.add(overlay, BorderLayout.CENTER);
        gamePanel.setOnStateChanged(() -> showState());

        add(hudPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        // SWING TIMER menjalankan lambda setiap 100 ms DI THREAD TAMPILAN (Event Dispatch Thread, EDT).
        // Komponen Swing tidak aman diubah dari thread lain. Jika game loop memanggil setText sendiri,
        // teksnya bisa diubah tepat saat EDT sedang menggambarnya, dan hasilnya tidak bisa diramalkan.
        // Karena itu arahnya dibalik: game loop hanya mengubah data, EDT yang datang membacanya.
        // (Ada juga java.util.Timer, tetapi ia berjalan di thread lain, jadi tidak cocok di sini)
        hudTimer = new Timer(HUD_DELAY, e -> hudPanel.refresh());
    }

    // Baris pertama: peta yang dipakai atau pesan kesalahannya (Tahap 09). Baris kedua: petunjuk tombol
    private JPanel createStatusBar() {
        JLabel mapLabel = createStatusLabel(getGameInfo(), Theme.TEXT);
        if (gamePanel.getMapError() != null) {
            mapLabel = createStatusLabel("Peta gagal dimuat: " + gamePanel.getMapError()
                    + ". Memakai peta cadangan.", Theme.ERROR);
        }

        JPanel bar = new JPanel(new GridLayout(2, 1)); // GRIDLAYOUT: 2 baris, 1 kolom, tingginya sama
        bar.setPreferredSize(new Dimension(WIDTH_PX, STATUS_HEIGHT));
        bar.setBackground(Theme.PANEL);
        bar.setBorder(BorderFactory.createEmptyBorder(2, 16, 4, 16));
        bar.add(mapLabel);
        bar.add(createStatusLabel("Gerak: WASD / panah   |   Serang: SPASI   |   "
                + "Ramuan: 1 Hati, 2 Kilat, 3 Tameng   |   Jeda: P / ESC", Theme.TEXT));
        return bar;
    }

    private String getGameInfo() {
        return "Peta " + MapList.getName(settings.getMapPath()) + "   |   Level " + settings.getDifficulty();
    }

    private static JLabel createStatusLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        return label;
    }

    public void start() {
        hudTimer.start();
        gamePanel.startGame();
        gamePanel.requestFocusInWindow(); // tombol keyboard dikirim ke komponen yang memegang fokus
    }

    // Harus dipanggil sebelum layar ini dibuang. Tanpa ini, thread game loop dan Timer tetap berjalan
    // di belakang layar, dan karena masih menunjuk object ini, garbage collector tidak bisa membuangnya
    public void stop() {
        hudTimer.stop();
        overlay.stopAnimation();
        gamePanel.stopGame();
    }

    // Selalu berjalan di EDT, karena GamePanel mengirimnya lewat SwingUtilities.invokeLater
    private void showState() {
        Player player = gamePanel.getPlayer();
        hudPanel.refresh(); // supaya HUD dan overlay menampilkan angka yang sama
        String coins = "Koin " + player.getItemCount(Player.ITEM_COIN) + " dari " + gamePanel.getTotalCoins();
        overlay.showState(gamePanel.getState(), player.getName() + ": nilai " + player.getScore(),
                getGameInfo() + "   |   " + coins, hasNext);
        gamePanel.requestFocusInWindow();
    }
}
