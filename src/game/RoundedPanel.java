package game;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

// RoundedPanel: kotak dengan sudut melengkung, dipakai oleh menu dan overlay
public class RoundedPanel extends JPanel {

    private static final int ARC = 28;

    public RoundedPanel(LayoutManager layout, int padding) {
        super(layout);
        setOpaque(false); // sudutnya harus tembus pandang, jadi latarnya digambar sendiri
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.setColor(Theme.BOX);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
        g2.setColor(Theme.BUTTON);
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, ARC, ARC);
        g2.dispose();
    }
}
