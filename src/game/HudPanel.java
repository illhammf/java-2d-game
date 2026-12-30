package game;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// HudPanel: informasi pemain di atas kanvas.
// Sampai Tahap 10 HUD digambar huruf demi huruf di paintComponent. Sekarang isinya KOMPONEN:
// JLabel menggambar teksnya sendiri dan layout manager mengatur posisinya
public class HudPanel extends JPanel {

    static final int HEIGHT_PX = 48;

    private final GamePanel gamePanel; // sumber data yang ditampilkan
    private final JLabel nameLabel = createLabel();
    private final JLabel scoreLabel = createLabel();
    private final JLabel coinLabel = createLabel();
    private final JLabel potionLabel = createLabel();
    private final HeartsBar heartsBar = new HeartsBar();

    public HudPanel(GamePanel gamePanel) {
        super(new BorderLayout()); // data di tengah, hati di sisi kanan (EAST)
        this.gamePanel = gamePanel;
        setPreferredSize(new Dimension(GamePanel.WIDTH_PX, HEIGHT_PX));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10)); // jarak kosong di kanan

        // FLOWLAYOUT menata komponen berurutan dari kiri, seperti kata dalam satu baris tulisan
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 14));
        info.setOpaque(false); // tembus pandang, sehingga warna HudPanel yang terlihat
        info.add(nameLabel);
        info.add(scoreLabel);
        info.add(coinLabel);
        info.add(potionLabel); // paling akhir, supaya petunjuknya tidak menggeser label lain

        add(info, BorderLayout.CENTER);
        add(heartsBar, BorderLayout.EAST);
        refresh();
    }

    private static JLabel createLabel() {
        JLabel label = new JLabel();
        label.setForeground(Theme.TEXT);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        return label;
    }

    // Membaca data terbaru lewat GETTER, lalu menulisnya ke komponen.
    // Hanya boleh dipanggil dari thread tampilan (lihat Timer di GameScreen)
    public void refresh() {
        Player player = gamePanel.getPlayer();
        nameLabel.setText(player.getName());
        scoreLabel.setText("Skor: " + player.getScore());
        coinLabel.setText("Koin: " + player.getItemCount(Player.ITEM_COIN)
                + " dari " + gamePanel.getTotalCoins());

        String potionText = "Ramuan: " + player.getItemCount(Player.ITEM_POTION);
        if (player.canUseItem(Player.ITEM_POTION)) { // petunjuk hanya tampil jika ramuan memang bisa dipakai
            potionText += " (tekan SPASI / F)";
        }
        potionLabel.setText(potionText);
        heartsBar.setEnergy(player.getEnergy());
    }
}
