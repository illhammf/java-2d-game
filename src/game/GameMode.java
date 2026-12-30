package game;

// GameMode: tujuan permainan, ditanyakan setelah tombol Mulai ditekan.
// Aturan mainnya SAMA persis. Bedanya hanya satu: apakah hasilnya dicatat di papan nilai
public enum GameMode {

    GRADED("Pengambilan Nilai", true),
    FUN("Main Biasa", false);

    private final String label;
    private final boolean recorded; // true = hasilnya dicatat

    GameMode(String label, boolean recorded) {
        this.label = label;
        this.recorded = recorded;
    }

    public boolean isRecorded() { return recorded; }

    @Override
    public String toString() {
        return label;
    }
}
