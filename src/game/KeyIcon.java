package game;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;

// KeyIcon: ikon lain yang ditambahi gambar tombol keyboard di sebelah kirinya.
// Class ini MEMBUNGKUS sebuah Icon dan ia sendiri juga Icon (hubungan HAS-A sekaligus IS-A),
// jadi JLabel memakainya seperti ikon biasa dan EntityIcon tidak perlu diubah
public class KeyIcon implements Icon {

    private static final int CAP_SIZE = 16; // ukuran gambar tombol
    private static final int SHIFT = 9;     // ikon aslinya digeser ke kanan supaya tombolnya tidak menutupi
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 11);

    private final Icon icon;
    private final String key;

    public KeyIcon(Icon icon, char key) {
        this.icon = icon;
        this.key = String.valueOf(key); // char menjadi String, karena drawString meminta String
    }

    @Override
    public int getIconWidth() { return icon.getIconWidth() + SHIFT; }

    @Override
    public int getIconHeight() { return icon.getIconHeight(); }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        icon.paintIcon(c, g, x + SHIFT, y);

        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.translate(x, y + (getIconHeight() - CAP_SIZE) / 2);
        g2.setColor(new Color(150, 160, 155));
        g2.fillRoundRect(0, 2, CAP_SIZE, CAP_SIZE, 6, 6); // sisi bawah tombol
        g2.setColor(new Color(245, 248, 245));
        g2.fillRoundRect(0, 0, CAP_SIZE, CAP_SIZE, 6, 6);
        g2.setColor(Theme.PANEL);
        g2.setFont(FONT);
        g2.drawString(key, (CAP_SIZE - g2.getFontMetrics().stringWidth(key)) / 2, 12);
        g2.dispose();
    }
}
