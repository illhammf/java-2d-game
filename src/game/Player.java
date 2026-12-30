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

    // Nama item, dipakai sebagai KUNCI di inventory. Konstanta mencegah salah ketik seperti "koin".
    // Kunci untuk ramuan adalah label milik PotionType
    public static final String ITEM_COIN = "Koin";

    // ---- ATRIBUT (private: tidak bisa diubah langsung dari class lain) ----
    private String name = "Pemain";  // nilai bawaan jika nama tidak valid
    private int speed = 4;
    private double energy = 50.0;
    private boolean alive = true;
    private int score;               // nilai awal int = 0
    private final KeyHandler keys;   // tombol yang mengendalikan pemain ini
    private boolean walking;         // hanya untuk gambar: kaki digerakkan atau diam
    private int lookX;               // hanya untuk gambar: arah pandang, -1, 0, atau 1
    private int lookY = 1;
    private int immuneFrames;        // sisa frame kebal setelah terkena musuh, 0 = tidak kebal
    private int speedFrames;         // sisa frame Ramuan Kilat
    private int shieldFrames;        // sisa frame Ramuan Tameng
    private int attackTimer;         // hitung mundur satu serangan, 0 = siap menyerang lagi
    private int touchDamage = DEFAULT_DAMAGE; // energi yang hilang setiap tersentuh musuh

    // INVENTORY: MAP menyimpan pasangan KUNCI -> NILAI, misalnya "Koin" -> 5.
    // Map adalah interface, HashMap adalah isinya. Nilainya Integer, bukan int, karena
    // Collections hanya menyimpan object; Java mengubah int menjadi Integer secara otomatis.
    // Tidak ada getInventory(): Map ini tidak pernah diserahkan ke luar (ENKAPSULASI)
    private final Map<String, Integer> inventory = new HashMap<>();

    // ---- KONSTANTA ----
    private static final int MAX_SPEED = 8;
    private static final double MAX_ENERGY = 100.0;
    private static final int IMMUNE_TIME = GamePanel.FPS * 3 / 2; // 90 frame = sekitar 1,5 detik
    private static final int DEFAULT_DAMAGE = 10; // dipakai jika tingkat kesulitan tidak mengaturnya
    private static final double POTION_ENERGY = 30; // energi yang dipulihkan Ramuan Hati
    private static final int EFFECT_TIME = GamePanel.FPS * 6; // Ramuan Kilat dan Tameng bekerja 6 detik
    private static final int SPEED_BONUS = 2;
    private static final int ATTACK_TIME = 30;   // frame dari satu ayunan ke ayunan berikutnya
    private static final int ATTACK_ACTIVE = 12; // hanya 12 frame pertama yang bisa mengenai musuh
    private static final int ATTACK_REACH = 34;  // jarak pusat serangan dari badan pemain, dalam piksel
    private static final int ATTACK_SIZE = 60;   // lebar dan tinggi kotak serangan
    private static final int BLINK_FRAMES = 10; // tampil 10 frame, hilang 10 frame, berulang
    private static final Color SKIN = new Color(241, 194, 160);
    private static final Color SHIRT = new Color(46, 88, 220);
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
        for (PotionType type : PotionType.values()) { // values() = semua pilihan di dalam enum
            inventory.put(type.getLabel(), 0);
        }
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

    // Damage 0 atau negatif membuat musuh tidak berbahaya atau malah menyembuhkan, jadi ditolak
    public void setTouchDamage(int damage) {
        if (damage > 0) {
            touchDamage = damage;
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
            addEffect(new FloatingText("+" + coin.getValue(), coin.getX(), coin.getY(), Theme.COIN));
            addEffect(new Sparkle(coin.getX(), coin.getY(), Theme.COIN));
            addItem(ITEM_COIN); // jumlah koin hanya dicatat di inventory, tidak ada data ganda
            SoundPlayer.play(Sound.COIN);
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

    // Ramuan tidak bisa dipakai jika pemain sudah kalah, ramuannya habis, atau tidak ada gunanya sekarang.
    // Dipakai oleh usePotion DAN warna angka di HUD, supaya aturannya hanya ditulis sekali
    public boolean canUsePotion(PotionType type) {
        if (!alive || getItemCount(type.getLabel()) == 0) {
            return false;
        }
        return switch (type) {
            case HEAL -> energy < MAX_ENERGY;
            case SPEED -> speedFrames == 0; // khasiat yang sama tidak bisa ditumpuk
            case SHIELD -> shieldFrames == 0;
        };
    }

    // Memakai satu ramuan. Mengembalikan false, dan ramuannya TIDAK berkurang, jika tidak ada gunanya
    public boolean usePotion(PotionType type) {
        if (!canUsePotion(type)) {
            return false;
        }
        String item = type.getLabel();
        inventory.put(item, getItemCount(item) - 1); // put pada kunci yang sudah ada = mengganti nilainya
        String message = switch (type) {
            case HEAL -> {
                addEnergy(POTION_ENERGY);
                yield "Segar!"; // YIELD: nilai yang dihasilkan cabang ini jika isinya lebih dari satu baris
            }
            case SPEED -> {
                speedFrames = EFFECT_TIME;
                yield "Ngebut!";
            }
            case SHIELD -> {
                shieldFrames = EFFECT_TIME;
                yield "Kebal!";
            }
        };
        addEffect(new FloatingText(message, getX(), getY(), type.getColor()));
        addEffect(new Sparkle(getX(), getY(), type.getColor()));
        SoundPlayer.play(Sound.POTION);
        return true;
    }

    // OVERLOADING: dua method bernama takeDamage, dibedakan oleh parameternya.
    // Pilihannya sudah pasti saat KOMPILASI, berbeda dengan overriding yang dipilih saat program berjalan
    public void takeDamage() {
        takeDamage(touchDamage); // memanggil versi di bawah, supaya aturan kebal ditulis sekali saja
    }

    // Terkena musuh. Selama kebal, sentuhan diabaikan: tanpa jeda ini energi berkurang
    // di SETIAP frame (60 kali per detik) dan habis seketika
    public void takeDamage(int amount) {
        if (!alive || immuneFrames > 0 || shieldFrames > 0) {
            return;
        }
        addEnergy(-amount);
        addEffect(new FloatingText("Aduh!", getX(), getY(), Theme.ERROR));
        SoundPlayer.play(Sound.HURT);
        if (alive) {
            immuneFrames = IMMUNE_TIME;
        }
    }

    // ---- MENYERANG ----
    // Kotak yang terkena ayunan pedang, berada di depan arah pandang pemain.
    // Saat tidak menyerang, hasilnya kotak berukuran 0 x 0. Kotak seperti itu tidak pernah bersentuhan
    // dengan apa pun, jadi pemanggil tidak perlu memeriksa null
    public Rectangle getAttackArea() {
        if (attackTimer <= ATTACK_TIME - ATTACK_ACTIVE) {
            return new Rectangle();
        }
        Rectangle body = getHitbox();
        int centerX = (int) body.getCenterX() + lookX * ATTACK_REACH;
        int centerY = (int) body.getCenterY() + lookY * ATTACK_REACH;
        return new Rectangle(centerX - ATTACK_SIZE / 2, centerY - ATTACK_SIZE / 2, ATTACK_SIZE, ATTACK_SIZE);
    }

    // Semua penghitung mundur berkurang satu setiap frame, dan berhenti di 0
    private void countDown() {
        immuneFrames = Math.max(0, immuneFrames - 1);
        speedFrames = Math.max(0, speedFrames - 1);
        shieldFrames = Math.max(0, shieldFrames - 1);
        attackTimer = Math.max(0, attackTimer - 1);
    }

    // ---- PERILAKU ----
    // OVERRIDING update milik Entity: pemain bergerak mengikuti tombol
    @Override
    public void update(TileMap map) {
        if (!alive) {
            return; // energi habis: tombol tidak lagi berpengaruh
        }
        countDown();
        PotionType potion = keys.takePotionRequest();
        if (potion != null) {
            usePotion(potion);
        }
        // attackTimer diperiksa LEBIH DULU: tekanan saat pedang belum siap tetap tersimpan sampai ayunan berikutnya
        if (attackTimer == 0 && keys.takeAttackRequest()) {
            attackTimer = ATTACK_TIME;
            SoundPlayer.play(Sound.SWORD);
        }

        int step = speed;
        if (speedFrames > 0) {
            step += SPEED_BONUS;
        }
        int dx = 0;
        int dy = 0;

        if (keys.up) {
            dy = -step;
        } else if (keys.down) {
            dy = step;
        }

        if (keys.left) {
            dx = -step;
        } else if (keys.right) {
            dx = step;
        }

        walking = dx != 0 || dy != 0;
        if (walking) { // saat berhenti, arah pandang terakhir dipertahankan
            lookX = Integer.signum(dx);
            lookY = Integer.signum(dy);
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
        drawShadow(g2, 32);
        if (speedFrames > 0) { // cincin di kaki yang membesar berulang kali
            int ring = speedFrames % 20;
            g2.setColor(PotionType.SPEED.getColor());
            g2.drawOval(getX() + 14 - ring / 2, getY() + 38 - ring / 4, 20 + ring, 8 + ring / 2);
        }
        int x = getX();
        int y = getY();

        // Melangkah: setiap 7 frame kaki kiri dan kanan bergantian terangkat, badan ikut naik 2 piksel.
        // Diam: badan naik turun 1 piksel, seperti bernapas
        int leftLift = 0;
        int rightLift = 0;
        if (walking) {
            if (getFrame() / 7 % 2 == 0) {
                leftLift = 5;
            } else {
                rightLift = 5;
            }
            y -= getFrame() / 7 % 2 * 2;
        } else {
            y += (int) Math.round(wave(80));
        }

        g2.setColor(new Color(45, 40, 60));
        g2.fillRoundRect(x + 12, getY() + 39 - leftLift, 10, 8, 5, 5);  // kaki kiri
        g2.fillRoundRect(x + 26, getY() + 39 - rightLift, 10, 8, 5, 5); // kaki kanan

        g2.setColor(SKIN);
        g2.fillOval(x + 1, y + 30 - rightLift, 9, 9);  // tangan berayun berlawanan dengan kaki
        g2.fillOval(x + 38, y + 30 - leftLift, 9, 9);
        g2.setColor(SHIRT);
        g2.fillRoundRect(x + 4, y + 23, 40, 13, 12, 12); // lengan baju
        g2.fillRoundRect(x + 9, y + 23, 30, 18, 10, 10); // badan
        g2.setColor(Theme.COIN);
        g2.fillOval(x + 22, y + 30, 4, 4);               // kancing

        g2.setColor(SKIN);
        g2.fillRoundRect(x + 8, y + 2, 32, 24, 16, 16);  // kepala
        if (lookY < 0) {
            g2.setColor(new Color(95, 62, 42));          // menghadap atas: yang terlihat hanya rambut
            g2.fillRoundRect(x + 8, y + 6, 32, 16, 12, 12);
        } else {
            drawFace(g2, x + lookX * 4, y);
        }
        g2.setColor(SHIRT);
        g2.fillRoundRect(x + 7, y - 2, 34, 11, 10, 10);  // topi
        g2.setColor(new Color(32, 64, 170));
        g2.fillRoundRect(x + 13 + lookX * 8, y + 6, 22, 4, 4, 4); // lidah topi mengikuti arah pandang

        drawSword(g2);
        // Gelembung tameng. Pada detik terakhir ia berkedip sebagai peringatan
        if (shieldFrames > GamePanel.FPS || shieldFrames / 6 % 2 == 1) {
            g2.setColor(new Color(255, 205, 90, 70));
            g2.fillOval(getX() - 6, getY() - 8, 60, 62);
            g2.setColor(PotionType.SHIELD.getColor());
            g2.drawOval(getX() - 6, getY() - 8, 60, 62);
        }

        if (SHOW_HITBOX) {
            Rectangle h = getHitbox();
            Rectangle a = getAttackArea();
            g2.setColor(Color.RED);
            g2.drawRect(h.x, h.y, h.width, h.height);
            g2.drawRect(a.x, a.y, a.width, a.height);
        }
    }

    // Pedang hanya terlihat selama ayunannya aktif. rotate memutar kertas gambar, bukan pedangnya:
    // bilahnya selalu digambar mengarah ke kanan, lalu kertasnya diputar ke arah pandang
    private void drawSword(Graphics2D g2) {
        int elapsed = ATTACK_TIME - attackTimer; // sudah berapa frame sejak ayunan dimulai
        if (attackTimer == 0 || elapsed >= ATTACK_ACTIVE) {
            return;
        }
        double swing = Math.toRadians(-70 + 140.0 * elapsed / ATTACK_ACTIVE); // dari -70 sampai 70 derajat
        Graphics2D local = (Graphics2D) g2.create();
        local.translate(getX() + 24, getY() + 28);
        local.rotate(Math.atan2(lookY, lookX)); // atan2 mengubah arah (x, y) menjadi sudut
        local.setColor(new Color(255, 255, 255, 70));
        local.fillArc(-52, -52, 104, 104, 70, -(int) (140.0 * elapsed / ATTACK_ACTIVE)); // jejak ayunan
        local.rotate(swing);
        local.setColor(new Color(110, 75, 45));
        local.fillRoundRect(12, -3, 10, 6, 3, 3);  // gagang
        local.setColor(new Color(225, 232, 240));
        local.fillRoundRect(21, -4, 32, 8, 8, 8);  // bilah
        local.dispose();
    }

    private void drawFace(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(240, 150, 140));
        g2.fillOval(x + 12, y + 18, 6, 4); // pipi
        g2.fillOval(x + 30, y + 18, 6, 4);
        g2.setColor(Color.BLACK);
        if (immuneFrames > 0) {
            g2.fillOval(x + 21, y + 19, 6, 6);           // mulut terbuka karena kaget
        } else {
            g2.drawArc(x + 20, y + 16, 8, 6, 180, 180);  // tersenyum
        }
        if (getFrame() % 170 >= 162) { // berkedip
            g2.fillRect(x + 15, y + 14, 6, 2);
            g2.fillRect(x + 27, y + 14, 6, 2);
        } else {
            g2.fillOval(x + 16, y + 11, 5, 7);
            g2.fillOval(x + 27, y + 11, 5, 7);
        }
    }
}