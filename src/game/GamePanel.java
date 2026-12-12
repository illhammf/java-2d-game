package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

// GamePanel adalah kanvas game
public class GamePanel extends JPanel {

    // KONSTANTA (static final): nilainya tetap, ditulis dengan HURUF_BESAR
    static final int TILE_SIZE = 48; // ukuran satu petak (piksel)
    static final int COLUMNS = 16;   // jumlah petak ke samping
    static final int ROWS = 12;      // jumlah petak ke bawah

    // EXPRESSION: nilai dihitung dari nilai lain
    static final int WIDTH_PX = TILE_SIZE * COLUMNS; // 48 * 16 = 768
    static final int HEIGHT_PX = TILE_SIZE * ROWS;   // 48 * 12 = 576

    // VARIABEL yang menyimpan objek player
    private final Player player;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
        setBackground(new Color(99, 155, 86));

        // variabel lokal: hanya dikenal di dalam constructor ini
        int startX = (WIDTH_PX - TILE_SIZE) / 2;  // posisi tengah horizontal
        int startY = (HEIGHT_PX - TILE_SIZE) / 2; // posisi tengah vertikal

        player = new Player("Ilham Firmansyah", startX, startY, TILE_SIZE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        player.draw(g2);

        // menampilkan isi variabel ke layar
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14)); // lebar huruf sama, jadi teks rata
        g2.drawString("Nama      : " + player.name, 16, 24);   // "+" menggabungkan teks
        g2.drawString("Posisi    : " + player.x + ", " + player.y, 16, 42);
        g2.drawString("Kecepatan : " + player.speed, 16, 60);
        g2.drawString("Energi    : " + player.energy, 16, 78);
        g2.drawString("Hidup     : " + player.alive, 16, 96);
        g2.drawString("Petak     : " + player.getColumn() + ", " + player.getRow(), 16, 114);
    }
}