package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// KeyHandler mencatat tombol arah yang sedang ditekan dan permintaan memakai ramuan (SPASI)
public class KeyHandler extends KeyAdapter {

    // volatile: perubahan nilai langsung terlihat oleh thread game loop
    volatile boolean up, down, left, right;

    private volatile boolean spaceHeld;       // SPASI masih ditahan
    private volatile boolean potionRequested; // ada satu tekanan SPASI yang belum diproses

    // Mengembalikan true SEKALI untuk setiap tekanan SPASI, lalu permintaannya dihapus
    boolean takePotionRequest() {
        if (!potionRequested) {
            return false;
        }
        potionRequested = false;
        return true;
    }

    @Override
    public void keyPressed(KeyEvent e) {  // dipanggil saat tombol ditekan
        setKey(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) { // dipanggil saat tombol dilepas
        setKey(e.getKeyCode(), false);
    }

    private void setKey(int code, boolean pressed) {
        // SWITCH: memilih satu cabang berdasarkan nilai "code"
        switch (code) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> up = pressed;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> down = pressed;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> left = pressed;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> right = pressed;
            case KeyEvent.VK_SPACE -> setSpace(pressed);
            default -> { } // tombol lain diabaikan
        }
    }

    // Tombol yang DITAHAN membuat Windows memanggil keyPressed berulang kali (auto-repeat).
    // Hanya panggilan pertama yang dihitung, supaya satu tekanan = satu ramuan
    private void setSpace(boolean pressed) {
        if (pressed && !spaceHeld) {
            potionRequested = true;
        }
        spaceHeld = pressed;
    }
}
