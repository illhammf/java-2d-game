package demo;

import game.MapFormatException;
import game.Player;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

// ExceptionDemo mencetak contoh exception satu per satu ke terminal.
//
// EXCEPTION = object yang menjelaskan sebuah kegagalan. Ada dua kelompok:
//   UNCHECKED (turunan RuntimeException): biasanya kesalahan di kode, contoh 1 sampai 4.
//     Compiler tidak memaksa menangkapnya. Perbaikan terbaik adalah membetulkan kodenya.
//   CHECKED (turunan Exception lainnya): masalah dari luar program, contoh 5 dan 8.
//     Compiler memaksa: tangkap dengan try-catch, atau teruskan dengan throws.
//
// Contoh 1 sampai 4 sengaja dibuat salah untuk dipelajari. Pada program sungguhan, kesalahan seperti itu
// dicegah dengan pemeriksaan if, bukan dibiarkan terjadi lalu ditangkap
public class ExceptionDemo {

    private static Player savedPlayer; // atribut object yang tidak diisi bernilai null

    public static void main(String[] args) {
        divideByZero();
        parseWrongNumber();
        readOutsideArray();
        useNull();
        readMissingFile();
        showFinally("12");
        showFinally("abc");
        throwManually();
        useCustomException();

        System.out.println();
        System.out.println("Program selesai normal, karena semua exception di atas ditangkap.");
    }

    // 1. UNCHECKED: pembagian int dengan nol
    private static void divideByZero() {
        printTitle("1. ArithmeticException (unchecked)");
        int score = 80;
        int coins = 0;
        try {
            System.out.println("Menghitung 80 / 0 ...");
            int average = score / coins;                 // exception terjadi di sini
            System.out.println("Hasil: " + average);     // DILEWATI, tidak pernah dicetak
        } catch (ArithmeticException e) {
            printCaught(e);
        }
    }

    // 2. UNCHECKED: teks yang bukan angka tidak bisa diubah menjadi int
    private static void parseWrongNumber() {
        printTitle("2. NumberFormatException (unchecked)");
        try {
            System.out.println("Integer.parseInt(\"dua\") ...");
            int number = Integer.parseInt("dua");
            System.out.println("Hasil: " + number);
        } catch (NumberFormatException e) {
            printCaught(e);
        }
    }

    // 3. UNCHECKED: array berukuran 3 hanya punya kotak nomor 0, 1, dan 2
    private static void readOutsideArray() {
        printTitle("3. ArrayIndexOutOfBoundsException (unchecked)");
        int[] numbers = {10, 20, 30};
        try {
            System.out.println("Membaca numbers[3] dari array berukuran 3 ...");
            System.out.println("Hasil: " + numbers[3]);
        } catch (ArrayIndexOutOfBoundsException e) {
            printCaught(e);
        }
    }

    // 4. UNCHECKED: memanggil method lewat reference null. Inilah yang dicegah di Tahap 06
    //    dengan "if (c != null)" sebelum koin digambar
    private static void useNull() {
        printTitle("4. NullPointerException (unchecked, lihat Tahap 06)");
        try {
            System.out.println("savedPlayer bernilai null, lalu getName() dipanggil ...");
            System.out.println("Nama: " + savedPlayer.getName());
        } catch (NullPointerException e) {
            printCaught(e);
        }
    }

    // 5. CHECKED: tanpa try-catch, method ini tidak lolos kompilasi.
    //    FileNotFoundException adalah turunan IOException, jadi yang KHUSUS harus ditulis lebih dulu.
    //    Jika urutannya dibalik, compiler menolak karena catch kedua tidak akan pernah tercapai
    private static void readMissingFile() {
        printTitle("5. IOException (checked)");
        System.out.println("Membuka file tidak-ada.txt ...");
        try (BufferedReader reader = new BufferedReader(new FileReader("tidak-ada.txt"))) {
            System.out.println("Baris pertama: " + reader.readLine());
        } catch (FileNotFoundException e) {
            printCaught(e);
            System.out.println("=> File tidak ditemukan. Masalahnya di luar kode, jadi program harus siap.");
        } catch (IOException e) {
            printCaught(e);
            System.out.println("=> File ada, tetapi gagal dibaca.");
        }
    }

    // 6. FINALLY selalu dijalankan, baik berhasil maupun gagal
    private static void showFinally(String text) {
        printTitle("6. try-catch-finally dengan teks \"" + text + "\"");
        try {
            System.out.println("[try]     mulai");
            int number = Integer.parseInt(text);
            System.out.println("[try]     berhasil, angka = " + number);
        } catch (NumberFormatException e) {
            System.out.println("[catch]   gagal, sisa blok try dilewati");
        } finally {
            System.out.println("[finally] selalu dijalankan");
        }
        System.out.println("[setelah] program lanjut");
    }

    // 7. THROW: melempar exception sendiri ketika menerima nilai yang tidak masuk akal
    private static void throwManually() {
        printTitle("7. throw");
        try {
            System.out.println("checkSpeed(4) ...");
            checkSpeed(4);
            System.out.println("checkSpeed(-1) ...");
            checkSpeed(-1);
            System.out.println("Baris ini dilewati.");
        } catch (IllegalArgumentException e) {
            printCaught(e);
        }
    }

    // IllegalArgumentException bersifat unchecked, jadi "throws" tidak wajib ditulis
    private static void checkSpeed(int speed) {
        if (speed < 1) {
            throw new IllegalArgumentException("Kecepatan " + speed + " tidak boleh kurang dari 1");
        }
        System.out.println("Kecepatan " + speed + " diterima.");
    }

    // 8. CUSTOM EXCEPTION: exception yang sama dengan yang dipakai game saat membaca peta
    private static void useCustomException() {
        printTitle("8. Custom exception: MapFormatException (checked)");
        try {
            System.out.println("Memeriksa baris \"#..#\" yang seharusnya 5 kolom ...");
            checkRow(4, "#..#", 5);
        } catch (MapFormatException e) {
            printCaught(e);
            System.out.println("Nomor baris lewat getLine() : " + e.getLine());
            System.out.println("=> Exception buatan sendiri bisa membawa data tambahan.");
        }
    }

    // THROWS mengumumkan checked exception kepada pemanggil. THROW yang benar-benar melemparnya
    private static void checkRow(int line, String row, int columns) throws MapFormatException {
        if (row.length() != columns) {
            throw new MapFormatException(line, "jumlah kolom " + row.length() + ", seharusnya " + columns);
        }
    }

    private static void printCaught(Exception e) {
        System.out.println("Ditangkap : " + e.getClass().getSimpleName());
        System.out.println("Pesan     : " + e.getMessage());
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }
}
