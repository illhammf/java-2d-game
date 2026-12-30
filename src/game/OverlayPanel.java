package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// OverlayPanel: lapisan setengah transparan di atas kanvas untuk keadaan jeda, kalah, dan menang
public class OverlayPanel extends JPanel {

    private static final Color SHADE = new Color(0, 0, 0, 165); // angka keempat = kepekatan, 0 sampai 255

    private final JLabel titleLabel = new JLabel("", JLabel.CENTER);
    private final JLabel detailLabel = new JLabel("", JLabel.CENTER);
    private final JButton resumeButton;

    // ActionListener = "apa yang dijalankan saat tombol diklik". Overlay tidak tahu cara melanjutkan game
    // atau membuka menu. Ia hanya menerima perintahnya dari GameScreen, lalu memasangnya ke tombol
    public OverlayPanel(ActionListener onResume, ActionListener onRestart, ActionListener onMenu) {
        // GRIDBAGLAYOUT tanpa pengaturan tambahan menaruh satu komponen tepat di tengah
        super(new GridBagLayout());
        setOpaque(false); // latarnya digambar sendiri di paintComponent, karena setengah transparan
        setVisible(false);

        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
        detailLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        detailLabel.setForeground(Theme.TEXT);

        resumeButton = createButton("Lanjut", onResume);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(resumeButton);
        buttons.add(createButton("Main Lagi", onRestart));
        buttons.add(createButton("Menu Utama", onMenu));

        JPanel box = new JPanel(new BorderLayout(0, 16)); // jarak antarbagian 16 piksel
        box.setBackground(Theme.PANEL); // kotak berwarna, supaya teks tidak bertumpuk dengan gambar game
        box.setBorder(BorderFactory.createEmptyBorder(24, 36, 28, 36)); // atas, kiri, bawah, kanan
        box.add(titleLabel, BorderLayout.NORTH);
        box.add(detailLabel, BorderLayout.CENTER);
        box.add(buttons, BorderLayout.SOUTH);
        add(box);
    }

    private static JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        button.addActionListener(listener);
        // Tombol yang diklik biasanya mengambil FOKUS, lalu tombol keyboard dikirim kepadanya, bukan ke kanvas.
        // Dengan false, kanvas tetap menerima WASD, SPASI, dan P setelah tombol ini diklik
        button.setFocusable(false);
        return button;
    }

    // Menyesuaikan isi overlay dengan keadaan permainan
    public void showState(GameState state, int score, int coins, int totalCoins) {
        String result = "Skor " + score + ", koin " + coins + " dari " + totalCoins;
        switch (state) {
            case PAUSED -> setTexts("Jeda", Theme.TEXT, "Tekan P atau ESC untuk melanjutkan");
            case GAME_OVER -> setTexts("Energi habis", Theme.ERROR, result);
            case WON -> setTexts("Semua koin terkumpul!", Theme.COIN, result);
            case PLAYING -> { } // overlay disembunyikan, teksnya tidak perlu diganti
        }
        resumeButton.setVisible(state == GameState.PAUSED); // setelah kalah atau menang tidak bisa dilanjutkan
        setVisible(state != GameState.PLAYING);
    }

    private void setTexts(String title, Color color, String detail) {
        titleLabel.setText(title);
        titleLabel.setForeground(color);
        detailLabel.setText(detail);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(SHADE);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
