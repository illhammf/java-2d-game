package game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ScoreBoard: papan nilai yang tersimpan di file, sehingga tetap ada setelah game ditutup.
// Isinya nama mahasiswa, jadi folder hasil/ masuk .gitignore dan tidak ikut ter-push ke GitHub
public class ScoreBoard {

    static final String DEFAULT_PATH = "hasil/papan-nilai.csv";

    private final File file;
    private int skippedLines; // baris yang tidak bisa dibaca pada pemanggilan load terakhir

    // Hasil yang belum masuk file. Excel MENGUNCI file yang sedang dibukanya, jadi menyimpan bisa gagal.
    // Nilai mahasiswa tidak boleh hilang karena itu: hasilnya menunggu di sini, lalu dicoba lagi nanti
    private final List<ScoreEntry> unsaved = new ArrayList<>();

    public ScoreBoard(String path) {
        file = new File(path);
    }

    public String getPath() { return file.getPath(); }
    public int getSkippedLines() { return skippedLines; }

    public void add(ScoreEntry entry) {
        unsaved.add(entry);
    }

    // Menulis semua hasil yang menunggu. Mengembalikan false jika filenya tidak bisa ditulis
    public boolean save() {
        if (unsaved.isEmpty()) {
            return true;
        }
        try {
            write();
            unsaved.clear(); // hanya sampai di sini jika tidak ada exception
            return true;
        } catch (IOException e) {
            System.err.println("Papan nilai belum tersimpan: " + e.getMessage());
            return false;
        }
    }

    private void write() throws IOException {
        file.getAbsoluteFile().getParentFile().mkdirs(); // membuat folder hasil jika belum ada
        boolean isNew = !file.exists();
        // FileWriter dengan parameter true = APPEND: menambah di akhir file, hasil yang lama tidak ditimpa
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (isNew) {
                writer.write(ScoreEntry.HEADER);
                writer.newLine();
            }
            for (ScoreEntry entry : unsaved) {
                writer.write(entry.toLine());
                writer.newLine();
            }
        }
    }

    // Membaca semua hasil, terurut dari yang terbaik. File yang belum ada = papan nilai masih kosong
    public List<ScoreEntry> load() throws IOException {
        List<ScoreEntry> entries = new ArrayList<>(unsaved);
        skippedLines = 0;
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line = reader.readLine();
                while (line != null) {
                    if (!line.isBlank() && !line.equals(ScoreEntry.HEADER)) {
                        addLine(entries, line);
                    }
                    line = reader.readLine();
                }
            }
        }
        Collections.sort(entries); // memakai compareTo milik ScoreEntry
        return entries;
    }

    // Satu baris yang rusak tidak boleh menghilangkan semua hasil lain, jadi baris itu dilewati dan dihitung
    private void addLine(List<ScoreEntry> entries, String line) {
        try {
            entries.add(ScoreEntry.fromLine(line));
        } catch (IllegalArgumentException e) {
            skippedLines++;
        }
    }
}
