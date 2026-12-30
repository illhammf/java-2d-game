package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

// TileMap menyimpan dan menggambar peta yang tersusun dari petak
public class TileMap {

    // Kode petak
    static final int GRASS = 0;
    static final int ROAD = 1;
    static final int TREE = 2;
    static final int WATER = 3;

    private static final Color GRASS_LIGHT = new Color(108, 165, 94);
    private static final Color GRASS_DARK = new Color(74, 128, 66);

    // ARRAY 2 DIMENSI [baris][kolom] berisi kode petak
    private final int[][] map;
    private int frame; // penghitung untuk animasi air dan pohon
    private BufferedImage ground; // gambar tanah yang disimpan, null = belum dibuat
    private double groundScale;   // skala layar saat gambar itu dibuat

    // Sejak Tahap 09 isi peta berasal dari file, dibaca oleh MapLoader
    public TileMap(int[][] map) {
        this.map = map;
    }

    // Ukuran peta dalam petak. Sejak Tahap 13 setiap peta boleh punya ukuran sendiri
    public int getColumns() { return map[0].length; }
    public int getRows() { return map.length; }

    // METHOD dengan 2 PARAMETER (col, row) dan NILAI BALIK boolean
    // Menjawab: "apakah petak ini tidak bisa dilewati?"
    public boolean isSolid(int col, int row) {
        // petak di luar peta dianggap padat, supaya pemain tidak keluar peta
        if (row < 0 || row >= map.length || col < 0 || col >= map[0].length) {
            return true;
        }
        return map[row][col] == TREE || map[row][col] == WATER; // pohon dan air tidak bisa dilewati
    }

    // ---- POHON TAMBAHAN (lihat TreePlanter). Tidak ada method yang bisa mengubah petak menjadi apa saja:
    // rumput hanya bisa menjadi pohon, dan pohon hanya bisa kembali menjadi rumput (ENKAPSULASI) ----
    public boolean isGrass(int col, int row) {
        return isTile(col, row, GRASS);
    }

    public void plantTree(int col, int row) {
        if (isGrass(col, row)) {
            map[row][col] = TREE;
        }
    }

