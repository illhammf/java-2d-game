package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

// CoinArrow: panah di sekitar pemain yang menunjuk ke koin terdekat.
// Arahnya LURUS, bukan jalan yang harus dilewati. Mencari jalan memutari pohon tetap tugas pemain
public class CoinArrow {

    private static final int DISTANCE = 54;                       // jarak panah dari badan pemain, dalam piksel
    private static final int HIDE_RANGE = GamePanel.TILE_SIZE * 2; // koin sedekat ini sudah jelas terlihat

    private CoinArrow() {
    }

    public static void draw(Graphics2D g2, Player player, List<Entity> entities) {
        Entity target = findNearest(player, entities);
        if (target == null || getDistance(player, target) < HIDE_RANGE) {
            return;
        }
        int distanceX = target.getX() - player.getX();
        int distanceY = target.getY() - player.getY();

        Graphics2D local = (Graphics2D) g2.create();
        // Panahnya selalu digambar mengarah ke KANAN, lalu kertas gambarnya diputar (sama seperti pedang).
        // atan2 mengubah jarak mendatar dan tegak menjadi sudut
        local.translate(player.getX() + 24, player.getY() + 26);
        local.rotate(Math.atan2(distanceY, distanceX));
        local.translate(DISTANCE + 4 * player.wave(40), 0); // maju mundur, seolah berkata "ke sini!"
        int[] arrowX = {14, -2, -2, -12, -12, -2, -2};
        int[] arrowY = {0, -12, -5, -5, 5, 5, 12};
        local.setColor(new Color(0, 0, 0, 70));
        local.translate(2, 3);
        local.fillPolygon(arrowX, arrowY, arrowX.length); // bayangan
        local.translate(-2, -3);
        local.setColor(Theme.COIN);
        local.fillPolygon(arrowX, arrowY, arrowX.length);
        local.setColor(new Color(150, 110, 0));
        local.drawPolygon(arrowX, arrowY, arrowX.length);
        local.dispose();
    }

    // Mencari nilai TERKECIL: ingat yang terbaik sejauh ini, lalu ganti jika ada yang lebih dekat.
    // Yang ditanya isTarget(), bukan "apakah ini koin?", jadi jenis entity tidak perlu diperiksa.
    // Mengembalikan null jika tidak ada lagi yang harus dikumpulkan
    private static Entity findNearest(Player player, List<Entity> entities) {
        Entity nearest = null;
        for (Entity e : entities) {
            if (e.isTarget() && (nearest == null || getDistance(player, e) < getDistance(player, nearest))) {
                nearest = e;
            }
        }
        return nearest;
    }

    private static double getDistance(Entity a, Entity b) {
        return Math.hypot(a.getX() - b.getX(), a.getY() - b.getY());
    }
}
