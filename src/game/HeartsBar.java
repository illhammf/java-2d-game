package game;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

// HeartsBar: komponen Swing buatan sendiri yang menampilkan energi sebagai 5 hati.
// EXTENDS JComponent: class induk semua komponen Swing. Dengan mewarisinya, HeartsBar bisa dipasang
// di panel mana pun, sama seperti JLabel atau JButton. Yang ditulis sendiri hanya cara menggambarnya
public class HeartsBar extends JComponent {

    private static final int HEARTS = 5;
    private static final int ENERGY_PER_HALF = 10; // setengah hati = 10 energi, satu hati = 20
    private static final int HEART_W = 24;
    private static final int HEART_H = 22;
    private static final int GAP = 5;

    private static final int LOW_HALVES = 2; // satu hati atau kurang = berdetak sebagai peringatan
    private static final int BEAT_TIME = 3;  // berganti ukuran setiap 3 kali penyegaran HUD

    private int beat;   // penghitung untuk animasi berdetak
    private int halves; // jumlah SETENGAH hati yang terisi: 0 sampai 10

    public HeartsBar() {
        // Layout manager bertanya "berapa ukuran yang kamu inginkan?" lewat preferred size
        setPreferredSize(new Dimension(HEARTS * (HEART_W + GAP), HEART_H));
    }

    // Mengubah energi menjadi jumlah setengah hati.
    // Math.ceil membulatkan ke ATAS: energi 1 tetap tampil setengah hati, sehingga
    // semua hati kosong selalu berarti energi benar-benar 0
    static int toHalves(double energy) {
        int result = (int) Math.ceil(energy / ENERGY_PER_HALF);
        return Math.max(0, Math.min(HEARTS * 2, result));
    }

    public void setEnergy(double energy) {
        int newHalves = toHalves(energy);
        if (newHalves != halves) { // tidak perlu menggambar ulang jika tampilannya sama
            halves = newHalves;
            repaint();
        }
        if (halves > 0 && halves <= LOW_HALVES) {
            beat++; // method ini dipanggil HUD setiap 100 ms, jadi sekaligus dipakai sebagai detak
            repaint();
        }
    }

    // OVERRIDING paintComponent: dipanggil oleh Swing setiap kali komponen perlu digambar
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create(); // salinan, supaya pengaturan di sini tidak terbawa keluar
        Theme.smooth(g2);

        int y = (getHeight() - HEART_H) / 2;
        for (int i = 0; i < HEARTS; i++) {
            int x = i * (HEART_W + GAP);
            int filled = Math.max(0, Math.min(2, halves - i * 2)); // bagian hati ini: 0, 1, atau 2 setengah

            if (halves > 0 && halves <= LOW_HALVES && beat / BEAT_TIME % 2 == 1) {
                y = (getHeight() - HEART_H) / 2 - 3; // berdetak: semua hati melompat 3 piksel
            }

            g2.setColor(Theme.EMPTY);
            fillHeart(g2, x, y);

            // Hati merah digambar di atasnya, tetapi hanya bagian di dalam clip yang terlihat.
            // Lebar clip 0 = kosong, separuh = setengah hati, penuh = satu hati
            Graphics2D part = (Graphics2D) g2.create();
            part.clipRect(x, y, filled * HEART_W / 2, HEART_H);
            part.setColor(Theme.HEART);
            fillHeart(part, x, y);
            part.dispose();
        }
        g2.dispose(); // salinan Graphics dilepas setelah selesai dipakai
    }

    // Hati = dua lingkaran di atas dan satu segitiga di bawah
    private void fillHeart(Graphics2D g2, int x, int y) {
        g2.fillOval(x, y, 13, 13);
        g2.fillOval(x + 11, y, 13, 13);
        int[] px = {x + 1, x + 12, x + 23};
        int[] py = {y + 9, y + HEART_H, y + 9};
        g2.fillPolygon(px, py, 3);
        g2.fillRect(x + 8, y + 5, 8, 5); // menutup celah di antara kedua lingkaran
    }
}
