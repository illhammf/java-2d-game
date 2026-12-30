package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// TimePanel: pertanyaan kedua setelah mode. Mau pakai batas waktu? Jika ya, berapa detik?
public class TimePanel extends ScenePanel {

    private static final int ICON_SIZE = 72;
    private static final int MIN_SECONDS = 10;
    private static final int MAX_SECONDS = 600;

    private final JLabel playerLabel = createLabel("", 15, Theme.COIN);
    // Isinya tidak dikosongkan setelah bermain, jadi waktu yang sama tidak perlu diketik ulang untuk pemain berikutnya
    private final JTextField secondsField = new JTextField("60", 4); // 4 = lebar kotak, dalam huruf
    private final JLabel messageLabel = createLabel("", 13, Theme.TEXT);
    private final JButton timedButton = new GameButton("Pakai Waktu", Theme.BUTTON_MAIN);
    private final JButton untimedButton = new GameButton("Tanpa Waktu", Theme.BUTTON);
    private final JButton backButton = new GameButton("Kembali", Theme.BUTTON);

    public TimePanel(MenuScene scene) {
        super(new GridBagLayout(), scene);
        secondsField.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        secondsField.setHorizontalAlignment(JTextField.CENTER);

        JPanel header = createPanel(new GridLayout(2, 1, 0, 6));
        header.add(createLabel("Mau pakai batas waktu?", 26, Theme.TEXT));
        header.add(playerLabel);

        JPanel input = createPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        input.add(secondsField);
        input.add(createLabel("detik", 15, Theme.TEXT));

        JPanel options = createPanel(new GridLayout(1, 2, 28, 0));
        options.add(createOption(new Clock(60), input, timedButton));
        options.add(createOption(new GhostEnemy(0, 0, 0),
                createLabel("Santai, main sampai selesai", 13, Theme.TEXT), untimedButton));

        JPanel footer = createPanel(new BorderLayout(0, 18));
        JPanel backRow = createPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        backRow.add(backButton);
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(backRow, BorderLayout.CENTER);

        JPanel box = new RoundedPanel(new BorderLayout(0, 20), 30);
        box.add(header, BorderLayout.NORTH);
        box.add(options, BorderLayout.CENTER);
        box.add(footer, BorderLayout.SOUTH);
        add(box);
    }

    // Satu pilihan: gambar, isian atau penjelasan, lalu tombol
    private static JPanel createOption(Entity entity, Component middle, JButton button) {
        JPanel option = createPanel(new BorderLayout(0, 14));
        option.add(new JLabel(new EntityIcon(entity, ICON_SIZE)), BorderLayout.NORTH);
        option.add(middle, BorderLayout.CENTER);
        option.add(button, BorderLayout.SOUTH);
        return option;
    }

    public void showSettings(GameSettings settings) {
        playerLabel.setText(settings.getPlayerName() + "   |   " + settings.getMode());
        showMessage("Isi " + MIN_SECONDS + " sampai " + MAX_SECONDS + " detik. 60 detik = 1 menit", Theme.TEXT);
    }

    // Menaruh kursor di kotak isian dan memilih isinya, sehingga angka lama langsung tergantikan saat mengetik
    public void focusInput() {
        secondsField.requestFocusInWindow();
        secondsField.selectAll();
    }

    // VALIDASI isian. Isi kotak teks selalu String, jadi harus diubah menjadi int. Integer.parseInt melempar
    // NumberFormatException jika isinya bukan angka, misalnya "satu menit" atau kosong (Tahap 09)
    public boolean checkTime() {
        try {
            int seconds = getSeconds();
            if (seconds >= MIN_SECONDS && seconds <= MAX_SECONDS) {
                return true;
            }
            showMessage("Waktunya harus antara " + MIN_SECONDS + " dan " + MAX_SECONDS + " detik", Theme.ERROR);
        } catch (NumberFormatException e) {
            showMessage("Tulis angka saja, contoh: 90", Theme.ERROR);
        }
        focusInput();
        return false;
    }

    // Hanya dipanggil setelah checkTime mengembalikan true
    public int getSeconds() {
        return Integer.parseInt(secondsField.getText().trim());
    }

    private void showMessage(String text, Color color) {
        messageLabel.setText(text);
        messageLabel.setForeground(color);
    }

    // Dipasangi listener oleh ScreenManager, sama seperti ModePanel
    public JButton getTimedButton() { return timedButton; }
    public JButton getUntimedButton() { return untimedButton; }
    public JButton getBackButton() { return backButton; }
}
