package game;

import java.awt.Color;
import java.awt.Graphics2D;

// ChaserEnemy: musuh yang mengejar pemain bila pemain cukup dekat.
// Turunan dari Enemy, jadi hitbox, patroli, dan onTouch (mengurangi energi) langsung diwarisi.
//
// Manfaat POLYMORPHISM: jenis baru ini cukup ditambahkan ke array Entity[] di GamePanel.
// Tidak ada satu pun loop yang berubah, karena ChaserEnemy juga Entity
public class ChaserEnemy extends Enemy {

    private static final int CHASE_RANGE = 5 * GamePanel.TILE_SIZE; // jarak pandang: 5 petak
    private static final int CHASE_SPEED = 2; // lebih lambat dari pemain (4), supaya bisa dihindari

    private final Player target; // reference ke pemain yang dikejar, bukan salinannya

    // dx dan dy adalah arah patroli saat pemain jauh, sama seperti Enemy
    public ChaserEnemy(int col, int row, int dx, int dy, Player target) {
        super(col, row, dx, dy);
        this.target = target;
    }

    // OVERRIDING: menimpa cara bergerak milik Enemy
    @Override
    public void update(TileMap map) {
        int distanceX = target.getX() - getX(); // negatif = pemain ada di kiri
        int distanceY = target.getY() - getY(); // negatif = pemain ada di atas

        // Math.hypot menghitung jarak lurus dengan teorema Pythagoras
        boolean near = Math.hypot(distanceX, distanceY) < CHASE_RANGE;

        if (near && target.isAlive()) {
            chase(distanceX, distanceY, map);
        } else {
            super.update(map); // SUPER.method(): pakai versi Enemy, yaitu berpatroli
        }
    }

    // Sumbu X dan Y dicoba terpisah seperti Player, sehingga bisa menyusur sisi pohon.
    // Pengejar hanya mendekat lurus dan tidak mencari jalan memutar, jadi ia BISA tersangkut
    // di balik pohon. Pemain boleh memanfaatkannya untuk berlindung
    private void chase(int distanceX, int distanceY, TileMap map) {
        tryMove(limitStep(distanceX), 0, map); // tidak menembus pohon, karena memakai tryMove
        tryMove(0, limitStep(distanceY), map);
        lookAt(distanceX, distanceY);
    }

    // Membatasi langkah antara -2 dan 2. Jika jaraknya hanya 1 piksel, langkahnya juga 1
    private int limitStep(int distance) {
        return Math.max(-CHASE_SPEED, Math.min(CHASE_SPEED, distance));
    }

    // OVERRIDING: gambar Enemy dipakai lagi lewat super.draw, lalu ditambah tanduk dan alis
    @Override
    public void draw(Graphics2D g2) {
        super.draw(g2);
        int x = getX();
        int y = getY();

        g2.setColor(new Color(255, 170, 40));
        g2.fillRect(x + 8, y, 6, 10);        // tanduk kiri
        g2.fillRect(x + 34, y, 6, 10);       // tanduk kanan

        g2.setColor(Color.BLACK);
        g2.fillRect(x + 11, y + 13, 6, 3);   // alis kiri, bagian luar
        g2.fillRect(x + 16, y + 15, 6, 3);   // alis kiri, bagian dalam
        g2.fillRect(x + 31, y + 13, 6, 3);   // alis kanan, bagian luar
        g2.fillRect(x + 26, y + 15, 6, 3);   // alis kanan, bagian dalam
    }
}
