package game; // class ini berada di folder (package) "game"

import javax.swing.JFrame;       // JFrame = jendela aplikasi
import javax.swing.SwingUtilities;

// Main adalah titik awal program
public class Main {

    public static void main(String[] args) {
        // invokeLater: tampilan Swing dibuat di thread khusus GUI (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Java 2D Game"); // membuat objek jendela
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // tombol X = program berhenti
            window.setResizable(false); // ukuran jendela dikunci

            GamePanel gamePanel = new GamePanel(); // objek "kanvas" tempat menggambar
            window.add(gamePanel);                 // kanvas dipasang ke jendela
            window.pack();                         // ukuran jendela mengikuti ukuran kanvas

            window.setLocationRelativeTo(null); // jendela muncul di tengah layar
            window.setVisible(true);            // tampilkan jendela
        });
    }
}