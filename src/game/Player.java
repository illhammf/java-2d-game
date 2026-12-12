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

    public Player(String name, int x, int y, int size) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.size = size;
    }

    // dipanggil sekitar 60 kali per detik oleh game loop
    public void update(KeyHandler keys) {
        // IF - ELSE IF: hanya satu arah per sumbu yang dijalankan
        if (keys.up) {
            y = y - speed;        // ke atas berarti y berkurang
        } else if (keys.down) {
            y += speed;           // += cara singkat dari y = y + speed
        }

        if (keys.left) {
            x -= speed;
        } else if (keys.right) {
            x += speed;
        }

        // batasi agar pemain tidak keluar layar
        if (x < 0) {
            x = 0;
        }
        if (x > GamePanel.WIDTH_PX - size) {
            x = GamePanel.WIDTH_PX - size;
        }
        if (y < 0) {
            y = 0;
        }
        if (y > GamePanel.HEIGHT_PX - size) {
            y = GamePanel.HEIGHT_PX - size;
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
    }
}