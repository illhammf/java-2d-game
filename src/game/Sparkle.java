package game;

import java.awt.Color;
import java.awt.Graphics2D;

// Sparkle: percikan yang menyebar dari satu titik ke segala arah, lalu mengecil dan hilang
public class Sparkle extends Entity {

    private static final int LIFE_TIME = 24; // frame
    private static final int DOTS = 8;

    private final Color color;
    private int age;

    public Sparkle(int x, int y, Color color) {
        super(x, y, GamePanel.TILE_SIZE, 0, 0, 0, 0); // hitbox 0 x 0, tidak bisa disentuh
        this.color = color;
    }

    @Override
    public void update(TileMap map) {
        age++;
    }

    @Override
    public boolean isRemoved() {
        return age >= LIFE_TIME;
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(color);
        int centerX = getX() + getSize() / 2;
        int centerY = getY() + getSize() / 2;
        double distance = 10 + age * 1.2;
        int dot = Math.max(1, 7 - age / 4);
        for (int i = 0; i < DOTS; i++) {
            double angle = 2 * Math.PI * i / DOTS; // satu putaran penuh dibagi rata untuk setiap titik
            int x = (int) (centerX + Math.cos(angle) * distance);
            int y = (int) (centerY + Math.sin(angle) * distance);
            g2.fillOval(x - dot / 2, y - dot / 2, dot, dot);
        }
    }
}