    public void removeTree(int col, int row) {
        if (isTile(col, row, TREE)) {
            map[row][col] = GRASS;
        }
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

    // ---- GAMBAR ----

    // Warna satu petak di minimap
    public Color getMapColor(int col, int row) {
        return switch (map[row][col]) {
            case ROAD -> new Color(214, 180, 122);
            case WATER -> new Color(70, 145, 205);
            case TREE -> new Color(34, 88, 46);
            default -> GRASS_LIGHT;
        };
    }

    // Dipanggil sekali per frame, supaya air dan pohon bergerak
    public void nextFrame() {
        frame++;
    }

    public void draw(Graphics2D g2, int size) {
        drawGround(g2, size);

        // Air dan pohon bergerak, jadi digambar ulang di setiap frame.
        // FOR bersarang: loop luar untuk baris, loop dalam untuk kolom
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                int x = col * size; // nomor kolom diubah menjadi piksel
                int y = row * size;
                if (!g2.hitClip(x, y, size, size)) {
                    continue; // petak di luar layar tidak perlu digambar
                }
                if (map[row][col] == WATER) {
                    drawWaves(g2, col, row, x, y);
                } else if (map[row][col] == TREE) {
                    drawTree(g2, col, row, x, y);
                }
            }
        }
    }

    // Tanah tidak pernah berubah, jadi cukup digambar SEKALI ke dalam gambar di memori, lalu gambar itu yang
    // ditampilkan di setiap frame. Alasannya sama dengan gambar static di Coin: tidak mengulang pekerjaan.
    //
    // Layar Windows bisa memakai skala, misalnya 125%. Gambarnya dibuat sesuai skala itu supaya tetap tajam
    private void drawGround(Graphics2D g2, int size) {
        int width = map[0].length * size;
        int height = map.length * size;
        // Untuk pratinjau yang diperkecil, gambarnya tetap dibuat pada ukuran asli (skala 1). Petak yang digambar
        // langsung dalam ukuran pecahan, misalnya 17,8 piksel, meninggalkan garis tipis di antaranya
        double scale = Math.max(1, g2.getTransform().getScaleX());
        if (ground == null || groundScale != scale) {
            ground = createGround(size, (int) Math.ceil(width * scale), (int) Math.ceil(height * scale), scale);
            groundScale = scale;
        }
        g2.drawImage(ground, 0, 0, width, height, null);
    }

    private BufferedImage createGround(int size, int imageWidth, int imageHeight, double scale) {
        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        Theme.smooth(g2);
        g2.scale(scale, scale);
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length; col++) {
                int x = col * size;
                int y = row * size;
                switch (map[row][col]) {
                    case ROAD -> drawRoad(g2, col, row, x, y, size);
                    case WATER -> drawWater(g2, col, row, x, y, size);
                    default -> drawGrass(g2, col, row, x, y, size); // rumput, termasuk di bawah pohon
                }
            }
        }
        g2.dispose();
        return image;
    }

    // Angka 0 sampai 6 yang TETAP untuk petak yang sama. Dipakai untuk memilih hiasan, sehingga peta terlihat
    // bervariasi. Jika memakai angka acak, hiasannya akan berganti di setiap frame
    private int pattern(int col, int row) {
        return (col * 5 + row * 3 + col * row) % 7;
    }

    private boolean isTile(int col, int row, int code) {
        return row >= 0 && row < map.length && col >= 0 && col < map[0].length && map[row][col] == code;
    }

    private void drawGrass(Graphics2D g2, int col, int row, int x, int y, int size) {
        if ((col + row) % 2 == 0) { // pola papan catur yang halus
            g2.setColor(Theme.GRASS);
        } else {
            g2.setColor(GRASS_LIGHT);
        }
        g2.fillRect(x, y, size, size);

        int pattern = pattern(col, row);
        if (pattern == 1 || pattern == 4) { // rumput tinggi
            g2.setColor(GRASS_DARK);
            for (int i = 0; i < 3; i++) {
                g2.fillRect(x + 12 + i * 5, y + 30 - i % 2 * 3, 2, 7 + i % 2 * 3);
            }
        } else if (pattern == 3) { // bunga
            g2.setColor(Color.WHITE);
            g2.fillOval(x + 30, y + 12, 5, 5);
            g2.fillOval(x + 36, y + 12, 5, 5);
            g2.fillOval(x + 33, y + 9, 5, 5);
            g2.fillOval(x + 33, y + 15, 5, 5);
            g2.setColor(Theme.COIN);
            g2.fillOval(x + 33, y + 12, 5, 5);
        }
    }

    private void drawRoad(Graphics2D g2, int col, int row, int x, int y, int size) {
        g2.setColor(new Color(214, 180, 122));
        g2.fillRect(x, y, size, size);
        g2.setColor(new Color(190, 154, 98));
        int pattern = pattern(col, row);
        g2.fillOval(x + 8 + pattern * 3, y + 10 + pattern, 6, 4); // kerikil
        g2.fillOval(x + 32 - pattern * 2, y + 32 - pattern, 5, 4);
        drawEdges(g2, col, row, x, y, size, ROAD, 3);
    }

    private void drawWater(Graphics2D g2, int col, int row, int x, int y, int size) {
        g2.setColor(new Color(70, 145, 205));
        g2.fillRect(x, y, size, size);
        if (pattern(col, row) == 2) { // daun teratai
            g2.setColor(new Color(60, 140, 75));
            g2.fillArc(x + 14, y + 20, 20, 14, 40, 310);
        }
        g2.setColor(new Color(225, 205, 150)); // tepi berpasir
        drawEdges(g2, col, row, x, y, size, WATER, 4);
    }

    private void drawWaves(Graphics2D g2, int col, int row, int x, int y) {
        int shift = (int) (6 * Math.cos((frame + col * 20 + row * 9) / 25.0)); // ombak bergeser kiri kanan
        g2.setColor(new Color(150, 205, 240));
        g2.fillRoundRect(x + 12 + shift, y + 10, 16, 3, 3, 3);
        g2.fillRoundRect(x + 22 - shift, y + 36, 12, 3, 3, 3);
    }

    // Menggambar garis hanya di sisi yang bersebelahan dengan petak jenis lain
    private void drawEdges(Graphics2D g2, int col, int row, int x, int y, int size, int code, int width) {
        if (!isTile(col, row - 1, code)) {
            g2.fillRect(x, y, size, width);
        }
        if (!isTile(col, row + 1, code)) {
            g2.fillRect(x, y + size - width, size, width);
        }
        if (!isTile(col - 1, row, code)) {
            g2.fillRect(x, y, width, size);
        }
        if (!isTile(col + 1, row, code)) {
            g2.fillRect(x + size - width, y, width, size);
        }
    }

    private void drawTree(Graphics2D g2, int col, int row, int x, int y) {
        int sway = (int) Math.round(1.5 * Math.cos(frame / 40.0 + col + row)); // daun bergoyang, batang diam
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillOval(x + 8, y + 38, 32, 9);         // bayangan di tanah
        g2.setColor(new Color(110, 75, 45));
        g2.fillRect(x + 20, y + 26, 8, 18);        // batang
        g2.setColor(new Color(34, 88, 46));
        g2.fillOval(x + 3 + sway, y + 1, 42, 35);  // daun, lapisan gelap
        g2.setColor(new Color(48, 118, 60));
        g2.fillOval(x + 6 + sway, y + 2, 34, 27);  // daun, lapisan terang
        g2.setColor(new Color(78, 150, 84));
        g2.fillOval(x + 11 + sway, y + 6, 13, 8);  // kena cahaya
        if (pattern(col, row) == 5) {              // beberapa pohon berbuah
            g2.setColor(Theme.HEART);
            g2.fillOval(x + 28 + sway, y + 11, 6, 6);
            g2.fillOval(x + 14 + sway, y + 20, 6, 6);
            g2.fillOval(x + 32 + sway, y + 22, 6, 6);
        }
    }
}
