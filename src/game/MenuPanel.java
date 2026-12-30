package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

// MenuPanel: kartu "menu", layar pertama yang dilihat pemain
public class MenuPanel extends JPanel {

    private static final int FRAME_DELAY = 25; // milidetik, sekitar 40 gambar per detik

    // JCOMBOBOX: daftar pilihan. <MapChoice> = generics seperti pada List (Tahap 10)
    private final JComboBox<MapChoice> mapBox = new JComboBox<>();
    private final JButton startButton = new GameButton("Mulai", Theme.BUTTON_MAIN);
    private final MapPreview preview = new MapPreview();
    private final JLabel infoLabel = createLabel("", 13);

    private final WavyTitle title = new WavyTitle("Java 2D Game", GameScreen.WIDTH_PX, 100);
    private final MenuScene scene = new MenuScene();
    private final Timer animationTimer = new Timer(FRAME_DELAY, e -> animate());

    public MenuPanel(String initialMap) {
        super(new BorderLayout());
        // Ukurannya sama dengan layar game, supaya jendela tidak berubah ukuran saat berpindah layar
        setPreferredSize(new Dimension(GameScreen.WIDTH_PX, GameScreen.HEIGHT_PX));
        setBorder(BorderFactory.createEmptyBorder(16, 0, 110, 0)); // ruang di bawah untuk pemain yang berlari

        mapBox.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        for (MapChoice choice : MapList.getMaps()) {
            mapBox.addItem(choice);
        }
        for (MapChoice choice : MapList.getBrokenMaps()) {
            mapBox.addItem(choice);
        }
        selectMap(initialMap.replace('\\', '/')); // Windows juga menerima maps\map01.txt
        mapBox.addActionListener(e -> updatePreview()); // dijalankan setiap kali pilihan berganti
        updatePreview();

        // EVENT HANDLING: Swing memanggil kode kita saat sesuatu terjadi, bukan kita yang terus memeriksa.
        // Lambda "e -> ..." adalah isi dari ActionListener.actionPerformed(ActionEvent e).
        // Tombol Mulai dipasangi listener oleh ScreenManager, karena ia yang berpindah layar
        JButton helpButton = new GameButton("Cara Bermain", Theme.BUTTON);
        helpButton.addActionListener(e -> showHelp());
        JButton exitButton = new GameButton("Keluar", Theme.BUTTON);
        exitButton.addActionListener(e -> confirmExit());

        // GRIDLAYOUT(0, 1): satu kolom dengan jumlah baris mengikuti isinya, semua kotak berukuran sama
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        form.setOpaque(false);
        form.add(createLabel("Pilih peta:", 16));
        form.add(mapBox);
        form.add(startButton);
        form.add(helpButton);
        form.add(exitButton);

        JPanel mapInfo = new JPanel(new BorderLayout(0, 10));
        mapInfo.setOpaque(false);
        mapInfo.add(preview, BorderLayout.CENTER);
        mapInfo.add(infoLabel, BorderLayout.SOUTH);

        JPanel box = new RoundedPanel(new BorderLayout(24, 0), 24);
        box.add(mapInfo, BorderLayout.WEST);
        box.add(form, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridBagLayout()); // menaruh box tepat di tengah
        center.setOpaque(false);
        center.add(box);
        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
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
        GamePanel panel = new GamePanel(choice.getPath());
        preview.showMap(panel);
        if (panel.getMapError() == null) {
            setInfo(panel.getTotalCoins() + " koin. " + choice.getDescription(), Theme.TEXT);
        } else {
            setInfo(panel.getMapError(), Theme.ERROR);
        }
    }

    private void setInfo(String text, Color color) {
        infoLabel.setText(text);
        infoLabel.setForeground(color);
    }

    // ---- ANIMASI: Swing Timer hanya berjalan selama menu terlihat ----
    public void startAnimation() { animationTimer.start(); }
    public void stopAnimation() { animationTimer.stop(); }

    private void animate() {
        scene.update();
        title.nextFrame();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        scene.draw(g2);
        g2.dispose();
    }

    public JButton getStartButton() { return startButton; }

    public String getSelectedMap() {
        return mapBox.getItemAt(mapBox.getSelectedIndex()).getPath();
    }

    // JOPTIONPANE: dialog siap pakai. "this" = komponen induk, supaya dialog muncul di tengah jendela
    private void showHelp() {
        JOptionPane.showMessageDialog(this, new HelpPanel(), "Cara Bermain", JOptionPane.PLAIN_MESSAGE);
    }

    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari game?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            System.exit(0); // menghentikan program beserta semua thread-nya
        }
    }
}
