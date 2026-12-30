package game; // class ini berada di folder (package) "game"

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;       // JFrame = jendela aplikasi
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

// Main adalah titik awal program.
//
// Di Tahap 01 isi main diberikan sebagai "kerangka siap pakai". Sekarang setiap barisnya bisa dijelaskan
public class Main {

    private static final String DEFAULT_MAP = "maps/map01.txt";

    // args berisi kata yang ditulis setelah nama class di terminal, contoh:
    //   java -cp out game.Main maps/rusak/kolom-kurang.txt   -> args[0] = "maps/rusak/kolom-kurang.txt"
    // Peta itu menjadi pilihan awal di menu.
    //
    // Lokasi peta bersifat RELATIF: dihitung dari folder tempat perintah java dijalankan,
    // bukan dari letak file .class. Karena itu jalankan dari folder utama repository
    public static void main(String[] args) {
        String mapPath;
        if (args.length > 0) { // diperiksa dulu, supaya args[0] tidak melempar exception
            mapPath = args[0];
        } else {
            mapPath = DEFAULT_MAP;
        }

        // EVENT DISPATCH THREAD (EDT): satu thread milik Swing yang menggambar komponen dan menjalankan
        // semua listener, bergantian satu per satu. Method main berjalan di thread LAIN, sedangkan komponen
        // Swing hanya aman disentuh dari EDT. invokeLater menitipkan pekerjaan ini ke antrean EDT.
        // "() -> createWindow(mapPath)" adalah lambda untuk interface Runnable (sama seperti game loop)
        SwingUtilities.invokeLater(() -> createWindow(mapPath));
    }

    private static void createWindow(String mapPath) {
        useSystemLook(); // sebelum komponen dibuat, karena komponen mengambil tampilannya saat dibuat

        JFrame window = new JFrame("Java 2D Game"); // object jendela, tulisan = judul di bingkainya
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // bawaan: tombol X hanya MENYEMBUNYIKAN jendela
        window.setResizable(false); // ukuran kanvas tetap, jadi jendela tidak boleh ditarik

        // Tahap 01 memasang GamePanel langsung ke jendela. Sekarang yang dipasang adalah wadah semua layar
        ScreenManager screens = new ScreenManager(mapPath, new ScoreBoard(ScoreBoard.DEFAULT_PATH));
        window.add(screens);
        SoundPlayer.start();

        // Menekan tombol X di tengah Pengambilan Nilai tetap harus tercatat, jadi ScreenManager diberi tahu
        // sebelum program berakhir. WindowAdapter sama seperti KeyAdapter: isinya kosong, timpa yang perlu saja.
        // Kurung kurawal setelah "new WindowAdapter()" membuat class turunan TANPA NAMA yang dipakai sekali di sini
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                screens.close();
            }
        });

        window.pack();                      // ukuran jendela = preferred size isinya + bingkai
        window.setVisible(true);            // jendela baru benar-benar muncul di sini
        window.pack();                      // hitung ulang ukuran setelah bingkai jendela tampil
        window.setLocationRelativeTo(null); // null = relatif terhadap layar, yaitu di tengahnya

        screens.showMenu(); // setelah jendela tampil, karena fokus hanya bisa diberikan ke komponen yang terlihat
    }

    // LOOK AND FEEL = gaya gambar komponen. Bawaan Java bernama Metal; di sini dipakai gaya sistem operasi.
    // Method ini melempar CHECKED exception (Tahap 09). Kegagalannya tidak penting: game tetap bisa dimainkan
    // dengan tampilan bawaan, jadi cukup dicatat dan program dilanjutkan.
    // Tanda | = satu catch untuk dua jenis exception
    private static void useSystemLook() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("Tampilan sistem tidak bisa dipakai, memakai tampilan bawaan: " + e.getMessage());
        }
    }
}
