package game;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// HelpPanel: isi dialog "Cara Bermain". JOptionPane bisa menampilkan komponen apa pun, bukan hanya teks
public class HelpPanel extends JPanel {

    private static final int ICON_SIZE = 40;

    public HelpPanel() {
        super(new GridLayout(0, 1, 0, 4)); // satu kolom, satu baris untuk setiap penjelasan
        setBackground(Theme.PANEL); // latar gelap, supaya hantu yang putih tetap terlihat
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        Player player = new Player("Bantuan", 0, 0, GamePanel.TILE_SIZE);

        addRow(player, "Kamu. Gerak: WASD atau panah. Jeda: P atau ESC");
        addRow(new Coin(0, 0), "Koin. Kumpulkan semuanya. Menambah setengah hati");
        addRow(new Potion(0, 0), "Ramuan. Pakai dengan SPASI atau F. Menambah satu setengah hati");
        addRow(new Enemy(0, 0, 0, 0), "Penjaga. Berjalan bolak-balik");
        addRow(new ChaserEnemy(0, 0, 0, 0, player), "Pengejar. Mengejar jika kamu dekat");
        addRow(new SlimeEnemy(0, 0), "Slime. Melompat ke arah acak");
        addRow(new BatEnemy(0, 0, 0, 0), "Kelelawar. Terbang miring dan memantul");
        addRow(new GhostEnemy(0, 0, 0), "Hantu. Tidak berbahaya saat menghilang");
        addLabel(new JLabel("Tersentuh musuh mengurangi setengah hati. Air dan pohon tidak bisa dilewati."));
    }

    // Parameter bertipe Entity, jadi method ini berlaku untuk semua turunannya (POLYMORPHISM)
    private void addRow(Entity entity, String text) {
        JLabel label = new JLabel(text, new EntityIcon(entity, ICON_SIZE), JLabel.LEFT);
        label.setIconTextGap(14);
        addLabel(label);
    }

    private void addLabel(JLabel label) {
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        label.setForeground(Theme.TEXT);
        add(label);
    }
}
