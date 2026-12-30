package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map;

// Player menjelaskan data dan perilaku pemain.
// ENKAPSULASI: atribut dibuat PRIVATE, akses lewat method (getter/setter)
// EXTENDS: posisi, ukuran, hitbox, dan tryMove diwarisi dari Entity
public class Player extends Entity {

    // Nama item, dipakai sebagai KUNCI di inventory. Konstanta mencegah salah ketik seperti "koin"
    public static final String ITEM_COIN = "Koin";
    public static final String ITEM_POTION = "Ramuan";

    // ---- ATRIBUT (private: tidak bisa diubah langsung dari class lain) ----
    private String name = "Pemain";  // nilai bawaan jika nama tidak valid
    private int speed = 4;
    private double energy = 50.0;
    private boolean alive = true;
    private int score;               // nilai awal int = 0
    private final KeyHandler keys;   // tombol yang mengendalikan pemain ini
    private int immuneFrames;        // sisa frame kebal setelah terkena musuh, 0 = tidak kebal

    // INVENTORY: MAP menyimpan pasangan KUNCI -> NILAI, misalnya "Koin" -> 5.
    // Map adalah interface, HashMap adalah isinya. Nilainya Integer, bukan int, karena
    // Collections hanya menyimpan object; Java mengubah int menjadi Integer secara otomatis.
    // Tidak ada getInventory(): Map ini tidak pernah diserahkan ke luar (ENKAPSULASI)
    private final Map<String, Integer> inventory = new HashMap<>();

    // ---- KONSTANTA ----
    private static final int MAX_SPEED = 8;
    private static final double MAX_ENERGY = 100.0;
    private static final int IMMUNE_TIME = GamePanel.FPS * 3 / 2; // 90 frame = sekitar 1,5 detik
    private static final int DEFAULT_DAMAGE = 10; // energi yang berkurang pada takeDamage()
    private static final double POTION_ENERGY = 30; // energi yang dipulihkan satu ramuan
    private static final int BLINK_FRAMES = 10; // tampil 10 frame, hilang 10 frame, berulang
    private static final int HIT_X = 8;
    private static final int HIT_Y = 24;
    private static final int HIT_W = 32;
    private static final int HIT_H = 24;
    private static final boolean SHOW_HITBOX = false; // ubah ke true untuk melihat hitbox

    // OVERLOADING constructor: versi tanpa keyboard, misalnya untuk MemoryDemo.
    // KeyHandler baru tidak terhubung ke jendela mana pun, jadi pemainnya diam
    public Player(String name, int x, int y, int size) {
        this(name, x, y, size, new KeyHandler());
    }

    // KeyHandler diterima di sini, bukan di update, supaya parameter update SAMA untuk semua Entity
    public Player(String name, int x, int y, int size, KeyHandler keys) {
        // bagian Entity diisi lebih dulu lewat super(...), baru bagian khusus Player
        super(x, y, size, HIT_X, HIT_Y, HIT_W, HIT_H);
        setName(name); // memakai setter agar validasi ikut berlaku
        this.keys = keys;
        inventory.put(ITEM_COIN, 0);
        inventory.put(ITEM_POTION, 0);
    }

    // ---- GETTER: membaca nilai (getX, getY, getSize diwarisi dari Entity) ----
    public String getName() { return name; }
    public int getSpeed() { return speed; }
    public double getEnergy() { return energy; }
    public boolean isAlive() { return alive; }
    public int getScore() { return score; }

    // ---- SETTER dengan VALIDASI: menjaga data tetap masuk akal ----
    public void setName(String name) {
        if (name != null && !name.isBlank()) { // tolak null dan teks kosong
            this.name = name.trim();
        }
    }

    // Validasi gaya 1: nilai tidak valid DITOLAK (nilai lama dipertahankan)
    public void setSpeed(int speed) {
        if (speed >= 1 && speed <= MAX_SPEED) {
            this.speed = speed;
        }
    }

    // Validasi gaya 2: nilai di luar batas DIPOTONG ke batas terdekat
    public void setEnergy(double energy) {
        if (energy < 0) {
            this.energy = 0;
        } else if (energy > MAX_ENERGY) {
            this.energy = MAX_ENERGY;
        } else {
            this.energy = energy;
        }

        if (this.energy == 0) {
            alive = false; // diperiksa di sini supaya energi 0 selalu berarti kalah
        }
    }

    // Tidak ada setScore: skor hanya boleh BERTAMBAH lewat method ini
    public void addScore(int points) {
        if (points > 0) {
            score += points;
        }
    }

    public void addEnergy(double amount) {
        setEnergy(energy + amount); // memakai setter, jadi batas 0..100 tetap dijaga
    }

