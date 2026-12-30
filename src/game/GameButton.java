package game;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

// GameButton: JButton dengan gambar sendiri. Klik, Enter, dan ActionListener tetap diwarisi dari JButton;
// yang ditulis ulang hanya tampilannya
public class GameButton extends JButton {

    private static final int DEPTH = 5; // tebal bagian bawah tombol, dalam piksel
    private static final int ARC = 16;  // kelengkungan sudut

    private final Color color;

    public GameButton(String text, Color color) {
        super(text);
        this.color = color;
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        setForeground(Theme.TEXT);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9 + DEPTH, 18));
        // Tampilan bawaan dimatikan, karena digantikan oleh paintComponent di bawah
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        addActionListener(e -> SoundPlayer.play(Sound.CLICK)); // satu tombol boleh punya beberapa listener
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int faceHeight = getHeight() - DEPTH;

        g2.setColor(color.darker());
        g2.fillRoundRect(0, DEPTH, getWidth(), faceHeight, ARC, ARC); // sisi bawah yang lebih gelap

        // ButtonModel menyimpan keadaan tombol: ditekan, atau penunjuk mouse berada di atasnya
        if (getModel().isPressed()) {
            g2.translate(0, DEPTH - 1); // permukaan turun, seolah benar-benar tertekan
        }
        if (getModel().isRollover()) {
            g2.setColor(color.brighter());
        } else {
            g2.setColor(color);
        }
        g2.fillRoundRect(0, 0, getWidth(), faceHeight, ARC, ARC);
        if (isFocusOwner() || isDefaultButton()) { // garis tepi menandai tombol yang ditekan oleh Enter
            g2.setColor(Theme.COIN);
            g2.drawRoundRect(1, 1, getWidth() - 3, faceHeight - 3, ARC, ARC);
        }
        super.paintComponent(g2); // JButton menulis teksnya di atas permukaan
        g2.dispose();
    }
}
