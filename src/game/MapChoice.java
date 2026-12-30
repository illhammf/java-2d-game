package game;

// MapChoice: satu pilihan di daftar peta pada menu, yaitu teks yang tampil dan lokasi filenya
public class MapChoice {

    private final String label;
    private final String path;

    public MapChoice(String label, String path) {
        this.label = label;
        this.path = path;
    }

    public String getPath() { return path; }

    // OVERRIDING toString milik Object: JComboBox memanggil toString untuk menentukan teks yang ditampilkan
    @Override
    public String toString() {
        return label;
    }
}
