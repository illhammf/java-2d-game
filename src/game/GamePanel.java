package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

// GamePanel adalah kanvas game. "extends JPanel" = mewarisi kemampuan JPanel
// (inheritance dibahas lengkap di Tahap 07)
public class GamePanel extends JPanel {

    // membuat OBJEK player dari CLASS Player
    private final Player player = new Player(376, 276);

    // constructor: dijalankan sekali saat objek GamePanel dibuat
    public GamePanel() {
        setPreferredSize(new Dimension(800, 600)); // lebar 800, tinggi 600 piksel
        setBackground(new Color(99, 155, 86));     // warna rumput (R, G, B)
    }

    // dipanggil otomatis oleh Swing setiap kali panel perlu digambar
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);         // bersihkan layar dan gambar latar
        Graphics2D g2 = (Graphics2D) g;  // Graphics2D = "kuas" yang fiturnya lebih lengkap
        player.draw(g2);                 // minta objek player menggambar dirinya
    }
}