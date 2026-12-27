# Java 2D Game: bahan ajar PBO

Repository bahan ajar untuk mahasiswa mata kuliah PBO (Java). Pemilik: Ilham Firmansyah (asdos PBO).
Game 2D tampak atas dengan Java Swing, tanpa library tambahan. Tujuannya menunjukkan bahwa setiap materi
PBO terlihat bekerja di satu program yang sama, dibangun bertahap.

## Aturan kerja (penting)
- Bahasa: Indonesia akademik yang jelas. Istilah teknis tetap Inggris. Komentar kode berbahasa Indonesia.
- Kerjakan SATU tahap per giliran. Setelah kode jadi, berhenti dan minta pemilik menjalankannya serta
  mengirim screenshot. Dokumentasi (`docs/tahap-XX.md`) ditulis setelah itu.
- JANGAN menjalankan `git commit`, `git tag`, atau `git push`. Pemilik yang melakukannya sendiri.
  Repository ini tidak boleh mencatat agen AI sebagai contributor. Jangan menambahkan baris Co-Authored-By.
- Jangan mengklaim kode "sudah diuji di layar" bila hanya dikompilasi. Jelaskan apa yang benar-benar dijalankan.
- Jangan mengarang screenshot. Screenshot berasal dari program yang dijalankan pemilik.
- Jangan menghapus file atau mengubah tahap yang sudah selesai tanpa menjelaskan alasannya.
- Tanpa Maven/Gradle: `javac -d out src/game/*.java` lalu `java -cp out game.Main`. Platform: Windows, PowerShell, JDK 25.
- Pakai konsep yang SUDAH dipelajari mahasiswa pada tahap tersebut. Konsep yang belum dipelajari
  (misalnya exception sebelum Tahap 09) hanya boleh muncul bila terpaksa, dengan penjelasan singkat.

## Peta tahap
| Tahap | Materi | Isi di game | Status |
|---|---|---|---|
| 01 | Class dan Object | jendela, `Player` | selesai |
| 02 | Tipe data, variable, method, expression | konstanta, posisi, HUD | selesai |
| 03 | Control statement | game loop, keyboard, peta (array 2D) | selesai |
| 04 | Function dan parameter | tabrakan: `isSolid`, `isBlocked` | selesai |
| 05 | Encapsulation | `private`, getter/setter, `Coin`, skor | kode selesai, dokumentasi belum |
| 06 | Memory management | stack/heap, reference, `null`, garbage collector; koin yang diambil dihapus dari array | belum |
| 07 | Inheritance | `Entity` (abstract), `Player`, `Coin`, `Enemy` | belum |
| 08 | Polymorphism | `Entity[]`, overriding `update()` dan `draw()`, overloading | belum |
| 09 | Exception handling | peta dibaca dari file, `try-catch`, custom exception | belum |
| 10 | Java Collections Framework | `ArrayList`, `HashMap` (padanan "STL" di Java) | belum |
| 11 | Java GUI | menu, pause, game over | belum |
| 12 | Presentasi dan review | peta materi, screenshot akhir | belum |

Array dipakai sampai Tahap 09 supaya Tahap 10 menunjukkan alasan beralih ke `ArrayList`.

## Format dokumentasi per tahap (`docs/tahap-XX.md`)
Judul dan materi (status di kelas), tujuan, screenshot (`../screenshots/tahap-XX.png`), konsep (dengan analogi),
tabel file yang berubah, penjelasan kode penting, cara menjalankan, latihan singkat.
Setiap tahap juga memperbarui `README.md`: gambar terbaru, daftar tahap, dan tabel Peta Materi.

## Pengujian
Tulis pemeriksaan otomatis kecil di folder sementara (di luar repository) untuk logika yang bisa diuji tanpa layar,
misalnya tabrakan dan validasi setter. Tampilan dan input keyboard diuji oleh pemilik.

## Tag Git (dijalankan pemilik)
Setiap tahap diberi tag `tahap-XX` pada commit yang berisi kode DAN dokumentasi tahap itu.