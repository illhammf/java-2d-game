# Tahap 04: Function dan Parameter

**Materi:** Pertemuan 04 (sudah dipelajari)

## Tujuan
Membuat karakter tidak bisa menembus pohon, tetapi tetap bisa menyusur sisi pohon.

![Hasil Tahap 04](../screenshots/tahap-04.png)

## Konsep
Method (function) adalah potongan kode bernama yang bisa dipanggil berulang kali.

| Istilah | Arti | Contoh |
|---|---|---|
| Parameter | "kotak kosong" di definisi method | `isSolid(int col, int row)` |
| Argumen | nilai yang dikirim saat memanggil | `isSolid(3, 5)` |
| Return type | jenis nilai yang dikembalikan | `boolean`, `int`, `void` |
| `return` | mengirim nilai kembali ke pemanggil | `return map[row][col] == 2;` |

## Method yang dibuat
| Method | Parameter | Mengembalikan | Tugas |
|---|---|---|---|
| `TileMap.isSolid` | `col`, `row` | `boolean` | apakah satu petak tidak bisa dilewati |
| `TileMap.isBlocked` | `px`, `py`, `w`, `h` | `boolean` | apakah sebuah kotak menyentuh petak padat |
| `Player.update` | `keys`, `map` | `void` | menghitung arah gerak |
| `Player.move` | `dx`, `dy`, `map` | `void` | menggeser pemain bila aman |

## Method memanggil method
```
update()  ->  move()  ->  isBlocked()  ->  isSolid()
```
Memecah pekerjaan besar menjadi method kecil membuat kode mudah dibaca dan diuji.

## Hitbox
Hitbox adalah kotak untuk mendeteksi tabrakan. Ukurannya dibuat lebih kecil dari gambar dan hanya di bagian kaki, sehingga kepala boleh tumpang tindih dengan pohon (sudut pandang tampak atas). Ubah `SHOW_HITBOX` menjadi `true` untuk melihatnya sebagai garis merah.

## Memeriksa sumbu X dan Y terpisah
```java
if (!map.isBlocked(x + dx + HIT_X, y + HIT_Y, HIT_W, HIT_H)) { x += dx; }
if (!map.isBlocked(x + HIT_X, y + dy + HIT_Y, HIT_W, HIT_H)) { y += dy; }
```
Jika hanya satu sumbu yang terhalang, sumbu lain tetap bergerak, sehingga pemain **menyusur** dinding dan tidak macet.

## Mengapa ada `- 1`?
```java
int rightCol = (px + w - 1) / size;
```
Kotak dengan `px = 0` dan `w = 48` menempati piksel 0 sampai **47**. Tanpa `- 1`, hasilnya `48 / 48 = 1`, sehingga petak kolom 1 ikut dianggap tersentuh padahal tidak. Dengan `- 1`, hasilnya `47 / 48 = 0`, yaitu kolom 0 saja.

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```

## Latihan
1. Ubah `HIT_H` menjadi 48. Apa yang terasa berbeda saat berjalan dekat pohon?
2. Ubah `isSolid` agar petak jalan (kode 1) juga tidak bisa dilewati. Apa yang terjadi?
3. Tuliskan method `isGrass(int col, int row)` yang mengembalikan `true` untuk rumput.