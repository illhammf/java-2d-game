package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

// ScenePanel: CLASS INDUK untuk semua layar yang berlatar pemandangan bergerak (menu, mode, waktu, papan nilai).
// Alasannya sama dengan Entity di Tahap 07: ukuran, animasi, dan latar yang sama cukup ditulis sekali
public abstract class ScenePanel extends JPanel {

    private static final int FRAME_DELAY = 25; // milidetik, sekitar 40 gambar per detik

    private final MenuScene scene; // satu object dipakai bersama, jadi pelarinya tidak mengulang saat layar berganti
    private final Timer animationTimer = new Timer(FRAME_DELAY, e -> animate());

    protected ScenePanel(LayoutManager layout, MenuScene scene) {
        super(layout);
        this.scene = scene;
        // Ukurannya sama dengan layar game, supaya jendela tidak berubah ukuran saat berpindah layar
        setPreferredSize(new Dimension(GameScreen.WIDTH_PX, GameScreen.HEIGHT_PX));
    }

    // ---- ANIMASI: Swing Timer hanya berjalan selama layarnya terlihat ----
    public void startAnimation() { animationTimer.start(); }
    public void stopAnimation() { animationTimer.stop(); }

    // Turunan boleh menimpanya untuk menggerakkan bagian lain, misalnya judul di menu
    protected void animate() {
        scene.update();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        scene.draw(g2);
        g2.dispose();
    }

    // ---- Pembantu untuk menyusun isi layar. PROTECTED STATIC: bisa langsung dipakai semua turunan ----

    // Panel tembus pandang, untuk mengatur letak komponen tanpa menutupi latarnya
    protected static JPanel createPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    protected static JLabel createLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        label.setForeground(color);
        label.putClientProperty("html.disable", true); // alasannya sama seperti di OverlayPanel
        return label;
    }
}
