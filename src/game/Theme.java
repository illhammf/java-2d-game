package game;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Theme: warna yang dipakai bersama oleh menu, HUD, kanvas, dan overlay.
// Dikumpulkan di satu tempat supaya tampilannya seragam dan mudah diganti
public class Theme {

    static final Color GRASS = new Color(99, 155, 86);
    static final Color PANEL = new Color(30, 58, 36);     // hijau tua, latar HUD dan bilah status
    static final Color BOX = new Color(24, 46, 30, 235);  // kotak menu dan overlay, sedikit tembus pandang
    static final Color BUTTON = new Color(72, 112, 84);
    static final Color BUTTON_MAIN = new Color(226, 132, 38); // jingga, untuk tombol yang paling utama
    static final Color TEXT = Color.WHITE;
    static final Color DIM = new Color(135, 160, 142);    // teks redup, untuk yang sedang tidak bisa dipakai
    static final Color COIN = new Color(255, 215, 60);    // kuning koin, untuk judul
    static final Color HEART = new Color(232, 58, 72);    // merah hati
    static final Color EMPTY = new Color(78, 98, 82);     // hati yang kosong
    static final Color ERROR = new Color(255, 125, 115);  // merah terang supaya terbaca di latar gelap

    // Constructor PRIVATE: class ini hanya berisi konstanta static, jadi tidak perlu dibuat object-nya
    private Theme() {
    }

    // ANTIALIASING: tepi bentuk dihaluskan, sehingga lingkaran tidak tampak bergerigi
    static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    // Membuat semua gambar setelah ini tembus pandang. 1 = pekat, 0 = tidak terlihat.
    // Akhiran f = bilangan bertipe float, karena getInstance meminta float, bukan double
    static void fade(Graphics2D g2, float opacity) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
    }
}
