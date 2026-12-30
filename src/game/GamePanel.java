package game;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

// GamePanel adalah kanvas game: menjalankan game loop dan menggambar peta beserta entity.
// Teks dan tombol bukan lagi urusannya, melainkan HudPanel, OverlayPanel, dan GameScreen.
// "extends JPanel" = komponen kosong yang bisa kita gambari sendiri lewat paintComponent.
// "implements Runnable" = punya method run() untuk dijalankan oleh thread
public class GamePanel extends JPanel implements Runnable {

    static final int TILE_SIZE = 48;
    static final int COLUMNS = 16; // ukuran LAYAR dalam petak. Petanya boleh lebih besar (lihat TileMap)
    static final int ROWS = 12;
    static final int WIDTH_PX = TILE_SIZE * COLUMNS;  // 768
    static final int HEIGHT_PX = TILE_SIZE * ROWS;    // 576
    static final int FPS = 60;
    private static final int PATROL_SPEED = 2; // pergeseran musuh per frame

    private static final int MAX_SCORE = 100;       // nilai jika semua koin terkumpul
    private static final int COIN_DISTANCE = 3;     // jarak minimal koin dari titik awal pemain, dalam petak
    private static final int CHASER_DISTANCE = 10;  // pengejar tambahan tidak boleh muncul di dekat pemain

    private final Player player;
    private final TileMap tileMap;
    private final KeyHandler keys = new KeyHandler();
    private final Clock clock;           // sisa waktu
    private final ClockBadge clockBadge; // gambar waktunya
    private final Minimap minimap;
    private volatile Thread gameThread; // null = game loop tidak berjalan

    // Hanya game loop yang MENGUBAH state, thread lain hanya membacanya (volatile: selalu nilai terbaru).
    // Karena penulisnya satu, "jeda" dan "kalah" yang terjadi bersamaan tidak bisa saling menimpa
    private volatile GameState state = GameState.PLAYING;
    private volatile boolean resumeRequested; // tombol Lanjut diklik, menunggu diproses game loop
    private Runnable onStateChanged;          // dijalankan di EDT setiap kali state berubah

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

    public GamePanel(GameSettings settings) {
        super(new BorderLayout()); // overlay yang dipasang di CENTER akan menutupi seluruh kanvas
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
        setBackground(Theme.GRASS);
        setFocusable(true);   // JPanel biasanya tidak bisa menerima fokus, padahal keyboard membutuhkannya
        addKeyListener(keys); // keys diberi tahu setiap kali ada tombol ditekan atau dilepas

        Difficulty difficulty = settings.getDifficulty();
        MapData data = loadMap(settings.getMapPath());
        tileMap = new TileMap(data.getTiles());
        player = createPlayer(data.getPlayer(), settings.getPlayerName());
        player.setTouchDamage(difficulty.getDamage());

        // Tempat yang sudah dipakai ramuan dan musuh tidak ikut diacak
        List<EntitySpawn> used = new ArrayList<>(data.getPotions());
        used.addAll(data.getEnemies());
        Point start = new Point(data.getPlayer().getCol(), data.getPlayer().getRow());
        // Pohon ditanam SEBELUM mencari petak kosong, supaya koin tidak muncul di petak yang ada pohonnya
        TreePlanter.plant(tileMap, start, used, difficulty.getTreePercent());
        RandomTiles freeTiles = new RandomTiles(tileMap, start, used);

        // URUTAN DAFTAR = URUTAN GAMBAR: yang digambar belakangan menutupi yang sebelumnya.
        // Karena itu urutannya koin, ramuan, musuh, lalu pemain PALING AKHIR.
        // add menaruh di posisi terakhir, jadi ukuran dan nomor kotak tidak perlu diurus lagi
        totalCoins = addCoins(data.getCoins().size(), freeTiles);
        for (EntitySpawn spawn : data.getPotions()) {
            entities.add(createPotion(spawn));
        }
        for (EntitySpawn spawn : data.getEnemies()) {
            entities.add(createEnemy(spawn, difficulty));
        }
        addChasers(difficulty, freeTiles);
        entities.add(player);

        clock = new Clock(settings.getTimeLimit());
        clockBadge = new ClockBadge(clock);
        minimap = new Minimap(tileMap);
    }

