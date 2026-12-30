package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;

// ChaserEnemy: musuh yang mengejar pemain bila pemain cukup dekat.
// Turunan dari Enemy, jadi hitbox, patroli, dan onTouch (mengurangi energi) langsung diwarisi.
//
// Manfaat POLYMORPHISM: jenis baru ini cukup ditambahkan ke daftar List<Entity> di GamePanel.
// Tidak ada satu pun loop yang berubah, karena ChaserEnemy juga Entity
public class ChaserEnemy extends Enemy {

    private static final int HEALTH = 3; // paling kuat: tiga pukulan

    // true = memutari pohon dengan BFS. false = mendekat lurus seperti Tahap 08 dan 09
    private static final boolean USE_PATHFINDING = true;

    private static final int ALERT_TIME = 40; // lama tanda seru tampil, dalam frame

    private int chaseFrames; // sudah berapa frame mengejar, 0 = tidak mengejar. Hanya untuk gambar
    private final Player target; // reference ke pemain yang dikejar, bukan salinannya

    // Sejak Tahap 13 bukan konstanta lagi, karena nilainya mengikuti tingkat kesulitan
    private final int speed;    // piksel per frame, selalu lebih lambat dari pemain (4)
    private final int range;    // jarak pandang dalam piksel
    private final int maxSteps; // batas panjang jalan memutar, dalam petak

    // Versi pendek untuk pengejar yang hanya menjadi hiasan, misalnya di menu dan ikon
    public ChaserEnemy(int col, int row, int dx, int dy, Player target) {
        this(col, row, dx, dy, target, Difficulty.EASY);
    }

    // dx dan dy adalah arah patroli saat pemain jauh, sama seperti Enemy
    public ChaserEnemy(int col, int row, int dx, int dy, Player target, Difficulty difficulty) {
        super(col, row, dx, dy, HEALTH);
        this.target = target;
        speed = difficulty.getChaserSpeed();
        range = difficulty.getChaserRange() * GamePanel.TILE_SIZE;
        maxSteps = difficulty.getChaserRange() * 2; // boleh memutar sampai dua kali jarak pandangnya
    }

    // OVERRIDING: menimpa cara bergerak milik Enemy
    @Override
    protected void move(TileMap map) {
        int distanceX = target.getX() - getX(); // negatif = pemain ada di kiri
        int distanceY = target.getY() - getY(); // negatif = pemain ada di atas

        // Math.hypot menghitung jarak lurus dengan teorema Pythagoras
        boolean near = Math.hypot(distanceX, distanceY) < range;

        if (near && target.isAlive()) {
            chaseFrames++;
            Point next = null;
            if (USE_PATHFINDING) {
                next = PathFinder.findNextTile(map, tileOf(this), tileOf(target), maxSteps);
            }
            if (next != null) {
                // bergerak ke petak berikutnya di jalur, bukan langsung ke pemain
                chase(next.x * getSize() - getX(), next.y * getSize() - getY(), map);
            } else {
                chase(distanceX, distanceY, map); // sudah satu petak, tidak ada jalan, atau BFS dimatikan
            }
            lookAt(distanceX, distanceY); // mata selalu ke arah pemain
        } else {
            chaseFrames = 0;
            super.move(map); // SUPER.method(): pakai versi Enemy, yaitu berpatroli
        }
    }

    // Petak tempat titik tengah hitbox berada. Untuk pemain, itu adalah petak yang dipijak kakinya
    private Point tileOf(Entity entity) {
        int centerX = (int) entity.getHitbox().getCenterX();
        int centerY = (int) entity.getHitbox().getCenterY();
        return new Point(centerX / getSize(), centerY / getSize());
    }

    // Sumbu X dan Y dicoba terpisah seperti Player, sehingga bisa menyusur sisi pohon.
    // Tanpa BFS, pengejar hanya mendekat lurus dan bisa tersangkut di balik pohon
    private void chase(int distanceX, int distanceY, TileMap map) {
        tryMove(limitStep(distanceX), 0, map); // tidak menembus pohon, karena memakai tryMove
        tryMove(0, limitStep(distanceY), map);
    }

    // Membatasi langkah antara -speed dan speed. Jika jaraknya hanya 1 piksel, langkahnya juga 1
    private int limitStep(int distance) {
        return Math.max(-speed, Math.min(speed, distance));
    }

    // OVERRIDING: badan Enemy dipakai lagi lewat super.drawBody, lalu ditambah tanduk dan alis
    @Override
    protected void drawBody(Graphics2D g2) {
        g2.setColor(new Color(255, 170, 40));
        int[] leftHorn = {8, 6, 18};
        int[] rightHorn = {40, 42, 30};
        int[] hornY = {13, -2, 7};
        g2.fillPolygon(leftHorn, hornY, 3);
        g2.fillPolygon(rightHorn, hornY, 3);
        super.drawBody(g2);

        g2.setColor(Color.BLACK);
        int[] browY = {13, 18, 21, 16};
        g2.fillPolygon(new int[]{10, 22, 22, 10}, browY, 4); // alis miring = marah
        g2.fillPolygon(new int[]{38, 26, 26, 38}, browY, 4);

        if (chaseFrames > 0 && chaseFrames < ALERT_TIME) { // tanda seru saat baru melihat pemain
            g2.setColor(Theme.COIN);
            g2.fillRoundRect(22, -20, 5, 11, 4, 4);
            g2.fillOval(22, -7, 5, 5);
        }
    }

    // Kembang kempis lebih cepat saat mengejar
    @Override
    protected double getSquash() {
        if (chaseFrames > 0) {
            return 0.09 * wave(20);
        }
        return super.getSquash();
    }
}
