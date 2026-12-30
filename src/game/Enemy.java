package game;

import java.awt.Color;
import java.awt.Graphics2D;

// Enemy: musuh yang berpatroli bolak-balik.
// Posisi, hitbox, dan cara bergeser sudah DIWARISI dari Entity.
// Class ini hanya menulis yang khusus milik musuh: arah, akibat sentuhan, dan gambarnya
public class Enemy extends Entity {

    // Hitbox 40 x 40, menyisakan 4 piksel di tiap sisi petak
    private static final int HIT_OFFSET = 4;
    private static final int HIT_SIZE = 40;
    private static final int HURT_TIME = 24;     // frame, lama musuh terdiam setelah terpukul
    private static final int DEFAULT_HEALTH = 2; // jumlah pukulan sampai kalah
    static final int RESPAWN_SECONDS = 15;       // musuh yang kalah muncul lagi setelah selama ini
    private static final int APPEAR_TIME = 90;   // frame terakhir dari waktu itu: sudah terlihat, belum berbahaya

    private int dx; // pergeseran per frame: negatif = kiri, positif = kanan
    private int dy; // pergeseran per frame: negatif = atas, positif = bawah
    private int lookX; // arah pandang mata: -1 = kiri, 0 = lurus, 1 = kanan
    private int lookY; // arah pandang mata: -1 = atas, 0 = lurus, 1 = bawah

    private final int maxHealth;
    private int health;     // sisa pukulan yang bisa ditahan, 0 = kalah
    private int hurtFrames; // sisa frame terdiam karena terpukul, 0 = normal
    private int respawnFrames; // sisa frame sampai muncul lagi, 0 = sedang hidup

    // Contoh: dx = 2, dy = 0 berarti patroli horizontal; dx = 0, dy = 2 berarti vertikal
    public Enemy(int col, int row, int dx, int dy) {
        this(col, row, dx, dy, DEFAULT_HEALTH);
    }

    // OVERLOADING constructor untuk turunan yang lebih lemah atau lebih kuat dari Enemy biasa
    protected Enemy(int col, int row, int dx, int dy, int health) {
        super(col * GamePanel.TILE_SIZE, row * GamePanel.TILE_SIZE, GamePanel.TILE_SIZE,
              HIT_OFFSET, HIT_OFFSET, HIT_SIZE, HIT_SIZE);
        this.dx = dx;
        this.dy = dy;
        this.maxHealth = health;
        this.health = health;
        lookAt(dx, dy);
    }

    // Mengarahkan mata. PROTECTED karena turunan seperti ChaserEnemy bergerak dengan caranya sendiri.
    // signum menghasilkan -1, 0, atau 1 sesuai tanda bilangan
    protected void lookAt(int directionX, int directionY) {
        lookX = Integer.signum(directionX);
        lookY = Integer.signum(directionY);
    }

    // OVERRIDING update milik Entity. Aturan "terpukul berarti terdiam" berlaku untuk SEMUA musuh, jadi ditulis
    // sekali di sini. Turunan menimpa move, bukan update, sehingga tidak bisa lupa memeriksanya.
    // Polanya sama dengan draw di bawah: kerangka di induk, isi di turunan (TEMPLATE METHOD)
    @Override
    public void update(TileMap map) {
        if (respawnFrames > 0) {
            respawnFrames--;
            if (respawnFrames == 0) {
                health = maxHealth; // hidup lagi dengan nyawa penuh
            }
            return;
        }
        if (hurtFrames > 0) {
            hurtFrames--;
            return;
        }
        move(map);
    }

    // Cara bergerak. Bawaan: maju terus; jika terhalang pohon, berbalik arah
    protected void move(TileMap map) {
        if (!tryMove(dx, dy, map)) { // tryMove diwarisi dari Entity
            dx = -dx; // tanda minus membalik arah: 2 menjadi -2, dan sebaliknya
            dy = -dy;
        }
        lookAt(dx, dy);
    }

    // OVERRIDING: musuh mengurangi energi pemain. Jeda kebal tetap diatur oleh Player
    @Override
    public void onTouch(Player player) {
        if (hurtFrames == 0 && respawnFrames == 0) { // yang baru terpukul atau belum muncul tidak berbahaya
            player.takeDamage(); // versi tanpa parameter = damage standar
        }
    }

    // OVERRIDING: terkena pedang. Satu ayunan menyentuh musuh selama beberapa frame, jadi hurtFrames
    // sekaligus menjaga supaya satu ayunan hanya dihitung satu pukulan (sama seperti jeda kebal pemain)
    @Override
    public void onHit() {
        if (hurtFrames > 0 || respawnFrames > 0) {
            return;
        }
        health--;
        hurtFrames = HURT_TIME;
        addEffect(new Sparkle(getX(), getY(), Theme.HEART));
        if (health == 0) {
            addEffect(new FloatingText("Kalah!", getX(), getY(), Theme.TEXT));
            SoundPlayer.play(Sound.DEFEAT);
            leaveMap(); // setelah efeknya dibuat, karena efek memakai posisi terakhir musuh
        } else {
            SoundPlayer.play(Sound.HIT);
        }
    }

