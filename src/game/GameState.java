package game;

// ENUM: tipe data yang nilainya hanya boleh salah satu dari daftar ini.
// Dibandingkan dengan int (0 = main, 1 = jeda, ...) atau String, enum tidak bisa salah ketik dan tidak bisa
// berisi nilai yang tidak dikenal: compiler langsung menolaknya
//
// Setiap keadaan membawa dua data: tulisan untuk papan nilai, dan suara yang terdengar saat keadaan itu dimulai
public enum GameState {

    PLAYING("Berhenti", Sound.CLICK),  // permainan berjalan. "Berhenti" = layarnya ditutup sebelum selesai
    PAUSED("Berhenti", Sound.CLICK),   // dijeda, bisa dilanjutkan
    GAME_OVER("Kalah", Sound.LOSE),    // energi habis
    TIME_UP("Waktu habis", Sound.TIME_UP),
    WON("Menang", Sound.WIN);          // semua koin terkumpul

    private final String result;
    private final Sound sound;

    GameState(String result, Sound sound) {
        this.result = result;
        this.sound = sound;
    }

    public String getResult() { return result; }
    public Sound getSound() { return sound; }

    public boolean isFinished() {
        return this != PLAYING && this != PAUSED;
    }
}
