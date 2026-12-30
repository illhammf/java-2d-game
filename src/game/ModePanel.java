package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// ModePanel: pertanyaan setelah tombol Mulai. Permainan ini untuk nilai, atau hanya untuk bersenang-senang?
public class ModePanel extends ScenePanel {

    private static final int ICON_SIZE = 72;

    private final JLabel playerLabel = createLabel("", 15, Theme.COIN);
    private final JButton gradedButton = new GameButton(GameMode.GRADED.toString(), Theme.BUTTON_MAIN);
    private final JButton funButton = new GameButton(GameMode.FUN.toString(), Theme.BUTTON);
    private final JButton backButton = new GameButton("Kembali", Theme.BUTTON);

    public ModePanel(MenuScene scene) {
        super(new GridBagLayout(), scene); // satu komponen tepat di tengah
        playerLabel.putClientProperty("html.disable", true); // alasannya sama seperti di OverlayPanel

        // Ruang kosong di kiri dan kanan: pada layar berskala 125%, teks bisa sedikit lebih lebar dari perkiraan Swing
        playerLabel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        JPanel header = createPanel(new GridLayout(2, 1, 0, 6));
        header.add(createLabel("Permainan ini untuk apa?", 26, Theme.TEXT));
        header.add(playerLabel);

        JPanel options = createPanel(new GridLayout(1, 2, 28, 0)); // dua pilihan bersebelahan, lebarnya sama
        options.add(createOption(new Coin(0, 0), gradedButton,
                "Hasilnya dicatat di papan nilai", "Berhenti di tengah juga dicatat"));
        options.add(createOption(new SlimeEnemy(0, 0), funButton,
                "Bebas mencoba berkali-kali", "Hasilnya tidak dicatat"));

        JPanel footer = createPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.add(backButton);

        JPanel box = new RoundedPanel(new BorderLayout(0, 22), 30);
        box.add(header, BorderLayout.NORTH);
        box.add(options, BorderLayout.CENTER);
        box.add(footer, BorderLayout.SOUTH);
        add(box);
    }

    // Satu pilihan: gambar, tombol, lalu dua baris penjelasan
    private static JPanel createOption(Entity entity, JButton button, String line1, String line2) {
        JPanel texts = createPanel(new GridLayout(2, 1, 0, 2));
        texts.add(createLabel(line1, 13, Theme.TEXT));
        texts.add(createLabel(line2, 13, Theme.TEXT));

        JPanel option = createPanel(new BorderLayout(0, 12));
        option.add(new JLabel(new EntityIcon(entity, ICON_SIZE)), BorderLayout.NORTH);
        option.add(button, BorderLayout.CENTER);
        option.add(texts, BorderLayout.SOUTH);
        return option;
    }

    private static JPanel createPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private static JLabel createLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        label.setForeground(color);
        return label;
    }

    // Menampilkan pilihan dari menu, supaya salah nama atau salah level ketahuan SEBELUM permainan dimulai
    public void showSettings(GameSettings settings) {
        playerLabel.setText(settings.getPlayerName() + "   |   " + MapList.getName(settings.getMapPath())
                + "   |   Level " + settings.getDifficulty());
    }

    // Dipasangi listener oleh ScreenManager, sama seperti tombol Mulai
    public JButton getGradedButton() { return gradedButton; }
    public JButton getFunButton() { return funButton; }
    public JButton getBackButton() { return backButton; }
}
