package game; // class ini berada di folder (package) "game"

import javax.swing.JFrame;       // JFrame = jendela aplikasi
import javax.swing.SwingUtilities;

// Main adalah titik awal program
public class Main {

    public static void main(String[] args) {
        // invokeLater: tampilan Swing dibuat di thread khusus GUI (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Java 2D Game");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(false);

            GamePanel gamePanel = new GamePanel();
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