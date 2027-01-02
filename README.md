# Java 2D Game

**Bahasa Indonesia** | [English](README.en.md)

Game 2D tampak atas yang dibuat dengan **Java Swing**, tanpa game engine dan tanpa library tambahan.
Repository ini adalah bahan belajar mata kuliah **Pemrograman Berorientasi Objek (PBO)**: ternyata Java juga bisa dipakai membuat game.

Game dibangun bertahap. Setiap tahap memakai satu materi kuliah dan punya penjelasannya sendiri.

[![Halaman web Java 2D Game](screenshots/tahap-16_web.png)](https://illhammf.github.io/java-2d-game/)

**[Buka halaman web](https://illhammf.github.io/java-2d-game/)** | **[Lihat rilis terbaru](https://github.com/illhammf/java-2d-game/releases/latest)**

## Unduh dan main
Tidak perlu memasang JDK atau mengompilasi kode.

| Komputer | Unduh | Cara membuka |
|---|---|---|
| Windows | [java-2d-game-windows.zip](https://github.com/illhammf/java-2d-game/releases/latest/download/java-2d-game-windows.zip) | ekstrak ZIP-nya, lalu buka `Java 2D Game.exe` |
| macOS, Linux, atau yang sudah punya Java 17 ke atas | [java-2d-game-jar.zip](https://github.com/illhammf/java-2d-game/releases/latest/download/java-2d-game-jar.zip) | ekstrak ZIP-nya, lalu jalankan `java -jar java-2d-game.jar` dari foldernya |

Jika Windows menampilkan peringatan SmartScreen, klik **More info**, lalu **Run anyway**. Peringatan itu muncul karena aplikasinya tidak memakai sertifikat berbayar.

## Tampilan
| Menu | Bermain |
|---|---|
| ![Menu](screenshots/tahap-14_menu.png) | ![Bermain](screenshots/tahap-14_ingame.png) |
| **Pertanyaan mode** | **Waktu habis** |
| ![Pertanyaan mode](screenshots/tahap-14_konfirmasi.png) | ![Waktu habis](screenshots/tahap-15_waktuhabis.png) |

### Dari satu kotak sampai menjadi game
| Tahap 01 | Tahap 05 | Tahap 08 | Tahap 14 |
|---|---|---|---|
| ![Tahap 01](screenshots/tahap-01.png) | ![Tahap 05](screenshots/tahap-05.png) | ![Tahap 08](screenshots/tahap-08.png) | ![Tahap 14](screenshots/tahap-14_ingame.png) |
| jendela dan pemain | peta dan koin | musuh | kamera, waktu, dan minimap |

## Menjalankan dari kode sumber
Untuk membaca dan mengubah kodenya, butuh **JDK 25** dan **Git**. Cara memasangnya ada di [Persiapan](docs/persiapan.md).
```powershell
git clone https://github.com/illhammf/java-2d-game.git
cd java-2d-game
javac -d out src/game/*.java
java -cp out game.Main
```
Jalankan dari folder utama repository, karena game membaca peta dari folder `maps`.

## Cara bermain
Kumpulkan semua koin untuk mendapat nilai 100. Tempat koin diacak setiap permainan dimulai.
Panah kuning menunjuk koin terdekat, dan peta kecil di pojok menampilkan seluruh peta.

| Mode | Hasilnya |
|---|---|
| Pengambilan Nilai | dicatat di papan nilai, termasuk jika berhenti di tengah permainan |
| Main Biasa | tidak dicatat |

Setelah memilih mode, tentukan batas waktunya: ketik 10 sampai 600 detik, atau pilih **Tanpa Waktu**. Saat waktu habis, koin yang sudah diambil tetap dihitung.

Papan nilai tersimpan di `hasil/papan-nilai.csv`, di dalam folder game, dan bisa dibuka dengan Excel. Tutup file itu selama permainan, karena Excel menguncinya.

| Tombol | Fungsi |
|---|---|
| WASD atau panah | bergerak |
| SPASI | mengayunkan pedang |
| F atau 1 | Ramuan Hati: menambah satu setengah hati |
| G atau 2 | Ramuan Kilat: lari lebih cepat selama 6 detik |
| H atau 3 | Ramuan Tameng: kebal selama 6 detik |
| P atau ESC | jeda dan lanjut |
| M | menyalakan dan mematikan suara |

| Musuh | Perilaku | Pukulan sampai kalah |
|---|---|---|
| Penjaga | berjalan bolak-balik | 2 |
| Pengejar | mengejar jika pemain dekat, bisa memutari pohon | 3 |
| Slime | melompat ke arah acak | 1 |
| Kelelawar | terbang miring dan memantul | 1 |
| Hantu | saat memudar tidak berbahaya dan tidak bisa dipukul | 2 |

Musuh yang kalah muncul lagi di tempat awalnya setelah 15 detik.

| Level | Pengejar tambahan | Hati yang hilang saat tersentuh | Pohon tambahan |
|---|---|---|---|
| Mudah | 0 | 0,5 | 0% |
| Sedang | 3 | 0,5 | 7% |
| Sulit | 6 | 1 | 14% |
| Sangat Sulit | 12 | 1,5 | 22% |

| Peta | Ukuran (petak) | Koin | Musuh di level Mudah |
|---|---|---|---|
| 1. Padang Rumput | 24 x 18 | 10 | penjaga, pengejar |
| 2. Danau Kembar | 28 x 21 | 20 | penjaga, slime |
| 3. Hutan Hantu | 32 x 24 | 20 | semua jenis |
| 4. Rawa Slime | 32 x 24 | 20 | penjaga, pengejar, slime, kelelawar |
| 5. Sarang Monster | 36 x 27 | 25 | semua jenis |

## Peta materi
Mulai dari Tahap 01, lalu lanjutkan berurutan.

| Tahap | Pertemuan | Materi | Yang dibuat di game |
|---|---|---|---|
| [01](docs/tahap-01.md) | 01 | Class dan Object | jendela dan pemain |
| [02](docs/tahap-02.md) | 02 | Data Type, Variable, Method, Expression | posisi dan informasi pemain |
| [03](docs/tahap-03.md) | 03 | Control Statement | game loop, keyboard, peta |
| [04](docs/tahap-04.md) | 04 | Function dan Parameter | tabrakan dengan pohon |
| [05](docs/tahap-05.md) | 05-06 | Encapsulation | koin dan skor |
| [06](docs/tahap-06.md) | 07 | Memory Management | koin yang dilepas dari memori |
| [07](docs/tahap-07.md) | 08-09 | Inheritance | `Entity` dan musuh pertama |
| [08](docs/tahap-08.md) | 10 | Polymorphism | musuh pengejar |
| [09](docs/tahap-09.md) | 11 | Exception Handling | peta dari file dan peta cadangan |
| [10](docs/tahap-10.md) | 12 | Java Collections Framework | inventory, ramuan, pencarian jalan |
| [11](docs/tahap-11.md) | 13 | Java GUI | menu, jeda, hati, layar kalah dan menang |
| [12](docs/tahap-12.md) | - | Pengembangan: gabungan materi | lima peta, musuh baru, animasi |
| [13](docs/tahap-13.md) | - | Pengembangan: gabungan materi | level, kamera, pedang, nilai |
| [14](docs/tahap-14.md) | - | Pengembangan: gabungan materi | papan nilai, batas waktu, suara, minimap |
| [15](docs/tahap-15.md) | - | Pengembangan: gabungan materi | pilihan waktu, tombol ramuan, musuh yang kembali |
| [16](docs/tahap-16.md) | - | Pengembangan: rilis | file unduhan, rilis otomatis, halaman web |

## Isi repository
| Folder | Isi |
|---|---|
| [src/game](src/game) | kode game. Daftar singkat setiap class ada di [src/README](src/README) |
| [src/demo](src/demo) | program terminal kecil untuk membuktikan konsep |
| [maps](maps) | file peta, termasuk peta yang sengaja dibuat salah |
| [docs](docs) | penjelasan dan latihan setiap tahap |
| [screenshots](screenshots) | gambar setiap tahap |
| [site](site) | halaman web |
| [release](release) | pembuat file ZIP yang dibagikan |
| [.github/workflows](.github/workflows) | rilis dan halaman web yang diterbitkan otomatis |

## Melihat kode per tahap
Setiap tahap diberi Git tag.
```powershell
git checkout tahap-01   # melihat kode pada Tahap 01
git checkout main       # kembali ke versi terbaru
```
Tag yang diawali `v`, misalnya `v1.0.0`, menandai versi yang bisa diunduh.
