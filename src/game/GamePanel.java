package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

// GamePanel adalah kanvas game. "implements Runnable" = punya method run() untuk thread
public class GamePanel extends JPanel implements Runnable {

    static final int TILE_SIZE = 48;
    static final int COLUMNS = 16;
    static final int ROWS = 12;
    static final int WIDTH_PX = TILE_SIZE * COLUMNS;  // 768
    static final int HEIGHT_PX = TILE_SIZE * ROWS;    // 576
    static final int FPS = 60;

    private final Player player;
    private final TileMap tileMap = new TileMap();
    private final KeyHandler keys = new KeyHandler();
    private Thread gameThread;

    // ARRAY of object: satu variabel menyimpan banyak koin. Argumen = (kolom, baris)
    private final Coin[] coins = {
        new Coin(3, 1), new Coin(9, 2), new Coin(13, 1), new Coin(2, 6),
        new Coin(12, 6), new Coin(5, 9), new Coin(9, 9), new Coin(13, 10)
    };

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
        setBackground(new Color(99, 155, 86));
        setFocusable(true);
        addKeyListener(keys);

        int startX = (WIDTH_PX - TILE_SIZE) / 2;
        int startY = (HEIGHT_PX - TILE_SIZE) / 2;
        player = new Player("Ilham Firmansyah", startX, startY, TILE_SIZE);
    }

    public void startGame() {
        if (gameThread == null) {
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    @Override
    public void run() {
        while (gameThread != null) {
            player.update(keys, tileMap);
            checkCoins();   // periksa apakah pemain menyentuh koin
            repaint();

            try {
                Thread.sleep(1000 / FPS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    // for-each: "untuk setiap coin di dalam array coins"
    private void checkCoins() {
        for (Coin coin : coins) {
            if (!coin.isCollected() && coin.getBounds().intersects(player.getHitbox())) {
                player.collect(coin);
            }
        }
    }

    // menghitung koin yang sudah diambil
    private int countCollected() {
        int total = 0;
        for (Coin coin : coins) {
            if (coin.isCollected()) {
                total++;
            }
        }
        return total;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        tileMap.draw(g2, TILE_SIZE);
        for (Coin coin : coins) {
            coin.draw(g2);
        }
        player.draw(g2);
        drawHud(g2);
    }

    // HUD = informasi di layar. Data dibaca lewat GETTER, bukan akses atribut langsung
    private void drawHud(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(8, 6, 280, 78);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g2.drawString("Nama   : " + player.getName(), 16, 22);
        g2.drawString("Skor   : " + player.getScore(), 16, 40);
        g2.drawString("Energi : " + player.getEnergy(), 16, 58);
        g2.drawString("Koin   : " + countCollected() + " / " + coins.length, 16, 76);

        if (countCollected() == coins.length) { // semua koin terkumpul
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
            g2.setColor(Color.BLACK);
            g2.drawString("Semua koin terkumpul!", 192, 122); // bayangan teks
            g2.setColor(new Color(255, 215, 60));
            g2.drawString("Semua koin terkumpul!", 190, 120); // teks utama
        }
    }
}