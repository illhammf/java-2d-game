package game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

// Entity: CLASS INDUK (superclass) untuk semua benda di dalam peta.
// Isinya hanya bagian yang SAMA pada Player, Coin, dan Enemy, supaya tidak ditulis berulang.
//
// ABSTRACT: Entity hanya konsep umum, jadi "new Entity(...)" ditolak compiler.
// Yang dibuat adalah turunannya: "Player ADALAH Entity", "Coin ADALAH Entity" (hubungan IS-A)
public abstract class Entity {

    // Tetap PRIVATE walaupun ada turunan. Class turunan memiliki data ini di dalam object-nya,
    // tetapi harus membacanya lewat getter. Dengan begitu posisi hanya bisa berubah lewat tryMove
    private int x;
    private int y;
    private final int startX; // tempat pertama kali muncul
    private final int startY;
    private final int size;

    // Letak dan ukuran hitbox, dihitung dari pojok kiri atas entity
    private final int hitX;
    private final int hitY;
    private final int hitW;
    private final int hitH;

    private int frame; // nomor frame untuk ANIMASI, bertambah satu di setiap frame
    private final List<Entity> newEffects = new ArrayList<>(); // efek yang menunggu diambil GamePanel

    // PROTECTED: bisa dipakai oleh class turunan (dan class lain di package game).
    // Constructor ini tidak perlu public, karena hanya dipanggil turunan lewat super(...)
    protected Entity(int x, int y, int size, int hitX, int hitY, int hitW, int hitH) {
        this.x = x;
        this.y = y;
        startX = x;
        startY = y;
        this.size = size;
        this.hitX = hitX;
        this.hitY = hitY;
        this.hitW = hitW;
        this.hitH = hitH;
        frame = (x + y * 3) / 8; // nilai awal berbeda menurut posisi, supaya koin tidak berputar serempak
    }

    // ---- Diwariskan: turunan langsung memiliki semua method ini ----
    public int getX() { return x; }
    public int getY() { return y; }
    public int getSize() { return size; }

    // Mengembalikan kotak baru, bukan menyerahkan atribut aslinya
    public Rectangle getHitbox() {
        return new Rectangle(x + hitX, y + hitY, hitW, hitH);
    }

    // Menggeser entity bila tujuannya tidak terhalang. Mengembalikan true jika berhasil bergeser.
    // PROTECTED, bukan public: bergerak adalah keputusan entity itu sendiri,
    // sehingga class di luar package tidak bisa memindahkannya sembarangan
    protected boolean tryMove(int dx, int dy, TileMap map) {
        if (map.isBlocked(x + dx + hitX, y + dy + hitY, hitW, hitH)) {
            return false;
        }
        x += dx;
        y += dy;
        return true;
    }

    // Satu-satunya perpindahan yang tidak lewat tryMove. Aman, karena tempat awal pasti tidak terhalang
    protected void returnToStart() {
        x = startX;
        y = startY;
    }

    // ---- ANIMASI: gambar berubah sedikit demi sedikit mengikuti nomor frame ----
    void nextFrame() {
        frame++;
    }

    protected int getFrame() { return frame; }

    // Bilangan yang naik turun dengan halus antara 1 dan -1. Satu putaran selesai dalam period frame.
    // Hampir semua animasi di game ini memakai method ini: koin berputar, musuh kembang kempis, sayap mengepak
    protected double wave(int period) {
        return Math.cos(2 * Math.PI * frame / period);
    }

    protected void drawShadow(Graphics2D g2, int width) {
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillOval(x + (size - width) / 2, y + size - 9, width, 9);
    }

    // ---- EFEK: tulisan dan percikan yang muncul karena entity ini ----
    // Entity tidak mengenal GamePanel, jadi ia hanya MENITIPKAN efeknya di sini
    protected void addEffect(Entity effect) {
        newEffects.add(effect);
    }

    // Dipanggil GamePanel di setiap frame: menyerahkan titipan, lalu mengosongkannya
    List<Entity> takeEffects() {
        if (newEffects.isEmpty()) {
            return List.of(); // daftar kosong
        }
        List<Entity> taken = new ArrayList<>(newEffects); // salinan, karena yang asli dikosongkan
        newEffects.clear();
        return taken;
    }

    // ---- Perilaku BAWAAN: turunan boleh menimpanya (OVERRIDING) bila butuh perilaku lain ----
    // Bukan abstract, jadi turunan yang tidak membutuhkannya tidak wajib menulis apa pun.
    //
    // Saat GamePanel memanggil e.update(...), Java melihat OBJECT yang ditunjuk e ketika program
    // berjalan, lalu menjalankan versi milik object itu. Inilah DYNAMIC BINDING

    // Dipanggil setiap frame. Bawaan: diam saja (dipakai Coin)
    public void update(TileMap map) {
    }

    // Dipanggil saat hitbox entity ini bersentuhan dengan pemain. Bawaan: tidak terjadi apa-apa
    public void onTouch(Player player) {
    }

    // Dipanggil saat entity ini terkena ayunan pedang pemain. Bawaan: tidak terjadi apa-apa (koin, ramuan)
    public void onHit() {
    }

    // true = benda yang harus dikumpulkan, jadi ditunjuk oleh panah di sekitar pemain. Bawaan: bukan
    public boolean isTarget() {
        return false;
    }

    // Warna titiknya di minimap. Bawaan: null, artinya tidak ditampilkan (tulisan dan percikan)
    public Color getMapColor() {
        return null;
    }

    // true = entity sudah selesai dipakai dan boleh dihapus dari daftar. Bawaan: tidak pernah
    public boolean isRemoved() {
        return false;
    }

    // METHOD ABSTRACT: tidak punya isi, karena bentuk tiap entity berbeda.
    // Setiap turunan WAJIB menulis isinya sendiri, jika tidak, compiler menolak
    public abstract void draw(Graphics2D g2);
}
