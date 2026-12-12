package game;

import java.awt.Color;
import java.awt.Graphics2D;

// CLASS = cetakan (blueprint). Player menjelaskan data dan perilaku pemain
public class Player {

    // ATRIBUT: data yang dimiliki setiap objek Player
    // (akan dibuat private di Tahap 05: Encapsulation)
    int x; // posisi horizontal, dihitung dari kiri
    int y; // posisi vertikal, dihitung dari atas

    // CONSTRUCTOR: mengisi posisi awal saat objek dibuat
    public Player(int x, int y) {
        this.x = x; // this.x = atribut objek, x = nilai dari parameter
        this.y = y;
    }

    // METHOD: perilaku objek, yaitu menggambar dirinya sendiri
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(241, 194, 160)); // warna kulit
        g2.fillRect(x + 8, y, 32, 24);         // kepala

        g2.setColor(new Color(46, 88, 220));   // warna biru
        g2.fillRect(x + 8, y, 32, 8);          // rambut
        g2.fillRect(x, y + 24, 48, 16);        // badan

        g2.setColor(Color.BLACK);
        g2.fillRect(x + 16, y + 12, 4, 4);     // mata kiri
        g2.fillRect(x + 28, y + 12, 4, 4);     // mata kanan

        g2.fillRect(x + 8, y + 40, 12, 8);     // kaki kiri
        g2.fillRect(x + 28, y + 40, 12, 8);    // kaki kanan
    }
}