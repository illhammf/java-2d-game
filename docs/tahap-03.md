# Tahap 03: Control Statement

**Materi:** Pertemuan 03 (sudah dipelajari)

## Tujuan
Menggerakkan karakter dengan **WASD** atau **tombol panah** di atas peta petak.

![Hasil Tahap 03](../screenshots/tahap-03.png)

## Control statement yang dipakai
| Jenis | Kegunaan | Lokasi |
|---|---|---|
| `if`, `else if` | menentukan arah dan membatasi posisi | `Player.update` |
| `switch` | memilih tombol dan jenis petak | `KeyHandler`, `TileMap` |
| `for` | menggambar peta baris demi baris | `TileMap.draw` |
| `while` | mengulang game loop | `GamePanel.run` |

## File
| File | Perubahan |
|---|---|
| `KeyHandler.java` | baru, mencatat tombol yang ditekan |
| `TileMap.java` | baru, data dan gambar peta |
| `GamePanel.java` | menambah game loop |
| `Player.java` | menambah `update` |
| `Main.java` | memberi fokus keyboard, memulai game loop, memperbaiki ukuran jendela |

## Game loop
```
while:  update posisi  ->  repaint  ->  jeda 16 ms  ->  ulangi
```
Seperti *flipbook*: gambar diganti sekitar 60 kali per detik sehingga tampak bergerak.

## Peta sebagai array 2 dimensi
`map[row][col]`, dengan `0` rumput, `1` jalan, `2` pohon.
Posisi layar: `x = col * size`, `y = row * size`.

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```

## Yang belum ada
Karakter masih bisa menembus pohon. Deteksi tabrakan dibahas di Tahap 04.

## Latihan
1. Ubah `speed` menjadi 8. Apa yang terjadi?
2. Ubah angka di `map` untuk membuat peta sendiri.
3. Gerak diagonal lebih cepat daripada lurus. Kenapa? (Petunjuk: teorema Pythagoras.)