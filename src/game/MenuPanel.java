package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// MenuPanel: kartu "menu", layar pertama yang dilihat pemain
public class MenuPanel extends ScenePanel {

    private static final int MAX_NAME = 30;    // huruf
    // REGEX = pola teks. Artinya: diawali huruf (\\p{L}), lalu boleh huruf, angka, spasi, titik, petik, dan tanda hubung.
    // Titik koma ditolak karena menjadi pemisah kolom di file papan nilai
    private static final String NAME_PATTERN = "\\p{L}[\\p{L}0-9 .'-]*";
    private static final double HEART_ENERGY = 20; // energi satu hati, untuk keterangan level

    private final JTextField nameField = new JTextField(); // kotak isian satu baris
    // JCOMBOBOX: daftar pilihan. <MapChoice> = generics seperti pada List (Tahap 10)
    private final JComboBox<MapChoice> mapBox = new JComboBox<>();
    // Isinya langsung dari enum: values() mengembalikan array semua pilihan, sesuai urutan penulisannya
    private final JComboBox<Difficulty> levelBox = new JComboBox<>(Difficulty.values());
    private final JButton startButton = new GameButton("Mulai", Theme.BUTTON_MAIN);
    private final JButton scoreButton = new GameButton("Papan Nilai", Theme.BUTTON);
    private final JButton soundButton = new GameButton("Suara: Nyala", Theme.BUTTON);
    private final JButton exitButton = new GameButton("Keluar", Theme.BUTTON);
    private final MapPreview preview = new MapPreview();
    private final JLabel infoLabel = createLabel("", 13);
    private final JLabel levelLabel = createLabel("", 13);
    private final JLabel timeLabel = createLabel("", 13);
    private final WavyTitle title = new WavyTitle("Java 2D Game", GameScreen.WIDTH_PX, 100);

