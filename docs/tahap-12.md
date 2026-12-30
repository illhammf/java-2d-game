# Tahap 12: Pengembangan Game

**Materi:** gabungan Pertemuan 08-13 (sudah dipelajari). Tidak ada materi baru.

## Tujuan
Menambah peta, musuh, animasi, dan tampilan baru **tanpa membongkar** kode yang sudah ada. Di sinilah manfaat inheritance dan polymorphism paling terasa.

![Hasil Tahap 12](../screenshots/tahap-12_ingame.png)

| Menu | Menang |
|---|---|
| ![Menu](../screenshots/tahap-12_menu.png) | ![Menang](../screenshots/tahap-12_menang.png) |

Gambar menang diambil di peta 5, yaitu peta terakhir. Di peta 1 sampai 4 ada satu tombol lagi: **Peta Berikutnya**.

## Masalah dari Tahap 11
- Hanya ada satu peta, jadi permainan cepat selesai.
- Musuh hanya dua jenis, dan semuanya tampak kaku karena gambarnya tidak pernah berubah.
- Tidak ada tanda di layar saat koin diambil atau pemain terkena musuh.

## Musuh dan petak baru
| Simbol | Isi | Perilaku |
|---|---|---|
| `S` | `SlimeEnemy` | diam sebentar, lalu melompat satu petak ke arah acak |
| `B` | `BatEnemy` | terbang miring dan memantul |
| `G` | `GhostEnemy` | berpatroli, tidak berbahaya saat memudar |
| `~` | air | tidak bisa dilewati, sama seperti pohon |

`GamePanel` tidak membutuhkan loop khusus untuk musuh baru, karena semuanya `Entity`. Untuk membuatnya, cukup tiga baris di `createEnemy`:
```java
case MapLoader.SLIME -> new SlimeEnemy(col, row);
case MapLoader.BAT -> new BatEnemy(col, row, dx, dy / 2);
case MapLoader.GHOST -> new GhostEnemy(col, row, dx);
```

## Template method: kerangka di induk, isi di turunan
Semua musuh digambar dengan urutan yang sama: bayangan, posisi, gepeng atau memanjang, lalu badan. Jika setiap musuh menulis `draw` sendiri, urutan itu akan ditulis lima kali.

Bayangkan **formulir**: susunannya sudah dicetak, setiap orang hanya mengisi kolom yang kosong. `Enemy.draw` adalah formulirnya:
```java
double squash = getSquash();
// translate memindahkan titik (0, 0) ke kaki musuh, scale mengubah ukuran dari titik itu.
// Setelah translate kedua, drawBody cukup memakai koordinat 0 sampai 48 di dalam petaknya
local.translate(getX() + 24, getY() + 44 - getLift());
local.scale(1 + squash, 1 - squash);
local.translate(-24, -44);
drawBody(local);
```

| Kolom isian | Arti | Contoh yang menimpanya |
|---|---|---|
| `getLift()` | tinggi dari tanah | slime saat melompat, kelelawar, hantu |
| `getSquash()` | gepeng atau memanjang | slime, pengejar |
| `drawBody(g2)` | bentuk badan | semua musuh baru |

`getLift` hanya memengaruhi **gambar**. Hitbox tetap di tanah, jadi slime yang sedang melompat tetap bisa menyentuh pemain.

## Animasi: gambar yang berubah sedikit demi sedikit
Setiap entity menyimpan nomor `frame` yang bertambah satu di setiap frame. Nomor itu diubah menjadi bilangan yang naik turun dengan halus:
```java
protected double wave(int period) {
    return Math.cos(2 * Math.PI * frame / period);
}
```
Hasilnya selalu antara 1 dan -1, seperti **ayunan**. `period` adalah lama satu ayunan. Method ini ditulis sekali di `Entity`, lalu dipakai bersama:

| Dipakai oleh | Yang diayunkan |
|---|---|
| `Coin` | lebar gambar, sehingga koin tampak berputar |
| `Potion` | posisi naik turun |
| `Enemy` | ukuran badan, sehingga musuh kembang kempis |
| `BatEnemy` | ujung sayap |

