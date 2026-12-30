package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// Potion: ramuan. Berbeda dengan koin, ramuan DISIMPAN dulu di inventory
// dan baru bekerja saat pemain menekan tombolnya. Khasiatnya ditentukan oleh PotionType
public class Potion extends Entity {

    private final PotionType type;
    private boolean taken; // false = belum diambil

    public Potion(int col, int row, PotionType type) {
        super(col * GamePanel.TILE_SIZE, row * GamePanel.TILE_SIZE, GamePanel.TILE_SIZE,
              12, 12, 24, 24);
        this.type = type;
    }

    @Override
    public void onTouch(Player player) {
        if (!taken) { // dijaga supaya satu ramuan tidak masuk inventory dua kali
            taken = true;
            player.addItem(type.getLabel());
            // Tombolnya ikut ditulis, supaya pemain langsung tahu cara memakainya
            addEffect(new FloatingText(type.getLabel() + " (" + type.getKey() + ")", getX(), getY(), Theme.TEXT));
            SoundPlayer.play(Sound.PICKUP);
        }
    }

    @Override
    public Color getMapColor() {
        return type.getColor();
    }

    @Override
    public boolean isRemoved() {
        return taken;
    }

    @Override
    public void draw(Graphics2D g2) {
        drawShadow(g2, 22);
        Rectangle b = getHitbox();
        b.y += (int) (2 * wave(70)); // melayang naik turun. b hanya salinan, jadi hitbox aslinya tidak berubah
        g2.setColor(new Color(130, 85, 45));
        g2.fillRect(b.x + 9, b.y - 2, 6, 4);     // sumbat
        g2.setColor(new Color(225, 235, 245));
        g2.fillRect(b.x + 8, b.y + 2, 8, 7);     // leher botol
        g2.fillOval(b.x + 1, b.y + 6, 22, 19);   // badan botol
        g2.setColor(type.getColor());
        g2.fillOval(b.x + 3, b.y + 9, 18, 14);   // isi ramuan
        g2.setColor(new Color(255, 255, 255, 150)); // putih setengah tembus pandang, cocok untuk semua warna
        g2.fillOval(b.x + 7, b.y + 11, 5, 4);    // kilap

        // gelembung naik di dalam botol, lalu mulai lagi dari bawah
        int rise = getFrame() / 5 % 9;
        g2.setColor(new Color(255, 255, 255, 190));
        g2.fillOval(b.x + 13, b.y + 19 - rise, 4, 4);
    }
}