    // Menaruh koin di petak acak. Mengembalikan jumlah koin yang benar-benar terpasang.
    //
    // MAX_SCORE dibagi rata ke semua koin, sehingga mengambil SEMUA koin selalu bernilai tepat 100.
    // Jika tidak habis dibagi, sisanya diberikan satu-satu. Contoh 8 koin: 100 / 8 = 12 sisa 4,
    // jadi empat koin pertama bernilai 13 dan empat lainnya 12
    private int addCoins(int count, RandomTiles freeTiles) {
        List<Point> places = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Point place = freeTiles.take(COIN_DISTANCE);
            if (place != null) { // null = petak kosongnya habis
                places.add(place);
            }
        }
        for (int i = 0; i < places.size(); i++) {
            int value = MAX_SCORE / places.size();
            if (i < MAX_SCORE % places.size()) {
                value++;
            }
            entities.add(new Coin(places.get(i).x, places.get(i).y, value));
        }
        return places.size();
    }

    // Pengejar tambahan sesuai tingkat kesulitan, di luar yang sudah tertulis di file peta
    private void addChasers(Difficulty difficulty, RandomTiles freeTiles) {
        for (int i = 0; i < difficulty.getExtraChasers(); i++) {
            Point place = freeTiles.take(CHASER_DISTANCE);
            if (place != null) {
                entities.add(createEnemy(new EntitySpawn(MapLoader.CHASER, place.x, place.y), difficulty));
            }
        }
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

    // P menandai petak pijakan. Pemain muncul setengah petak ke kiri-atas dari petak itu
    private Player createPlayer(EntitySpawn spawn, String name) {
        int startX = spawn.getCol() * TILE_SIZE;
        int startY = spawn.getRow() * TILE_SIZE - TILE_SIZE / 2;
        if (!tileMap.isSolid(spawn.getCol() - 1, spawn.getRow())) {
            startX -= TILE_SIZE / 2; // hanya jika petak kirinya bebas, supaya kaki tidak terjepit pohon
        }
        return new Player(name, startX, startY, TILE_SIZE, keys);
    }

    // File peta tidak menyimpan arah, jadi dipakai aturan: musuh mulai bergerak ke arah TENGAH peta.
    // Contoh: musuh horizontal di sisi kanan mulai ke kiri, musuh vertikal di atas mulai ke bawah
    private Enemy createEnemy(EntitySpawn spawn, Difficulty difficulty) {
        int col = spawn.getCol();
        int row = spawn.getRow();
        int dx = PATROL_SPEED;
        int dy = PATROL_SPEED;
        if (col >= tileMap.getColumns() / 2) {
            dx = -PATROL_SPEED;
        }
        if (row >= tileMap.getRows() / 2) {
            dy = -PATROL_SPEED;
        }

        return switch (spawn.getSymbol()) {
            case MapLoader.CHASER -> new ChaserEnemy(col, row, 0, dy, player, difficulty);
            case MapLoader.ENEMY_VERTICAL -> new Enemy(col, row, 0, dy);
            case MapLoader.SLIME -> new SlimeEnemy(col, row);
            case MapLoader.BAT -> new BatEnemy(col, row, dx, dy / 2);
            case MapLoader.GHOST -> new GhostEnemy(col, row, dx);
            default -> new Enemy(col, row, dx, 0); // simbol E; simbol lain sudah ditolak MapLoader
        };
    }

    private Potion createPotion(EntitySpawn spawn) {
        PotionType type = switch (spawn.getSymbol()) {
            case MapLoader.POTION_SPEED -> PotionType.SPEED;
            case MapLoader.POTION_SHIELD -> PotionType.SHIELD;
            default -> PotionType.HEAL; // simbol R
        };
        return new Potion(spawn.getCol(), spawn.getRow(), type);
    }

    // ---- GETTER untuk HUD, overlay, dan bilah status ----
    public Player getPlayer() { return player; }
    public int getTotalCoins() { return totalCoins; }
    public String getMapError() { return mapError; }
    public GameState getState() { return state; }
    public Clock getClock() { return clock; }

    public void setOnStateChanged(Runnable action) {
        onStateChanged = action;
    }

    public void startGame() {
        if (gameThread == null) {
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    // Menghentikan game loop dengan rapi: perulangan di run() selesai karena gameThread menjadi null,
    // dan interrupt membangunkannya jika sedang tidur, sehingga thread-nya langsung berakhir.
    // Thread.stop() TIDAK dipakai, karena mematikan thread secara paksa di tengah pekerjaannya
    public void stopGame() {
        Thread thread = gameThread;
        gameThread = null;
        if (thread != null) {
            thread.interrupt();
        }
    }

    // Dipanggil tombol Lanjut. Hanya menitipkan permintaan; yang mengubah state tetap game loop
    public void resumeGame() {
        resumeRequested = true;
    }

    @Override
    public void run() {
        while (gameThread != null) {
            updateGame();
            repaint(); // MEMINTA Swing menggambar ulang; paintComponent dipanggil belakangan oleh EDT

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

    // Satu frame. Selain PLAYING tidak ada entity yang diperbarui: musuh berhenti dan pemain tidak bergerak
    private void updateGame() {
        checkPause();
        if (state == GameState.PLAYING) {
            updateEntities(); // semua entity bergerak
            checkAttack();    // akibat ayunan pedang
            checkTouches();   // akibat bersentuhan dengan pemain
            addEffects();     // tulisan dan percikan yang baru muncul
            removeEntities(); // keluarkan entity yang sudah selesai dari daftar
            clock.nextFrame();
            clock.update(tileMap); // hanya dipanggil di sini, jadi waktunya otomatis berhenti saat dijeda
            checkResult();    // kalah, menang, atau waktu habis?
        } else {
            keys.takePotionRequest(); // dibuang, supaya tombol yang ditekan saat jeda tidak bekerja setelah lanjut
            keys.takeAttackRequest();
        }
    }

    // P atau ESC menjeda dan melanjutkan. Setelah permainan selesai, keduanya tidak berpengaruh
    private void checkPause() {
        boolean pausePressed = keys.takePauseRequest();
        boolean resumeClicked = resumeRequested;
        resumeRequested = false;

        if (state == GameState.PLAYING && pausePressed) {
            changeState(GameState.PAUSED);
        } else if (state == GameState.PAUSED && (pausePressed || resumeClicked)) {
            changeState(GameState.PLAYING);
        }
    }

    // Urutannya penting: koin terakhir yang diambil tepat di detik terakhir tetap dihitung menang
    private void checkResult() {
        if (!player.isAlive()) {
            changeState(GameState.GAME_OVER);
        } else if (player.getItemCount(Player.ITEM_COIN) == totalCoins) {
            changeState(GameState.WON);
        } else if (clock.isTimeUp()) {
            changeState(GameState.TIME_UP);
        }
    }

    // Method ini berjalan di thread game loop, padahal overlay adalah komponen Swing yang hanya boleh
    // disentuh dari EDT. invokeLater menitipkan pekerjaannya ke antrean EDT, lalu game loop langsung lanjut
    private void changeState(GameState newState) {
        state = newState;
        SoundPlayer.play(newState.getSound());
        if (onStateChanged != null) {
            SwingUtilities.invokeLater(onStateChanged);
        }
    }

    // Tidak ada pemeriksaan jenis object di sini. Java yang memilih versi update yang tepat:
    // koin dan ramuan diam, musuh berpatroli, pengejar mengejar, pemain mengikuti tombol
    private void updateEntities() {
        tileMap.nextFrame();
        for (Entity e : entities) {
            e.nextFrame();
            e.update(tileMap);
        }
    }

    // Sama seperti checkTouches: tidak ada pertanyaan "apakah ini musuh?". Semua yang terkena diberi tahu lewat
    // onHit. Koin dan ramuan memakai versi bawaan Entity, jadi tidak terjadi apa-apa
    private void checkAttack() {
        Rectangle area = player.getAttackArea();
        for (Entity e : entities) {
            if (e.getHitbox().intersects(area)) {
                e.onHit();
            }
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

    // Mengambil efek yang dititipkan setiap entity. Efek juga Entity, jadi cukup masuk ke daftar yang sama.
    // Menambah isi daftar di dalam for-each aman di sini, karena CopyOnWriteArrayList (Tahap 10)
    private void addEffects() {
        for (Entity e : entities) {
            entities.addAll(e.takeEffects());
        }
    }

    // Menghapus semua entity yang isRemoved()-nya true. Tidak ada lagi kotak null yang harus diperiksa
    // seperti di Tahap 06: entity benar-benar keluar dari daftar, dan daftarnya memendek.
    // Object-nya tidak lagi ditunjuk siapa pun, sehingga menjadi kandidat garbage collector
    private void removeEntities() {
        entities.removeIf(e -> e.isRemoved());
    }

    // CUSTOM PAINTING: Swing memanggil method ini setiap kali kanvas perlu digambar. Jangan memanggilnya
    // sendiri, cukup minta lewat repaint().
    // super.paintComponent mengisi latar dengan warna background. Tanpa itu, gambar frame lama tertinggal
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g; // object aslinya memang Graphics2D, yang kemampuannya lebih lengkap
        Theme.smooth(g2);

        // KAMERA: yang bergeser bukan pemain, melainkan seluruh dunia ke arah sebaliknya. Bayangkan melihat peta
        // besar lewat bingkai foto: saat bingkai digeser ke kanan, gambar di dalamnya tampak bergeser ke kiri.
        // Posisi semua entity tetap dihitung dari pojok peta, jadi tabrakan dan BFS tidak perlu diubah.
        // translate dikerjakan pada salinan, supaya overlay di atas kanvas tidak ikut bergeser
        //
        // Pada layar berskala, misalnya 125%, posisi kamera bisa jatuh di pecahan piksel (6 x 1,25 = 7,5). Gambar tanah
        // yang besar lalu harus dihitung ulang piksel demi piksel dan game tersendat, jadi posisinya dibulatkan dulu
        Graphics2D world = (Graphics2D) g2.create();
        double scale = g2.getTransform().getScaleX();
        world.translate(-Math.round(getCameraX() * scale) / scale, -Math.round(getCameraY() * scale) / scale);
        drawWorld(world);
        CoinArrow.draw(world, player, entities); // menempel pada pemain, jadi ikut bergeser bersama dunia
        world.dispose();
        drawInfo(g2);
    }

    // Informasi yang menempel di LAYAR: digambar tanpa kamera, di atas dunia
    private void drawInfo(Graphics2D g2) {
        Graphics2D layer = createLayer(g2, minimap.getArea());
        minimap.draw(layer, entities, player, new Rectangle(getCameraX(), getCameraY(), WIDTH_PX, HEIGHT_PX));
        layer.dispose();

        if (clock.hasLimit()) { // tanpa batas waktu, jamnya tidak ditampilkan
            layer = createLayer(g2, clockBadge.getArea());
            clockBadge.draw(layer);
            layer.dispose();
            clockBadge.drawCountdown(g2);
        }
    }

    // Lapisan gambar untuk satu kotak informasi. Jika pemain berada di bawah kotak itu, lapisannya dibuat
    // tembus pandang, supaya pemain dan musuh di dekatnya tetap terlihat
    private Graphics2D createLayer(Graphics2D g2, Rectangle area) {
        Graphics2D layer = (Graphics2D) g2.create();
        Rectangle nearPlayer = new Rectangle(player.getX() - getCameraX(), player.getY() - getCameraY(),
                TILE_SIZE, TILE_SIZE);
        nearPlayer.grow(TILE_SIZE / 2, TILE_SIZE / 2); // diperluas setengah petak ke semua sisi
        if (nearPlayer.intersects(area)) {
            Theme.fade(layer, 0.3f);
        }
        return layer;
    }

    // Menggambar seluruh dunia tanpa kamera. Dipakai juga oleh MapPreview di menu
    void drawWorld(Graphics2D g2) {
        tileMap.draw(g2, TILE_SIZE);
        for (Entity e : entities) {
            // Entity di luar layar dilewati. Diberi ruang satu petak, karena tulisan dan bayangan melebihi petaknya
            if (g2.hitClip(e.getX() - TILE_SIZE, e.getY() - TILE_SIZE, TILE_SIZE * 3, TILE_SIZE * 3)) {
                e.draw(g2);
            }
        }
    }

    // Ukuran seluruh peta dalam piksel
    int getMapWidth() { return tileMap.getColumns() * TILE_SIZE; }
    int getMapHeight() { return tileMap.getRows() * TILE_SIZE; }

    // Titik dunia yang tampil di pojok kiri atas layar. Pemain diusahakan di tengah
    int getCameraX() {
        return limitCamera(player.getX() + (TILE_SIZE - WIDTH_PX) / 2, getMapWidth() - WIDTH_PX);
    }

    int getCameraY() {
        return limitCamera(player.getY() + (TILE_SIZE - HEIGHT_PX) / 2, getMapHeight() - HEIGHT_PX);
    }

    // Kamera berhenti di tepi peta, sehingga bagian di luar peta tidak pernah terlihat
    private int limitCamera(int position, int max) {
        return Math.max(0, Math.min(max, position));
    }
}
