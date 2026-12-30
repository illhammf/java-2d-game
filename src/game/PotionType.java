package game;

import java.awt.Color;

// PotionType: jenis ramuan. Bentuk botol dan cara mengambilnya sama, yang berbeda hanya DATA-nya
// (nama dan warna). Karena itu cukup satu class Potion dengan enum, tidak perlu tiga class turunan.
// Musuh berbeda: PERILAKU-nya yang tidak sama, jadi di sana dipakai inheritance
public enum PotionType {

    HEAL("Ramuan Hati", new Color(150, 60, 200)),
    SPEED("Ramuan Kilat", new Color(40, 150, 235)),
    SHIELD("Ramuan Tameng", new Color(240, 165, 30));

    private final String label; // sekaligus menjadi KUNCI di inventory Player
    private final Color color;

    PotionType(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() { return label; }
    public Color getColor() { return color; }
}
