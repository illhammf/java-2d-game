# Tahap 14: Waktu, Suara, dan Papan Nilai

**Materi:** gabungan Pertemuan 03-13 (sudah dipelajari). Hal baru dijelaskan singkat di dokumen ini: menulis file, `Comparable`, dan suara.

## Tujuan
Membuat hasil permainan **tersimpan** walaupun game ditutup, dan membuat permainan lebih seru dengan batas waktu, suara, serta petunjuk arah.

![Hasil Tahap 14](../screenshots/tahap-14_ingame.png)

| Menu | Pertanyaan mode |
|---|---|
| ![Menu](../screenshots/tahap-14_menu.png) | ![Pertanyaan mode](../screenshots/tahap-14_konfirmasi.png) |
| **Layar hasil** | **Papan nilai yang masih kosong** |
| ![Layar hasil](../screenshots/tahap-14_nilai.png) | ![Papan nilai](../screenshots/tahap-14_papannilai.png) |

## Masalah dari Tahap 13
- Nilai hilang begitu game ditutup.
- Tidak ada batas waktu, jadi semua orang bisa menang asalkan sabar.
- Di peta besar, koin terakhir sulit dicari.
- Level sulit hanya berbeda di musuhnya, petanya tetap sama.

## Dua mode permainan
Setelah tombol **Mulai**, muncul pertanyaan "Permainan ini untuk apa?".

| Mode | Hasilnya |
|---|---|
| Pengambilan Nilai | dicatat di papan nilai |
| Main Biasa | tidak dicatat |

Aturan mainnya sama persis. Karena bedanya hanya satu, `GameMode` cukup menyimpan satu `boolean`:
```java
GRADED("Pengambilan Nilai", true),
FUN("Main Biasa", false);
```

Menu, pertanyaan mode, dan papan nilai punya latar bergerak yang sama. Bagian yang sama itu dipindahkan ke class induk `ScenePanel`. Alasannya persis seperti `Entity` di Tahap 07: kode yang berulang cukup ditulis sekali.

## Papan nilai

### Menyimpan ke file
Variable hanya hidup selama program berjalan. Supaya hasilnya tetap ada, isinya ditulis ke file `hasil/papan-nilai.csv`. **CSV** adalah file teks biasa: satu baris untuk satu hasil, dan kolomnya dipisah titik koma. Excel bisa membukanya.
```java
try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
```
`true` berarti **append**: menambah di akhir file. Tanpa itu, isi lama ditimpa. Bayangkan **buku tamu**: tamu baru menulis di baris berikutnya, bukan merobek halaman lama.

### Saat file gagal ditulis
Excel mengunci file yang sedang dibukanya, jadi menyimpan bisa gagal. Nilai mahasiswa tidak boleh hilang karena itu:
```java
try {
    write();
    unsaved.clear();
    return true;
} catch (IOException e) {
    System.err.println("Papan nilai belum tersimpan: " + e.getMessage());
    return false;
}
```
Jika `write` melempar exception, baris `unsaved.clear()` dilewati. Hasilnya tetap menunggu di daftar `unsaved`, lalu dicoba lagi saat papan nilai dibuka. Pemain juga diberi tahu di layar.

Ini penerapan Tahap 09: exception **ditangani**, bukan disembunyikan.

### Mengurutkan object
`Collections.sort` bisa mengurutkan angka, tetapi tidak tahu mana `ScoreEntry` yang lebih baik. `ScoreEntry` menjelaskannya sendiri lewat interface `Comparable`:
```java
public int compareTo(ScoreEntry other) {
    if (score != other.score) {
        return other.score - score;
    }
    if (level != other.level) {
        return other.level.compareTo(level);
    }
    return seconds - other.seconds;
}
```

| Hasil `compareTo` | Artinya |
|---|---|
| negatif | object ini di depan |
| 0 | setara |
| positif | object ini di belakang |

Urutannya: nilai terbesar, lalu level tersulit, lalu waktu tercepat.

### Tabel di layar
`JTable` hanya **menampilkan**. Isinya disimpan object lain, yaitu `DefaultTableModel`. Menambah baris ke model membuat tabelnya ikut berubah, seperti layar bioskop yang mengikuti filmnya.

## Waktu
Batas waktu mengikuti level dan jumlah koin, jadi peta besar mendapat waktu lebih lama.

`Clock` menghitung **frame**, bukan membaca jam komputer:
```java
if (framesLeft == 0) {
    return;
}
framesLeft--;
```
Ada dua keuntungan:
- `update` hanya dipanggil saat status `PLAYING`. Saat dijeda, waktunya ikut berhenti tanpa kode tambahan.
- Di laptop lambat, gerakan dan waktu melambat bersama, jadi pemainnya tidak rugi.

Wajah jamnya tersenyum, lalu cemas saat waktu tinggal seperempat, lalu panik pada 10 detik terakhir.

Saat waktu habis, `GameState` berubah menjadi `TIME_UP`. Urutan pemeriksaannya penting:
```java
if (!player.isAlive()) {
    changeState(GameState.GAME_OVER);
} else if (player.getItemCount(Player.ITEM_COIN) == totalCoins) {
    changeState(GameState.WON);
} else if (clock.isTimeUp()) {
    changeState(GameState.TIME_UP);
}
```
Koin terakhir yang diambil tepat di detik terakhir tetap dihitung menang.

