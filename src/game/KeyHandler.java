package game;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

// KeyHandler mencatat tombol arah yang sedang ditekan, permintaan menyerang (SPASI),
// permintaan memakai ramuan (F, G, H atau 1, 2, 3), dan permintaan jeda (P atau ESC).
// Tombol M menyalakan dan mematikan suara.
//
// KEYLISTENER adalah interface dengan tiga method. KeyAdapter sudah mengisi ketiganya dengan method kosong,
// jadi kita cukup menimpa (OVERRIDING) yang diperlukan. Dipasang ke kanvas lewat addKeyListener
public class KeyHandler extends KeyAdapter {

    // volatile: perubahan nilai langsung terlihat oleh thread game loop
    volatile boolean up, down, left, right;

    private volatile boolean attackRequested;  // ada satu tekanan yang belum diproses game loop
    private volatile PotionType potionRequest; // ramuan yang diminta, null = tidak ada
    private volatile boolean pauseRequested;

    // SET: kumpulan tanpa isi kembar. Berisi kode tombol yang sedang ditahan
    private final Set<Integer> heldKeys = new HashSet<>();

    // Mengembalikan true SEKALI untuk setiap tekanan SPASI, lalu permintaannya dihapus
    boolean takeAttackRequest() {
        if (!attackRequested) {
            return false;
        }
        attackRequested = false;
        return true;
    }

    // Sama seperti di atas, tetapi yang dikembalikan adalah jenis ramuannya
    PotionType takePotionRequest() {
        PotionType request = potionRequest;
        potionRequest = null;
        return request;
    }

    // Untuk P atau ESC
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
                case KeyEvent.VK_SPACE -> attackRequested = true;
                case KeyEvent.VK_1, KeyEvent.VK_NUMPAD1 -> potionRequest = PotionType.HEAL;
                case KeyEvent.VK_2, KeyEvent.VK_NUMPAD2 -> potionRequest = PotionType.SPEED;
                case KeyEvent.VK_3, KeyEvent.VK_NUMPAD3 -> potionRequest = PotionType.SHIELD;
                case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> pauseRequested = true;
                case KeyEvent.VK_M -> SoundPlayer.toggle(); // tidak mengubah permainan, jadi tidak perlu dititipkan
                default -> {
                    PotionType type = PotionType.fromKey(code);
                    if (type != null) { // tombol lain diabaikan
                        potionRequest = type;
                    }
                }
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
