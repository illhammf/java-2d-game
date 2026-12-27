package game;

// CUSTOM EXCEPTION: jenis kesalahan buatan sendiri, khusus untuk isi file peta yang salah.
//
// "extends Exception" menjadikannya CHECKED: compiler MEMAKSA pemanggil menangkapnya (try-catch)
// atau meneruskannya (throws). Cocok untuk masalah dari luar program, seperti file yang salah ketik.
// Turunan RuntimeException bersifat UNCHECKED: tidak dipaksa, biasanya karena kesalahan di kode
public class MapFormatException extends Exception {

    private final int line; // nomor baris yang salah, dimulai dari 1. Nilai 0 = kesalahan seluruh file

    // Untuk kesalahan yang letaknya jelas, contoh: "Baris 4: jumlah kolom 15, seharusnya 16"
    public MapFormatException(int line, String detail) {
        super("Baris " + line + ": " + detail); // pesan disimpan oleh Exception, dibaca lewat getMessage()
        this.line = line;
    }

    // Untuk kesalahan yang tidak punya nomor baris, contoh: tidak ada koin di seluruh peta
    public MapFormatException(String detail) {
        super(detail);
        this.line = 0;
    }

    public int getLine() {
        return line;
    }
}