    public MenuPanel(String initialMap, MenuScene scene) {
        super(new BorderLayout(), scene);
        setBorder(BorderFactory.createEmptyBorder(16, 0, 110, 0)); // ruang di bawah untuk pemain yang berlari

        Font inputFont = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
        nameField.setFont(inputFont);
        mapBox.setFont(inputFont);
        levelBox.setFont(inputFont);
        for (MapChoice choice : MapList.getMaps()) {
            mapBox.addItem(choice);
        }
        for (MapChoice choice : MapList.getBrokenMaps()) {
            mapBox.addItem(choice);
        }
        selectMap(initialMap.replace('\\', '/')); // Windows juga menerima maps\map01.txt
        mapBox.addActionListener(e -> updatePreview()); // dijalankan setiap kali pilihan berganti
        levelBox.addActionListener(e -> updatePreview());
        updatePreview();

        // EVENT HANDLING: Swing memanggil kode kita saat sesuatu terjadi, bukan kita yang terus memeriksa.
        // Lambda "e -> ..." adalah isi dari ActionListener.actionPerformed(ActionEvent e).
        // Tombol Mulai, Papan Nilai, dan Keluar dipasangi listener oleh ScreenManager, karena ia yang berpindah layar
        JButton helpButton = new GameButton("Cara Bermain", Theme.BUTTON);
        helpButton.addActionListener(e -> showHelp());
        soundButton.addActionListener(e -> {
            SoundPlayer.toggle();
            updateSoundButton();
        });

        // GRIDLAYOUT(0, 1): satu kolom dengan jumlah baris mengikuti isinya, semua kotak berukuran sama
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 9));
        form.setOpaque(false);
        form.add(createRow("Nama", nameField));
        form.add(createRow("Peta", mapBox));
        form.add(createRow("Level", levelBox));
        form.add(startButton);
        form.add(createButtonPair(scoreButton, soundButton));
        form.add(createButtonPair(helpButton, exitButton));

        JPanel infoLines = new JPanel(new GridLayout(3, 1));
        infoLines.setOpaque(false);
        infoLines.add(infoLabel);
        infoLines.add(levelLabel);
        infoLines.add(timeLabel);

        // Pratinjau di NORTH, supaya tingginya tetap. Komponen di CENTER ditarik mengisi sisa ruang dan gambarnya melar
        JPanel mapInfo = new JPanel(new BorderLayout(0, 6));
        mapInfo.setOpaque(false);
        mapInfo.add(preview, BorderLayout.NORTH);
        mapInfo.add(infoLines, BorderLayout.CENTER);

        JPanel box = new RoundedPanel(new BorderLayout(24, 0), 24);
        box.add(mapInfo, BorderLayout.WEST);
        box.add(form, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridBagLayout()); // menaruh box tepat di tengah
        center.setOpaque(false);
        center.add(box);
        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    // Satu baris isian: tulisan di kiri, komponennya mengisi sisa tempat.
    // Parameter bertipe JComponent, jadi berlaku untuk JTextField maupun JComboBox (POLYMORPHISM)
    private static JPanel createRow(String text, JComponent input) {
        JLabel label = createLabel(text, 15);
        label.setPreferredSize(new Dimension(50, 36)); // lebar sama, supaya semua isian sejajar
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    private static JPanel createButtonPair(JButton left, JButton right) {
        JPanel pair = new JPanel(new GridLayout(1, 2, 10, 0)); // dua tombol bersebelahan
        pair.setOpaque(false);
        pair.add(left);
        pair.add(right);
        return pair;
    }

    private static JLabel createLabel(String text, int fontSize) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        label.setForeground(Theme.TEXT);
        return label;
    }

    // Memilih peta di daftar. Peta yang tidak dikenal, misalnya dari command line, ditambahkan dulu
    public void selectMap(String path) {
        for (int i = 0; i < mapBox.getItemCount(); i++) {
            if (mapBox.getItemAt(i).getPath().equals(path)) {
                mapBox.setSelectedIndex(i);
                return;
            }
        }
        MapChoice extra = new MapChoice(path, path, "Peta dari command line");
        mapBox.addItem(extra);
        mapBox.setSelectedItem(extra);
    }

    // Peta yang rusak tetap punya pratinjau, karena GamePanel memakai peta cadangan (Tahap 09)
    private void updatePreview() {
        MapChoice choice = mapBox.getItemAt(mapBox.getSelectedIndex());
        Difficulty level = getSelectedLevel();
        GamePanel panel = new GamePanel(getSettings());
        preview.showMap(panel);
        if (panel.getMapError() == null) {
            setInfo(panel.getTotalCoins() + " koin acak. " + choice.getDescription(), Theme.TEXT);
        } else {
            setInfo(panel.getMapError(), Theme.ERROR);
        }
        levelLabel.setText("+" + level.getExtraChasers() + " pengejar. Tersentuh musuh: -"
                + level.getDamage() / HEART_ENERGY + " hati");
        timeLabel.setText("Waktu " + Clock.format(panel.getClock().getSecondsLeft())
                + ". Pohon tambahan: " + level.getTreePercent() + "%");
    }

    // Suara bisa juga dimatikan dengan tombol M di tengah permainan, jadi tulisannya diperbarui saat menu dibuka
    public void updateSoundButton() {
        if (SoundPlayer.isEnabled()) {
            soundButton.setText("Suara: Nyala");
        } else {
            soundButton.setText("Suara: Mati");
        }
    }

    // VALIDASI isian: nama dipakai di layar nilai, jadi tidak boleh kosong. Pesannya tampil di menu,
    // lalu fokus dikembalikan ke kotak nama supaya pemain bisa langsung mengetik
    public boolean checkName() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            setInfo("Isi namamu dulu sebelum mulai", Theme.ERROR);
        } else if (name.length() > MAX_NAME) {
            setInfo("Nama paling panjang " + MAX_NAME + " huruf", Theme.ERROR);
        } else if (!name.matches(NAME_PATTERN)) {
            setInfo("Nama diawali huruf, tanpa simbol seperti ; < =", Theme.ERROR);
        } else {
            return true;
        }
        nameField.requestFocusInWindow();
        return false;
    }

    private void setInfo(String text, Color color) {
        infoLabel.setText(text);
        infoLabel.setForeground(color);
    }

    // OVERRIDING: selain pemandangan, judulnya juga bergerak
    @Override
    protected void animate() {
        title.nextFrame();
        super.animate();
    }

    public JButton getStartButton() { return startButton; }
    public JButton getScoreButton() { return scoreButton; }
    public JButton getExitButton() { return exitButton; }

    public JTextField getNameField() { return nameField; }

    public String getSelectedMap() {
        return mapBox.getItemAt(mapBox.getSelectedIndex()).getPath();
    }

    private Difficulty getSelectedLevel() {
        return levelBox.getItemAt(levelBox.getSelectedIndex());
    }

    // Mengumpulkan semua isian menjadi satu object untuk dikirim ke permainan
    public GameSettings getSettings() {
        return new GameSettings(nameField.getText().trim(), getSelectedMap(), getSelectedLevel());
    }

    // JOPTIONPANE: dialog siap pakai. "this" = komponen induk, supaya dialog muncul di tengah jendela
    private void showHelp() {
        JOptionPane.showMessageDialog(this, new HelpPanel(), "Cara Bermain", JOptionPane.PLAIN_MESSAGE);
    }
}
