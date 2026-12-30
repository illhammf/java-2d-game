package game;

// MapChoice: satu pilihan di daftar peta pada menu
public class MapChoice {

    private final String label;       // teks yang tampil di daftar
    private final String path;        // lokasi filenya
    private final String description; // keterangan singkat di bawah pratinjau

    public MapChoice(String label, String path, String description) {
        this.label = label;
        this.path = path;
        this.description = description;
    }

    public String getPath() { return path; }
    public String getDescription() { return description; }

    // OVERRIDING toString milik Object: JComboBox memanggil toString untuk menentukan teks yang ditampilkan
    @Override
    public String toString() {
        return label;
    }
}
