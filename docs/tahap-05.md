# Tahap 05: Encapsulation

**Materi:** Pertemuan 05-06 (sudah dipelajari)

## Tujuan
Melindungi data pemain dengan `private`, lalu memakainya untuk fitur baru: mengumpulkan koin dan mencatat skor.

![Hasil Tahap 05](../screenshots/tahap-05.png)

## Konsep
Encapsulation berarti menyembunyikan data di dalam class dan hanya mengizinkan akses lewat method.

Analoginya **mesin ATM**: saldo tidak bisa diambil langsung dari brankas. Semua harus lewat mesin, dan mesin memeriksa permintaan terlebih dahulu.

| Istilah | Arti | Contoh di game |
|---|---|---|
| `private` | hanya bisa diakses dari dalam class itu sendiri | `private int score;` |
| Getter | method untuk membaca nilai | `getScore()`, `isCollected()` |
| Setter | method untuk mengubah nilai, disertai validasi | `setEnergy(80)` |
| Validasi | memeriksa nilai sebelum disimpan | energi selalu 0 sampai 100 |

Getter untuk `boolean` memakai awalan `is`, bukan `get`.

## File
| File | Perubahan |
|---|---|
| `Coin.java` | baru, koin yang bisa dikumpulkan |
| `Player.java` | atribut menjadi `private`, menambah getter, setter, skor, dan `collect` |
| `GamePanel.java` | menambah array koin, pemeriksaan sentuhan, dan informasi skor |

## Sebelum dan sesudah
```java
player.energy = -500;    // sebelum: diterima, padahal tidak masuk akal
player.setEnergy(-500);  // sesudah: energi menjadi 0
```
Jika baris pertama ditulis di `GamePanel` sekarang, compiler menolaknya: `energy has private access in Player`.

## Dua gaya validasi
| Method | Jika nilai tidak valid | Contoh |
|---|---|---|
| `setSpeed` | ditolak, nilai lama dipertahankan | `setSpeed(20)`: kecepatan tetap 4 |
| `setEnergy` | dipotong ke batas terdekat | `setEnergy(150)`: energi menjadi 100 |

## Tidak semua atribut perlu setter
Skor tidak memiliki `setScore`. Skor hanya bisa **bertambah** lewat `addScore`, dan angka negatif diabaikan.
```java
public void addScore(int points) {
    if (points > 0) {
        score += points;
    }
}
```
Koin juga begitu: statusnya hanya bisa diubah dengan `collect()`, dan tidak ada method untuk mengembalikannya.

## Alur mengambil koin
```
checkCoins()  ->  player.collect(coin)  ->  coin.collect()
                                        ->  addScore(10)
                                        ->  addEnergy(10)
```
`GamePanel` hanya memeriksa apakah koin tersentuh. Akibatnya diatur oleh `Player`. Dua kotak dianggap bersentuhan jika `intersects` mengembalikan `true`.

## Array of object
```java
for (Coin coin : coins) {
    coin.draw(g2);
}
```
Satu variabel `coins` menyimpan 8 object `Coin`. Bentuk `for` ini disebut *for-each*, dibaca "untuk setiap `coin` di dalam `coins`".

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```
Kumpulkan 8 koin sampai muncul tulisan "Semua koin terkumpul!".

## Latihan
1. Tulis `player.score = 1000;` di constructor `GamePanel`, setelah `player` dibuat. Apa pesan error-nya, dan kenapa?
2. Panggil `player.setSpeed(20)` lalu `player.setSpeed(8)`. Mana yang berpengaruh?
3. Buat method `useEnergy(double amount)` di `Player` yang mengurangi energi tanpa pernah kurang dari 0.
4. Atribut di `KeyHandler` belum `private`. Ubah menjadi `private`, lalu tambahkan getter seperti `isUp()`. Class mana yang ikut berubah?
