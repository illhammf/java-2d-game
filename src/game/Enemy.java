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

    // Urutan menggambar SAMA untuk semua musuh: bayangan, posisi, gepeng atau memanjang, lalu badan.
    // Turunan tidak menulis ulang draw, cukup menimpa bagian yang berbeda: getLift, getSquash, drawBody.
    // Pola ini disebut TEMPLATE METHOD: kerangkanya di induk, isinya di turunan
    @Override
    public void draw(Graphics2D g2) {
        drawShadow(g2, 34);
        Graphics2D local = (Graphics2D) g2.create(); // salinan, supaya pergeseran di sini tidak terbawa keluar
        double squash = getSquash();
        // translate memindahkan titik (0, 0) ke kaki musuh, scale mengubah ukuran dari titik itu.
        // Setelah translate kedua, drawBody cukup memakai koordinat 0 sampai 48 di dalam petaknya
        local.translate(getX() + 24, getY() + 44 - getLift());
        local.scale(1 + squash, 1 - squash);
        local.translate(-24, -44);
        drawBody(local);
        local.dispose();
    }

    // Tinggi dari tanah dalam piksel. Hanya memengaruhi gambar, hitbox tetap di tanah
    protected int getLift() {
        return 0;
    }

    // Positif = gepeng, negatif = memanjang
    protected double getSquash() {
        return 0.05 * wave(40);
    }

    protected void drawBody(Graphics2D g2) {
        g2.setColor(new Color(120, 25, 40));
        g2.fillOval(4, 4, 40, 40);  // garis tepi
        g2.setColor(new Color(214, 62, 76));
        g2.fillOval(6, 6, 36, 36);  // badan
        g2.setColor(new Color(240, 125, 130));
        g2.fillOval(12, 9, 11, 6);  // kilap
        drawEyes(g2, 17);
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(17, 33, 14, 3, 3, 3); // mulut
    }

    // Mata berkedip sebentar setiap 150 frame. y = letak bagian atas mata
    protected void drawEyes(Graphics2D g2, int y) {
        if (getFrame() % 150 >= 142) {
            g2.setColor(Color.BLACK);
            g2.fillRect(13, y + 5, 9, 2);
            g2.fillRect(27, y + 5, 9, 2);
            return;
        }
        g2.setColor(Color.WHITE);
        g2.fillOval(12, y, 10, 11);  // mata kiri
        g2.fillOval(26, y, 10, 11);  // mata kanan
        g2.setColor(Color.BLACK);    // pupil bergeser ke arah pandang
        g2.fillOval(15 + lookX * 2, y + 3 + lookY * 2, 5, 5);
        g2.fillOval(29 + lookX * 2, y + 3 + lookY * 2, 5, 5);
    }
}
