package game;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

// PathFinder mencari jalan terpendek antarpetak dengan BFS (Breadth-First Search).
//
// Bayangkan air yang dituang di petak tujuan: air merembes ke tetangga terdekat dulu, lalu ke tetangga
// berikutnya, dan tidak bisa menembus pohon. Petak yang lebih dulu basah pasti lebih dekat.
//
// QUEUE (antrean) menjaga urutan itu: yang masuk lebih dulu diproses lebih dulu (FIFO)
public class PathFinder {

    private static final int[][] DIRECTIONS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}}; // atas, bawah, kiri, kanan

    // Mengembalikan petak BERIKUTNYA yang harus dituju dari start menuju goal (Point: x = kolom, y = baris).
    // Mengembalikan null jika sudah sampai, atau tidak ada jalan sepanjang maxSteps petak.
    //
    // Pencarian dimulai dari GOAL, bukan dari start. Dengan begitu, saat start ditemukan,
    // petak yang menemukannya langsung menjadi langkah pertama yang kita cari
    public static Point findNextTile(TileMap map, Point start, Point goal, int maxSteps) {
        if (start.equals(goal)) {
            return null;
        }

        Queue<Point> queue = new ArrayDeque<>();         // petak yang menunggu diproses
        Map<Point, Integer> distance = new HashMap<>();  // petak yang sudah dikunjungi -> jaraknya ke goal
        queue.add(goal);
        distance.put(goal, 0);

        while (!queue.isEmpty()) {
            Point current = queue.poll(); // mengambil sekaligus menghapus petak paling depan
            int steps = distance.get(current);
            if (steps == maxSteps) {
                continue; // batas kedalaman: tetangganya tidak perlu diperiksa
            }
            for (int[] direction : DIRECTIONS) {
                Point neighbor = new Point(current.x + direction[0], current.y + direction[1]);
                if (map.isSolid(neighbor.x, neighbor.y) || distance.containsKey(neighbor)) {
                    continue; // pohon, atau sudah pernah dikunjungi
                }
                if (neighbor.equals(start)) {
                    return current;
                }
                distance.put(neighbor, steps + 1);
                queue.add(neighbor);
            }
        }
        return null;
    }

    // Semua petak yang bisa didatangi dari start, termasuk start sendiri. Caranya sama seperti di atas:
    // air dituang di start, lalu dibiarkan merembes sampai tidak ada lagi petak baru
    public static List<Point> findReachable(TileMap map, Point start) {
        List<Point> result = new ArrayList<>();
        Queue<Point> queue = new ArrayDeque<>();
        Set<Point> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Point current = queue.poll();
            result.add(current);
            for (int[] direction : DIRECTIONS) {
                Point neighbor = new Point(current.x + direction[0], current.y + direction[1]);
                // add milik Set mengembalikan false jika petaknya sudah pernah dicatat
                if (!map.isSolid(neighbor.x, neighbor.y) && visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return result;
    }
}