    // Mengambil koin: logika "apa yang terjadi" ada di dalam Player
    public void collect(Coin coin) {
        if (!coin.isCollected()) {
            coin.collect();
            addScore(coin.getValue());
            addEnergy(10);
            addItem(ITEM_COIN); // jumlah koin hanya dicatat di inventory, tidak ada data ganda
        }
    }

    // ---- INVENTORY ----
    // merge: jika kunci belum ada, simpan 1; jika sudah ada, jumlahkan nilai lama dengan 1
    public void addItem(String item) {
        inventory.merge(item, 1, Integer::sum);
    }

    // getOrDefault: mengembalikan 0 jika kunci tidak ada, sehingga pemanggil tidak menerima null
    public int getItemCount(String item) {
        return inventory.getOrDefault(item, 0);
    }

    // Item tidak bisa dipakai jika pemain sudah kalah, item habis, energi penuh, atau item itu bukan ramuan.
    // Dipakai oleh useItem DAN petunjuk di HUD, supaya aturannya hanya ditulis sekali
    public boolean canUseItem(String item) {
        return alive && getItemCount(item) > 0
                && ITEM_POTION.equals(item) && energy < MAX_ENERGY; // equals, bukan == (Tahap 06)
    }

    // Memakai satu item. Mengembalikan false, dan itemnya TIDAK berkurang, jika tidak ada gunanya
    public boolean useItem(String item) {
        if (!canUseItem(item)) {
            return false;
        }
        inventory.put(item, getItemCount(item) - 1); // put pada kunci yang sudah ada = mengganti nilainya
        addEnergy(POTION_ENERGY);
        return true;
    }

    // OVERLOADING: dua method bernama takeDamage, dibedakan oleh parameternya.
    // Pilihannya sudah pasti saat KOMPILASI, berbeda dengan overriding yang dipilih saat program berjalan
    public void takeDamage() {
        takeDamage(DEFAULT_DAMAGE); // memanggil versi di bawah, supaya aturan kebal ditulis sekali saja
    }

    // Terkena musuh. Selama kebal, sentuhan diabaikan: tanpa jeda ini energi berkurang
    // di SETIAP frame (60 kali per detik) dan habis seketika
    public void takeDamage(int amount) {
        if (!alive || immuneFrames > 0) {
            return;
        }
        addEnergy(-amount);
        if (alive) {
            immuneFrames = IMMUNE_TIME;
        }
    }

    // ---- PERILAKU ----
    // OVERRIDING update milik Entity: pemain bergerak mengikuti tombol
    @Override
    public void update(TileMap map) {
        if (!alive) {
            return; // energi habis: tombol tidak lagi berpengaruh
        }
        if (immuneFrames > 0) {
            immuneFrames--; // hitung mundur satu setiap frame
        }
        if (keys.takePotionRequest()) {
            useItem(ITEM_POTION);
        }

        int dx = 0;
        int dy = 0;

        if (keys.up) {
            dy = -speed;
        } else if (keys.down) {
            dy = speed;
        }

        if (keys.left) {
            dx = -speed;
        } else if (keys.right) {
            dx = speed;
        }

        move(dx, dy, map);
    }

    // Sumbu X dan Y dicoba terpisah, supaya pemain bisa menyusur sisi pohon (Tahap 04)
    private void move(int dx, int dy, TileMap map) {
        tryMove(dx, 0, map); // tryMove diwarisi dari Entity
        tryMove(0, dy, map);
    }

    public int getColumn() {
        return getX() / getSize();
    }

    public int getRow() {
        return getY() / getSize();
    }

    @Override
    public void draw(Graphics2D g2) {
        // Berkedip selama kebal: hasil bagi genap = digambar, ganjil = dilewati
        if (immuneFrames / BLINK_FRAMES % 2 == 1) {
            return;
        }
        int x = getX();
        int y = getY();
        int u = getSize() / 12;

        g2.setColor(new Color(241, 194, 160));
        g2.fillRect(x + 2 * u, y, 8 * u, 6 * u);

        g2.setColor(new Color(46, 88, 220));
        g2.fillRect(x + 2 * u, y, 8 * u, 2 * u);
        g2.fillRect(x, y + 6 * u, 12 * u, 4 * u);

        g2.setColor(Color.BLACK);
        g2.fillRect(x + 4 * u, y + 3 * u, u, u);
        g2.fillRect(x + 7 * u, y + 3 * u, u, u);
        g2.fillRect(x + 2 * u, y + 10 * u, 3 * u, 2 * u);
        g2.fillRect(x + 7 * u, y + 10 * u, 3 * u, 2 * u);

        if (SHOW_HITBOX) {
            Rectangle h = getHitbox();
            g2.setColor(Color.RED);
            g2.drawRect(h.x, h.y, h.width, h.height);
        }
    }
}