package game;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.Timer;

// ScenePanel: CLASS INDUK untuk semua layar yang berlatar pemandangan bergerak (menu, pilihan mode, papan nilai).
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
}
