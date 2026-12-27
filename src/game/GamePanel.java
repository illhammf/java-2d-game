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

    // POLYMORPHISM: satu array bertipe class induk bisa menampung semua object turunannya.
    // Isinya REFERENCE ke object di heap; kotaknya menjadi null setelah koin diambil (Tahap 06)
    private final Entity[] entities;
    private int totalCoins; // bertambah setiap kali createCoin dipanggil

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
        setBackground(new Color(99, 155, 86));
        setFocusable(true);
        addKeyListener(keys);

        int startX = (WIDTH_PX - TILE_SIZE) / 2;
        int startY = (HEIGHT_PX - TILE_SIZE) / 2;
        player = new Player("Ilham Firmansyah", startX, startY, TILE_SIZE, keys);

        // URUTAN ARRAY = URUTAN GAMBAR: yang digambar belakangan menutupi yang sebelumnya.
        // Karena itu pemain ditaruh TERAKHIR, supaya selalu tampil paling atas
        entities = new Entity[] {
            // koin, argumen = (kolom, baris)
            createCoin(6, 1), createCoin(9, 2), createCoin(13, 1), createCoin(2, 6),
            createCoin(12, 6), createCoin(5, 9), createCoin(9, 9), createCoin(13, 10),
            // musuh, argumen = (kolom, baris, geser x per frame, geser y per frame)
            new Enemy(3, 3, 2, 0),    // horizontal, di antara dua pohon baris 3
            new Enemy(14, 1, 0, 2),   // vertikal, di sisi kanan peta
            new Enemy(13, 7, -2, 0),  // horizontal, mulai bergerak ke kiri
            new ChaserEnemy(1, 9, 0, -2, player), // vertikal di sisi kiri, mengejar bila pemain dekat
            player
        };
    }

    // Membuat koin sekaligus menghitungnya, sehingga total koin selalu cocok dengan isi array
    private Coin createCoin(int col, int row) {
        totalCoins++;
        return new Coin(col, row);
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
            updateEntities(); // semua entity bergerak
            checkTouches();   // akibat bersentuhan dengan pemain
            removeEntities(); // kosongkan kotak milik entity yang sudah selesai
            repaint();

            try {
                Thread.sleep(1000 / FPS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    // Tidak ada pemeriksaan jenis object di sini. Java yang memilih versi update yang tepat:
    // koin diam, musuh berpatroli, pengejar mengejar, pemain mengikuti tombol
    private void updateEntities() {
        for (Entity e : entities) {
            if (e != null) {
                e.update(tileMap);
            }
        }
    }

    // GamePanel hanya tahu "ada yang tersentuh". Akibatnya ditentukan oleh onTouch masing-masing
    private void checkTouches() {
        for (Entity e : entities) {
            // e != player: pemain tidak perlu diperiksa terhadap dirinya sendiri
            if (e != null && e != player && e.getHitbox().intersects(player.getHitbox())) {
                e.onTouch(player);
            }
        }
    }

    // Memakai for biasa, bukan for-each, karena kita butuh nomor kotak (i) untuk mengisinya dengan null.
    // Setelah itu tidak ada lagi yang menunjuk ke object-nya, sehingga menjadi kandidat
    // GARBAGE COLLECTOR. Ukuran array tetap; cara yang lebih praktis ada di Tahap 10
    private void removeEntities() {
        for (int i = 0; i < entities.length; i++) {
            if (entities[i] != null && entities[i].isRemoved()) {
                entities[i] = null; // aman dibaca dua kali: hanya thread game loop yang mengisi null
            }
        }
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
        for (int i = 0; i < entities.length; i++) {
            // Array ini dipakai oleh DUA thread: game loop (mengisi null) dan Swing (menggambar).
            // Jika ditulis "if (entities[i] != null) entities[i].draw(g2)", kotaknya bisa berubah
            // menjadi null tepat di antara dua pembacaan itu, lalu muncul NullPointerException.
            // Variabel lokal e membaca kotak SEKALI saja dan hanya milik thread ini (ada di stack)
            Entity e = entities[i];
            if (e != null) {
                e.draw(g2);
            }
        }
        drawHud(g2);
    }

    // HUD = informasi di layar. Data dibaca lewat GETTER, bukan akses atribut langsung
    private void drawHud(Graphics2D g2) {
        int active = totalCoins - player.getCoinsCollected(); // dihitung sekali supaya angka dan pesan selalu cocok

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(8, 6, 280, 96);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g2.drawString("Nama   : " + player.getName(), 16, 22);
        g2.drawString("Skor   : " + player.getScore(), 16, 40);
        g2.drawString("Energi : " + player.getEnergy(), 16, 58);
        g2.drawString("Koin   : " + active + " aktif dari " + totalCoins, 16, 76);
        g2.drawString("Memori : " + getUsedMemory() + " MB", 16, 94);

        if (!player.isAlive()) {
            drawMessage(g2, "Energi habis", new Color(255, 110, 110)); // sementara, sampai Tahap 11
        } else if (active == 0) { // tidak ada koin yang tersisa
            drawMessage(g2, "Semua koin terkumpul!", new Color(255, 215, 60));
        }
    }

    // Menulis pesan besar di tengah layar, dengan bayangan hitam di belakangnya
    private void drawMessage(Graphics2D g2, String text, Color color) {
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
        int x = (WIDTH_PX - g2.getFontMetrics().stringWidth(text)) / 2; // lebar teks dalam piksel
        g2.setColor(Color.BLACK);
        g2.drawString(text, x + 2, 152); // bayangan teks
        g2.setColor(color);
        g2.drawString(text, x, 150);     // teks utama
    }
}