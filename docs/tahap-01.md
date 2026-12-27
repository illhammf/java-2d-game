# Tahap 01: Class dan Object

**Materi:** Pertemuan 01 (sudah dipelajari)

## Tujuan
Menampilkan jendela game berisi satu karakter yang dibuat dari class `Player`.

![Hasil Tahap 01](../screenshots/tahap-01.png)

## Konsep
Class adalah **cetakan kue**, object adalah **kue** yang dihasilkan. Satu cetakan bisa menghasilkan banyak kue.

| Istilah | Arti | Contoh di game |
|---|---|---|
| Class | cetakan berisi data dan perilaku | `class Player` |
| Object | wujud nyata yang dibuat dari class | `new Player(376, 276)` |
| Atribut | data milik object | `x`, `y` |
| Method | perilaku object | `draw(g2)` |
| Constructor | dijalankan sekali saat object dibuat | `Player(int x, int y)` |

## File
| File | Tugas |
|---|---|
| `Main.java` | titik awal program, membuat jendela |
| `GamePanel.java` | kanvas tempat menggambar |
| `Player.java` | data dan gambar karakter |

## Alur program
```
Main  ->  JFrame (jendela)  ->  GamePanel (kanvas)  ->  Player (karakter)
```

## Penjelasan kode
Potongan kode berikut berasal dari versi Tahap 01. Kode di versi terbaru sudah berkembang.

### Membuat class
```java
public class Player {
    int x; // atribut
    int y;

    public Player(int x, int y) { // constructor
        this.x = x;
        this.y = y;
    }
}
```
`this.x` adalah atribut milik object, sedangkan `x` adalah nilai yang dikirim lewat parameter.

### Membuat object
```java
private final Player player = new Player(376, 276);
```
Kata kunci `new` membuat object baru, lalu constructor mengisi posisi awalnya.

### Memanggil method
```java
player.draw(g2);
```
Tanda titik berarti "minta object `player` menjalankan `draw`". `GamePanel` tidak perlu tahu cara menggambar karakter, karena itu tugas `Player`.

## Koordinat layar
Titik (0, 0) ada di **pojok kiri atas**. Nilai `x` bertambah ke kanan, nilai `y` bertambah ke **bawah**.

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```

## Latihan
Kerjakan pada kode Tahap 01.
1. Ubah `new Player(376, 276)` menjadi `new Player(0, 0)`. Di mana karakter muncul, dan kenapa?
2. Buat object `Player` kedua di posisi lain, lalu gambar keduanya. Berapa class dan berapa object yang ada sekarang?
3. Ganti warna baju karakter di method `draw`. Kenapa kedua karakter ikut berubah?
