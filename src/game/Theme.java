package game;

import java.awt.Color;

// Theme: warna yang dipakai bersama oleh menu, HUD, kanvas, dan overlay.
// Dikumpulkan di satu tempat supaya tampilannya seragam dan mudah diganti
public class Theme {

    static final Color GRASS = new Color(99, 155, 86);
    static final Color PANEL = new Color(30, 58, 36);     // hijau tua, latar HUD dan bilah status
    static final Color TEXT = Color.WHITE;
    static final Color COIN = new Color(255, 215, 60);    // kuning koin, untuk judul
    static final Color HEART = new Color(232, 58, 72);    // merah hati
    static final Color EMPTY = new Color(78, 98, 82);     // hati yang kosong
    static final Color ERROR = new Color(255, 125, 115);  // merah terang supaya terbaca di latar gelap

    // Constructor PRIVATE: class ini hanya berisi konstanta static, jadi tidak perlu dibuat object-nya
    private Theme() {
    }
}
