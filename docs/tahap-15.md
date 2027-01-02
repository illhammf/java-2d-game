# Tahap 15: Pilihan Waktu, Tombol Ramuan, dan Musuh yang Kembali

**Materi:** gabungan Pertemuan 03-13 (sudah dipelajari). Yang paling terasa di sini: validasi input, enum yang menyimpan data, dan `protected`.

## Tujuan
Membuat permainan bisa **diatur pemainnya**: batas waktunya diketik sendiri, setiap ramuan punya tombol, dan peta tidak lagi kosong setelah semua musuh kalah.

![Hasil Tahap 15](../screenshots/tahap-15_waktuhabis.png)

Gambar di atas adalah permainan dengan batas waktu 30 detik. Di bagian atas, setiap ramuan sudah menampilkan huruf tombolnya.

## Masalah dari Tahap 14
- Batas waktunya ditentukan program, dan di peta besar terasa terlalu lama.
- Ada tiga ramuan, tetapi tombol 2 dan 3 sulit diingat.
- Setelah semua musuh dikalahkan, sisa permainannya tidak menantang.

## Waktu yang diketik sendiri
Setelah memilih mode, muncul pertanyaan "Mau pakai batas waktu?".

| Tombol | Hasilnya |
|---|---|
| Pakai Waktu | waktu menghitung mundur dari angka yang diketik, 10 sampai 600 detik |
| Tanpa Waktu | bermain sampai selesai, jamnya tidak ditampilkan |

### Jangan percaya isi kotak teks
Isi `JTextField` selalu `String`, dan pemain bisa mengetik apa saja. Bayangkan **petugas loket**: uang yang diterima diperiksa dulu, baru karcisnya diberikan.
```java
try {
    int seconds = getSeconds();
    if (seconds >= MIN_SECONDS && seconds <= MAX_SECONDS) {
        return true;
    }
    showMessage("Waktunya harus antara " + MIN_SECONDS + " dan " + MAX_SECONDS + " detik", Theme.ERROR);
} catch (NumberFormatException e) {
    showMessage("Tulis angka saja, contoh: 90", Theme.ERROR);
}
```
Ada dua jenis kesalahan, dan penanganannya berbeda:

| Yang diketik | Yang terjadi | Ditangani oleh |
|---|---|---|
| `abc`, `1,5`, atau kosong | `Integer.parseInt` melempar `NumberFormatException` | `catch` |
| `9` atau `601` | angkanya sah, tetapi di luar batas | `if` |

Exception muncul saat teks **gagal diubah** menjadi angka. Angka yang hanya terlalu kecil tidak menggagalkan apa pun, jadi cukup `if`.

### Menambah data tanpa mengubah object
`GameSettings` tidak punya setter. Setiap layar melengkapinya dengan membuat object baru:
```java
public GameSettings withTimeLimit(int seconds) {
    return new GameSettings(playerName, mapPath, difficulty, mode, seconds);
}
```
Hasilnya, pengaturan yang sedang dipakai sebuah permainan tidak mungkin berubah di tengah jalan.

### Batas waktu ikut dicatat
Nilai 100 dalam 60 detik berbeda dengan nilai 100 tanpa batas waktu. Karena itu papan nilai punya kolom baru, **Batas**.

Jumlah kolom di file CSV berubah dari 7 menjadi 8. File `papan-nilai.csv` dari Tahap 14 perlu diganti namanya dulu, karena barisnya tidak lagi sesuai dan akan dilewati.

## Satu tombol untuk setiap ramuan

| Ramuan | Tombol |
|---|---|
| Hati | F atau 1 |
| Kilat | G atau 2 |
| Tameng | H atau 3 |

Hurufnya disimpan di enum, bersama nama dan warnanya:
```java
HEAL("Ramuan Hati", new Color(150, 60, 200), 'F'),
SPEED("Ramuan Kilat", new Color(40, 150, 235), 'G'),
SHIELD("Ramuan Tameng", new Color(240, 165, 30), 'H');
```
`KeyHandler`, HUD, Cara Bermain, dan bilah status semuanya membaca dari sini. Jika hurufnya ditulis di setiap tempat itu, mengganti satu tombol berarti mengubah banyak file, dan satu yang terlewat membuat petunjuknya salah.

