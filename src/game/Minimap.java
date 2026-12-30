package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

// Minimap: seluruh peta dalam ukuran kecil di pojok kanan bawah
public class Minimap {

    private static final int WIDTH_PX = 160;
    private static final int MARGIN = 10; // jarak dari tepi kanvas
    private static final int DOT_SIZE = 5;

    private final BufferedImage image; // satu petak = satu piksel, dibuat sekali karena petanya tidak berubah
    private final double scale;        // dari piksel peta ke piksel minimap
    private final Rectangle area;

    public Minimap(TileMap map) {
        image = new BufferedImage(map.getColumns(), map.getRows(), BufferedImage.TYPE_INT_RGB);
        for (int row = 0; row < map.getRows(); row++) {
            for (int col = 0; col < map.getColumns(); col++) {
                image.setRGB(col, row, map.getMapColor(col, row).getRGB());
            }
        }
        scale = (double) WIDTH_PX / (map.getColumns() * GamePanel.TILE_SIZE);
        int height = (int) (map.getRows() * GamePanel.TILE_SIZE * scale); // perbandingan sisinya mengikuti peta
        area = new Rectangle(GamePanel.WIDTH_PX - WIDTH_PX - MARGIN, GamePanel.HEIGHT_PX - height - MARGIN,
                WIDTH_PX, height);
    }

    public Rectangle getArea() {
        return new Rectangle(area); // salinan, supaya posisi minimap tidak bisa diubah dari luar
    }

    // view = bagian peta yang sedang terlihat di layar, dalam piksel peta
    public void draw(Graphics2D g2, List<Entity> entities, Player player, Rectangle view) {
        g2.setColor(Theme.BOX);
        g2.fillRoundRect(area.x - 4, area.y - 4, area.width + 8, area.height + 8, 8, 8);

        // Gambar satu piksel per petak dibesarkan. NEAREST_NEIGHBOR = tepi petaknya tetap tegas, tidak dikaburkan
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(image, area.x, area.y, area.width, area.height, null);

        // Setiap entity menentukan warnanya sendiri, jadi musuh jenis baru otomatis muncul di minimap (POLYMORPHISM)
        for (Entity e : entities) {
            Color color = e.getMapColor();
            if (color != null) { // null = tidak ditampilkan, misalnya tulisan dan percikan
                drawDot(g2, e, color, DOT_SIZE);
            }
        }
        drawDot(g2, player, Color.BLACK, DOT_SIZE + 4); // pemain paling besar dan bergaris tepi
        drawDot(g2, player, Color.WHITE, DOT_SIZE + 2);

        g2.setColor(new Color(255, 255, 255, 170));
        g2.drawRect(area.x + toMap(view.x), area.y + toMap(view.y), toMap(view.width) - 1, toMap(view.height) - 1);
    }

    private void drawDot(Graphics2D g2, Entity e, Color color, int size) {
        int centerX = area.x + toMap(e.getX() + e.getSize() / 2);
        int centerY = area.y + toMap(e.getY() + e.getSize() / 2);
        g2.setColor(color);
        g2.fillOval(centerX - size / 2, centerY - size / 2, size, size);
    }

    private int toMap(int worldPixels) {
        return (int) (worldPixels * scale);
    }
}