## Suara tanpa file suara
Suara adalah getaran. Di komputer, suara hanyalah deretan angka: posisi membran speaker yang dicatat 44.100 kali per detik.

Karena hanya angka, suaranya bisa **dihitung**. Setiap suara ditulis sebagai data nada di enum `Sound`, seperti not lagu:
```java
COIN(Wave.SQUARE, 0.16, new int[][]{{1047, 1047, 60}, {1568, 1568, 190}}),
```

| Angka | Arti |
|---|---|
| `1047, 1047` | tinggi nada di awal dan di akhir, dalam hertz |
| `60` | lamanya, dalam milidetik |

`ToneMaker` mengubah data itu menjadi deretan angka, lalu `SoundPlayer` memutarnya.

### Kenapa butuh thread sendiri
Memutar ulang suara bisa menahan program puluhan milidetik, padahal satu frame hanya 16 milidetik. Jika dikerjakan game loop, permainan tersendat setiap kali koin diambil.

Bayangkan **kasir dan dapur** di restoran. Kasir hanya menempelkan pesanan lalu melayani pembeli berikutnya, dan dapur yang memasaknya:
```java
public static void play(Sound sound) {
    if (started && enabled) {
        QUEUE.add(sound);
    }
}
```
`QUEUE` adalah antrean seperti di Tahap 10. Jenisnya `BlockingQueue`, yang aman dipakai dua thread.

## Panah dan minimap
Panah kuning menunjuk koin terdekat, dan minimap menampilkan semua benda. Keduanya harus tahu benda mana yang penting, tanpa bertanya "apakah ini koin?". Jawabannya kembali ke **polymorphism**:

| Method di `Entity` | Bawaan | Yang menimpa |
|---|---|---|
| `isTarget()` | `false` | `Coin` |
| `getMapColor()` | `null`, tidak ditampilkan | `Coin`, `Potion`, `Enemy` |

Semua jenis musuh mewarisi warna merah dari `Enemy`, jadi musuh baru otomatis muncul di minimap.

## Pohon mengikuti level

| Level | Pohon tambahan | Waktu per koin |
|---|---|---|
| Mudah | 0% | 9 detik |
| Sedang | 7% | 8 detik |
| Sulit | 14% | 7 detik |
| Sangat Sulit | 22% | 6 detik |

Persennya dihitung dari petak rumput. Bahayanya, satu pohon bisa menutup satu-satunya jalan ke sebuah koin. Karena itu `TreePlanter` memeriksa setiap pohon setelah ditanam:
```java
map.plantTree(tile.x, tile.y);
if (PathFinder.findReachable(map, start).size() == tilesLeft - 1) {
    tilesLeft--;
    treesLeft--;
} else {
    map.removeTree(tile.x, tile.y);
}
```
Satu pohon seharusnya mengurangi petak yang bisa didatangi tepat **satu**, yaitu petaknya sendiri. Jika berkurang lebih banyak, ada tempat yang terkurung, jadi pohonnya dicabut lagi.

## File
| File | Perubahan |
|---|---|
| `GameMode.java`, `ModePanel.java` | baru, mode permainan dan pertanyaannya |
| `ScoreEntry.java`, `ScoreBoard.java`, `ScorePanel.java` | baru, satu hasil, file CSV, dan tabelnya |
| `ScenePanel.java` | baru, class induk layar berlatar pemandangan |
| `Clock.java`, `ClockBadge.java` | baru, hitung mundur dan gambarnya |
| `Sound.java`, `Wave.java`, `ToneMaker.java`, `SoundPlayer.java` | baru, data nada, pembuat suara, dan pemutarnya |
| `CoinArrow.java`, `Minimap.java` | baru, panah dan peta kecil |
| `TreePlanter.java` | baru, pohon tambahan |
| `Difficulty.java`, `GameSettings.java`, `GameState.java` | persen pohon dan waktu, mode, `TIME_UP` |
| `Entity.java`, `Coin.java`, `Potion.java`, `Enemy.java`, `Player.java` | `isTarget`, `getMapColor`, dan suara |
| `GamePanel.java`, `TileMap.java`, `Theme.java` | waktu, lapisan informasi di atas kanvas, menanam pohon |
| `ScreenManager.java`, `GameScreen.java`, `MenuPanel.java`, `OverlayPanel.java`, `HelpPanel.java`, `GameButton.java`, `KeyHandler.java`, `Main.java` | layar baru, pencatatan hasil, tombol M |
| `.gitignore` | folder `hasil/`, karena berisi nama mahasiswa |

## Menjalankan
Jalankan dari folder utama repository.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
```
Tombol `M` menyalakan dan mematikan suara.

## Latihan
1. Tukar dua nada pada `COIN` di `Sound`, lalu dengarkan. Apa bedanya, dan kenapa `ToneMaker` tidak perlu diubah?
2. Misalkan `Clock` memakai jam komputer, bukan frame. Apa yang terjadi pada sisa waktu jika pemain menjeda permainan selama 30 detik?
3. Budi mendapat nilai 80 di level Sulit dalam 50 detik. Ani mendapat nilai 80 di level Mudah dalam 20 detik. Siapa yang lebih atas di papan nilai? Jelaskan memakai `compareTo`.
4. Tulis method `findBest(String name)` di `ScoreBoard` yang mengembalikan hasil terbaik milik satu orang, atau `null` jika belum ada. Petunjuk: daftar dari `load()` sudah terurut.
