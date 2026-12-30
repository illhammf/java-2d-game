package game;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// ScorePanel: layar papan nilai
public class ScorePanel extends ScenePanel {

    private static final String[] COLUMNS = {"No", "Nama", "Nilai", "Level", "Peta", "Hasil", "Waktu", "Batas",
            "Tanggal"};
    private static final int[] COLUMN_WIDTHS = {30, 130, 42, 84, 118, 78, 46, 46, 116};

    private static final int TABLE_WIDTH = 690;
    private static final int TABLE_HEIGHT = 370;

    private final ScoreBoard board;
    // JTABLE hanya MENAMPILKAN tabel. Isinya disimpan object lain, yaitu TABLE MODEL.
    // Mengubah model membuat tabelnya ikut berubah. 0 = belum ada baris
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0);
    private final JLabel infoLabel = new JLabel("", JLabel.CENTER);
    private final JButton backButton = new GameButton("Kembali", Theme.BUTTON_MAIN);

    public ScorePanel(MenuScene scene, ScoreBoard board) {
        super(new GridBagLayout(), scene);
        this.board = board;

        JLabel title = new JLabel("Papan Nilai", JLabel.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        title.setForeground(Theme.COIN);
        infoLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        // Ukuran tetap: pesan yang panjang dipotong "...", bukan melebarkan kotak sampai tabelnya terjepit
        infoLabel.setPreferredSize(new Dimension(TABLE_WIDTH, 18));

        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);
        footer.add(infoLabel, BorderLayout.NORTH);
        footer.add(backButton, BorderLayout.CENTER);

        // JSCROLLPANE: jendela geser. Tabelnya boleh lebih panjang daripada tempatnya
        JScrollPane scroll = new JScrollPane(createTable());
        scroll.setPreferredSize(new Dimension(TABLE_WIDTH, TABLE_HEIGHT));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BUTTON));
        scroll.getViewport().setBackground(Theme.PANEL);

        JPanel box = new RoundedPanel(new BorderLayout(0, 14), 22);
        box.add(title, BorderLayout.NORTH);
        box.add(scroll, BorderLayout.CENTER);
        box.add(footer, BorderLayout.SOUTH);
        add(box);
    }

    private JTable createTable() {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null); // tanpa editor, isi sel tidak bisa diketik ulang
        table.getTableHeader().setReorderingAllowed(false);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        table.setRowHeight(26);
        table.setBackground(Theme.PANEL);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.BUTTON);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }
        return table;
    }

    // Dipanggil setiap kali layar ini dibuka. Hasil yang tadinya gagal disimpan dicoba lagi di sini
    public void refresh() {
        boolean saved = board.save();
        model.setRowCount(0); // mengosongkan tabel
        try {
            List<ScoreEntry> entries = board.load();
            for (ScoreEntry e : entries) {
                model.addRow(new Object[]{model.getRowCount() + 1, e.getName(), e.getScore(), e.getLevel(),
                        e.getMapName(), e.getResult(), Clock.format(e.getSeconds()), formatLimit(e.getTimeLimit()),
                        e.getDate()});
            }
            showInfo(entries.size() + " hasil, tersimpan di " + board.getPath(), Theme.TEXT);
        } catch (IOException e) {
            showInfo("Papan nilai tidak bisa dibaca: " + e.getMessage(), Theme.ERROR);
            return;
        }

        if (!saved) {
            showInfo("Ada hasil yang BELUM tersimpan. Tutup " + board.getPath()
                    + " di Excel, lalu buka layar ini lagi", Theme.ERROR);
        } else if (board.getSkippedLines() > 0) {
            showInfo(board.getSkippedLines() + " baris di " + board.getPath() + " rusak dan dilewati", Theme.ERROR);
        }
    }

    private static String formatLimit(int seconds) {
        if (seconds == GameSettings.NO_TIME_LIMIT) {
            return "bebas";
        }
        return Clock.format(seconds);
    }

    private void showInfo(String text, Color color) {
        infoLabel.setText(text);
        infoLabel.setForeground(color);
    }

    public JButton getBackButton() { return backButton; }
}
