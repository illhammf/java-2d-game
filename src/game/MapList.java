package game;

import java.util.List;

// MapList: daftar peta yang dikenal game. Menambah peta baru cukup dengan membuat filenya di folder maps
// dan menambah satu baris di sini. Menu dan tombol "Peta Berikutnya" mengikuti daftar ini
public class MapList {

    private static final String BROKEN = " (rusak, untuk demo)";

    // List.of membuat daftar yang isinya tidak bisa diubah. Urutannya = urutan bermain
    private static final List<MapChoice> MAPS = List.of(
            new MapChoice("1. Padang Rumput", "maps/map01.txt", "Mudah: musuh patroli dan satu pengejar"),
            new MapChoice("2. Danau Kembar", "maps/map02.txt", "Mudah: slime pelompat di tepi danau"),
            new MapChoice("3. Hutan Hantu", "maps/map03.txt", "Sedang: hantu yang bisa menghilang"),
            new MapChoice("4. Rawa Slime", "maps/map04.txt", "Sedang: jembatan sempit dan banyak slime"),
            new MapChoice("5. Sarang Monster", "maps/map05.txt", "Sulit: semua jenis musuh berkumpul"));

    private static final List<MapChoice> BROKEN_MAPS = List.of(
            new MapChoice("kolom-kurang" + BROKEN, "maps/rusak/kolom-kurang.txt", ""),
            new MapChoice("simbol-salah" + BROKEN, "maps/rusak/simbol-salah.txt", ""),
            new MapChoice("tanpa-koin" + BROKEN, "maps/rusak/tanpa-koin.txt", ""));

    private MapList() {
    }

    public static List<MapChoice> getMaps() { return MAPS; }
    public static List<MapChoice> getBrokenMaps() { return BROKEN_MAPS; }

    // Peta setelah path. Mengembalikan null jika path adalah peta terakhir atau tidak ada di daftar
    public static MapChoice getNext(String path) {
        for (int i = 0; i < MAPS.size() - 1; i++) { // peta terakhir tidak punya peta berikutnya
            if (MAPS.get(i).getPath().equals(path)) {
                return MAPS.get(i + 1);
            }
        }
        return null;
    }

    // Nama peta untuk ditampilkan. Peta di luar daftar ditampilkan dengan lokasi filenya
    public static String getName(String path) {
        for (MapChoice choice : MAPS) {
            if (choice.getPath().equals(path)) {
                return choice.toString();
            }
        }
        return path;
    }
}
