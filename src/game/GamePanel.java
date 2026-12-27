package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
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

    // POLYMORPHISM: satu daftar bertipe class induk menampung semua object turunannya.
    //
    // Mengapa bukan ArrayList biasa? Daftar ini dipakai DUA thread: game loop menghapus entity,
    // sementara Swing membacanya untuk menggambar. ArrayList yang diubah saat sedang dibaca bisa melempar
    // ConcurrentModificationException secara acak. CopyOnWriteArrayList membuat salinan baru setiap kali
    // isinya berubah, sehingga pembaca selalu menyelesaikan daftar lama dengan aman.
    // Keduanya sama-sama List, jadi cara memakainya tidak berbeda
    private final List<Entity> entities = new CopyOnWriteArrayList<>();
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

        // URUTAN DAFTAR = URUTAN GAMBAR: yang digambar belakangan menutupi yang sebelumnya.
        // Karena itu urutannya koin, ramuan, musuh, lalu pemain PALING AKHIR.
        // add menaruh di posisi terakhir, jadi ukuran dan nomor kotak tidak perlu diurus lagi
        for (EntitySpawn spawn : data.getCoins()) {
            entities.add(new Coin(spawn.getCol(), spawn.getRow()));
        }
        for (EntitySpawn spawn : data.getPotions()) {
            entities.add(new Potion(spawn.getCol(), spawn.getRow()));
        }
        for (EntitySpawn spawn : data.getEnemies()) {
            entities.add(createEnemy(spawn));
        }
        entities.add(player);
        totalCoins = data.getCoins().size();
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
            removeEntities(); // keluarkan entity yang sudah selesai dari daftar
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
    // koin dan ramuan diam, musuh berpatroli, pengejar mengejar, pemain mengikuti tombol
    private void updateEntities() {
        for (Entity e : entities) {
            e.update(tileMap);
        }
    }

    // GamePanel hanya tahu "ada yang tersentuh". Akibatnya ditentukan oleh onTouch masing-masing
    private void checkTouches() {
        for (Entity e : entities) {
            // e != player: pemain tidak perlu diperiksa terhadap dirinya sendiri
            if (e != player && e.getHitbox().intersects(player.getHitbox())) {
                e.onTouch(player);
            }
        }
    }

    // Menghapus semua entity yang isRemoved()-nya true. Tidak ada lagi kotak null yang harus diperiksa
    // seperti di Tahap 06: entity benar-benar keluar dari daftar, dan daftarnya memendek.
    // Object-nya tidak lagi ditunjuk siapa pun, sehingga menjadi kandidat garbage collector
    private void removeEntities() {
        entities.removeIf(e -> e.isRemoved());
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
        for (Entity e : entities) {
            e.draw(g2);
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
        int active = totalCoins - player.getItemCount(Player.ITEM_COIN); // koin yang belum diambil

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(8, 6, 280, 114);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g2.drawString("Nama   : " + player.getName(), 16, 22);
        g2.drawString("Skor   : " + player.getScore(), 16, 40);
        g2.drawString("Energi : " + player.getEnergy(), 16, 58);

        // Item ditulis satu per satu supaya urutannya TETAP. Jika isi HashMap dicetak dengan loop,
        // urutannya tidak dijamin dan bisa berbeda dari urutan memasukkannya
        g2.drawString("Koin   : " + active + " aktif dari " + totalCoins, 16, 76);
        g2.drawString("Ramuan : " + player.getItemCount(Player.ITEM_POTION) + " (tekan SPASI)", 16, 94);

        g2.drawString("Memori : " + getUsedMemory() + " MB", 16, 112);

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