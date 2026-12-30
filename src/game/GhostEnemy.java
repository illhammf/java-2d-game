package game;

import java.awt.Color;
import java.awt.Graphics2D;

// GhostEnemy: hantu yang berpatroli sambil bergantian tampak dan menghilang.
// Saat menghilang ia tidak berbahaya. Inilah saat yang tepat untuk melewatinya
public class GhostEnemy extends Enemy {

    private static final int SOLID_TIME = 180; // 3 detik tampak
    private static final int FADED_TIME = 120; // 2 detik menghilang
    private static final int FADE_SPEED = 12;  // perubahan kepekatan per frame
    private static final int MIN_ALPHA = 60;   // saat menghilang tetap terlihat samar

    private int timer;
    private int alpha = 255; // kepekatan gambar: 255 = pekat, 0 = tidak terlihat

    public GhostEnemy(int col, int row, int dx) {
        super(col, row, dx, 0);
    }

    private boolean isFaded() {
        return timer >= SOLID_TIME;
    }

    @Override
    protected void move(TileMap map) {
        super.move(map); // patroli milik Enemy tetap dipakai
        timer = (timer + 1) % (SOLID_TIME + FADED_TIME); // sisa bagi: kembali ke 0 setelah satu putaran
        if (isFaded()) {
            alpha = Math.max(MIN_ALPHA, alpha - FADE_SPEED);
        } else {
            alpha = Math.min(255, alpha + FADE_SPEED);
        }
    }

    // OVERRIDING onTouch: hanya melukai saat tampak
    @Override
    public void onTouch(Player player) {
        if (!isFaded()) {
            super.onTouch(player);
        }
    }

    // Aturan yang adil: saat memudar hantu tidak melukai, tetapi juga tidak bisa dipukul
    @Override
    public void onHit() {
        if (!isFaded()) {
            super.onHit();
        }
    }

    @Override
    protected int getLift() {
        return 5 + (int) (3 * wave(70));
    }

    @Override
    protected void drawBody(Graphics2D g2) {
        g2.setColor(new Color(240, 244, 255, alpha)); // angka keempat = kepekatan
        g2.fillRoundRect(6, 4, 36, 34, 36, 36);
        for (int i = 0; i < 3; i++) { // ujung bawah bergelombang
            g2.fillOval(6 + i * 12, 27 + (int) (2 * Math.sin(getFrame() / 6.0 + i)), 12, 15);
        }
        g2.setColor(new Color(50, 55, 90, alpha));
        g2.fillOval(15, 16, 7, 9);
        g2.fillOval(27, 16, 7, 9);
        g2.fillOval(21, 28, 7, 5);
        g2.setColor(new Color(255, 160, 180, alpha / 2));
        g2.fillOval(9, 24, 7, 4);  // pipi
        g2.fillOval(33, 24, 7, 4);
    }
}
