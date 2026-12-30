package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

// WavyTitle: judul yang hurufnya bergelombang naik turun
public class WavyTitle extends JComponent {

    private final String text;
    private int frame;

    public WavyTitle(String text, int width, int height) {
        this.text = text;
        setPreferredSize(new Dimension(width, height));
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 56));
    }

    public void nextFrame() {
        frame++;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        FontMetrics metrics = g2.getFontMetrics(getFont()); // pengukur lebar huruf
        g2.setFont(getFont());
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int baseY = getHeight() / 2 + metrics.getAscent() / 2;

        for (int i = 0; i < text.length(); i++) {
            String letter = text.substring(i, i + 1);
            int y = baseY + (int) (5 * Math.cos(frame / 12.0 - i * 0.6)); // tiap huruf sedikit terlambat
            g2.setColor(new Color(60, 40, 10));
            g2.drawString(letter, x + 3, y + 4); // bayangan
            g2.setColor(Theme.COIN);
            g2.drawString(letter, x, y);
            x += metrics.stringWidth(letter);
        }
        g2.dispose();
    }
}
