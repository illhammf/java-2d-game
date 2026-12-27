package game;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

// MapLoader membaca file peta dan memeriksa isinya.
// Class ini hanya MELAPORKAN kesalahan lewat exception. Yang memutuskan tindakannya adalah
// pemanggil (GamePanel), karena hanya pemanggil yang tahu apakah game masih bisa dilanjutkan
public class MapLoader {

    // Simbol di file peta. Petak di bawah P, C, E, V, dan H dianggap rumput
    static final char TREE = '#';
    static final char GRASS = '.';
    static final char ROAD = '=';
    static final char PLAYER = 'P';
    static final char COIN = 'C';
    static final char ENEMY_HORIZONTAL = 'E';
    static final char ENEMY_VERTICAL = 'V';
    static final char CHASER = 'H';

    // Peta cadangan berupa teks, isinya sama dengan maps/map01.txt.
    // Tanda """ adalah TEXT BLOCK: String yang boleh ditulis dalam beberapa baris
    private static final String FALLBACK = """
            ################
            #.....C=.....CV#
            #.##...=.C..#..#
            #.#E...=....#..#
            #......=.......#
            #==============#
            #.C....=P...C..#
            #...#..=.....E.#
            #..##..=..###..#
            #H...C.=.C.....#
            #......=.....C.#
            ################""";

    // THROWS: mengumumkan bahwa method ini bisa gagal dengan dua cara, dan pemanggil wajib mengurusnya.
    //   IOException        = file tidak ada atau tidak bisa dibaca
    //   MapFormatException = file terbaca, tetapi isinya salah
    public static MapData load(String path) throws IOException, MapFormatException {
        String[] lines = new String[GamePanel.ROWS];
        int count = 0;

        // TRY-WITH-RESOURCES: reader yang dibuat di dalam kurung ditutup OTOMATIS saat blok selesai,
        // baik berhasil maupun gagal. File yang tidak ditutup bisa tetap terkunci oleh program
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            while (line != null) { // readLine mengembalikan null jika isi file sudah habis
                if (count == lines.length) {
                    throw new MapFormatException(count + 1, "baris berlebih, seharusnya " + GamePanel.ROWS);
                }
                lines[count] = line;
                count++;
                line = reader.readLine();
            }
        }
        return parse(lines, count);
    }

    // Peta cadangan diurai oleh parser yang SAMA, jadi aturannya tidak ditulis dua kali
    public static MapData loadFallback() {
        String[] lines = FALLBACK.split("\n"); // memecah teks menjadi satu String per baris
        try {
            return parse(lines, lines.length);
        } catch (MapFormatException e) {
            // Teks ini ada di dalam kode. Jika salah, penyebabnya programmer, bukan file pengguna,
            // jadi diganti dengan exception UNCHECKED yang menghentikan program.
            // e ikut dikirim supaya penyebab aslinya tetap tercatat
            throw new IllegalStateException("Peta cadangan di MapLoader salah", e);
        }
    }

    // Memeriksa semua baris, lalu mengubahnya menjadi MapData
    private static MapData parse(String[] lines, int count) throws MapFormatException {
        if (count == 0) {
            throw new MapFormatException(1, "file peta kosong");
        }
        if (count < GamePanel.ROWS) {
            throw new MapFormatException(count + 1,
                    "tidak ada, peta hanya " + count + " baris, seharusnya " + GamePanel.ROWS);
        }

        // PUTARAN 1: periksa simbol sambil menghitung, karena ukuran array harus diketahui
        // sebelum array dibuat. ArrayList di Tahap 10 bisa bertambah sendiri tanpa dihitung dulu
        int playerCount = 0;
        int coinCount = 0;
        int enemyCount = 0;
        for (int row = 0; row < GamePanel.ROWS; row++) {
            String line = lines[row];
            int lineNumber = row + 1; // indeks mulai dari 0, nomor baris di editor mulai dari 1
            if (line.length() != GamePanel.COLUMNS) {
                throw new MapFormatException(lineNumber,
                        "jumlah kolom " + line.length() + ", seharusnya " + GamePanel.COLUMNS);
            }
            for (int col = 0; col < GamePanel.COLUMNS; col++) {
                char symbol = line.charAt(col);
                switch (symbol) {
                    case TREE, GRASS, ROAD -> { } // petak biasa, tidak perlu dihitung
                    case COIN -> coinCount++;
                    case ENEMY_HORIZONTAL, ENEMY_VERTICAL, CHASER -> enemyCount++;
                    case PLAYER -> {
                        playerCount++;
                        if (playerCount > 1) {
                            throw new MapFormatException(lineNumber, "ada P kedua, seharusnya hanya satu");
                        }
                    }
                    default -> throw new MapFormatException(lineNumber,
                            "simbol '" + symbol + "' di kolom " + (col + 1) + " tidak dikenal");
                }
            }
        }
        if (playerCount == 0) {
            throw new MapFormatException("Tidak ada P (posisi awal pemain)");
        }
        if (coinCount == 0) {
            throw new MapFormatException("Tidak ada C (koin), minimal satu");
        }

        // PUTARAN 2: ukuran sudah diketahui, buat array lalu isi.
        // Peta dibaca dua kali dan nomor kotaknya harus diurus sendiri: repot, tetapi begitulah array
        int[][] tiles = new int[GamePanel.ROWS][GamePanel.COLUMNS]; // nilai awal 0 = rumput
        EntitySpawn player = null;
        EntitySpawn[] coins = new EntitySpawn[coinCount];
        EntitySpawn[] enemies = new EntitySpawn[enemyCount];
        int nextCoin = 0;  // nomor kotak kosong berikutnya
        int nextEnemy = 0;
        for (int row = 0; row < GamePanel.ROWS; row++) {
            for (int col = 0; col < GamePanel.COLUMNS; col++) {
                char symbol = lines[row].charAt(col);
                switch (symbol) {
                    case TREE -> tiles[row][col] = TileMap.TREE;
                    case ROAD -> tiles[row][col] = TileMap.ROAD;
                    case PLAYER -> player = new EntitySpawn(symbol, col, row);
                    case COIN -> {
                        coins[nextCoin] = new EntitySpawn(symbol, col, row);
                        nextCoin++;
                    }
                    case ENEMY_HORIZONTAL, ENEMY_VERTICAL, CHASER -> {
                        enemies[nextEnemy] = new EntitySpawn(symbol, col, row);
                        nextEnemy++;
                    }
                    default -> { } // rumput: tetap 0
                }
            }
        }
        return new MapData(tiles, player, coins, enemies);
    }
}
