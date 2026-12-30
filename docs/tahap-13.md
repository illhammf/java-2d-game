# Tahap 13: Level, Kamera, dan Nilai

**Materi:** gabungan Pertemuan 06-13 (sudah dipelajari). Tidak ada materi baru.

## Tujuan
Membuat permainan yang bisa **dinilai**: pemain mengisi nama, memilih level, lalu mengumpulkan semua koin untuk mendapat nilai 100.

![Hasil Tahap 13](../screenshots/tahap-13_ingame.png)

| Menu | Layar hasil |
|---|---|
| ![Menu](../screenshots/tahap-13_menu.png) | ![Kalah](../screenshots/tahap-13_kalah.png) |

## Masalah dari Tahap 12
- Peta hanya sebesar layar.
- Koin selalu di tempat yang sama, jadi letaknya bisa dihafal.
- Pemain hanya bisa menghindar, tidak bisa melawan.
- Semua orang bermain dengan kesulitan yang sama.

## Enum yang menyimpan data: `Difficulty`
Di Tahap 11, `GameState` hanya berisi nama. Enum juga boleh punya atribut, constructor, dan method seperti class biasa.

Bayangkan **daftar menu di warung**: setiap baris punya nama, harga, dan isi. Semua angka kesulitan terkumpul di satu tempat:
```java
EASY("Mudah", 0, 10, 2, 5),
MEDIUM("Sedang", 3, 10, 2, 7),
HARD("Sulit", 6, 20, 3, 9),
VERY_HARD("Sangat Sulit", 12, 30, 3, 12);
```

| Level | Pengejar tambahan | Hati yang hilang | Kecepatan pengejar | Jarak pandang |
|---|---|---|---|---|
| Mudah | 0 | 0,5 | 2 | 5 petak |
| Sedang | 3 | 0,5 | 2 | 7 petak |
| Sulit | 6 | 1 | 3 | 9 petak |
| Sangat Sulit | 12 | 1,5 | 3 | 12 petak |

Kecepatan dihitung dalam piksel per frame. Kecepatan pemain 4, jadi pengejar selalu bisa ditinggal lari.

`GamePanel` tidak perlu bertanya "jika Sulit, maka ...". Ia cukup memanggil getter, misalnya `difficulty.getExtraChasers()`.

## Object yang tidak bisa diubah: `GameSettings`
Nama, peta, dan level dikirim dari menu ke `ScreenManager`, `GameScreen`, lalu `GamePanel`. Ketiganya dibungkus menjadi satu object, seperti **formulir pendaftaran** yang diserahkan dalam satu map.

Semua atributnya `final` dan tidak ada setter. Object seperti ini disebut **immutable**: level tidak bisa berubah di tengah permainan. Untuk pindah peta, dibuat object baru dengan nama dan level yang sama:
```java
public GameSettings withMap(String newMapPath) {
    return new GameSettings(playerName, newMapPath, difficulty);
}
```

## Kamera
Kamera tidak menggeser pemain. Yang digeser adalah **seluruh dunia ke arah sebaliknya**.

Bayangkan melihat peta besar lewat **bingkai foto**. Saat bingkai digeser ke kanan, gambar di dalamnya tampak bergeser ke kiri.
```java
Graphics2D world = (Graphics2D) g2.create();
double scale = g2.getTransform().getScaleX();
world.translate(-Math.round(getCameraX() * scale) / scale, -Math.round(getCameraY() * scale) / scale);
drawWorld(world);
world.dispose();
```
- Posisi entity tetap dihitung dari pojok peta. Karena itu tabrakan (Tahap 04) dan pencarian jalan (Tahap 10) tidak perlu diubah.
- Kamera berhenti di tepi peta, sehingga bagian di luar peta tidak pernah terlihat.
- `Math.round` membulatkan posisi ke piksel layar. Tanpa ini, gambar bisa tersendat pada layar berskala 125%.

## Koin acak
Di file peta, simbol `C` sekarang hanya menentukan **jumlah** koin. Tempatnya diacak setiap permainan dimulai oleh `RandomTiles`:

1. `PathFinder.findReachable` mencari semua petak yang **bisa didatangi** pemain, dengan BFS seperti di Tahap 10.
2. Petak yang sudah dipakai ramuan dan musuh dikeluarkan.
3. `Collections.shuffle(tiles)` mengacak urutannya, seperti mengocok kartu.
4. Setiap koin mengambil satu petak. Petak yang diambil keluar dari daftar, jadi tidak ada koin yang bertumpuk.

Tanpa langkah pertama, koin bisa muncul di tempat yang terkurung, dan nilai 100 menjadi mustahil.

### Kenapa nilainya selalu tepat 100
Nilai 100 dibagi rata ke semua koin. Jika tidak habis dibagi, sisanya diberikan satu-satu:
```java
int value = MAX_SCORE / places.size();
if (i < MAX_SCORE % places.size()) {
    value++;
}
```

| Jumlah koin | Pembagian | Total |
|---|---|---|
| 20 | 20 koin x 5 | 100 |
| 8 | 4 koin x 13, 4 koin x 12 | 100 |

Mengalahkan musuh tidak menambah nilai.