### Ikon yang membungkus ikon
Gambar huruf di sebelah botol dibuat oleh `KeyIcon`:
```java
public KeyIcon(Icon icon, char key) {
```
`KeyIcon` adalah `Icon` (**IS-A**) dan sekaligus menyimpan `Icon` lain (**HAS-A**). Seperti **casing ponsel**: ponselnya tidak diubah, hanya dibungkus. `JLabel` tetap menganggapnya ikon biasa.

## Musuh yang muncul lagi
Sebelumnya musuh yang kalah dihapus dari daftar. Sekarang object yang sama hanya **bersembunyi**, seperti pemain bola yang duduk di bangku cadangan lalu masuk lagi:
```java
protected void leaveMap() {
    respawnFrames = RESPAWN_SECONDS * GamePanel.FPS;
    hurtFrames = 0;
    returnToStart();
}
```
Hitungan mundurnya ada di `update`:
```java
if (respawnFrames > 0) {
    respawnFrames--;
    if (respawnFrames == 0) {
        health = maxHealth; // hidup lagi dengan nyawa penuh
    }
    return;
}
```

| Sisa waktu | Keadaan musuh |
|---|---|
| 15 sampai 1,5 detik | tidak terlihat, juga di minimap |
| 1,5 detik terakhir | tumbuh dan tembus pandang, belum berbahaya |
| 0 | hidup lagi dengan nyawa penuh |

### Kenapa tidak dihapus lalu dibuat lagi
`GamePanel` harus tahu jenis musuhnya untuk menulis `new SlimeEnemy(...)` atau `new BatEnemy(...)`. Sejak Tahap 08, `GamePanel` sengaja **tidak** memeriksa jenis object. Dengan cara ini setiap musuh mengurus kemunculannya sendiri, dan `GamePanel` tidak berubah sama sekali.

### Kenapa `protected`
Slime bisa kalah di tengah lompatan. Lompatannya harus dibatalkan, jadi `SlimeEnemy` menambahkan satu langkah:
```java
@Override
protected void leaveMap() {
    super.leaveMap();
    timer = 0;
}
```
Jika `leaveMap` dibuat `private`, `SlimeEnemy` tidak bisa menimpanya. Jika `public`, class lain yang tidak berkepentingan bisa memanggilnya.

### Memilih angka 15
Jeda munculnya musuh dipilih lewat percobaan, bukan tebakan. Sebuah bot yang bermain hati-hati menjalankan 80 permainan di level Sangat Sulit, Peta 1 sampai 4:

| Jeda | Bot menang |
|---|---|
| 10 detik | 33 dari 80 |
| **15 detik** | **47 dari 80** |
| 20 detik | 56 dari 80 |

Dengan 15 detik, musuh tetap mengancam, tetapi mengalahkannya masih ada gunanya.

## File
| File | Perubahan |
|---|---|
| `TimePanel.java` | baru, pertanyaan batas waktu |
| `KeyIcon.java` | baru, ikon dengan huruf tombolnya |
| `Entity.java`, `Enemy.java`, `SlimeEnemy.java` | kembali ke tempat awal dan muncul lagi |
| `PotionType.java`, `KeyHandler.java`, `Potion.java`, `HudPanel.java` | tombol setiap ramuan |
| `GameSettings.java`, `Clock.java`, `Difficulty.java`, `GamePanel.java` | batas waktu dari pemain, 0 berarti tanpa batas |
| `ScoreEntry.java`, `ScorePanel.java` | kolom Batas |
| `ScreenManager.java`, `ScenePanel.java`, `ModePanel.java` | layar baru, dan pembuat label yang dipakai bersama |
| `GameScreen.java`, `HelpPanel.java`, `MenuPanel.java`, `OverlayPanel.java` | petunjuk dan keterangan yang mengikuti aturan baru |

## Menjalankan
Jalankan dari folder utama repository.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
```

## Latihan
1. Ubah `RESPAWN_SECONDS` di `Enemy` menjadi 3, lalu mainkan. Apa yang berubah pada cara bermainmu?
2. Ganti tombol Ramuan Kilat menjadi `R`. Berapa file yang perlu diubah? Jelaskan kenapa.
3. Apa yang terjadi jika baris `super.leaveMap();` di `SlimeEnemy` dihapus? Jawab dulu, baru buktikan dengan menjalankannya.
4. Buat pemain bisa mengetik waktu dalam menit dengan akhiran `m`, misalnya `2m` untuk 120 detik. Petunjuk: `endsWith` dan `substring`.
