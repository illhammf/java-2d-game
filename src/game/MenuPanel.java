package game;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

// MenuPanel: kartu "menu", layar pertama yang dilihat pemain
public class MenuPanel extends JPanel {

    private static final String BROKEN = " (rusak, untuk demo)";

    // JCOMBOBOX: daftar pilihan. <MapChoice> = generics seperti pada List (Tahap 10)
    private final JComboBox<MapChoice> mapBox = new JComboBox<>();
    private final JButton startButton = createButton("Mulai");

    public MenuPanel(String initialMap) {
        super(new GridBagLayout()); // satu komponen tepat di tengah
        // Ukurannya sama dengan layar game, supaya jendela tidak berubah ukuran saat berpindah layar
        setPreferredSize(new Dimension(GameScreen.WIDTH_PX, GameScreen.HEIGHT_PX));
        setBackground(Theme.GRASS);

        fillMapBox(initialMap);

        JLabel title = new JLabel("Java 2D Game", JLabel.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 44));
        title.setForeground(Theme.COIN);

        JLabel mapLabel = new JLabel("Pilih peta:");
        mapLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        mapLabel.setForeground(Theme.TEXT);

        // EVENT HANDLING: Swing memanggil kode kita saat sesuatu terjadi, bukan kita yang terus memeriksa.
        // Lambda "e -> ..." adalah isi dari ActionListener.actionPerformed(ActionEvent e).
        // Tombol Mulai dipasangi listener oleh ScreenManager, karena ia yang berpindah layar
        JButton helpButton = createButton("Cara Bermain");
        helpButton.addActionListener(e -> showHelp());
        JButton exitButton = createButton("Keluar");
        exitButton.addActionListener(e -> confirmExit());

        // GRIDLAYOUT(0, 1): satu kolom dengan jumlah baris mengikuti isinya, semua kotak berukuran sama
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setOpaque(false);
        form.add(mapLabel);
        form.add(mapBox);
        form.add(startButton);
        form.add(helpButton);
        form.add(exitButton);

        JPanel box = new JPanel(new BorderLayout(0, 20));
        box.setBackground(Theme.PANEL);
        box.setBorder(BorderFactory.createEmptyBorder(28, 48, 36, 48)); // atas, kiri, bawah, kanan
        box.add(title, BorderLayout.NORTH);
        box.add(form, BorderLayout.CENTER);
        add(box);
    }

    private static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        return button;
    }

    // Peta dari command line menjadi pilihan awal. Jika tidak ada di daftar, ia ditambahkan
    private void fillMapBox(String initialMap) {
        mapBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        mapBox.addItem(new MapChoice("map01", "maps/map01.txt"));
        mapBox.addItem(new MapChoice("kolom-kurang" + BROKEN, "maps/rusak/kolom-kurang.txt"));
        mapBox.addItem(new MapChoice("simbol-salah" + BROKEN, "maps/rusak/simbol-salah.txt"));
        mapBox.addItem(new MapChoice("tanpa-koin" + BROKEN, "maps/rusak/tanpa-koin.txt"));

        String path = initialMap.replace('\\', '/'); // Windows juga menerima maps\map01.txt
        for (int i = 0; i < mapBox.getItemCount(); i++) {
            if (mapBox.getItemAt(i).getPath().equals(path)) {
                mapBox.setSelectedIndex(i);
                return;
            }
        }
        MapChoice extra = new MapChoice(path, path);
        mapBox.addItem(extra);
        mapBox.setSelectedItem(extra);
    }

    public JButton getStartButton() { return startButton; }

    public String getSelectedMap() {
        return mapBox.getItemAt(mapBox.getSelectedIndex()).getPath();
    }

    // JOPTIONPANE: dialog siap pakai. "this" = komponen induk, supaya dialog muncul di tengah jendela
    private void showHelp() {
        String text = "Kumpulkan semua koin dan hindari musuh.\n\n"
                + "Gerak: WASD atau tombol panah\n"
                + "Memakai ramuan: SPASI atau F\n"
                + "Jeda: P atau ESC\n\n"
                + "Terkena musuh mengurangi setengah hati.\n"
                + "Koin menambah setengah hati, ramuan menambah satu setengah hati.\n"
                + "Ramuan tidak bisa dipakai saat hati penuh.";
        JOptionPane.showMessageDialog(this, text, "Cara Bermain", JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari game?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            System.exit(0); // menghentikan program beserta semua thread-nya
        }
    }
}
