# Tahap 06: Memory Management

**Materi:** Pertemuan 07 (sudah dipelajari)

## Tujuan
Melihat cara Java menyimpan object di memori, lalu benar-benar melepas koin yang sudah diambil, bukan hanya menyembunyikannya.

![Hasil Tahap 06](../screenshots/tahap-06.png)

## Masalah dari Tahap 05
Koin yang diambil hanya ditandai `collected` dan tidak digambar. Object-nya masih tersimpan di array walaupun tidak akan dipakai lagi.

## Konsep
Bayangkan object sebagai **rumah** dan variabel sebagai **kertas berisi alamat rumah**. Menyalin kertas tidak membuat rumah baru. Jika tidak ada lagi kertas yang memuat alamat sebuah rumah, rumah itu boleh dibongkar.

| Istilah | Arti | Contoh di game |
|---|---|---|
| Stack | tempat variabel lokal, hilang saat method selesai | `i` dan `c` di `checkCoins` |
| Heap | tempat semua object yang dibuat dengan `new` | object `Player`, `Coin`, dan array `coins` |
| Reference | alamat menuju object di heap | isi `coins[0]` |
| `null` | reference yang tidak menunjuk ke object mana pun | koin yang sudah diambil |
| Aliasing | dua variabel menunjuk ke satu object | `Coin c = coins[i];` |
| `static` | satu salinan milik class, dipakai bersama semua object | gambar koin |
| Garbage collector | pembersih object yang tidak bisa dijangkau lagi | koin setelah `coins[i] = null` |

```
STACK (checkCoins)      HEAP
                        array coins
                        [0] null
                        [1] ----------> Coin (9, 2)
                        [2] ------+
                                  +---> Coin (13, 1)
c --------------------------------+
```
Saat `i` bernilai 2, `c` dan `coins[2]` menunjuk ke satu object yang sama.

## File
| File | Perubahan |
|---|---|
| `GamePanel.java` | koin yang diambil menjadi `null`, HUD menampilkan koin aktif dan memori |
| `Coin.java` | gambar koin dibuat sekali dan dipakai bersama |
| `MemoryDemo.java` | baru, di folder `src/demo`, membuktikan konsep memori di terminal |

## Menghapus koin dari array
```java
Coin c = coins[i]; // menyalin reference, bukan menyalin object
if (c != null && c.getBounds().intersects(player.getHitbox())) {
    player.collect(c);
    coins[i] = null;
}
```
`coins[i] = null` tidak menghapus object secara langsung. Baris ini hanya memutus reference. Karena tidak ada lagi yang menunjuk ke koin itu, object-nya menjadi **kandidat** garbage collector. Kapan dibersihkan, Java yang menentukan.

Array `coins` diberi `final`, tetapi isinya tetap bisa diganti. `final` hanya mengunci variabelnya, bukan kotak di dalamnya.

## Mengapa memakai variabel lokal `c`?
Array koin dipakai oleh dua thread: game loop mengisi `null`, sedangkan Swing menggambar.
```java
if (coins[i] != null) coins[i].draw(g2); // berbahaya: kotak dibaca DUA kali

Coin c = coins[i];                       // aman: kotak dibaca SEKALI
if (c != null) {
    c.draw(g2);
}
```
Pada cara pertama, kotak bisa berubah menjadi `null` di antara dua pembacaan, lalu muncul `NullPointerException`.

## Satu gambar untuk semua koin
```java
private static final BufferedImage IMAGE = createImage();
```
`createImage()` hanya dijalankan sekali. Ada satu object gambar di heap yang dipakai bersama oleh delapan koin. Data pikselnya 26 x 26 x 4 byte = 2704 byte. Tanpa `static`, ada delapan gambar yang isinya sama.

## Membaca angka memori di HUD
Angka ini adalah memori heap yang terpakai oleh **seluruh program**, bukan hanya koin. Nilainya naik perlahan karena setiap penggambaran membuat object sementara, lalu turun saat garbage collector bekerja. Satu koin terlalu kecil untuk terlihat pada satuan MB.

## Bukti di terminal: MemoryDemo
| Percobaan | Hasil | Artinya |
|---|---|---|
| `b = a` lalu `b = 99` | `a` tetap 10 | primitif menyalin nilai |
| `p2 = p1` lalu `p2.setEnergy(20)` | energi lewat `p1` menjadi 20.0 | reference menyalin alamat |
| `s1 == s3` dan `s1.equals(s3)` | `false` dan `true` | `==` membandingkan alamat, `equals` pada `String` membandingkan isi |
| `p1.equals(p2)` pada dua `Player` berdata sama | `false` | `equals` bawaan hanya membandingkan alamat |
| `p1 = null`, `p2` masih menunjuk | nama lewat `p2` tetap `Ani` | object hidup selama masih ada yang menunjuk |
| `changeEnergy(player)` | energi menjadi 100.0 | method bisa mengubah isi object |
| `replacePlayer(player)` | nama tetap `Ani` | method tidak bisa mengganti variabel pemanggil |

Dua baris terakhir menunjukkan bahwa Java selalu **pass by value**. Untuk object, nilai yang disalin adalah reference-nya.

## Kekurangan array berisi `null`
- Setiap pembacaan harus memeriksa `null`.
- Ukuran array tetap: `coins.length` selalu 8 walaupun semua koin sudah diambil.
- Jumlah koin aktif harus dihitung sendiri lewat `countActive()`.

Masalah ini menjadi alasan beralih ke `ArrayList` di Tahap 10.

## Menjalankan
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
java -cp out demo.MemoryDemo
```

## Latihan
1. Ganti `new Coin(6, 1)` di array menjadi `null`, lalu jalankan game. Apa yang tertulis di HUD, dan kenapa tidak terjadi error?
2. Perhatikan `Coin a = coins[0];` lalu `coins[0] = null;`. Apakah object koin itu sudah menjadi kandidat garbage collector? Jelaskan.
3. Hapus kata `static` pada `IMAGE`. Berapa object gambar yang ada di heap saat game dimulai?
4. Tulis method `countEmpty()` di `GamePanel` yang mengembalikan jumlah kotak bernilai `null`.
