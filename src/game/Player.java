package game;

import java.awt.Color;
import java.awt.Graphics2D;

// Player menjelaskan data dan perilaku pemain
public class Player {

    // TIPE DATA menentukan jenis nilai yang boleh disimpan
    String name;           // teks
    int x;                 // bilangan bulat: posisi horizontal
    int y;                 // bilangan bulat: posisi vertikal
    int size;              // ukuran karakter (piksel)
    int speed = 4;         // jarak gerak per langkah (piksel)
    double energy = 100.0; // bilangan desimal
    boolean alive = true;  // hanya true atau false

    // HITBOX: kotak tak terlihat untuk mendeteksi tabrakan.
    // Dibuat lebih kecil dari gambar dan hanya di bagian kaki (tampak atas).
    static final int HIT_X = 8;   // jarak dari sisi kiri karakter
    static final int HIT_Y = 24;  // jarak dari atas karakter
    static final int HIT_W = 32;  // lebar hitbox
    static final int HIT_H = 24;  // tinggi hitbox
    static final boolean SHOW_HITBOX = true; // ubah ke false untuk menyembunyikan

    public Player(String name, int x, int y, int size) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.size = size;
    }

    // dipanggil sekitar 60 kali per detik oleh game loop
    // PARAMETER: keys (tombol yang ditekan) dan map (peta untuk memeriksa tabrakan)
    public void update(KeyHandler keys, TileMap map) {
        int dx = 0; // perubahan posisi horizontal pada langkah ini
        int dy = 0; // perubahan posisi vertikal pada langkah ini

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

        move(dx, dy, map); // memanggil method lain dengan 3 argumen
    }

    // Menggeser pemain hanya jika tujuannya tidak terhalang.
    // Sumbu X dan Y diperiksa TERPISAH agar pemain bisa menyusur dinding.
    private void move(int dx, int dy, TileMap map) {
        if (!map.isBlocked(x + dx + HIT_X, y + HIT_Y, HIT_W, HIT_H)) {
            x += dx; // tujuan aman, geser
        }
        if (!map.isBlocked(x + HIT_X, y + dy + HIT_Y, HIT_W, HIT_H)) {
            y += dy;
        }
    }

    // METHOD yang mengembalikan nilai (return type: int)
    public int getColumn() {
        return x / size; // pembagian int: angka di belakang koma dibuang
    }

    public int getRow() {
        return y / size;
    }

    // METHOD void: melakukan sesuatu tanpa mengembalikan nilai
    public void draw(Graphics2D g2) {
        int u = size / 12; // 1 "piksel karakter" = 48 / 12 = 4 piksel layar

        g2.setColor(new Color(241, 194, 160));            // warna kulit
        g2.fillRect(x + 2 * u, y, 8 * u, 6 * u);          // kepala

        g2.setColor(new Color(46, 88, 220));              // warna biru
        g2.fillRect(x + 2 * u, y, 8 * u, 2 * u);          // rambut
        g2.fillRect(x, y + 6 * u, 12 * u, 4 * u);         // badan

        g2.setColor(Color.BLACK);
        g2.fillRect(x + 4 * u, y + 3 * u, u, u);          // mata kiri
        g2.fillRect(x + 7 * u, y + 3 * u, u, u);          // mata kanan
        g2.fillRect(x + 2 * u, y + 10 * u, 3 * u, 2 * u); // kaki kiri
        g2.fillRect(x + 7 * u, y + 10 * u, 3 * u, 2 * u); // kaki kanan

        if (SHOW_HITBOX) { // gambar hitbox sebagai garis merah
            g2.setColor(Color.RED);
            g2.drawRect(x + HIT_X, y + HIT_Y, HIT_W, HIT_H);
        }
    }
}