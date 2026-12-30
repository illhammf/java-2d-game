# Tahap 09: Exception Handling

**Materi:** Pertemuan 11 (sudah dipelajari)

## Tujuan
Membaca peta dari file teks, dan membuat game tetap berjalan ketika file itu salah atau tidak ada.

![Isi file peta salah](../screenshots/tahap-09.png)

## Masalah dari Tahap 08
Peta tertulis di dalam kode, sehingga mengubah satu pohon berarti kompilasi ulang. Memindahkannya ke file menyelesaikan masalah itu, tetapi memunculkan masalah baru: file bisa hilang, terpotong, atau salah ketik.

## Konsep
Exception adalah object yang menjelaskan sebuah kegagalan saat program berjalan.

Analoginya **kurir paket**: jika alamat tidak ditemukan, kurir tidak membuang paketnya diam-diam. Ia melapor ke pengirim, dan pengirim yang memutuskan langkah berikutnya.

| Istilah | Arti | Contoh di game |
|---|---|---|
| `try` | kode yang mungkin gagal | `return MapLoader.load(path);` |
| `catch` | tindakan untuk satu jenis kegagalan | `catch (MapFormatException e)` |
| `throw` | melempar exception | baris peta kurang panjang |
| `throws` | mengumumkan bahwa method bisa melempar exception | `MapLoader.load` |
| `finally` | selalu dijalankan, berhasil maupun gagal | `ExceptionDemo` nomor 6 |
| try-with-resources | menutup file secara otomatis | `BufferedReader` di `MapLoader` |
| Custom exception | jenis exception buatan sendiri | `MapFormatException` |

### Checked dan unchecked
| | Checked | Unchecked |
|---|---|---|
| Turunan dari | `Exception` | `RuntimeException` |
| Dipaksa compiler untuk diurus | ya | tidak |
| Penyebab umum | masalah dari luar program | kesalahan di kode |
| Contoh | `IOException`, `MapFormatException` | `NullPointerException`, `ArithmeticException` |

## File
| File | Perubahan |
|---|---|
| `maps/map01.txt` | baru, peta utama |
| `maps/rusak/` | baru, 7 file yang sengaja salah |
| `MapLoader.java` | baru, membaca dan memeriksa file peta |
| `MapFormatException.java` | baru, custom exception dengan nomor baris |
| `MapData.java`, `EntitySpawn.java` | baru, wadah hasil membaca peta |
| `ExceptionDemo.java` | baru, di folder `src/demo`, contoh exception di terminal |
| `GamePanel.java` | menangkap exception dan memakai peta cadangan |
| `TileMap.java`, `Main.java` | peta diterima lewat constructor dan dipilih lewat argumen |

## Format file peta
Ukurannya tepat 16 kolom x 12 baris.

| Simbol | Arti | Simbol | Arti |
|---|---|---|---|
| `#` | pohon | `C` | koin, minimal satu |
| `.` | rumput | `E` | musuh patroli horizontal |
| `=` | jalan | `V` | musuh patroli vertikal |
| `P` | awal pemain, tepat satu | `H` | musuh pengejar |

Petak di bawah `P`, `C`, `E`, `V`, dan `H` dianggap rumput. Musuh mulai bergerak ke arah tengah peta.

## Melempar: `MapLoader`
```java
public static MapData load(String path) throws IOException, MapFormatException {
```
`throws` mengumumkan dua cara gagal: file tidak bisa dibaca, atau isinya salah. Saat menemukan kesalahan, `MapLoader` melempar exception beserta nomor barisnya:
```java
if (line.length() != GamePanel.COLUMNS) {
    throw new MapFormatException(lineNumber,
            "jumlah kolom " + line.length() + ", seharusnya " + GamePanel.COLUMNS);
}
```
File dibuka dengan try-with-resources, sehingga selalu ditutup walaupun terjadi exception di tengah jalan:
```java
try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
```

## Menangkap: `GamePanel`
```java
try {
    return MapLoader.load(path);
} catch (MapFormatException e) {      // file ada, isinya salah
    mapError = e.getMessage();
} catch (IOException e) {             // file tidak ada atau tidak bisa dibaca
    mapError = "File " + path + " tidak bisa dibaca";
}
```
Setelah salah satu `catch` dijalankan, game memakai peta cadangan. Screenshot di atas berasal dari `catch` pertama. Berikut hasil `catch` kedua, saat file tidak ada:

![File peta tidak ada](../screenshots/tahap-09-error.png)

### Mengapa tidak ditangkap di `MapLoader`?
`MapLoader` hanya tahu bahwa peta gagal dibaca. Yang tahu cara melanjutkan game adalah pemanggilnya. Jika `MapLoader` mengembalikan `null`, pemanggil bisa lupa memeriksanya, lalu muncul `NullPointerException` di tempat yang jauh dari penyebabnya.

## Peta cadangan
Peta cadangan adalah teks di dalam `MapLoader` yang diperiksa oleh method `parse` yang sama dengan file, sehingga aturannya hanya ditulis sekali.

## `InterruptedException` di game loop
Sejak Tahap 03, `Thread.sleep` ditulis di dalam `try-catch`. Alasannya, `sleep` melempar checked exception jika tidurnya dihentikan lewat `interrupt()`. Permintaan itu berarti "berhenti", jadi `return` mengakhiri `run()` dan thread game selesai.

## File peta yang sengaja salah
| File di `maps/rusak/` | Pesan |
|---|---|
| `kolom-kurang.txt` | Baris 4: jumlah kolom 15, seharusnya 16 |
| `baris-kurang.txt` | Baris 12: tidak ada, peta hanya 11 baris, seharusnya 12 |
| `simbol-salah.txt` | Baris 5: simbol 'X' di kolom 10 tidak dikenal |
| `dua-pemain.txt` | Baris 9: ada P kedua, seharusnya hanya satu |
| `tanpa-pemain.txt` | Tidak ada P (posisi awal pemain) |
| `tanpa-koin.txt` | Tidak ada C (koin), minimal satu |
| `kosong.txt` | Baris 1: file peta kosong |

## Yang belum ada
Jumlah koin dan musuh harus dihitung dulu sebelum array dibuat, sehingga isi peta dibaca dua kali. `ArrayList` di Tahap 10 menghilangkan kerepotan ini.

## Menjalankan
Jalankan dari **folder utama repository**, karena lokasi `maps/map01.txt` dihitung dari folder tempat perintah dijalankan.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
java -cp out game.Main maps/rusak/kolom-kurang.txt
java -cp out game.Main maps/tidak-ada.txt
java -cp out demo.ExceptionDemo
```

## Latihan
1. Salin `map01.txt` menjadi `map02.txt`, ubah isinya, lalu jalankan game dengan peta itu. Apakah perlu kompilasi ulang?
2. Hapus blok `catch (MapFormatException e)` di `loadMap`. Apa pesan error-nya, dan kenapa hal yang sama tidak terjadi pada exception unchecked?
3. Di `loadMap`, tambahkan `catch (Exception e)` sebagai `catch` pertama. Kenapa compiler menolaknya?
4. Tambahkan aturan di `parse`: kolom pertama dan terakhir setiap baris harus pohon. Lempar `MapFormatException` dengan nomor barisnya.
