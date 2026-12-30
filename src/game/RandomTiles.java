package game;

import java.awt.Point;
import java.util.Collections;
import java.util.List;

// RandomTiles: kumpulan petak kosong yang urutannya sudah diacak, seperti setumpuk kartu yang dikocok.
// GamePanel mengambil satu per satu untuk koin dan pengejar tambahan. Petak yang sudah diambil keluar
// dari tumpukan, jadi dua benda tidak mungkin mendapat petak yang sama
public class RandomTiles {

    private final Point start;      // petak awal pemain
    private final List<Point> tiles;

    // used = benda yang tempatnya sudah pasti, misalnya ramuan
    public RandomTiles(TileMap map, Point start, List<EntitySpawn> used) {
        this.start = start;
        // Hanya petak yang BISA DIDATANGI pemain. Koin di petak yang terkurung membuat game tidak bisa dimenangkan
        tiles = PathFinder.findReachable(map, start);
        for (EntitySpawn spawn : used) {
            tiles.remove(new Point(spawn.getCol(), spawn.getRow())); // remove memakai equals, bukan ==
        }
        Collections.shuffle(tiles); // mengacak urutan isi List
    }

    // Mengambil satu petak yang jaraknya dari pemain minimal minDistance petak.
    // Mengembalikan null jika tidak ada lagi petak yang memenuhi syarat
    public Point take(int minDistance) {
        for (int i = 0; i < tiles.size(); i++) {
            if (tiles.get(i).distance(start) >= minDistance) {
                return tiles.remove(i); // remove(nomor) mengembalikan isi yang dihapus
            }
        }
        return null;
    }
}
