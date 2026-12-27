# Tahap 08: Polymorphism

**Materi:** Pertemuan 10 (sudah dipelajari)

## Tujuan
Memproses semua benda di peta dengan satu array dan loop yang sama, lalu menambah jenis musuh baru tanpa mengubah loop tersebut.

![Hasil Tahap 08](../screenshots/tahap-08.png)

## Masalah dari Tahap 07
Koin dan musuh sudah sama-sama `Entity`, tetapi masih disimpan di array berbeda dan diproses dengan loop berbeda. Setiap jenis benda baru berarti array baru dan loop baru di `GamePanel`.

## Konsep
Polymorphism berarti satu perintah bisa menghasilkan perilaku berbeda, tergantung object yang menerimanya.

Analoginya **tombol play**: pemutar musik memutar lagu, pemutar video memutar film. Tombolnya sama, dan yang menekan tidak perlu tahu cara kerja di dalamnya.

| Istilah | Arti | Contoh di game |
|---|---|---|
| Overriding | turunan menulis ulang method induk, parameternya sama | `update` di `Enemy` dan `ChaserEnemy` |
| Overloading | method bernama sama dalam satu class, parameternya berbeda | `takeDamage()` dan `takeDamage(int amount)` |
| Dynamic binding | versi method dipilih saat program berjalan, sesuai object-nya | `e.update(tileMap)` |
| `super.method()` | memanggil versi milik induk | `super.update(map)` di `ChaserEnemy` |

| | Overriding | Overloading |
|---|---|---|
| Parameter | sama | berbeda |
| Dipilih berdasarkan | object yang ditunjuk | argumen yang dikirim |
| Dipilih kapan | saat program berjalan | saat kompilasi |

## File
| File | Perubahan |
|---|---|
| `ChaserEnemy.java` | baru, musuh yang mengejar pemain |
| `Entity.java` | menambah `update`, `onTouch`, dan `isRemoved` dengan isi bawaan |
| `GamePanel.java` | satu array `Entity[]` menggantikan `Coin[]` dan `Enemy[]` |
| `Coin.java` | menimpa `onTouch` dan `isRemoved`, dua constructor |
| `Enemy.java` | menimpa `update` dan `onTouch` |
| `Player.java` | dua versi `takeDamage`, `KeyHandler` diterima lewat constructor |

## Satu loop untuk semua
```java
for (Entity e : entities) {
    if (e != null) {
        e.update(tileMap);
    }
}
```
Variabel `e` selalu bertipe `Entity`, tetapi yang dijalankan mengikuti object-nya:

| Object | `update` | `onTouch` |
|---|---|---|
| `Coin` | bawaan `Entity`: diam | menambah skor dan energi |
| `Enemy` | berpatroli | mengurangi energi |
| `ChaserEnemy` | mengejar atau berpatroli | warisan `Enemy`: mengurangi energi |
| `Player` | mengikuti tombol | tidak diperiksa |

`GamePanel` tidak pernah bertanya "ini koin atau musuh?". Agar bisa begitu, parameter `update` harus sama untuk semua turunan. Karena itu `KeyHandler` disimpan di dalam `Player`, dan pemain yang dikejar disimpan di dalam `ChaserEnemy`.

## Tidak semua method harus `abstract`
| Method di `Entity` | Jenis | Alasan |
|---|---|---|
| `draw` | `abstract` | setiap benda pasti punya gambar sendiri |
| `update`, `onTouch`, `isRemoved` | punya isi bawaan | hanya ditimpa oleh turunan yang membutuhkannya |

## Urutan array adalah urutan gambar
Yang digambar belakangan menutupi yang sebelumnya. Pemain ditaruh di elemen terakhir supaya selalu tampil paling atas.

## Menambah jenis baru: `ChaserEnemy`
```java
if (near && target.isAlive()) {
    chase(distanceX, distanceY, map);
} else {
    super.update(map);
}
```
Jika pemain berjarak kurang dari 5 petak, musuh mengejar. Selain itu ia memakai perilaku `Enemy`. Di `GamePanel`, penambahannya cukup satu baris di dalam array:
```java
new ChaserEnemy(1, 9, 0, -2, player),
```
Tidak ada loop yang berubah. Inilah manfaat utama polymorphism.

### Mengapa pengejar bisa tersangkut?
Pada screenshot di atas, pengejar tertahan karena ada pohon di kanan dan di bawahnya. Ia hanya mencoba **mendekat lurus** ke pemain di sumbu X dan Y. Jika keduanya terhalang, ia diam, karena jalan memutar berarti menjauh dulu.

Mencari jalan memutar membutuhkan algoritma *pathfinding*, yang tidak dibahas di tahap ini. Pemain bisa memanfaatkan pohon untuk berlindung.

## Overloading
```java
public void takeDamage() {
    takeDamage(DEFAULT_DAMAGE);
}
```
Versi tanpa parameter memanggil versi berparameter, sehingga aturan jeda kebal hanya ditulis sekali. Constructor juga bisa di-overload: `new Coin(6, 1)` bernilai 10, sedangkan `new Coin(6, 1, 25)` bernilai 25. Di constructor, pemanggilannya memakai `this(...)`.

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```
Dekati musuh bertanduk di kiri bawah sampai ia mengejar.

## Latihan
1. Pindahkan `player` ke elemen pertama array. Apa yang berubah saat pemain bersentuhan dengan musuh, dan kenapa?
2. Ubah parameter `update` di `ChaserEnemy` menjadi `(TileMap map, int speed)`. Apa pesan error-nya? Hapus `@Override`, lalu jelaskan kenapa sekarang tidak error tetapi musuh berhenti mengejar.
3. Tambahkan satu `ChaserEnemy` lagi. Berapa baris di `GamePanel` yang perlu ditambah?
4. Buat class `Trap extends Entity` yang mengurangi 20 energi saat disentuh. Method apa saja yang perlu kamu tulis?
