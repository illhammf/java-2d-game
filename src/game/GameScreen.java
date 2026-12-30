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
    private final JLabel soundLabel = createStatusLabel("", Theme.TEXT);

    private final ScoreBoard scoreBoard;
    private boolean recorded; // true = hasil permainan ini sudah dicatat, supaya tidak tercatat dua kali

    public GameScreen(GameSettings settings, ScoreBoard scoreBoard, ActionListener onNext, ActionListener onRestart,
                      ActionListener onMenu) {
        super(new BorderLayout());
        this.settings = settings;
        this.scoreBoard = scoreBoard;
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
        hudTimer = new Timer(HUD_DELAY, e -> refresh());
        refresh();
    }

    private void refresh() {
        hudPanel.refresh();
        if (SoundPlayer.isEnabled()) {
            soundLabel.setText("Suara: nyala (M)");
        } else {
            soundLabel.setText("Suara: mati (M)");
        }
    }

    // Baris pertama: peta yang dipakai atau pesan kesalahannya (Tahap 09). Baris kedua: petunjuk tombol
    private JPanel createStatusBar() {
        JLabel mapLabel = createStatusLabel(getGameInfo(), Theme.TEXT);
        if (gamePanel.getMapError() != null) {
            mapLabel = createStatusLabel("Peta gagal dimuat: " + gamePanel.getMapError()
                    + ". Memakai peta cadangan.", Theme.ERROR);
        }

        JPanel firstLine = new JPanel(new BorderLayout(12, 0));
        firstLine.setOpaque(false);
        firstLine.add(mapLabel, BorderLayout.CENTER);
        firstLine.add(soundLabel, BorderLayout.EAST);

        JPanel bar = new JPanel(new GridLayout(2, 1)); // GRIDLAYOUT: 2 baris, 1 kolom, tingginya sama
        bar.setPreferredSize(new Dimension(WIDTH_PX, STATUS_HEIGHT));
        bar.setBackground(Theme.PANEL);
        bar.setBorder(BorderFactory.createEmptyBorder(2, 16, 4, 16));
        bar.add(firstLine);
        bar.add(createStatusLabel("Gerak: WASD / panah   |   Serang: SPASI   |   "
                + "Ramuan: " + PotionType.HEAL.getKey() + " Hati, " + PotionType.SPEED.getKey() + " Kilat, "
                + PotionType.SHIELD.getKey() + " Tameng   |   Jeda: P / ESC", Theme.TEXT));
        return bar;
    }

    private String getGameInfo() {
        String time = "Tanpa batas waktu";
        if (settings.getTimeLimit() != GameSettings.NO_TIME_LIMIT) {
            time = "Batas waktu " + Clock.format(settings.getTimeLimit());
        }
        return "Peta " + MapList.getName(settings.getMapPath()) + "   |   Level " + settings.getDifficulty()
                + "   |   " + settings.getMode() + "   |   " + time;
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
        SoundPlayer.play(Sound.START);
    }

    // Harus dipanggil sebelum layar ini dibuang. Tanpa ini, thread game loop dan Timer tetap berjalan
    // di belakang layar, dan karena masih menunjuk object ini, garbage collector tidak bisa membuangnya
    public void stop() {
        hudTimer.stop();
        overlay.stopAnimation();
        gamePanel.stopGame();
        recordResult(); // ditutup di tengah permainan pun dicatat, sebagai "Berhenti"
    }

    // Mencatat hasil ke papan nilai, hanya SEKALI untuk setiap permainan. Yang dipanggil lebih dulu yang mencatat:
    // showState saat permainan selesai, atau stop saat layarnya ditutup sebelum selesai
    private void recordResult() {
        if (recorded || !settings.getMode().isRecorded()) {
            return;
        }
        recorded = true;
        Player player = gamePanel.getPlayer();
        scoreBoard.add(new ScoreEntry(player.getName(), player.getScore(), settings.getDifficulty(),
                MapList.getName(settings.getMapPath()), gamePanel.getState().getResult(),
                gamePanel.getClock().getSecondsUsed(), settings.getTimeLimit()));
        scoreBoard.save();
    }

    // Selalu berjalan di EDT, karena GamePanel mengirimnya lewat SwingUtilities.invokeLater
    private void showState() {
        Player player = gamePanel.getPlayer();
        GameState state = gamePanel.getState();
        hudPanel.refresh(); // supaya HUD dan overlay menampilkan angka yang sama
        String detail = "Peta " + MapList.getName(settings.getMapPath()) + "   |   Level " + settings.getDifficulty()
                + "   |   Koin " + player.getItemCount(Player.ITEM_COIN) + " dari " + gamePanel.getTotalCoins()
                + "   |   Waktu " + Clock.format(gamePanel.getClock().getSecondsUsed());
        overlay.showState(state, player.getName() + ": nilai " + player.getScore(), detail, hasNext);
        if (state.isFinished()) {
            recordResult();
        }
        showNote(state);
        gamePanel.requestFocusInWindow();
    }

    // Pemain harus tahu apakah nilainya benar-benar tersimpan, terutama jika GAGAL
    private void showNote(GameState state) {
        if (!settings.getMode().isRecorded()) {
            overlay.showNote("Main Biasa: hasilnya tidak dicatat", Theme.DIM);
        } else if (!state.isFinished()) {
            overlay.showNote("Pengambilan Nilai: keluar sekarang dicatat sebagai Berhenti", Theme.COIN);
        } else if (scoreBoard.save()) {
            overlay.showNote("Tersimpan di papan nilai", Theme.COIN);
        } else {
            overlay.showNote("Nilai BELUM tersimpan! Tutup " + scoreBoard.getPath()
                    + " di Excel, lalu buka Papan Nilai", Theme.ERROR);
        }
    }
}
