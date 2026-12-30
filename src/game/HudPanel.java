package game;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// HudPanel: informasi pemain di atas kanvas.
// Sampai Tahap 10 HUD digambar huruf demi huruf di paintComponent. Sekarang isinya KOMPONEN:
// JLabel menggambar teksnya sendiri dan layout manager mengatur posisinya
public class HudPanel extends JPanel {

    static final int HEIGHT_PX = 48;
    private static final int ICON_SIZE = 32;
    // Lebar tetap, supaya label tidak bergeser-geser saat angkanya bertambah panjang
    private static final int NAME_WIDTH = 185;
    private static final int COIN_WIDTH = 95;
    private static final int SCORE_WIDTH = 90;
    private static final int POTION_WIDTH = 64;

    private final GamePanel gamePanel; // sumber data yang ditampilkan
    private final JLabel nameLabel = createLabel(new Player("HUD", 0, 0, GamePanel.TILE_SIZE));
    private final JLabel coinLabel = createLabel(new Coin(0, 0));
    private final JLabel scoreLabel = createLabel(null);
    // Satu label untuk setiap jenis ramuan. ENUMMAP = Map yang kuncinya enum, urutannya sama dengan urutan di enum
    private final Map<PotionType, JLabel> potionLabels = new EnumMap<>(PotionType.class);
    private final HeartsBar heartsBar = new HeartsBar();

    public HudPanel(GamePanel gamePanel) {
        super(new BorderLayout()); // data di tengah, hati di sisi kanan (EAST)
        this.gamePanel = gamePanel;
        setPreferredSize(new Dimension(GamePanel.WIDTH_PX, HEIGHT_PX));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10)); // jarak kosong di kanan

        // FLOWLAYOUT menata komponen berurutan dari kiri, seperti kata dalam satu baris tulisan
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 8));
        info.setOpaque(false); // tembus pandang, sehingga warna HudPanel yang terlihat
        nameLabel.putClientProperty("html.disable", true); // alasannya sama seperti di OverlayPanel
        nameLabel.setPreferredSize(new Dimension(NAME_WIDTH, ICON_SIZE)); // nama yang terlalu panjang dipotong "..."
        coinLabel.setPreferredSize(new Dimension(COIN_WIDTH, ICON_SIZE));
        scoreLabel.setPreferredSize(new Dimension(SCORE_WIDTH, ICON_SIZE));
        info.add(nameLabel);
        info.add(coinLabel);
        info.add(scoreLabel);
        for (PotionType type : PotionType.values()) {
            JLabel label = createLabel(new Potion(0, 0, type));
            label.setIcon(new KeyIcon(label.getIcon(), type.getKey())); // tombolnya terlihat di samping botol
            label.setIconTextGap(0);
            label.setPreferredSize(new Dimension(POTION_WIDTH, ICON_SIZE));
            potionLabels.put(type, label);
            info.add(label);
        }

        add(info, BorderLayout.CENTER);
        add(heartsBar, BorderLayout.EAST);
        refresh();
    }

    // entity = gambar ikonnya, null = tanpa ikon
    private static JLabel createLabel(Entity entity) {
        JLabel label = new JLabel();
        if (entity != null) {
            label.setIcon(new EntityIcon(entity, ICON_SIZE));
        }
        label.setForeground(Theme.TEXT);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        return label;
    }

    // Membaca data terbaru lewat GETTER, lalu menulisnya ke komponen.
    // Hanya boleh dipanggil dari thread tampilan (lihat Timer di GameScreen)
    public void refresh() {
        Player player = gamePanel.getPlayer();
        nameLabel.setText(player.getName());
        scoreLabel.setText("Nilai: " + player.getScore());
        coinLabel.setText(player.getItemCount(Player.ITEM_COIN) + " / " + gamePanel.getTotalCoins());

        for (PotionType type : PotionType.values()) {
            JLabel label = potionLabels.get(type);
            label.setText("x" + player.getItemCount(type.getLabel()));
            if (player.canUsePotion(type)) { // putih = bisa dipakai sekarang, redup = habis atau belum berguna
                label.setForeground(Theme.TEXT);
            } else {
                label.setForeground(Theme.DIM);
            }
        }
        heartsBar.setEnergy(player.getEnergy());
    }
}
