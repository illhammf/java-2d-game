package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.IOException;
import javax.swing.JPanel;

// GamePanel adalah kanvas game. "implements Runnable" = punya method run() untuk thread
public class GamePanel extends JPanel implements Runnable {

    static final int TILE_SIZE = 48;
    static final int COLUMNS = 16;
    static final int ROWS = 12;
    static final int WIDTH_PX = TILE_SIZE * COLUMNS;  // 768
    static final int HEIGHT_PX = TILE_SIZE * ROWS;    // 576
    static final int FPS = 60;
    private static final int PATROL_SPEED = 2; // pergeseran musuh per frame

    private final Player player;
    private final TileMap tileMap;
    private final KeyHandler keys = new KeyHandler();
    private Thread gameThread;

    // POLYMORPHISM: satu array bertipe class induk bisa menampung semua object turunannya.
    // Isinya REFERENCE ke object di heap; kotaknya menjadi null setelah koin diambil (Tahap 06)
    private final Entity[] entities;
    private final int totalCoins;
    private String mapError; // null = peta berhasil dimuat

    public GamePanel(String mapPath) {
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
        setBackground(new Color(99, 155, 86));
        setFocusable(true);
        addKeyListener(keys);

        MapData data = loadMap(mapPath);
        tileMap = new TileMap(data.getTiles());
        player = createPlayer(data.getPlayer());

        // Ukuran array harus dihitung dari jumlah tiap jenis, ditambah 1 untuk pemain
        EntitySpawn[] coins = data.getCoins();
        EntitySpawn[] enemies = data.getEnemies();
        totalCoins = coins.length;
        entities = new Entity[coins.length + enemies.length + 1];

        // URUTAN ARRAY = URUTAN GAMBAR: yang digambar belakangan menutupi yang sebelumnya.
        // Karena itu urutannya koin, musuh, lalu pemain di elemen TERAKHIR
        int next = 0; // nomor kotak berikutnya, harus dinaikkan sendiri (lebih mudah di Tahap 10)
        for (EntitySpawn spawn : coins) {
            entities[next] = new Coin(spawn.getCol(), spawn.getRow());
            next++;
        }
        for (EntitySpawn spawn : enemies) {
            entities[next] = createEnemy(spawn);
            next++;
        }
        entities[next] = player;
    }

    // Memuat peta dari file. Jika gagal, game TETAP berjalan dengan peta cadangan.
    // TRY berisi kode yang mungkin gagal, CATCH berisi tindakan untuk tiap jenis kegagalan.
    // Begitu ada exception, sisa blok try dilewati dan Java mencari catch pertama yang cocok.
    //
    // Catch disusun dari yang KHUSUS ke yang UMUM. Kedua exception ini tidak saling mewarisi,
    // tetapi "catch (Exception e)" di urutan pertama akan menelan keduanya, dan compiler menolaknya
    private MapData loadMap(String path) {
        try {
            return MapLoader.load(path);
        } catch (MapFormatException e) {      // file ada, isinya salah
            mapError = e.getMessage();
        } catch (IOException e) {             // file tidak ada atau tidak bisa dibaca
            mapError = "File " + path + " tidak bisa dibaca";
        }

        // Hanya sampai di sini jika salah satu catch dijalankan.
        // System.err = jalur keluaran khusus pesan kesalahan
        System.err.println("Peta gagal dimuat: " + mapError + ". Memakai peta cadangan.");
        return MapLoader.loadFallback();
    }

    // P menandai petak pijakan. Pemain muncul setengah petak ke kiri-atas, sehingga pada map01
    // posisinya sama dengan tahap sebelumnya: (360, 264)
    private Player createPlayer(EntitySpawn spawn) {
        int startX = spawn.getCol() * TILE_SIZE;
        int startY = spawn.getRow() * TILE_SIZE - TILE_SIZE / 2;
        if (!tileMap.isSolid(spawn.getCol() - 1, spawn.getRow())) {
            startX -= TILE_SIZE / 2; // hanya jika petak kirinya bebas, supaya kaki tidak terjepit pohon
        }
        return new Player("Ilham Firmansyah", startX, startY, TILE_SIZE, keys);
    }

    // File peta tidak menyimpan arah, jadi dipakai aturan: musuh mulai bergerak ke arah TENGAH peta.
    // Contoh: musuh horizontal di sisi kanan mulai ke kiri, musuh vertikal di atas mulai ke bawah
    private Enemy createEnemy(EntitySpawn spawn) {
        int col = spawn.getCol();
        int row = spawn.getRow();
        int dx = PATROL_SPEED;
        int dy = PATROL_SPEED;
        if (col >= COLUMNS / 2) {
            dx = -PATROL_SPEED;
        }
        if (row >= ROWS / 2) {
            dy = -PATROL_SPEED;
        }

        return switch (spawn.getSymbol()) {
            case MapLoader.CHASER -> new ChaserEnemy(col, row, 0, dy, player);
            case MapLoader.ENEMY_VERTICAL -> new Enemy(col, row, 0, dy);
            default -> new Enemy(col, row, dx, 0); // simbol E; simbol lain sudah ditolak MapLoader
        };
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

            // Thread.sleep dideklarasikan "throws InterruptedException", sebuah CHECKED exception:
            // tidur bisa dihentikan lebih awal jika ada yang memanggil interrupt() pada thread ini.
            // Kita menangkapnya di sini karena run() milik Runnable tidak boleh menulis "throws"
            try {
                Thread.sleep(1000 / FPS);
            } catch (InterruptedException e) {
                return; // interrupt = permintaan berhenti: keluar dari run(), sehingga thread game selesai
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
        if (mapError != null) {
            drawMapError(g2);
        }
    }

    // Memberi tahu pemain di bagian bawah layar bahwa peta yang tampil adalah peta cadangan
    private void drawMapError(Graphics2D g2) {
        g2.setColor(new Color(110, 20, 20, 220));
        g2.fillRect(0, HEIGHT_PX - 44, WIDTH_PX, 44);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g2.drawString("Peta gagal dimuat: " + mapError + ".", 16, HEIGHT_PX - 26);
        g2.drawString("Memakai peta cadangan.", 16, HEIGHT_PX - 8);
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