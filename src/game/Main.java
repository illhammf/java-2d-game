package game; // class ini berada di folder (package) "game"

import javax.swing.JFrame;       // JFrame = jendela aplikasi
import javax.swing.SwingUtilities;

// Main adalah titik awal program
public class Main {

    private static final String DEFAULT_MAP = "maps/map01.txt";

    // args berisi kata yang ditulis setelah nama class di terminal, contoh:
    //   java -cp out game.Main maps/rusak/kolom-kurang.txt   -> args[0] = "maps/rusak/kolom-kurang.txt"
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

        // invokeLater: tampilan Swing dibuat di thread khusus GUI (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Java 2D Game");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);

            GamePanel gamePanel = new GamePanel(mapPath);
            window.add(gamePanel);
            window.pack();

            window.setVisible(true);
            window.pack();                      // hitung ulang ukuran setelah bingkai jendela tampil
            window.setLocationRelativeTo(null); // posisikan di tengah layar

            gamePanel.requestFocusInWindow(); // agar tombol keyboard diterima panel
            gamePanel.startGame();            // mulai game loop
        });
    }
}