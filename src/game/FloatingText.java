package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

// FloatingText: tulisan kecil yang melayang naik lalu menghilang, misalnya "+10" saat koin diambil.
// Ia juga Entity, jadi GamePanel menggerakkan, menggambar, dan menghapusnya dengan loop yang SAMA
public class FloatingText extends Entity {

    private static final int LIFE_TIME = 45; // frame
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 18);

    private final String text;
    private final Color color;
    private int age;

    // Hitbox 0 x 0: tulisan tidak bisa disentuh
    public FloatingText(String text, int x, int y, Color color) {
        super(x, y, GamePanel.TILE_SIZE, 0, 0, 0, 0);
        this.text = text;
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
        int alpha = Math.max(0, 255 - 255 * age / LIFE_TIME); // makin tua makin pudar
        g2.setFont(FONT);
        int x = getX() + (getSize() - g2.getFontMetrics().stringWidth(text)) / 2;
        int y = getY() + 8 - age / 2;
        g2.setColor(new Color(0, 0, 0, alpha / 2));
        g2.drawString(text, x + 1, y + 2); // bayangan supaya terbaca di latar terang
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
        g2.drawString(text, x, y);
    }
}
