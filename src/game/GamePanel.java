package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

// GamePanel adalah kanvas game. "implements Runnable" = punya method run() untuk thread
public class GamePanel extends JPanel implements Runnable {

    static final int TILE_SIZE = 48; // ukuran satu petak (piksel)
    static final int COLUMNS = 16;
    static final int ROWS = 12;
    static final int WIDTH_PX = TILE_SIZE * COLUMNS;  // 768
    static final int HEIGHT_PX = TILE_SIZE * ROWS;    // 576
    static final int FPS = 60;                        // target gambar per detik

    private final Player player;
    private final TileMap tileMap = new TileMap();
    private final KeyHandler keys = new KeyHandler();
    private Thread gameThread; // jalur eksekusi khusus untuk game loop

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
        setBackground(new Color(99, 155, 86));
        setFocusable(true);   // panel boleh menerima keyboard
        addKeyListener(keys); // daftarkan pembaca keyboard

        int startX = (WIDTH_PX - TILE_SIZE) / 2;
        int startY = (HEIGHT_PX - TILE_SIZE) / 2;
        player = new Player("Ilham Firmansyah", startX, startY, TILE_SIZE);
    }

    public void startGame() {
        if (gameThread == null) { // IF: cegah loop dibuat dua kali
            gameThread = new Thread(this);
            gameThread.start();   // start() akan memanggil run()
        }
    }

    // GAME LOOP: ubah data, gambar ulang, tunggu, lalu ulangi
    @Override
    public void run() {
        while (gameThread != null) {
            player.update(keys, tileMap); // 1. UPDATE posisi (tileMap dikirim sebagai argumen)
            repaint();           // 2. minta Swing menggambar ulang

            try {
                Thread.sleep(1000 / FPS); // 3. jeda sekitar 16 milidetik
            } catch (InterruptedException e) { // wajib ditangani (dibahas di Tahap 09)
                return; // keluar dari loop
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        tileMap.draw(g2, TILE_SIZE); // peta digambar dulu (lapisan bawah)
        player.draw(g2);             // pemain di atas peta

        g2.setColor(new Color(0, 0, 0, 150)); // hitam transparan agar teks terbaca
        g2.fillRect(8, 6, 280, 40);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g2.drawString("Nama   : " + player.name, 16, 22);
        g2.drawString("Posisi : " + player.x + ", " + player.y, 16, 40);
    }
}