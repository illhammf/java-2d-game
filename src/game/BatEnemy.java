package game;

import java.awt.Color;
import java.awt.Graphics2D;

// BatEnemy: kelelawar yang terbang miring dan memantul, seperti bola di dalam kotak
public class BatEnemy extends Enemy {

    private int flyX; // pergeseran per frame
    private int flyY;

    public BatEnemy(int col, int row, int flyX, int flyY) {
        super(col, row, flyX, flyY, 1); // lemah, tetapi sulit dikenai
        this.flyX = flyX;
        this.flyY = flyY;
    }

    // Sumbu X dan Y dicoba terpisah: menabrak dinding samping hanya membalik X, sehingga arahnya memantul.
    // Enemy membalik keduanya sekaligus, jadi ia hanya bisa bolak-balik
    @Override
    protected void move(TileMap map) {
        if (!tryMove(flyX, 0, map)) {
            flyX = -flyX;
        }
        if (!tryMove(0, flyY, map)) {
            flyY = -flyY;
        }
        lookAt(flyX, 0);
    }

    @Override
    protected int getLift() {
        return 6 + (int) (3 * wave(30)); // melayang naik turun di atas tanah
    }

    @Override
    protected void drawBody(Graphics2D g2) {
        int flap = (int) (9 * wave(16)); // ujung sayap naik turun dengan cepat
        g2.setColor(new Color(72, 48, 112));
        int[] leftX = {16, -4, 2, 8, 16};
        int[] rightX = {32, 52, 46, 40, 32};
        int[] wingY = {20, 14 - flap, 27 - flap / 2, 26, 31};
        g2.fillPolygon(leftX, wingY, 5);
        g2.fillPolygon(rightX, wingY, 5);

        int[] leftEar = {13, 14, 22};
        int[] rightEar = {35, 34, 26};
        int[] earY = {16, 4, 12};
        g2.fillPolygon(leftEar, earY, 3);
        g2.fillPolygon(rightEar, earY, 3);
        g2.setColor(new Color(112, 80, 165));
        g2.fillOval(10, 10, 28, 28); // badan
        drawEyes(g2, 18);
        g2.setColor(Color.WHITE);
        g2.fillRect(20, 31, 2, 4);   // taring
        g2.fillRect(26, 31, 2, 4);
    }
}
