# Tahap 07: Inheritance

**Materi:** Pertemuan 08-09 (sudah dipelajari)

## Tujuan
Memindahkan kode yang sama pada `Player` dan `Coin` ke satu class induk, lalu memakainya untuk membuat musuh.

![Hasil Tahap 07](../screenshots/tahap-07.png)

## Masalah dari Tahap 06
`Player` dan `Coin` sama-sama punya posisi, kotak sentuh, dan `draw`. Jika musuh dibuat dengan cara yang sama, kode itu ditulis untuk ketiga kalinya. Saat ada kesalahan, perbaikannya juga harus dilakukan di tiga tempat.

## Konsep
Inheritance berarti sebuah class mewarisi data dan perilaku class lain.

Analoginya **formulir pendaftaran**: semua formulir punya kolom nama dan tanggal. Bagian itu cukup dibuat sekali sebagai formulir dasar, lalu setiap jenis formulir menambahkan kolomnya sendiri.

| Istilah | Arti | Contoh di game |
|---|---|---|
| Superclass | class induk | `Entity` |
| Subclass | class turunan | `Player`, `Coin`, `Enemy` |
| `extends` | menyatakan hubungan turunan | `class Enemy extends Entity` |
| `super(...)` | memanggil constructor induk | baris pertama constructor `Coin` |
| `abstract` class | class yang tidak bisa dibuat object-nya | `Entity` |
| `abstract` method | method tanpa isi, wajib ditulis turunan | `draw` |
| Overriding | turunan menulis isi method milik induk | `draw` di `Enemy` |
| `protected` | bisa dipakai turunan dan class di package yang sama | `tryMove` |

```
                Entity (abstract)
     posisi, ukuran, hitbox, tryMove, draw
          |            |            |
        Player        Coin        Enemy
     nama, skor,     nilai,     arah gerak,
     energi, kebal   gambar     damage
```

Cara mengujinya adalah kalimat **"adalah"**: "Enemy adalah Entity" masuk akal, jadi inheritance cocok. "Player adalah Coin" tidak masuk akal. Di Java, satu class hanya boleh memiliki satu induk langsung.

## File
| File | Perubahan |
|---|---|
| `Entity.java` | baru, class induk |
| `Enemy.java` | baru, musuh yang berpatroli |
| `Player.java` | turunan `Entity`, menambah `takeDamage` dan jeda kebal |
| `Coin.java` | turunan `Entity`, `getBounds()` diganti `getHitbox()` dari induk |
| `GamePanel.java` | menambah array musuh, pemeriksaan sentuhan, dan teks "Energi habis" |

## Memanggil constructor induk
```java
public Coin(int col, int row) {
    super(col * GamePanel.TILE_SIZE, row * GamePanel.TILE_SIZE, GamePanel.TILE_SIZE,
          12, 12, 24, 24);
    this.value = 10;
}
```
Bagian induk diisi lebih dulu, baru bagian khusus koin. Empat angka terakhir adalah letak dan ukuran hitbox.

## `private` tetap berlaku untuk turunan
Setiap object `Enemy` memiliki posisi `x`, tetapi `x` bersifat `private` di `Entity`. Menulis `x += 2;` di `Enemy` ditolak compiler:
```
error: x has private access in Entity
```
Posisi dibaca lewat `getX()` dan diubah lewat `tryMove`. Dengan begitu tidak ada entity yang bisa bergeser tanpa pemeriksaan pohon.

`tryMove` dibuat `protected`, bukan `public`, karena bergerak adalah keputusan entity itu sendiri.

## Satu method, dua pemakai
```java
// Player: kedua sumbu dicoba terpisah, sehingga bisa menyusur pohon
tryMove(dx, 0, map);
tryMove(0, dy, map);

// Enemy: jika terhalang, berbalik arah
if (!tryMove(dx, dy, map)) {
    dx = -dx;
    dy = -dy;
}
```
Pemeriksaan tabrakan dari Tahap 04 kini ditulis sekali di `Entity` dan dipakai dengan cara berbeda.

## Class dan method `abstract`
`Entity` hanya konsep umum, sehingga tidak punya gambar yang jelas. Compiler menjaga dua aturan:

| Yang ditulis | Pesan error |
|---|---|
| `new Entity(...)` | `Entity is abstract; cannot be instantiated` |
| class turunan tanpa `draw` | `... is not abstract and does not override abstract method draw(Graphics2D) in Entity` |

`@Override` membantu menemukan salah ketik. Jika `draw` tertulis `drwa`, compiler langsung menolak karena method itu tidak ada di induk.

## Jeda kebal
```
sentuh musuh  ->  energi -10  ->  kebal 90 frame (berkedip)  ->  bisa terkena lagi
```
Game loop berjalan sekitar 60 kali per detik. Tanpa jeda, energi 50 habis dalam 5 frame, kurang dari 0,1 detik. Jika energi mencapai 0, `alive` menjadi `false` dan pemain tidak bisa bergerak.

## Yang belum ada
Koin dan musuh masih digambar dengan loop terpisah, padahal keduanya `Entity`. Di Tahap 08, satu array `Entity[]` akan menampung semuanya. Layar game over dibuat di Tahap 11.

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```

## Latihan
1. Hapus pemanggilan `super(...)` di constructor `Coin`. Apa pesan error-nya, dan kenapa Java membutuhkannya?
2. Ubah musuh pertama menjadi `new Enemy(3, 3, 10, 0)`. Kenapa sekarang ia berbalik sebelum menyentuh pohon di kanan?
3. Sebutkan method yang dimiliki `Coin` tetapi tidak ditulis di `Coin.java`.
4. Buat class `Rock extends Entity` yang menggambar batu, lalu tampilkan satu di petak kosong. Method apa yang wajib kamu tulis?
