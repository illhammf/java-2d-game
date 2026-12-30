package game;

import java.awt.Color;

// PotionType: jenis ramuan. Bentuk botol dan cara mengambilnya sama, yang berbeda hanya DATA-nya
// (nama dan warna). Karena itu cukup satu class Potion dengan enum, tidak perlu tiga class turunan.
// Musuh berbeda: PERILAKU-nya yang tidak sama, jadi di sana dipakai inheritance
public enum PotionType {

    // F, G, dan H bersebelahan di keyboard, dekat dengan jari yang menekan D
    HEAL("Ramuan Hati", new Color(150, 60, 200), 'F'),
    SPEED("Ramuan Kilat", new Color(40, 150, 235), 'G'),
    SHIELD("Ramuan Tameng", new Color(240, 165, 30), 'H');

    private final String label; // sekaligus menjadi KUNCI di inventory Player
    private final Color color;
    private final char key; // tombolnya. Ditulis di sini saja, dipakai oleh KeyHandler, HUD, dan Cara Bermain

    PotionType(String label, Color color, char key) {
        this.label = label;
        this.color = color;
        this.key = key;
    }

    public String getLabel() { return label; }
    public Color getColor() { return color; }
    public char getKey() { return key; }

    // Mencari ramuan berdasarkan kode tombol, null = bukan tombol ramuan.
    // Kode tombol huruf di KeyEvent sama dengan kode huruf besarnya, misalnya KeyEvent.VK_F == 'F'
    public static PotionType fromKey(int keyCode) {
        for (PotionType type : values()) {
            if (type.key == keyCode) {
                return type;
            }
        }
        return null;
    }
}