    // Musuh yang kalah TIDAK dihapus dari daftar. Object yang sama hanya bersembunyi, kembali ke tempat awalnya,
    // lalu muncul lagi. PROTECTED, supaya turunan bisa ikut mengembalikan hitungannya sendiri ke awal
    protected void leaveMap() {
        respawnFrames = RESPAWN_SECONDS * GamePanel.FPS;
        hurtFrames = 0;
        returnToStart();
    }

    // Diwarisi semua jenis musuh, jadi semuanya tampil merah di minimap. Yang sedang bersembunyi tidak tampil
    @Override
    public Color getMapColor() {
        if (respawnFrames > 0) {
            return null;
        }
        return Theme.HEART;
    }

    // Urutan menggambar SAMA untuk semua musuh: bayangan, posisi, gepeng atau memanjang, lalu badan.
    // Turunan tidak menulis ulang draw, cukup menimpa bagian yang berbeda: getLift, getSquash, drawBody.
    // Pola ini disebut TEMPLATE METHOD: kerangkanya di induk, isinya di turunan
    @Override
    public void draw(Graphics2D g2) {
        if (respawnFrames > APPEAR_TIME) {
            return; // masih bersembunyi
        }
        drawShadow(g2, 34);
        Graphics2D local = (Graphics2D) g2.create(); // salinan, supaya pergeseran di sini tidak terbawa keluar
        double squash = getSquash();
        // translate memindahkan titik (0, 0) ke kaki musuh, scale mengubah ukuran dari titik itu.
        // Setelah translate kedua, drawBody cukup memakai koordinat 0 sampai 48 di dalam petaknya
        local.translate(getX() + 24, getY() + 44 - getLift());
        local.scale(1 + squash, 1 - squash);
        if (respawnFrames > 0) { // tumbuh dari tanah dan samar, sebagai peringatan supaya pemain sempat menjauh
            double grow = 1 - respawnFrames / (APPEAR_TIME + 1.0);
            local.scale(grow, grow);
            Theme.fade(local, 0.5f);
        }
        local.translate(-24, -44);
        if (hurtFrames / 4 % 2 == 0) { // berkedip saat terpukul
            drawBody(local);
        }
        local.dispose();
        if (health < maxHealth && respawnFrames == 0) {
            drawHealth(g2);
        }
    }

    // Batang kecil di atas kepala, hanya tampil setelah musuh pernah terpukul
    private void drawHealth(Graphics2D g2) {
        int width = 32;
        int x = getX() + (getSize() - width) / 2;
        int y = getY() - 8 - getLift();
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRect(x - 1, y - 1, width + 2, 6);
        g2.setColor(Theme.HEART);
        g2.fillRect(x, y, width * health / maxHealth, 4);
    }

    // Tinggi dari tanah dalam piksel. Hanya memengaruhi gambar, hitbox tetap di tanah
    protected int getLift() {
        return 0;
    }

    // Positif = gepeng, negatif = memanjang
    protected double getSquash() {
        return 0.05 * wave(40);
    }

    protected void drawBody(Graphics2D g2) {
        g2.setColor(new Color(120, 25, 40));
        g2.fillOval(4, 4, 40, 40);  // garis tepi
        g2.setColor(new Color(214, 62, 76));
        g2.fillOval(6, 6, 36, 36);  // badan
        g2.setColor(new Color(240, 125, 130));
        g2.fillOval(12, 9, 11, 6);  // kilap
        drawEyes(g2, 17);
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(17, 33, 14, 3, 3, 3); // mulut
    }

    // Mata berkedip sebentar setiap 150 frame. y = letak bagian atas mata
    protected void drawEyes(Graphics2D g2, int y) {
        if (getFrame() % 150 >= 142) {
            g2.setColor(Color.BLACK);
            g2.fillRect(13, y + 5, 9, 2);
            g2.fillRect(27, y + 5, 9, 2);
            return;
        }
        g2.setColor(Color.WHITE);
        g2.fillOval(12, y, 10, 11);  // mata kiri
        g2.fillOval(26, y, 10, 11);  // mata kanan
        g2.setColor(Color.BLACK);    // pupil bergeser ke arah pandang
        g2.fillOval(15 + lookX * 2, y + 3 + lookY * 2, 5, 5);
        g2.fillOval(29 + lookX * 2, y + 3 + lookY * 2, 5, 5);
    }
}
