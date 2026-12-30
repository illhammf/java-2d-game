package game;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;

// EntityIcon: memakai gambar sebuah entity sebagai ikon di JLabel.
// IMPLEMENTS Icon: JLabel hanya tahu bahwa sebuah Icon punya ukuran dan bisa digambar. Karena entity menggambar
// dirinya sendiri lewat draw, satu class ini cukup untuk koin, ramuan, pemain, dan semua musuh
public class EntityIcon implements Icon {

    private final Entity entity; // dibuat di posisi (0, 0) dan tidak pernah dipindahkan
    private final int size;

    public EntityIcon(Entity entity, int size) {
        this.entity = entity;
        this.size = size;
    }

    // Memajukan animasi. Ikon yang tidak memanggil method ini tampil diam
    public void nextFrame() {
        entity.nextFrame();
    }

    @Override
    public int getIconWidth() { return size; }

    @Override
    public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.translate(x, y);
        double scale = (double) size / entity.getSize(); // cast: tanpa ini hasil pembagian int dibulatkan
        g2.scale(scale, scale);
        entity.draw(g2);
        g2.dispose();
    }
}
