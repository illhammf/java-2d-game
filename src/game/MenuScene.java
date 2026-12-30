package game;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

// MenuScene: pemandangan di belakang menu. Pemain berlari melintasi layar, dikejar rombongan musuh.
// Yang dipakai adalah class YANG SAMA dengan di game (TileMap, Player, Enemy), jadi animasinya tidak ditulis ulang
public class MenuScene {

    // Hanya 16 kolom yang ditulis. Peta sebenarnya dua kali lebih lebar: 8 kolom tambahan di kiri dan di kanan
    // berada di luar layar, tempat rombongan muncul dan menghilang
    private static final String[] ROWS = {
            "################",
            "#..............#",
            "#..............#",
            "#..............#",
            "#~............~#",
            "~~............~~",
            "~~............~~",
            "#~............~#",
            "#..............#",
            "#..............#",
            "#..............#",
            "................",
            "================",
            "#.##.#.##.#.##.#"};
    private static final int HIDDEN_COLUMNS = 8;
    private static final int RUN_ROW = 12;  // baris jalan
    private static final int RUN_SPEED = 2; // sama dengan musuh, jadi jaraknya tetap dan pemain tidak tertangkap

    private final TileMap map = createMap();
    private final List<Entity> runners = new ArrayList<>(); // hanya dipakai EDT, jadi cukup ArrayList
    private Player player;

    public MenuScene() {
        restart();
    }

    private static TileMap createMap() {
        int columns = GamePanel.COLUMNS + 2 * HIDDEN_COLUMNS;
        int[][] tiles = new int[ROWS.length][columns];
        for (int row = 0; row < ROWS.length; row++) {
            for (int col = 0; col < columns; col++) {
                switch (ROWS[row].charAt((col + HIDDEN_COLUMNS) % GamePanel.COLUMNS)) {
                    case MapLoader.TREE -> tiles[row][col] = TileMap.TREE;
                    case MapLoader.ROAD -> tiles[row][col] = TileMap.ROAD;
                    case MapLoader.WATER -> tiles[row][col] = TileMap.WATER;
                    default -> { } // rumput
                }
            }
        }
        return new TileMap(tiles);
    }

    // Menaruh rombongan kembali di sisi kiri, di luar layar
    private void restart() {
        KeyHandler keys = new KeyHandler();
        keys.right = true; // seolah tombol kanan terus ditahan
        int size = GamePanel.TILE_SIZE;
        player = new Player("Menu", 7 * size, RUN_ROW * size, size, keys);
        player.setSpeed(RUN_SPEED);

        runners.clear();
        runners.add(new BatEnemy(0, RUN_ROW, RUN_SPEED, 0));
        runners.add(new GhostEnemy(1, RUN_ROW, RUN_SPEED));
        runners.add(new Enemy(3, RUN_ROW, RUN_SPEED, 0));
        runners.add(new ChaserEnemy(4, RUN_ROW, RUN_SPEED, 0, player));
        runners.add(player);
    }

    public void update() {
        map.nextFrame();
        int oldX = player.getX();
        for (Entity e : runners) {
            e.nextFrame();
            e.update(map);
        }
        if (player.getX() == oldX) { // sudah mentok di ujung kanan peta
            restart();
        }
    }

    public void draw(Graphics2D g2) {
        Graphics2D local = (Graphics2D) g2.create();
        local.translate(-HIDDEN_COLUMNS * GamePanel.TILE_SIZE, 0); // geser supaya kolom tersembunyi di luar layar
        map.draw(local, GamePanel.TILE_SIZE);
        for (Entity e : runners) {
            e.draw(local);
        }
        local.dispose();
    }
}
