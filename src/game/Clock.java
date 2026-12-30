package game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

// Clock: jam weker yang mencatat waktu bermain. Jika ada batas waktu, ia menghitung mundur dan wajahnya
// ikut berubah: tenang, cemas, lalu panik. Tanpa batas waktu, ia hanya mencatat waktu yang terpakai.
//
// Ia turunan Entity supaya bisa memakai wave dan EntityIcon, tetapi TIDAK dimasukkan ke daftar entity.
// Tempatnya di layar, bukan di dalam peta, sehingga tidak ikut bergeser bersama kamera.
//
// Waktunya dihitung dari FRAME, bukan dari jam komputer. Saat game dijeda, frame berhenti, jadi waktunya ikut
// berhenti. Laptop yang lambat juga tidak rugi, karena waktu dan gerakan pemain melambat bersama
public class Clock extends Entity {

    static final int PANIC_SECONDS = 10; // mulai dari sini setiap detik berbunyi "tik-tok"
    private static final Color CALM = new Color(120, 205, 95);
    private static final Color WORRIED = new Color(250, 185, 50);

    private final int limitFrames; // 0 = tanpa batas waktu
    private int framesUsed;

    // limitSeconds = GameSettings.NO_TIME_LIMIT berarti tanpa batas waktu
    public Clock(int limitSeconds) {
        super(0, 0, GamePanel.TILE_SIZE, 0, 0, 0, 0);
        limitFrames = limitSeconds * GamePanel.FPS;
    }

    // Jam yang waktunya sudah habis, untuk ikon di OverlayPanel
    static Clock createFinished() {
        Clock clock = new Clock(1);
        clock.framesUsed = clock.limitFrames;
        return clock;
    }

    // OVERRIDING: jam tidak bergerak, yang berubah adalah waktunya
    @Override
    public void update(TileMap map) {
        if (isTimeUp()) {
            return;
        }
        framesUsed++;
        if (isPanicking() && !isTimeUp() && getFramesLeft() % GamePanel.FPS == 0) {
            SoundPlayer.play(Sound.TICK);
        }
    }

    public boolean hasLimit() {
        return limitFrames > 0;
    }

    private int getFramesLeft() {
        return limitFrames - framesUsed;
    }

    // Tanpa batas waktu, ketiga method di bawah selalu false: && berhenti begitu hasLimit() bernilai false
    public boolean isTimeUp() {
        return hasLimit() && getFramesLeft() <= 0;
    }

    public boolean isPanicking() {
        return hasLimit() && getFramesLeft() <= PANIC_SECONDS * GamePanel.FPS;
    }

    // Sisa waktu tinggal seperempat
    private boolean isWorried() {
        return hasLimit() && getFramesLeft() * 4 <= limitFrames;
    }

    // Dibulatkan KE ATAS, supaya angka 0 baru muncul saat waktunya benar-benar habis
    public int getSecondsLeft() {
        return (getFramesLeft() + GamePanel.FPS - 1) / GamePanel.FPS;
    }

    public int getSecondsUsed() {
        return framesUsed / GamePanel.FPS;
    }

    // Seberapa jauh detik ini sudah berjalan: 0 = baru berganti angka, mendekati 1 = hampir berganti lagi
    double getSecondProgress() {
        return 1 - (getFramesLeft() - 1) % GamePanel.FPS / (double) GamePanel.FPS;
    }

    Color getColor() {
        if (isPanicking()) {
            return Theme.HEART;
        } else if (isWorried()) {
            return WORRIED;
        }
        return CALM;
    }

    // 75 menjadi "1:15". %02d = bilangan bulat dua angka, ditambah 0 di depan bila perlu
    public static String format(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    // ---- GAMBAR: di petak 48 x 48, sama seperti entity lain ----
    @Override
    public void draw(Graphics2D g2) {
        Graphics2D local = (Graphics2D) g2.create();
        local.translate(getX(), getY());
        if (isPanicking()) {
            local.rotate(Math.toRadians(9 * wave(8)), 24, 44); // bergetar kiri kanan, bertumpu di kakinya
        } else {
            local.rotate(Math.toRadians(4 * wave(60)), 24, 44); // bergoyang santai setiap detik
        }
        drawBells(local);
        drawBody(local);
        drawFace(local);
        local.dispose();
    }

    private void drawBells(Graphics2D g2) {
        g2.setColor(new Color(95, 65, 40));
        g2.fillRoundRect(11, 39, 6, 8, 4, 4); // kaki
        g2.fillRoundRect(31, 39, 6, 8, 4, 4);
        g2.fillRect(23, 2, 3, 8);             // tangkai pemukul
        g2.fillOval(20 + (int) (3 * wave(8)), 0, 8, 6);
        g2.setColor(new Color(245, 190, 60));
        g2.fillArc(5, 2, 17, 17, 30, 180);    // lonceng kiri dan kanan
        g2.fillArc(26, 2, 17, 17, -30, 180);
    }

    // Lingkaran luar menipis searah jarum jam, sesuai sisa waktunya
    private void drawBody(Graphics2D g2) {
        g2.setColor(new Color(60, 45, 40));
        g2.fillOval(4, 6, 40, 40);
        g2.setColor(new Color(130, 115, 105));
        g2.fillOval(6, 8, 36, 36);
        g2.setColor(getColor());
        if (hasLimit()) {
            g2.fillArc(6, 8, 36, 36, 90, 360 * getFramesLeft() / limitFrames);
        } else {
            g2.fillOval(6, 8, 36, 36);
        }
        g2.setColor(new Color(255, 250, 235));
        g2.fillOval(10, 12, 28, 28);
    }

    private void drawFace(Graphics2D g2) {
        g2.setColor(new Color(245, 160, 150)); // pipi
        g2.fillOval(12, 27, 6, 4);
        g2.fillOval(30, 27, 6, 4);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));      // garis setebal 2 piksel
        if (isTimeUp()) {                      // mata silang: X X
            drawCross(g2, 16);
            drawCross(g2, 27);
            g2.fillOval(20, 29, 8, 8);
        } else if (isPanicking()) {            // mata melotot, mulut menganga
            g2.drawOval(15, 18, 7, 8);
            g2.drawOval(26, 18, 7, 8);
            g2.fillOval(17, 21, 3, 3);
            g2.fillOval(28, 21, 3, 3);
            g2.fillOval(20, 29, 8, 8);
        } else {
            g2.fillOval(17, 19, 4, 6);
            g2.fillOval(27, 19, 4, 6);
            if (isWorried()) {
                g2.drawArc(20, 30, 8, 6, 0, 180);  // mulut melengkung ke bawah
            } else {
                g2.drawArc(19, 26, 10, 8, 180, 180); // tersenyum
            }
        }
        if (isWorried() && !isTimeUp()) {      // keringat menetes di dahi
            g2.setColor(new Color(90, 180, 240));
            g2.fillOval(34, 12 + getFrame() / 3 % 12, 5, 7);
        }
    }

    private void drawCross(Graphics2D g2, int x) {
        g2.drawLine(x, 19, x + 5, 24);
        g2.drawLine(x + 5, 19, x, 24);
    }
}