## Efek juga `Entity`
Tulisan "+10" dan percikan dibuat oleh `FloatingText` dan `Sparkle`. Keduanya `extends Entity`, sehingga digerakkan, digambar, dan dihapus oleh loop yang sudah ada.

`Player` tidak mengenal `GamePanel`, jadi ia tidak bisa memasukkan efek ke daftar sendiri. Ia hanya **menitipkannya**:
```java
addEffect(new Sparkle(coin.getX(), coin.getY(), Theme.COIN));
```
Di setiap frame, `GamePanel` mengambil titipan itu:
```java
for (Entity e : entities) {
    entities.addAll(e.takeEffects());
}
```
Menambah isi daftar di dalam for-each biasanya melempar `ConcurrentModificationException`. Di sini aman, karena daftarnya `CopyOnWriteArrayList` (Tahap 10).

## Menggambar sekali, memakai berkali-kali
Rumput, bunga, dan jalan tidak pernah berubah. Menggambarnya lagi 60 kali per detik hanya membuang waktu. `TileMap` melukisnya **sekali** ke `BufferedImage`, lalu menampilkan gambar itu di setiap frame. Alasannya sama dengan gambar `static` milik `Coin` di Tahap 06.

Air dan pohon tetap digambar ulang, karena keduanya bergerak.

## GUI: komponen buatan sendiri
| Class | Induk atau interface | Fungsi |
|---|---|---|
| `GameButton` | `JButton` | tombol berwarna |
| `RoundedPanel` | `JPanel` | kotak dengan sudut membulat |
| `WavyTitle` | `JComponent` | judul yang bergelombang |
| `MapPreview` | `JComponent` | gambar kecil peta yang dipilih |
| `EntityIcon` | `Icon` | memakai gambar entity sebagai ikon |

`EntityIcon` menerima `Entity`, jadi satu class cukup untuk ikon koin, ramuan, pemain, dan semua musuh. Hasilnya terlihat di dialog Cara Bermain:

![Cara Bermain](../screenshots/tahap-12_caramain.png)

## File
| File | Perubahan |
|---|---|
| `SlimeEnemy.java`, `BatEnemy.java`, `GhostEnemy.java` | baru, tiga jenis musuh |
| `FloatingText.java`, `Sparkle.java` | baru, efek tulisan dan percikan |
| `MapList.java`, `maps/map02.txt` sampai `map05.txt` | baru, daftar peta dan empat peta |
| `MenuScene.java`, `WavyTitle.java`, `MapPreview.java`, `HelpPanel.java` | baru, isi menu |
| `GameButton.java`, `RoundedPanel.java`, `EntityIcon.java`, `Confetti.java` | baru, komponen tampilan |
| `Entity.java` | `frame`, `wave`, bayangan, titipan efek |
| `Enemy.java`, `ChaserEnemy.java` | template method untuk menggambar |
| `Player.java`, `Coin.java`, `Potion.java` | animasi dan efek |
| `TileMap.java`, `MapLoader.java` | air, gambar tanah yang disimpan, simbol baru |
| `GamePanel.java` | membuat musuh baru dan mengambil efek |
| `GameScreen.java`, `OverlayPanel.java`, `ScreenManager.java` | tombol Peta Berikutnya, confetti |
| `MenuPanel.java`, `MapChoice.java`, `HudPanel.java`, `HeartsBar.java`, `Theme.java` | tampilan baru |

## Menjalankan
Jalankan dari folder utama repository.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
```

## Latihan
1. Di `BatEnemy`, ubah `wave(16)` menjadi `wave(60)`. Apa yang berubah, dan kenapa kecepatan terbangnya tetap sama?
2. Di `SlimeEnemy`, ubah `JUMP_HEIGHT` menjadi 60. Apakah slime sekarang bisa melompati pohon? Jelaskan alasannya.
3. Buat peta sendiri, `maps/map06.txt`, berukuran 16 x 12 petak. Tambahkan satu baris di `MapList`. Kenapa tombol Peta Berikutnya langsung muncul di peta 5?
4. Buat `BlueEnemy extends Enemy` yang hanya menimpa `drawBody`. Class apa saja yang perlu diubah supaya musuh ini bisa dipasang lewat file peta, dan kenapa loop di `GamePanel` tidak termasuk?
