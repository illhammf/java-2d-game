package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

// SlimeEnemy: slime yang diam sebentar, lalu melompat satu petak ke arah acak.
// Yang berbeda dari Enemy hanya cara bergerak dan gambarnya. Hitbox dan onTouch diwarisi
public class SlimeEnemy extends Enemy {

    private static final int REST_TIME = 45;   // frame, lama diam sebelum melompat
    private static final int JUMP_TIME = 24;   // frame, 24 x 2 piksel = 48 piksel = satu petak
    private static final int JUMP_SPEED = 2;
    private static final int JUMP_HEIGHT = 22; // piksel, hanya untuk gambar
    private static final int[][] DIRECTIONS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}}; // atas, bawah, kiri, kanan

    private final Random random = new Random(); // penghasil angka acak
    private int timer;       // 0 sampai REST_TIME = diam, sesudahnya = sedang melompat
    private int directionX;
    private int directionY;

    public SlimeEnemy(int col, int row) {
        super(col, row, 0, 0, 1); // lemah: kalah dengan satu pukulan
        timer = random.nextInt(REST_TIME); // supaya slime tidak melompat bersamaan
    }

    @Override
    protected void move(TileMap map) {
        timer++;
        if (timer == REST_TIME) {
            int[] direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
            directionX = direction[0];
            directionY = direction[1];
            lookAt(directionX, directionY);
            // Petak tujuan diperiksa sebelum melompat. Jika padat, slime melompat di tempat
            if (map.isSolid(getX() / getSize() + directionX, getY() / getSize() + directionY)) {
                directionX = 0;
                directionY = 0;
            }
        } else if (timer > REST_TIME) {
            tryMove(directionX * JUMP_SPEED, directionY * JUMP_SPEED, map);
        }
        if (timer == REST_TIME + JUMP_TIME) {
            timer = 0;
        }
    }

    // Slime bisa kalah di tengah lompatan. Lompatannya dibatalkan, supaya nanti ia muncul dalam keadaan diam
    @Override
    protected void leaveMap() {
        super.leaveMap();
        timer = 0;
    }

    // Tinggi lompatan mengikuti sin dari 0 sampai PI: naik dari 0, mencapai puncak, lalu turun ke 0
    @Override
    protected int getLift() {
        if (timer <= REST_TIME) {
            return 0;
        }
        return (int) (JUMP_HEIGHT * Math.sin(Math.PI * (timer - REST_TIME) / JUMP_TIME));
    }

    @Override
    protected double getSquash() {
        if (timer > REST_TIME) {
            return -0.12; // memanjang saat di udara
        }
        if (timer > REST_TIME - 12) {
            return 0.2;   // menunduk, ancang-ancang sebelum melompat
        }
        return 0.06 * wave(50);
    }

    @Override
    protected void drawBody(Graphics2D g2) {
        g2.setColor(new Color(170, 45, 110));
        g2.fillArc(3, 10, 42, 66, 0, 180);  // setengah lingkaran atas = bentuk tetesan
        g2.setColor(new Color(240, 105, 170));
        g2.fillArc(6, 13, 36, 58, 0, 180);
        g2.setColor(new Color(255, 185, 220));
        g2.fillOval(13, 17, 8, 5);          // kilap
        drawEyes(g2, 23);
        g2.setColor(new Color(110, 20, 65));
        g2.fillArc(20, 32, 8, 7, 180, 180); // mulut tersenyum
    }
}
