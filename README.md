# Java 2D Game

Game 2D sederhana yang dibuat dengan **Java Swing**, tanpa game engine.
Repository ini adalah bahan belajar mata kuliah **Pemrograman Berorientasi Objek (PBO)**: ternyata Java juga bisa dipakai membuat game.

![Tampilan terbaru](screenshots/tahap-12_ingame.png)

## Mulai dari sini
1. [Persiapan: perangkat yang dibutuhkan](docs/persiapan.md)
2. [Tahap 01: Class dan Object](docs/tahap-01.md)
3. [Tahap 02: Data Type, Variable, Method, Expression](docs/tahap-02.md)
4. [Tahap 03: Control Statement](docs/tahap-03.md)
5. [Tahap 04: Function dan Parameter](docs/tahap-04.md)
6. [Tahap 05: Encapsulation](docs/tahap-05.md)
7. [Tahap 06: Memory Management](docs/tahap-06.md)
8. [Tahap 07: Inheritance](docs/tahap-07.md)
9. [Tahap 08: Polymorphism](docs/tahap-08.md)
10. [Tahap 09: Exception Handling](docs/tahap-09.md)
11. [Tahap 10: Java Collections Framework](docs/tahap-10.md)
12. [Tahap 11: Java GUI](docs/tahap-11.md)
13. [Tahap 12: Pengembangan Game](docs/tahap-12.md)

## Menjalankan
Jalankan dari folder utama repository, karena game membaca peta dari folder `maps`.
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```

## Peta Materi
| Tahap | Pertemuan | Materi | Status di kelas | Kode di repository |
|---|---|---|---|---|
| [01](docs/tahap-01.md) | 01 | Introduction to OOP | Sudah | Tersedia |
| [02](docs/tahap-02.md) | 02 | Data Type, Variable, Method, Expression | Sudah | Tersedia |
| [03](docs/tahap-03.md) | 03 | Control Statement | Sudah | Tersedia |
| [04](docs/tahap-04.md) | 04 | Function and Parameter | Sudah | Tersedia |
| [05](docs/tahap-05.md) | 05-06 | Encapsulation | Sudah | Tersedia |
| [06](docs/tahap-06.md) | 07 | Memory Management | Sudah | Tersedia |
| [07](docs/tahap-07.md) | 08-09 | Inheritance | Sudah | Tersedia |
| [08](docs/tahap-08.md) | 10 | Polymorphism | Sudah | Tersedia |
| [09](docs/tahap-09.md) | 11 | Exception Handling | Sudah | Tersedia |
| [10](docs/tahap-10.md) | 12 | Java Collections Framework | Sudah | Tersedia |
| [11](docs/tahap-11.md) | 13 | Java GUI | Sudah | Tersedia |
| [12](docs/tahap-12.md) | - | Pengembangan Game (gabungan Pertemuan 08-13) | Sudah | Tersedia |

## Melihat kode per tahap
Setiap tahap diberi Git tag.
```powershell
git checkout tahap-01   # melihat kode pada Tahap 01
git checkout main       # kembali ke versi terbaru
```