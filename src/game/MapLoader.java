package game;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// MapLoader membaca file peta dan memeriksa isinya.
// Class ini hanya MELAPORKAN kesalahan lewat exception. Yang memutuskan tindakannya adalah
// pemanggil (GamePanel), karena hanya pemanggil yang tahu apakah game masih bisa dilanjutkan
public class MapLoader {

    // Simbol di file peta. Petak di bawah pemain, koin, ramuan, dan musuh dianggap rumput.
    // Sejak Tahap 13 simbol C hanya menentukan JUMLAH koin. Tempatnya diacak setiap permainan dimulai
    static final char TREE = '#';
    static final char GRASS = '.';
    static final char ROAD = '=';
    static final char WATER = '~';
    static final char PLAYER = 'P';
    static final char COIN = 'C';
    static final char POTION_HEAL = 'R';
    static final char POTION_SPEED = 'K';
    static final char POTION_SHIELD = 'T';
    static final char ENEMY_HORIZONTAL = 'E';
    static final char ENEMY_VERTICAL = 'V';
    static final char CHASER = 'H';
    static final char SLIME = 'S';
    static final char BAT = 'B';
    static final char GHOST = 'G';

    // Peta cadangan berupa teks, isinya sama dengan maps/map01.txt.
    // Tanda """ adalah TEXT BLOCK: String yang boleh ditulis dalam beberapa baris
    private static final String FALLBACK = """
            ########################
            #..........=...........#
            #.R..C..#..=C.V#.....K.#
            #C.##...#..=...#.C.##..#
            #..#.......=........#..#
            #..E....C..=...........#
            #.#...#....=.....#...#.#
            #.C........=...........#
            #======================#
            #..........=P..........#
            #..........=......C....#
            #H#.#.#....=.....#.#.#.#
            #...C......=........EC.#
            #..#...##..=...##...#..#
            #..##...#V.=...#...##..#
            #.T.....#..=...#.....R.#
            #.........C=...........#
            ########################""";

    // THROWS: mengumumkan bahwa method ini bisa gagal dengan dua cara, dan pemanggil wajib mengurusnya.
    //   IOException        = file tidak ada atau tidak bisa dibaca
    //   MapFormatException = file terbaca, tetapi isinya salah
    public static MapData load(String path) throws IOException, MapFormatException {
        List<String> lines = new ArrayList<>(); // kosong dulu, bertambah setiap kali add dipanggil

        // TRY-WITH-RESOURCES: reader yang dibuat di dalam kurung ditutup OTOMATIS saat blok selesai,
        // baik berhasil maupun gagal. File yang tidak ditutup bisa tetap terkunci oleh program
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            while (line != null) { // readLine mengembalikan null jika isi file sudah habis
                lines.add(line);
                line = reader.readLine();
            }
        }
        return parse(lines);
    }

    // Peta cadangan diurai oleh parser yang SAMA, jadi aturannya tidak ditulis dua kali
    public static MapData loadFallback() {
        List<String> lines = List.of(FALLBACK.split("\n")); // memecah teks menjadi satu String per baris
        try {
            return parse(lines);
        } catch (MapFormatException e) {
            // Teks ini ada di dalam kode. Jika salah, penyebabnya programmer, bukan file pengguna,
            // jadi diganti dengan exception UNCHECKED yang menghentikan program.
            // e ikut dikirim supaya penyebab aslinya tetap tercatat
            throw new IllegalStateException("Peta cadangan di MapLoader salah", e);
        }
    }

    // Memeriksa semua baris, lalu mengubahnya menjadi MapData
    private static MapData parse(List<String> lines) throws MapFormatException {
        int count = lines.size();
        if (count == 0) {
            throw new MapFormatException(1, "file peta kosong");
        }
        // Peta boleh lebih besar dari layar, karena ada kamera. Yang ditolak hanya peta yang lebih KECIL,
        // sebab sisa layarnya akan kosong
        if (count < GamePanel.ROWS) {
            throw new MapFormatException(count + 1,
                    "tidak ada, peta hanya " + count + " baris, minimal " + GamePanel.ROWS);
        }
        int columns = lines.get(0).length(); // baris pertama menentukan lebar peta, baris lain harus sama
        if (columns < GamePanel.COLUMNS) {
            throw new MapFormatException(1, "jumlah kolom " + columns + ", minimal " + GamePanel.COLUMNS);
        }

        // Di Tahap 09 peta dibaca DUA KALI: putaran pertama hanya menghitung, karena ukuran array
        // harus diketahui sebelum array dibuat. ArrayList bertambah sendiri, jadi cukup SATU putaran
        // dan tidak ada lagi nomor kotak yang harus dinaikkan dengan tangan
        int[][] tiles = new int[count][columns]; // ukurannya sudah pasti, jadi tetap array
        EntitySpawn player = null;
        List<EntitySpawn> coins = new ArrayList<>();
        List<EntitySpawn> potions = new ArrayList<>();
        List<EntitySpawn> enemies = new ArrayList<>();
        for (int row = 0; row < count; row++) {
            String line = lines.get(row);
            int lineNumber = row + 1; // indeks mulai dari 0, nomor baris di editor mulai dari 1
            if (line.length() != columns) {
                throw new MapFormatException(lineNumber,
                        "jumlah kolom " + line.length() + ", seharusnya " + columns);
            }
            for (int col = 0; col < columns; col++) {
                char symbol = line.charAt(col);
                switch (symbol) {
                    case GRASS -> { } // tidak perlu diisi, nilai awal petak sudah 0 = rumput
                    case TREE -> tiles[row][col] = TileMap.TREE;
                    case ROAD -> tiles[row][col] = TileMap.ROAD;
                    case WATER -> tiles[row][col] = TileMap.WATER;
                    case COIN -> coins.add(new EntitySpawn(symbol, col, row));
                    case POTION_HEAL, POTION_SPEED, POTION_SHIELD ->
                            potions.add(new EntitySpawn(symbol, col, row));
                    case ENEMY_HORIZONTAL, ENEMY_VERTICAL, CHASER, SLIME, BAT, GHOST ->
                            enemies.add(new EntitySpawn(symbol, col, row));
                    case PLAYER -> {
                        if (player != null) {
                            throw new MapFormatException(lineNumber, "ada P kedua, seharusnya hanya satu");
                        }
                        player = new EntitySpawn(symbol, col, row);
                    }
                    default -> throw new MapFormatException(lineNumber,
                            "simbol '" + symbol + "' di kolom " + (col + 1) + " tidak dikenal");
                }
            }
        }
        if (player == null) {
            throw new MapFormatException("Tidak ada P (posisi awal pemain)");
        }
        if (coins.isEmpty()) {
            throw new MapFormatException("Tidak ada C (koin), minimal satu");
        }
        return new MapData(tiles, player, coins, potions, enemies);
    }
}
