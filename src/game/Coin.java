package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

// Coin: benda yang bisa dikumpulkan pemain.
// Semua atribut PRIVATE: dunia luar hanya boleh lewat method (ENKAPSULASI)
// EXTENDS: Coin mewarisi posisi, ukuran, dan getHitbox() dari Entity
public class Coin extends Entity {

    // STATIC: milik class, jadi hanya ada SATU salinan untuk semua koin.
    // Satu object gambar di heap, dipakai bersama oleh delapan object Coin.
    // Tanpa static, setiap koin akan membuat dan menyimpan gambarnya sendiri.
    private static final BufferedImage IMAGE = createImage();

    // TANPA static: setiap object Coin punya salinannya sendiri di heap
    private final int value;    // nilai skor koin ini
    private boolean collected;  // false = belum diambil (nilai awal boolean)

    // OVERLOADING: dua constructor bernama sama, dibedakan oleh daftar parameternya.
    // Versi pendek memakai nilai standar 10. THIS(...) memanggil constructor lain di class yang sama
    public Coin(int col, int row) {
        this(col, row, 10);
    }

    public Coin(int col, int row, int value) {
        // SUPER(...) memanggil constructor Entity untuk mengisi bagian yang diwarisi.
        // Nomor petak diubah menjadi piksel; hitbox 24 x 24 berada di tengah petak
        super(col * GamePanel.TILE_SIZE, row * GamePanel.TILE_SIZE, GamePanel.TILE_SIZE,
              12, 12, 24, 24);
        this.value = value;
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

    // OVERRIDING: tersentuh pemain berarti diambil. "this" = object koin ini sendiri.
    // Skor, energi, dan penandaan koin diurus oleh collect milik Player (Tahap 05)
    @Override
    public void onTouch(Player player) {
        player.collect(this);
    }

    // Koin yang sudah diambil boleh dihapus dari array
    @Override
    public boolean isRemoved() {
        return collected;
    }

    // Menggambar koin ke dalam BufferedImage (gambar yang disimpan di memori).
    // Dipanggil SEKALI saja, yaitu saat class Coin pertama kali dipakai
    private static BufferedImage createImage() {
        // 26 x 26 = badan koin 24 piksel ditambah garis tepi 1 piksel di tiap sisi
        // ARGB = warna yang mendukung transparan, supaya sudut gambar tidak berwarna
        BufferedImage image = new BufferedImage(26, 26, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics(); // "kuas" untuk melukis ke dalam gambar
        g2.setColor(new Color(150, 110, 0));
        g2.fillOval(0, 0, 26, 26);              // garis tepi
        g2.setColor(new Color(255, 205, 40));
        g2.fillOval(1, 1, 24, 24);              // badan koin
        g2.setColor(new Color(255, 240, 150));
        g2.fillOval(6, 5, 8, 8);                // kilap
        g2.dispose();                           // kuas selesai dipakai
        return image;
    }

    // @Override: compiler memastikan method ini benar-benar mengisi draw milik Entity
    @Override
    public void draw(Graphics2D g2) {
        if (collected) {
            return; // koin yang sudah diambil tidak digambar
        }
        Rectangle b = getHitbox(); // method warisan dari Entity
        g2.drawImage(IMAGE, b.x - 1, b.y - 1, null); // semua koin memakai gambar yang sama
    }
}