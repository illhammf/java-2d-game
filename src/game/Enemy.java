package game;

import java.awt.Color;
import java.awt.Graphics2D;

// Enemy: musuh yang berpatroli bolak-balik.
// Posisi, hitbox, dan cara bergeser sudah DIWARISI dari Entity.
// Class ini hanya menulis yang khusus milik musuh: arah, akibat sentuhan, dan gambarnya
public class Enemy extends Entity {

    // Hitbox 40 x 40, menyisakan 4 piksel di tiap sisi petak
    private static final int HIT_OFFSET = 4;
    private static final int HIT_SIZE = 40;

    private int dx; // pergeseran per frame: negatif = kiri, positif = kanan
    private int dy; // pergeseran per frame: negatif = atas, positif = bawah
    private int lookX; // arah pandang mata: -1 = kiri, 0 = lurus, 1 = kanan
    private int lookY; // arah pandang mata: -1 = atas, 0 = lurus, 1 = bawah

    // Contoh: dx = 2, dy = 0 berarti patroli horizontal; dx = 0, dy = 2 berarti vertikal
    public Enemy(int col, int row, int dx, int dy) {
        super(col * GamePanel.TILE_SIZE, row * GamePanel.TILE_SIZE, GamePanel.TILE_SIZE,
              HIT_OFFSET, HIT_OFFSET, HIT_SIZE, HIT_SIZE);
        this.dx = dx;
        this.dy = dy;
        lookAt(dx, dy);
    }

    // Mengarahkan mata. PROTECTED karena turunan seperti ChaserEnemy bergerak dengan caranya sendiri.
    // signum menghasilkan -1, 0, atau 1 sesuai tanda bilangan
    protected void lookAt(int directionX, int directionY) {
        lookX = Integer.signum(directionX);
        lookY = Integer.signum(directionY);
    }

    // OVERRIDING update milik Entity: maju terus; jika terhalang pohon, berbalik arah
    @Override
    public void update(TileMap map) {
        if (!tryMove(dx, dy, map)) { // tryMove diwarisi dari Entity
            dx = -dx; // tanda minus membalik arah: 2 menjadi -2, dan sebaliknya
            dy = -dy;
        }
        lookAt(dx, dy);
    }

    // OVERRIDING: musuh mengurangi energi pemain. Jeda kebal tetap diatur oleh Player
    @Override
    public void onTouch(Player player) {
        player.takeDamage(); // versi tanpa parameter = damage standar
    }

    @Override
    public void draw(Graphics2D g2) {
        int x = getX(); // atribut x milik Entity bersifat private, jadi dibaca lewat getter
        int y = getY();

        g2.setColor(new Color(120, 25, 40));
        g2.fillOval(x + 4, y + 4, 40, 40);  // garis tepi
        g2.setColor(new Color(205, 55, 70));
        g2.fillOval(x + 6, y + 6, 36, 36);  // badan

        g2.setColor(Color.WHITE);
        g2.fillRect(x + 13, y + 17, 8, 9);  // mata kiri
        g2.fillRect(x + 27, y + 17, 8, 9);  // mata kanan

        // pupil bergeser 2 piksel ke arah pandang
        g2.setColor(Color.BLACK);
        g2.fillRect(x + 15 + lookX * 2, y + 19 + lookY * 2, 4, 5);
        g2.fillRect(x + 29 + lookX * 2, y + 19 + lookY * 2, 4, 5);

        g2.fillRect(x + 17, y + 33, 14, 3); // mulut
    }
}
