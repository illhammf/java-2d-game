package game;

import java.awt.CardLayout;
import javax.swing.JPanel;

// ScreenManager: wadah semua layar dan satu-satunya yang boleh berpindah layar.
//
// CARDLAYOUT menumpuk beberapa panel seperti setumpuk kartu: hanya satu yang terlihat, dan setiap
// kartu punya nama. Semua kartu berukuran sama, jadi jendela tidak berubah ukuran saat berpindah
public class ScreenManager extends JPanel {

    private static final String MENU = "menu";
    private static final String GAME = "game";

    private final CardLayout cards = new CardLayout();
    private final MenuPanel menuPanel;
    private GameScreen gameScreen; // null = tidak ada permainan yang berjalan

    public ScreenManager(String initialMap) {
        setLayout(cards);
        menuPanel = new MenuPanel(initialMap);
        menuPanel.getStartButton().addActionListener(e -> startFromMenu());
        add(menuPanel, MENU);
    }

    // Dipanggil setelah panel ini terpasang di jendela, karena getRootPane() mencari jendelanya
    public void showMenu() {
        closeGame();
        cards.show(this, MENU);
        menuPanel.startAnimation();
        // DEFAULT BUTTON: tombol yang ditekan saat pemain menekan Enter
        getRootPane().setDefaultButton(menuPanel.getStartButton());
        menuPanel.getNameField().requestFocusInWindow(); // langsung bisa mengetik nama, Enter tetap = Mulai
    }

    private void startFromMenu() {
        if (menuPanel.checkName()) {
            startGame(menuPanel.getSettings());
        }
    }

    // Tombol "Peta Berikutnya" hanya tampil jika peta berikutnya ada, tetapi null tetap diperiksa
    private void startNext(GameSettings settings) {
        MapChoice next = MapList.getNext(settings.getMapPath());
        if (next != null) {
            startGame(settings.withMap(next.getPath()));
        }
    }

    // Dipakai oleh "Mulai", "Main Lagi", dan "Peta Berikutnya". Permainan baru = object baru, sehingga skor, energi, inventory,
    // dan posisi musuh pasti kembali ke awal tanpa perlu mengatur ulang atributnya satu per satu
    private void startGame(GameSettings settings) {
        closeGame();
        menuPanel.stopAnimation();     // menu tidak terlihat, jadi tidak perlu terus digambar
        menuPanel.selectMap(settings.getMapPath()); // saat kembali ke menu, peta terakhir yang terpilih
        gameScreen = new GameScreen(settings, e -> startNext(settings), e -> startGame(settings), e -> showMenu());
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
            gameScreen.stop();
            remove(gameScreen);
            gameScreen = null;
        }
    }
}
