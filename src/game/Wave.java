package game;

// Wave: bentuk gelombang suara. Nada yang sama terdengar berbeda jika bentuk gelombangnya berbeda,
// seperti seruling dan terompet yang memainkan lagu yang sama
public enum Wave {
    SINE,     // bulat dan lembut, seperti siulan
    TRIANGLE, // lembut tetapi lebih jelas, seperti seruling
    SQUARE,   // tajam, suara khas game lama
    NOISE     // acak, seperti desis angin
}
