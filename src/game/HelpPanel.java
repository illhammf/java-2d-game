package game;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// HelpPanel: isi dialog "Cara Bermain". JOptionPane bisa menampilkan komponen apa pun, bukan hanya teks
public class HelpPanel extends JPanel {

    private static final int ICON_SIZE = 34;

    public HelpPanel() {
        super(new GridLayout(0, 1, 0, 4)); // satu kolom, satu baris untuk setiap penjelasan
        setBackground(Theme.PANEL); // latar gelap, supaya hantu yang putih tetap terlihat
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        Player player = new Player("Bantuan", 0, 0, GamePanel.TILE_SIZE);

        addRow(player, "Kamu. Gerak: WASD atau panah. Serang: SPASI. Jeda: P atau ESC");
        addRow(new Coin(0, 0), "Koin. Tempatnya acak. Semua koin = nilai 100. Menambah setengah hati");
        addRow(new Potion(0, 0, PotionType.HEAL), PotionType.HEAL.getKey() + " atau 1: Ramuan Hati. Menambah satu setengah hati");
        addRow(new Potion(0, 0, PotionType.SPEED), PotionType.SPEED.getKey() + " atau 2: Ramuan Kilat. Lari lebih cepat selama 6 detik");
        addRow(new Potion(0, 0, PotionType.SHIELD), PotionType.SHIELD.getKey() + " atau 3: Ramuan Tameng. Kebal selama 6 detik");
        addRow(new Enemy(0, 0, 0, 0), "Penjaga. Berjalan bolak-balik. Kalah dengan 2 pukulan");
        addRow(new ChaserEnemy(0, 0, 0, 0, player), "Pengejar. Mengejar jika kamu dekat. 3 pukulan");
        addRow(new SlimeEnemy(0, 0), "Slime. Melompat ke arah acak. 1 pukulan");
        addRow(new BatEnemy(0, 0, 0, 0), "Kelelawar. Terbang miring dan memantul. 1 pukulan");
        addRow(new GhostEnemy(0, 0, 0), "Hantu. Saat memudar tidak berbahaya dan tidak bisa dipukul. 2 pukulan");
        addRow(new Clock(60), "Batas waktu, boleh dipakai atau tidak. Saat habis, koin yang sudah diambil tetap dihitung");
        addLabel(new JLabel("Musuh yang kalah muncul lagi di tempat awalnya setelah " + Enemy.RESPAWN_SECONDS + " detik."));
        addLabel(new JLabel("Panah kuning menunjuk koin terdekat. Peta kecil di pojok menampilkan semuanya. M = suara."));
        addLabel(new JLabel("Makin sulit levelnya, makin banyak pohon dan pengejarnya."));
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
