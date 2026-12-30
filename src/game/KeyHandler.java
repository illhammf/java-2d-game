package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

// KeyHandler mencatat tombol arah yang sedang ditekan, permintaan memakai ramuan (SPASI atau F),
// dan permintaan jeda (P atau ESC).
//
// KEYLISTENER adalah interface dengan tiga method. KeyAdapter sudah mengisi ketiganya dengan method kosong,
// jadi kita cukup menimpa (OVERRIDING) yang diperlukan. Dipasang ke kanvas lewat addKeyListener
public class KeyHandler extends KeyAdapter {

    // volatile: perubahan nilai langsung terlihat oleh thread game loop
    volatile boolean up, down, left, right;

    private volatile boolean potionRequested; // ada satu tekanan yang belum diproses game loop
    private volatile boolean pauseRequested;

    // SET: kumpulan tanpa isi kembar. Berisi kode tombol yang sedang ditahan
    private final Set<Integer> heldKeys = new HashSet<>();

    // Mengembalikan true SEKALI untuk setiap tekanan SPASI atau F, lalu permintaannya dihapus
    boolean takePotionRequest() {
        if (!potionRequested) {
            return false;
        }
        potionRequested = false;
        return true;
    }

    // Sama seperti di atas, untuk P atau ESC
    boolean takePauseRequest() {
        if (!pauseRequested) {
            return false;
        }
        pauseRequested = false;
        return true;
    }

    // Tombol yang DITAHAN membuat Windows memanggil keyPressed berulang kali (auto-repeat).
    // add mengembalikan false jika tombolnya sudah tercatat, jadi hanya panggilan pertama yang dihitung
    @Override
    public void keyPressed(KeyEvent e) {  // dipanggil saat tombol ditekan
        int code = e.getKeyCode();
        setDirection(code, true);
        if (heldKeys.add(code)) {
            switch (code) {
                case KeyEvent.VK_SPACE, KeyEvent.VK_F -> potionRequested = true;
                case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> pauseRequested = true;
                default -> { } // tombol lain diabaikan
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) { // dipanggil saat tombol dilepas
        setDirection(e.getKeyCode(), false);
        heldKeys.remove(e.getKeyCode());
    }

    private void setDirection(int code, boolean pressed) {
        // SWITCH: memilih satu cabang berdasarkan nilai "code"
        switch (code) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> up = pressed;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> down = pressed;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> left = pressed;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> right = pressed;
            default -> { }
        }
    }
}
