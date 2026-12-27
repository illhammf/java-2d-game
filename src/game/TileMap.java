package game;

import java.awt.Color;
import java.awt.Graphics2D;

// TileMap menyimpan dan menggambar peta yang tersusun dari petak
public class TileMap {

    // Kode petak
    static final int GRASS = 0;
    static final int ROAD = 1;
    static final int TREE = 2;

    // ARRAY 2 DIMENSI [baris][kolom] berisi kode petak
    private final int[][] map;

    // Sejak Tahap 09 isi peta berasal dari file, dibaca oleh MapLoader
    public TileMap(int[][] map) {
        this.map = map;
    }

    // METHOD dengan 2 PARAMETER (col, row) dan NILAI BALIK boolean
    // Menjawab: "apakah petak ini tidak bisa dilewati?"
    public boolean isSolid(int col, int row) {
        // petak di luar peta dianggap padat, supaya pemain tidak keluar peta
        if (row < 0 || row >= map.length || col < 0 || col >= map[0].length) {
            return true;
        }
        return map[row][col] == TREE; // hanya pohon yang padat
    }

    // Menjawab: "apakah kotak (px, py, w, h) menyentuh petak padat?"
    // px, py = pojok kiri atas kotak dalam piksel; w, h = lebar dan tinggi kotak
    public boolean isBlocked(int px, int py, int w, int h) {
        if (px < 0 || py < 0) { // piksel negatif ada di luar peta
            return true;
        }
        int size = GamePanel.TILE_SIZE;

        // piksel diubah menjadi nomor petak (pembagian int membuang sisa)
        int leftCol = px / size;
        int rightCol = (px + w - 1) / size; // -1 karena piksel terakhir = px + w - 1
        int topRow = py / size;
        int bottomRow = (py + h - 1) / size;

        // periksa semua petak yang tersentuh kotak
        for (int row = topRow; row <= bottomRow; row++) {
            for (int col = leftCol; col <= rightCol; col++) {
                if (isSolid(col, row)) {
                    return true; // satu petak padat saja sudah cukup
                }
            }
        }
        return false;
    }

    public void draw(Graphics2D g2, int size) {
        // FOR bersarang: loop luar untuk baris, loop dalam untuk kolom
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                int x = col * size; // nomor kolom diubah menjadi piksel
                int y = row * size;

                switch (map[row][col]) {
                    case ROAD -> {
                        g2.setColor(new Color(205, 170, 110));
                        g2.fillRect(x, y, size, size);
                    }
                    case TREE -> {
                        g2.setColor(new Color(110, 75, 45));
                        g2.fillRect(x + size * 5 / 12, y + size / 2, size / 6, size / 2);
                        g2.setColor(new Color(40, 100, 50));
                        g2.fillOval(x + 4, y, size - 8, size * 3 / 4);
                    }
                    default -> { } // rumput: cukup warna latar panel
                }
            }
        }
    }
}