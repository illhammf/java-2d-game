package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// Player menjelaskan data dan perilaku pemain.
// ENKAPSULASI: atribut dibuat PRIVATE, akses lewat method (getter/setter)
public class Player {

    // ---- ATRIBUT (private: tidak bisa diubah langsung dari class lain) ----
    private String name = "Pemain";  // nilai bawaan jika nama tidak valid
    private int x;
    private int y;
    private final int size;          // final: ukuran tidak berubah
    private int speed = 4;
    private double energy = 50.0;
    private boolean alive = true;
    private int score;               // nilai awal int = 0

    // ---- KONSTANTA ----
    private static final int MAX_SPEED = 8;
    private static final double MAX_ENERGY = 100.0;
    private static final int HIT_X = 8;
    private static final int HIT_Y = 24;
    private static final int HIT_W = 32;
    private static final int HIT_H = 24;
    private static final boolean SHOW_HITBOX = false; // ubah ke true untuk melihat hitbox

    public Player(String name, int x, int y, int size) {
        setName(name); // memakai setter agar validasi ikut berlaku
        this.x = x;
        this.y = y;
        this.size = size;
    }

    // ---- GETTER: membaca nilai ----
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getSize() { return size; }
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
        }
    }

    // Mengembalikan salinan kotak tabrakan, bukan menyerahkan atribut aslinya
    public Rectangle getHitbox() {
        return new Rectangle(x + HIT_X, y + HIT_Y, HIT_W, HIT_H);
    }

    // ---- PERILAKU ----
    public void update(KeyHandler keys, TileMap map) {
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

    private void move(int dx, int dy, TileMap map) {
        if (!map.isBlocked(x + dx + HIT_X, y + HIT_Y, HIT_W, HIT_H)) {
            x += dx;
        }
        if (!map.isBlocked(x + HIT_X, y + dy + HIT_Y, HIT_W, HIT_H)) {
            y += dy;
        }
    }

    public int getColumn() {
        return x / size;
    }

    public int getRow() {
        return y / size;
    }

    public void draw(Graphics2D g2) {
        int u = size / 12;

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