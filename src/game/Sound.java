package game;

// Sound: semua efek suara di game. Tidak ada file suara di repository ini: setiap suara hanya berupa
// DATA nada seperti di bawah, lalu ToneMaker mengubahnya menjadi suara sungguhan.
//
// Satu nada = {frekuensi awal, frekuensi akhir, lama dalam milidetik}.
// Frekuensi = tinggi nada dalam hertz (getaran per detik): makin besar makin melengking.
// Jika awal dan akhirnya berbeda, nadanya meluncur, misalnya {800, 200, 300} terdengar "piuuu".
// Coba ubah angkanya, lalu dengarkan hasilnya
public enum Sound {

    //    bentuk gelombang, kekerasan (0 sampai 1), daftar nada
    COIN(Wave.SQUARE, 0.16, new int[][]{{1047, 1047, 60}, {1568, 1568, 190}}),                   // "ta-ting!"
    SWORD(Wave.NOISE, 0.30, new int[][]{{2500, 9000, 60}, {9000, 1500, 90}}),                    // "wusss"
    HIT(Wave.SQUARE, 0.22, new int[][]{{420, 110, 110}}),                                        // "duk!"
    DEFEAT(Wave.TRIANGLE, 0.50, new int[][]{{950, 160, 260}, {500, 1500, 60}}),                  // "piuuu-plop"
    HURT(Wave.SQUARE, 0.18, new int[][]{{620, 330, 120}, {400, 170, 200}}),                      // "a-duh"
    PICKUP(Wave.TRIANGLE, 0.45, new int[][]{{523, 659, 70}, {784, 1047, 110}}),                  // "plu-ip"
    POTION(Wave.SINE, 0.55, new int[][]{{220, 480, 90}, {220, 560, 90}, {260, 1100, 200}}),      // "glek glek aaah"
    TICK(Wave.SQUARE, 0.14, new int[][]{{1700, 1300, 28}, {0, 0, 90}, {1200, 950, 28}}),         // "tik-tok"
    CLICK(Wave.TRIANGLE, 0.40, new int[][]{{900, 600, 40}}),                                     // "tuk"
    START(Wave.TRIANGLE, 0.45, new int[][]{{523, 523, 90}, {659, 659, 90}, {784, 784, 90}, {1047, 1047, 230}}),
    WIN(Wave.SQUARE, 0.16, new int[][]{{523, 523, 110}, {659, 659, 110}, {784, 784, 110}, {1047, 1047, 220},
            {784, 784, 110}, {1047, 1047, 160}, {1319, 1319, 480}}),
    LOSE(Wave.SQUARE, 0.16, new int[][]{{392, 380, 260}, {370, 358, 260}, {349, 338, 260}, {330, 215, 750}}), // "wah wah waaah"
    TIME_UP(Wave.SQUARE, 0.18, new int[][]{{1480, 1480, 55}, {1175, 1175, 55}, {1480, 1480, 55}, {1175, 1175, 55},
            {1480, 1480, 55}, {1175, 1175, 55}, {1480, 1480, 55}, {1175, 1175, 55}, {0, 0, 80},
            {520, 520, 130}, {390, 180, 480}});                                                  // "kriiing! teeet"

    private final Wave wave;
    private final double volume;
    private final int[][] notes; // ARRAY 2 DIMENSI: satu baris = satu nada

    Sound(Wave wave, double volume, int[][] notes) {
        this.wave = wave;
        this.volume = volume;
        this.notes = notes;
    }

    public Wave getWave() { return wave; }
    public double getVolume() { return volume; }

    // package-private: array bisa diubah oleh penerimanya, jadi hanya diberikan ke class di package ini
    int[][] getNotes() { return notes; }
}
