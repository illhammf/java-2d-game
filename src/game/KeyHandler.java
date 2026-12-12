package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// KeyHandler mencatat tombol arah mana yang sedang ditekan
public class KeyHandler extends KeyAdapter {

    // volatile: perubahan nilai langsung terlihat oleh thread game loop
    volatile boolean up, down, left, right;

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
            default -> { } // tombol lain diabaikan
        }
    }
}