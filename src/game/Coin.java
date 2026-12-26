package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// Coin: benda yang bisa dikumpulkan pemain.
// Semua atribut PRIVATE: dunia luar hanya boleh lewat method (ENKAPSULASI)
public class Coin {

    private final int col;      // final: posisi petak tidak berubah setelah dibuat
    private final int row;
    private final int value;    // nilai skor koin ini
    private boolean collected;  // false = belum diambil (nilai awal boolean)

    public Coin(int col, int row) {
        this.col = col;
        this.row = row;
        this.value = 10;
    }

    // GETTER: hanya membaca, tanpa setter karena nilainya tidak boleh diubah dari luar
    public int getValue() {
        return value;
    }

    // penamaan getter untuk boolean memakai awalan "is"
    public boolean isCollected() {
        return collected;
    }

    // satu-satunya cara mengubah status koin
    public void collect() {
        collected = true;
    }

    // kotak sentuh koin (lebih kecil dari petaknya)
    public Rectangle getBounds() {
        int size = GamePanel.TILE_SIZE;
        return new Rectangle(col * size + 12, row * size + 12, 24, 24);
    }

    public void draw(Graphics2D g2) {
        if (collected) {
            return; // koin yang sudah diambil tidak digambar
        }
        Rectangle b = getBounds();
        g2.setColor(new Color(150, 110, 0));
        g2.fillOval(b.x - 1, b.y - 1, b.width + 2, b.height + 2); // garis tepi
        g2.setColor(new Color(255, 205, 40));
        g2.fillOval(b.x, b.y, b.width, b.height);                 // badan koin
        g2.setColor(new Color(255, 240, 150));
        g2.fillOval(b.x + 5, b.y + 4, 8, 8);                      // kilap
    }
}