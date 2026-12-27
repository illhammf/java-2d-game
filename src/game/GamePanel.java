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

    // ARRAY of object: isinya bukan object koin, melainkan REFERENCE (alamat) ke object di heap.
    // final hanya mengunci variabel coins; isi kotaknya tetap boleh diganti, misalnya menjadi null.
    // Argumen = (kolom, baris)
    private final Coin[] coins = {
        new Coin(6, 1), new Coin(9, 2), new Coin(13, 1), new Coin(2, 6),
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

    // Koin yang tersentuh diambil, lalu DIHAPUS dari array.
    // Memakai for biasa, bukan for-each, karena kita butuh nomor kotak (i) untuk mengisinya dengan null
    private void checkCoins() {
        for (int i = 0; i < coins.length; i++) {
            Coin c = coins[i]; // menyalin reference, bukan menyalin object
            if (c != null && c.getBounds().intersects(player.getHitbox())) {
                player.collect(c);
                // Tidak ada lagi yang menunjuk ke object Coin ini setelah method selesai,
                // sehingga object itu menjadi kandidat GARBAGE COLLECTOR (pembersih memori Java)
                coins[i] = null;
            }
        }
    }

    // Menghitung koin yang masih aktif, yaitu kotak array yang tidak null.
    // Ukuran array tidak pernah berubah: coins.length tetap 8 walaupun semua isinya null.
    // Karena itu setiap pembacaan harus memeriksa null. Cara yang lebih praktis ada di Tahap 10
    private int countActive() {
        int total = 0;
        for (int i = 0; i < coins.length; i++) {
            if (coins[i] != null) {
                total++;
            }
        }
        return total;
    }

    // Memori heap yang sedang terpakai, dalam MB (1 MB = 1024 * 1024 byte)
    private long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime(); // object yang mewakili program Java yang berjalan
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        tileMap.draw(g2, TILE_SIZE);
        for (int i = 0; i < coins.length; i++) {
            // Array ini dipakai oleh DUA thread: game loop (mengisi null) dan Swing (menggambar).
            // Jika ditulis "if (coins[i] != null) coins[i].draw(g2)", kotaknya bisa berubah menjadi
            // null tepat di antara dua pembacaan itu, lalu muncul NullPointerException.
            // Variabel lokal c membaca kotak SEKALI saja dan hanya milik thread ini (ada di stack)
            Coin c = coins[i];
            if (c != null) {
                c.draw(g2);
            }
        }
        player.draw(g2);
        drawHud(g2);
    }

    // HUD = informasi di layar. Data dibaca lewat GETTER, bukan akses atribut langsung
    private void drawHud(Graphics2D g2) {
        int active = countActive(); // dihitung sekali supaya angka dan pesan selalu cocok

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(8, 6, 280, 96);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g2.drawString("Nama   : " + player.getName(), 16, 22);
        g2.drawString("Skor   : " + player.getScore(), 16, 40);
        g2.drawString("Energi : " + player.getEnergy(), 16, 58);
        g2.drawString("Koin   : " + active + " aktif dari " + coins.length, 16, 76);
        g2.drawString("Memori : " + getUsedMemory() + " MB", 16, 94);

        if (active == 0) { // semua kotak sudah null, berarti semua koin terkumpul
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
            g2.setColor(Color.BLACK);
            g2.drawString("Semua koin terkumpul!", 192, 152); // bayangan teks
            g2.setColor(new Color(255, 215, 60));
            g2.drawString("Semua koin terkumpul!", 190, 150); // teks utama
        }
    }
}