## Menyerang
SPASI mengayunkan pedang. `Player.getAttackArea` menghasilkan kotak di depan pemain, lalu `GamePanel` memeriksa siapa saja yang terkena:
```java
private void checkAttack() {
    Rectangle area = player.getAttackArea();
    for (Entity e : entities) {
        if (e.getHitbox().intersects(area)) {
            e.onHit();
        }
    }
}
```
Tidak ada pertanyaan "apakah ini musuh?". `onHit` milik `Entity` tidak melakukan apa-apa, jadi koin dan ramuan aman. `Enemy` menimpanya dengan mengurangi nyawa, dan `GhostEnemy` menolaknya saat memudar. Ini **polymorphism** yang sama seperti `onTouch` di Tahap 08.

Saat pemain tidak menyerang, `getAttackArea` mengembalikan kotak 0 x 0. Kotak itu tidak pernah bersentuhan dengan apa pun, jadi `null` tidak perlu diperiksa.

### Dari `update` ke `move`
Musuh yang terpukul terdiam sebentar. Aturan ini berlaku untuk semua musuh, jadi ditulis sekali di `Enemy`:
```java
public void update(TileMap map) {
    if (hurtFrames > 0) {
        hurtFrames--;
        return;
    }
    move(map);
}
```
Turunannya sekarang menimpa `move`, bukan `update`. Polanya sama dengan **template method** di Tahap 12: kerangka di induk, isi di turunan.

## Enum atau inheritance?
Ramuan dan musuh sama-sama punya beberapa jenis, tetapi cara membuatnya berbeda.

| | Ramuan | Musuh |
|---|---|---|
| Yang berbeda | data: nama dan warna | perilaku: cara bergerak |
| Dibuat dengan | satu class `Potion` dan enum `PotionType` | satu class turunan untuk setiap jenis |

| Tombol | Ramuan | Khasiat |
|---|---|---|
| 1 atau F | Ramuan Hati | menambah satu setengah hati |
| 2 | Ramuan Kilat | lari lebih cepat selama 6 detik |
| 3 | Ramuan Tameng | kebal selama 6 detik |

Ramuan tidak berkurang jika tidak ada gunanya, misalnya Ramuan Hati saat energi penuh. Di HUD, jumlah ramuan yang sedang tidak bisa dipakai berwarna redup.

## Mengisi nama
Kotak nama memakai `JTextField`. Isinya diperiksa sebelum permainan dimulai:
```java
private void startFromMenu() {
    if (menuPanel.checkName()) {
        startGame(menuPanel.getSettings());
    }
}
```
Nama yang kosong atau lebih dari 30 huruf ditolak, dan pesannya tampil di menu.

## File
| File | Perubahan |
|---|---|
| `Difficulty.java` | baru, enum level beserta angkanya |
| `GameSettings.java` | baru, membawa nama, peta, dan level |
| `RandomTiles.java` | baru, petak kosong yang sudah diacak |
| `PotionType.java` | baru, enum jenis ramuan |
| `GamePanel.java` | kamera, koin acak, pengejar tambahan, pemeriksaan serangan |
| `Player.java`, `KeyHandler.java` | pedang, tiga ramuan, tombol baru |
| `Entity.java`, `Enemy.java` | `onHit`, nyawa musuh, `move` |
| `SlimeEnemy.java`, `BatEnemy.java`, `GhostEnemy.java`, `ChaserEnemy.java` | menimpa `move`, jumlah nyawa masing-masing |
| `Potion.java` | jenis ramuan dari `PotionType` |
| `MapLoader.java`, `TileMap.java`, `PathFinder.java` | ukuran peta bebas, simbol `K` dan `T`, `findReachable` |
| `MenuPanel.java`, `ScreenManager.java`, `GameScreen.java` | nama, level, dan `GameSettings` |
| `HudPanel.java`, `OverlayPanel.java`, `HelpPanel.java`, `MapPreview.java`, `MapList.java`, `Theme.java` | tampilan nilai, ramuan, dan peta besar |
| `maps/map01.txt` sampai `map05.txt` | diperbesar, paling kecil 24 x 18 petak |

## Menjalankan
Jalankan dari folder utama repository.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
```

![Cara Bermain](../screenshots/tahap-13_caramain.png)

## Latihan
1. Tambahkan level kelima di `Difficulty`: `IMPOSSIBLE("Mustahil", 20, 40, 3, 15)`. Kenapa level itu langsung muncul di menu, padahal `MenuPanel` tidak diubah?
2. Ubah `SHOW_HITBOX` di `Player` menjadi `true`, lalu ayunkan pedang ke empat arah. Kotak mana yang muncul saat menyerang, dan apa yang terjadi pada kotak itu setelah ayunannya selesai?
3. Sebuah peta berisi 7 koin. Hitung nilai setiap koin memakai rumus di atas, lalu buktikan bahwa jumlahnya 100.
4. Tambahkan jenis keempat di `PotionType`, misalnya `FREEZE("Ramuan Beku", Color.CYAN)`, lalu kompilasi. Method mana yang ditunjuk oleh pesan error, dan kenapa error ini justru membantu?
