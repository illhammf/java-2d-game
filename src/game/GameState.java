package game;

// ENUM: tipe data yang nilainya hanya boleh salah satu dari daftar ini.
// Dibandingkan dengan int (0 = main, 1 = jeda, ...) atau String, enum tidak bisa salah ketik dan tidak bisa
// berisi nilai yang tidak dikenal: compiler langsung menolaknya
public enum GameState {
    PLAYING,   // permainan berjalan
    PAUSED,    // dijeda, bisa dilanjutkan
    GAME_OVER, // energi habis
    WON        // semua koin terkumpul
}
