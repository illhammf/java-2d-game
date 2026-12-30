package game;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ScoreEntry: satu baris di papan nilai. Semua atribut FINAL, karena hasil yang sudah terjadi tidak berubah.
//
// IMPLEMENTS Comparable: object ini tahu cara membandingkan dirinya dengan ScoreEntry lain,
// sehingga Collections.sort bisa mengurutkan daftarnya
public class ScoreEntry implements Comparable<ScoreEntry> {

    // File CSV: satu baris per hasil, kolomnya dipisah titik koma. Excel berbahasa Indonesia langsung mengenalinya
    static final String HEADER = "Nama;Nilai;Level;Peta;Hasil;Waktu (detik);Batas (detik);Tanggal";
    private static final String SEPARATOR = ";";
    private static final int COLUMN_COUNT = 8;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String name;
    private final int score;
    private final Difficulty level;
    private final String mapName;
    private final String result; // Menang, Kalah, Waktu habis, atau Berhenti
    private final int seconds;   // waktu yang terpakai
    private final int timeLimit; // batas waktunya, 0 = tanpa batas. Tanpa ini, hasil yang waktunya berbeda tampak setara
    private final String date;

    // Untuk hasil baru: tanggalnya diisi waktu sekarang
    public ScoreEntry(String name, int score, Difficulty level, String mapName, String result, int seconds,
                      int timeLimit) {
        this(name, score, level, mapName, result, seconds, timeLimit, LocalDateTime.now().format(DATE_FORMAT));
    }

    // Private: hanya dipakai constructor di atas dan fromLine
    private ScoreEntry(String name, int score, Difficulty level, String mapName, String result, int seconds,
                       int timeLimit, String date) {
        this.name = name;
        this.score = score;
        this.level = level;
        this.mapName = mapName;
        this.result = result;
        this.seconds = seconds;
        this.timeLimit = timeLimit;
        this.date = date;
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public Difficulty getLevel() { return level; }
    public String getMapName() { return mapName; }
    public String getResult() { return result; }
    public int getSeconds() { return seconds; }
    public int getTimeLimit() { return timeLimit; }
    public String getDate() { return date; }

    // Object -> satu baris teks. Titik koma di dalam nama peta diganti, karena akan terbaca sebagai batas kolom
    public String toLine() {
        return String.join(SEPARATOR, name.replace(SEPARATOR, ","), String.valueOf(score), level.toString(),
                mapName.replace(SEPARATOR, ","), result, String.valueOf(seconds), String.valueOf(timeLimit), date);
    }

    // Satu baris teks -> object. Melempar IllegalArgumentException jika isinya tidak sesuai, misalnya karena
    // filenya pernah diubah manual. NumberFormatException dari parseInt adalah turunan exception itu,
    // jadi pemanggil cukup menangkap satu jenis saja
    public static ScoreEntry fromLine(String line) {
        String[] parts = line.split(SEPARATOR);
        if (parts.length != COLUMN_COUNT) {
            throw new IllegalArgumentException("Jumlah kolom " + parts.length + ", seharusnya " + COLUMN_COUNT);
        }
        return new ScoreEntry(parts[0], Integer.parseInt(parts[1]), Difficulty.fromLabel(parts[2]), parts[3],
                parts[4], Integer.parseInt(parts[5]), Integer.parseInt(parts[6]), parts[7]);
    }

    // Aturan urutan: nilai terbesar dulu. Jika sama, level tersulit dulu. Jika masih sama, yang tercepat dulu.
    // Hasil negatif = object ini di depan, positif = di belakang
    @Override
    public int compareTo(ScoreEntry other) {
        if (score != other.score) {
            return other.score - score;
        }
        if (level != other.level) {
            return other.level.compareTo(level); // enum sudah Comparable, urutannya sesuai penulisan di Difficulty
        }
        return seconds - other.seconds;
    }
}
