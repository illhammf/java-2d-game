package game;

// GameSettings: semua pilihan pemain sebelum bermain, dibungkus menjadi satu object.
// Tanpa class ini, nama, peta, tingkat kesulitan, mode, dan batas waktu harus dikirim satu per satu
// dari menu ke ScreenManager, lalu ke GameScreen, lalu ke GamePanel.
//
// Semua atribut FINAL dan tidak ada setter (IMMUTABLE): pengaturan tidak bisa berubah di tengah permainan
public class GameSettings {

    static final int NO_TIME_LIMIT = 0;

    private final String playerName;
    private final String mapPath;
    private final Difficulty difficulty;
    private final GameMode mode;
    private final int timeLimit; // detik, NO_TIME_LIMIT = tanpa batas waktu

    // OVERLOADING: mode dan waktu baru ditanyakan setelah menu, jadi sebelum itu dipakai nilai yang paling bebas
    public GameSettings(String playerName, String mapPath, Difficulty difficulty) {
        this(playerName, mapPath, difficulty, GameMode.FUN, NO_TIME_LIMIT);
    }

    public GameSettings(String playerName, String mapPath, Difficulty difficulty, GameMode mode, int timeLimit) {
        this.playerName = playerName;
        this.mapPath = mapPath;
        this.difficulty = difficulty;
        this.mode = mode;
        this.timeLimit = timeLimit;
    }

    public String getPlayerName() { return playerName; }
    public String getMapPath() { return mapPath; }
    public Difficulty getDifficulty() { return difficulty; }
    public GameMode getMode() { return mode; }
    public int getTimeLimit() { return timeLimit; }

    // Karena tidak bisa diubah, berganti peta berarti membuat object baru dengan isi lain yang sama
    public GameSettings withMap(String newMapPath) {
        return new GameSettings(playerName, newMapPath, difficulty, mode, timeLimit);
    }

    public GameSettings withMode(GameMode newMode) {
        return new GameSettings(playerName, mapPath, difficulty, newMode, timeLimit);
    }

    public GameSettings withTimeLimit(int seconds) {
        return new GameSettings(playerName, mapPath, difficulty, mode, seconds);
    }
}
