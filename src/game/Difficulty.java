package game;

// Difficulty: tingkat kesulitan permainan.
//
// ENUM boleh punya atribut, constructor, dan method seperti class biasa. Setiap pilihan di bawah adalah
// satu object Difficulty yang dibuat sekali oleh Java. Dengan begitu semua angka kesulitan terkumpul
// di satu tabel, dan class lain cukup bertanya lewat getter, tanpa "jika mudah ... jika sulit ..."
public enum Difficulty {

    //        nama    pengejar tambahan, damage, kecepatan pengejar, jarak pandang (petak),
    //                pohon tambahan (persen), waktu (detik untuk setiap koin)
    EASY("Mudah", 0, 10, 2, 5, 0, 9),
    MEDIUM("Sedang", 3, 10, 2, 7, 7, 8),
    HARD("Sulit", 6, 20, 3, 9, 14, 7),
    VERY_HARD("Sangat Sulit", 12, 30, 3, 12, 22, 6);

    private final String label;
    private final int extraChasers; // pengejar di luar yang sudah ada di file peta
    private final int damage;       // energi yang hilang setiap kali tersentuh musuh, 20 = satu hati
    private final int chaserSpeed;  // piksel per frame. Pemain 4, jadi selalu bisa kabur
    private final int chaserRange;
    private final int treePercent;    // berapa persen petak rumput yang ditanami pohon tambahan
    private final int secondsPerCoin; // batas waktu mengikuti jumlah koin, jadi peta besar mendapat waktu lebih lama

    // Constructor enum selalu PRIVATE: tidak ada yang bisa membuat tingkat kesulitan kelima lewat "new"
    Difficulty(String label, int extraChasers, int damage, int chaserSpeed, int chaserRange,
               int treePercent, int secondsPerCoin) {
        this.label = label;
        this.extraChasers = extraChasers;
        this.damage = damage;
        this.chaserSpeed = chaserSpeed;
        this.chaserRange = chaserRange;
        this.treePercent = treePercent;
        this.secondsPerCoin = secondsPerCoin;
    }

    public int getExtraChasers() { return extraChasers; }
    public int getDamage() { return damage; }
    public int getChaserSpeed() { return chaserSpeed; }
    public int getChaserRange() { return chaserRange; }
    public int getTreePercent() { return treePercent; }
    public int getSecondsPerCoin() { return secondsPerCoin; }

    // Kebalikan dari toString: mencari pilihan berdasarkan namanya. Dipakai saat membaca papan nilai dari file
    public static Difficulty fromLabel(String label) {
        for (Difficulty level : values()) {
            if (level.label.equals(label)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Level tidak dikenal: " + label);
    }

    // Teks yang tampil di JComboBox, sama seperti MapChoice
    @Override
    public String toString() {
        return label;
    }
}
