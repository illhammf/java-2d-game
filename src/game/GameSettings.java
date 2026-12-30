package game;

// GameSettings: pilihan pemain di menu, dibungkus menjadi satu object.
// Tanpa class ini, nama, peta, tingkat kesulitan, dan mode harus dikirim satu per satu
// dari menu ke ScreenManager, lalu ke GameScreen, lalu ke GamePanel.
//
// Semua atribut FINAL dan tidak ada setter (IMMUTABLE): pengaturan tidak bisa berubah di tengah permainan
public class GameSettings {

    private final String playerName;
    private final String mapPath;
    private final Difficulty difficulty;
    private final GameMode mode;

    // OVERLOADING: mode baru ditanyakan setelah menu, jadi sebelum itu nilainya FUN (tidak dicatat)
    public GameSettings(String playerName, String mapPath, Difficulty difficulty) {
        this(playerName, mapPath, difficulty, GameMode.FUN);
    }

    public GameSettings(String playerName, String mapPath, Difficulty difficulty, GameMode mode) {
        this.playerName = playerName;
        this.mapPath = mapPath;
        this.difficulty = difficulty;
        this.mode = mode;
    }

    public String getPlayerName() { return playerName; }
    public String getMapPath() { return mapPath; }
    public Difficulty getDifficulty() { return difficulty; }
    public GameMode getMode() { return mode; }

    // Karena tidak bisa diubah, berganti peta berarti membuat object baru dengan isi lain yang sama
    public GameSettings withMap(String newMapPath) {
        return new GameSettings(playerName, newMapPath, difficulty, mode);
    }

    public GameSettings withMode(GameMode newMode) {
        return new GameSettings(playerName, mapPath, difficulty, newMode);
    }
}
