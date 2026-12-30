package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

// MapPreview: gambar kecil dari peta yang sedang dipilih di menu
public class MapPreview extends JComponent {

    private static final int WIDTH_PX = 320;
    private static final int HEIGHT_PX = 240;

    private BufferedImage image; // null = belum ada peta yang dipilih

    public MapPreview() {
        setPreferredSize(new Dimension(WIDTH_PX, HEIGHT_PX));
    }

    // Meminjam kanvas game: ia menggambar dunianya ke BufferedImage, bukan ke layar. Game loop-nya tidak dijalankan.
    // Gambarnya disimpan, jadi peta tidak perlu digambar ulang setiap kali menu bergerak.
    // Peta diperkecil sampai SELURUHNYA muat. Gambarnya dua kali ukuran tampil, supaya tajam di layar berskala
    public void showMap(GamePanel panel) {
        image = new BufferedImage(WIDTH_PX * 2, HEIGHT_PX * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        Theme.smooth(g2);
        double mapWidth = panel.getMapWidth();
        double mapHeight = panel.getMapHeight();
        double scale = Math.min(image.getWidth() / mapWidth, image.getHeight() / mapHeight);
        g2.translate((image.getWidth() - mapWidth * scale) / 2, (image.getHeight() - mapHeight * scale) / 2);
        g2.scale(scale, scale);
        panel.drawWorld(g2);
        g2.dispose();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.drawImage(image, 0, 0, getWidth(), getHeight(), null); // diperkecil mengikuti ukuran komponen
        g2.setColor(new Color(20, 40, 25));
        g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        g2.dispose();
    }
}
