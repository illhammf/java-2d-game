package game;

import java.awt.Graphics2D;
import java.awt.Rectangle;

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
    private final int size;

    // Letak dan ukuran hitbox, dihitung dari pojok kiri atas entity
    private final int hitX;
    private final int hitY;
    private final int hitW;
    private final int hitH;

    // PROTECTED: bisa dipakai oleh class turunan (dan class lain di package game).
    // Constructor ini tidak perlu public, karena hanya dipanggil turunan lewat super(...)
    protected Entity(int x, int y, int size, int hitX, int hitY, int hitW, int hitH) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.hitX = hitX;
        this.hitY = hitY;
        this.hitW = hitW;
        this.hitH = hitH;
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

    // true = entity sudah selesai dipakai dan boleh dihapus dari array. Bawaan: tidak pernah
    public boolean isRemoved() {
        return false;
    }

    // METHOD ABSTRACT: tidak punya isi, karena bentuk tiap entity berbeda.
    // Setiap turunan WAJIB menulis isinya sendiri, jika tidak, compiler menolak
    public abstract void draw(Graphics2D g2);
}
