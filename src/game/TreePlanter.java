package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// TreePlanter: menanam pohon tambahan di petak rumput yang diacak. Makin sulit levelnya, makin banyak pohonnya.
//
// Bahayanya: satu pohon di tempat yang salah bisa menutup satu-satunya jalan ke sebuah koin, dan permainan
// tidak mungkin dimenangkan. Karena itu setiap pohon diperiksa setelah ditanam, dan DICABUT lagi jika menutup jalan
public class TreePlanter {

    private static final int START_DISTANCE = 3; // petak kosong di sekitar titik awal pemain
    private static final int SPAWN_DISTANCE = 2; // petak kosong di sekitar musuh dan ramuan

    private TreePlanter() {
    }

    // percent = berapa persen petak rumput yang ditanami. used = musuh dan ramuan dari file peta
    public static void plant(TileMap map, Point start, List<EntitySpawn> used, int percent) {
        List<Point> reachable = PathFinder.findReachable(map, start);
        List<Point> grass = new ArrayList<>();
        for (Point tile : reachable) {
            if (map.isGrass(tile.x, tile.y)) { // jalan dan jembatan tidak ditanami
                grass.add(tile);
            }
        }

        int treesLeft = grass.size() * percent / 100;
        int tilesLeft = reachable.size();
        Collections.shuffle(grass);
        for (Point tile : grass) {
            if (treesLeft == 0) {
                return;
            }
            if (tile.distance(start) < START_DISTANCE || isNearSpawn(tile, used)) {
                continue;
            }
            map.plantTree(tile.x, tile.y);
            // Satu pohon seharusnya mengurangi petak yang bisa didatangi tepat SATU, yaitu petaknya sendiri.
            // Jika berkurang lebih banyak, ada petak lain yang ikut terkurung
            if (PathFinder.findReachable(map, start).size() == tilesLeft - 1) {
                tilesLeft--;
                treesLeft--;
            } else {
                map.removeTree(tile.x, tile.y);
            }
        }
    }

    private static boolean isNearSpawn(Point tile, List<EntitySpawn> used) {
        for (EntitySpawn spawn : used) {
            if (tile.distance(spawn.getCol(), spawn.getRow()) < SPAWN_DISTANCE) {
                return true;
            }
        }
        return false;
    }
}
