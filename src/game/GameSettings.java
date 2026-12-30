package game;

// GameSettings: pilihan pemain di menu, dibungkus menjadi satu object.
// Tanpa class ini, nama, peta, dan tingkat kesulitan harus dikirim satu per satu
// dari menu ke ScreenManager, lalu ke GameScreen, lalu ke GamePanel.
//
// Semua atribut FINAL dan tidak ada setter (IMMUTABLE): pengaturan tidak bisa berubah di tengah permainan
public class GameSettings {

    private final String playerName;
    private final String mapPath;
    private final Difficulty difficulty;

    public GameSettings(String playerName, String mapPath, Difficulty difficulty) {
        this.playerName = playerName;
        this.mapPath = mapPath;
        this.difficulty = difficulty;
    }

    public String getPlayerName() { return playerName; }
    public String getMapPath() { return mapPath; }
    public Difficulty getDifficulty() { return difficulty; }

    // Karena tidak bisa diubah, berganti peta berarti membuat object baru dengan nama dan kesulitan yang sama
    public GameSettings withMap(String newMapPath) {
        return new GameSettings(playerName, newMapPath, difficulty);
    }
}
