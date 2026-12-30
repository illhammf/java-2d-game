package game;

import java.awt.CardLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

// ScreenManager: wadah semua layar dan satu-satunya yang boleh berpindah layar.
//
// CARDLAYOUT menumpuk beberapa panel seperti setumpuk kartu: hanya satu yang terlihat, dan setiap
// kartu punya nama. Semua kartu berukuran sama, jadi jendela tidak berubah ukuran saat berpindah
//
//   menu --Mulai--> mode --pilih--> time --pilih--> game
//     \--Papan Nilai--> scores
public class ScreenManager extends JPanel {

    private static final String MENU = "menu";
    private static final String MODE = "mode";
    private static final String TIME = "time";
    private static final String SCORES = "scores";
    private static final String GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final MenuPanel menuPanel;
    private final ModePanel modePanel;
    private final TimePanel timePanel;
    private final ScorePanel scorePanel;
    private final ScoreBoard scoreBoard;
    private GameSettings chosen;   // pilihan pemain sejauh ini, dilengkapi satu per satu di setiap layar
    private GameScreen gameScreen; // null = tidak ada permainan yang berjalan

    public ScreenManager(String initialMap, ScoreBoard scoreBoard) {
        setLayout(cards);
        this.scoreBoard = scoreBoard;
        MenuScene scene = new MenuScene(); // satu pemandangan dipakai bersama oleh semua layar
        menuPanel = new MenuPanel(initialMap, scene);
        modePanel = new ModePanel(scene);
        timePanel = new TimePanel(scene);
        scorePanel = new ScorePanel(scene, scoreBoard);

        menuPanel.getStartButton().addActionListener(e -> showModes());
        menuPanel.getScoreButton().addActionListener(e -> showScores());
        menuPanel.getExitButton().addActionListener(e -> confirmExit());
        modePanel.getGradedButton().addActionListener(e -> showTime(GameMode.GRADED));
        modePanel.getFunButton().addActionListener(e -> showTime(GameMode.FUN));
        modePanel.getBackButton().addActionListener(e -> showMenu());
        timePanel.getTimedButton().addActionListener(e -> startTimed());
        timePanel.getUntimedButton().addActionListener(e -> startGame(chosen));
        timePanel.getBackButton().addActionListener(e -> showModes());
        scorePanel.getBackButton().addActionListener(e -> showMenu());

        add(menuPanel, MENU);
        add(modePanel, MODE);
        add(timePanel, TIME);
        add(scorePanel, SCORES);
    }

    // Dipanggil setelah panel ini terpasang di jendela, karena getRootPane() mencari jendelanya
    public void showMenu() {
        closeGame();
        menuPanel.updateSoundButton();
        showScene(MENU, menuPanel);
        // DEFAULT BUTTON: tombol yang ditekan saat pemain menekan Enter
        getRootPane().setDefaultButton(menuPanel.getStartButton());
        menuPanel.getNameField().requestFocusInWindow(); // langsung bisa mengetik nama, Enter tetap = Mulai
    }

    // Pertanyaan mode hanya muncul jika namanya sudah benar
    private void showModes() {
        if (menuPanel.checkName()) {
            chosen = menuPanel.getSettings(); // belum ada mode dan batas waktu
            modePanel.showSettings(chosen);
            showScene(MODE, modePanel);
            // Tidak ada default button: pilihan ini menentukan nilai, jadi harus dipilih dengan sengaja
            getRootPane().setDefaultButton(null);
            modePanel.requestFocusInWindow();
        }
    }

    private void showTime(GameMode mode) {
        chosen = chosen.withMode(mode);
        timePanel.showSettings(chosen);
        showScene(TIME, timePanel);
        getRootPane().setDefaultButton(timePanel.getTimedButton()); // ketik angkanya, lalu Enter
        timePanel.focusInput();
    }

    private void startTimed() {
        if (timePanel.checkTime()) {
            startGame(chosen.withTimeLimit(timePanel.getSeconds()));
        }
    }

    private void showScores() {
        scorePanel.refresh();
        showScene(SCORES, scorePanel);
        getRootPane().setDefaultButton(scorePanel.getBackButton());
        scorePanel.getBackButton().requestFocusInWindow();
    }

    // Hanya layar yang terlihat yang perlu bergerak
    private void showScene(String card, ScenePanel panel) {
        stopScenes();
        cards.show(this, card);
        panel.startAnimation();
    }

    private void stopScenes() {
        menuPanel.stopAnimation();
        modePanel.stopAnimation();
        timePanel.stopAnimation();
        scorePanel.stopAnimation();
    }

    // Tombol "Peta Berikutnya" hanya tampil jika peta berikutnya ada, tetapi null tetap diperiksa
    private void startNext(GameSettings settings) {
        MapChoice next = MapList.getNext(settings.getMapPath());
        if (next != null) {
            startGame(settings.withMap(next.getPath()));
        }
    }

    // Dipakai oleh pilihan waktu, "Main Lagi", dan "Peta Berikutnya". Permainan baru = object baru, sehingga skor,
    // energi, inventory, dan posisi musuh pasti kembali ke awal tanpa perlu mengatur ulang atributnya satu per satu
    private void startGame(GameSettings settings) {
        closeGame();
        stopScenes();
        menuPanel.selectMap(settings.getMapPath()); // saat kembali ke menu, peta terakhir yang terpilih
        gameScreen = new GameScreen(settings, scoreBoard, e -> startNext(settings), e -> startGame(settings),
                e -> showMenu());
        add(gameScreen, GAME);
        cards.show(this, GAME);
        // Tanpa ini, Enter di tengah permainan tetap menekan tombol Mulai yang sedang tersembunyi
        getRootPane().setDefaultButton(null);
        gameScreen.start();
    }

    // Menghentikan permainan lama dan membuangnya. Setelah tidak ditunjuk siapa pun,
    // object-nya menjadi kandidat garbage collector (Tahap 06)
    private void closeGame() {
        if (gameScreen != null) {
            gameScreen.stop(); // sekaligus mencatat hasilnya jika permainan belum selesai
            remove(gameScreen);
            gameScreen = null;
        }
    }

    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari game?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            close();
            System.exit(0); // menghentikan program beserta semua thread-nya
        }
    }

    // Kesempatan terakhir sebelum program berakhir. Setelah ini, hasil yang belum masuk file hilang selamanya,
    // jadi selama penyimpanannya gagal, pemain ditanya apakah ingin mencoba lagi
    public void close() {
        closeGame();
        int answer = JOptionPane.YES_OPTION;
        while (!scoreBoard.save() && answer == JOptionPane.YES_OPTION) {
            answer = JOptionPane.showConfirmDialog(this, "Ada nilai yang BELUM tersimpan.\nTutup "
                    + scoreBoard.getPath() + " di Excel, lalu pilih Yes untuk mencoba lagi.",
                    "Papan nilai", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        }
    }
}
