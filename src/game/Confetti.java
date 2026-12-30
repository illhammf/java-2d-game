package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

// Confetti: satu potong kertas warna-warni yang jatuh saat pemain menang
public class Confetti {

    private static final Color[] COLORS = {Theme.COIN, Theme.HEART, new Color(90, 170, 240),
            new Color(120, 210, 120), new Color(200, 130, 240)};

    private final int width;
    private final int height; // ukuran daerah tempat confetti jatuh
    private final int speed;
    private final Color color;
    private final int startX;
    private int y;
    private int age;

    public Confetti(int width, int height, Random random) {
        this.width = width;
        this.height = height;
        startX = random.nextInt(width);
        y = -random.nextInt(height); // mulai dari atas layar dengan ketinggian berbeda, supaya tidak jatuh serempak
        speed = 2 + random.nextInt(4);
        color = COLORS[random.nextInt(COLORS.length)];
    }

    public void update() {
        age++;
        y += speed;
        if (y > height) {
            y = -10; // kembali ke atas
        }
    }

    public void draw(Graphics2D g2) {
        int x = (startX + (int) (18 * Math.sin(age / 14.0)) + width) % width; // melayang ke kiri dan ke kanan
        int flip = 2 + (int) (6 * Math.abs(Math.cos(age / 7.0)));            // tingginya berubah = berputar
        g2.setColor(color);
        g2.fillRect(x, y, 8, flip);
    }
}
