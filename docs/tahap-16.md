# Tahap 16: Rilis dan Halaman Web

**Materi:** pengembangan, di luar materi kuliah. Kode Java di tahap ini **tidak berubah**. Yang bertambah adalah cara membagikannya.

## Tujuan
Membuat game bisa dimainkan **siapa saja**, tanpa memasang JDK dan tanpa mengetik perintah kompilasi.

[![Halaman web](../screenshots/tahap-16_web.png)](https://illhammf.github.io/java-2d-game/)

Halaman webnya ada di https://illhammf.github.io/java-2d-game/.

| Halaman rilis | Dikerjakan otomatis oleh GitHub |
|---|---|
| ![Halaman rilis](../screenshots/tahap-16_rilis.png) | ![GitHub Actions](../screenshots/tahap-16_actions.png) |

## Masalah dari Tahap 15
- Untuk bermain, orang harus memasang JDK dan Git, lalu mengetik beberapa perintah.
- Teman yang tidak belajar Java tidak bisa mencobanya.

## Dari kode menjadi program
Game yang sama bisa dibagikan dalam tiga bentuk:

| Bentuk | Isinya | Yang harus dimiliki pemain |
|---|---|---|
| kode sumber | file `.java` | JDK |
| file JAR | file `.class` hasil kompilasi | Java 17 ke atas |
| versi Windows | file JAR beserta Java-nya | tidak ada |

Bayangkan **makanan**. Kode sumber adalah resepnya. File JAR adalah masakan jadi yang masih harus dipanaskan, jadi butuh microwave, yaitu Java. Versi Windows adalah masakan yang dikirim bersama microwave-nya.

Semua langkah di bawah ini ada di `release/package.ps1`.

### File JAR
```powershell
jar --create --file dist/build/input/java-2d-game.jar --main-class game.Main -C dist/build/classes .
```
JAR sebenarnya adalah file ZIP. Di dalamnya ada 63 file `.class` dan catatan bahwa program dimulai dari `game.Main`. Karena sudah dicatat, pemain cukup mengetik `java -jar java-2d-game.jar`.

### Supaya jalan di Java yang lebih lama
```powershell
javac --release 17 -d dist/build/classes src/game/*.java
```
Secara bawaan, hasil kompilasi JDK 25 hanya bisa dijalankan Java 25 ke atas. Java yang lebih lama akan menolaknya dengan `UnsupportedClassVersionError`. Mirip dokumen dari aplikasi versi baru yang tidak bisa dibuka aplikasi versi lama.

`--release 17` membuat hasilnya bisa dijalankan Java 17 ke atas. Akibatnya, kode game tidak boleh memakai fitur yang baru ada setelah Java 17.

### Versi Windows
```powershell
jpackage --type app-image --name "Java 2D Game" --app-version $Version --dest dist/build/windows `
    --input dist/build/input --main-jar java-2d-game.jar --main-class game.Main --icon release/icon.ico `
    --add-modules java.desktop --jlink-options "--strip-debug --no-man-pages --no-header-files"
```
`jpackage` adalah alat bawaan JDK. Ia membuat `Java 2D Game.exe` dan menyertakan Java di sebelahnya. `--add-modules java.desktop` berarti yang dibawa hanya bagian Java yang dibutuhkan game, yaitu Swing dan pendukungnya.

### Folder `maps` harus ikut
Game membaca peta dari folder tempat ia dijalankan. Karena itu folder `maps` diletakkan di sebelah programnya.

Jika folder itu hilang, game tetap terbuka, tetapi semua pilihan peta berubah menjadi peta cadangan. Itu hasil kerja exception handling di Tahap 09.

Papan nilai juga disimpan di folder game, jadi **setiap komputer punya papan nilainya sendiri**.

## GitHub Actions
GitHub Actions seperti **asisten yang memegang daftar tugas**. Setiap kali belnya berbunyi, ia menyalakan komputer kosong, mengerjakan daftar itu dari atas ke bawah, lalu melapor: hijau berarti berhasil, merah berarti gagal.

| Istilah | Arti | Contoh di `release.yml` |
|---|---|---|
| event | bel yang memicu | tag `v1.0.0` di-push |
| job | pekerjaan di satu komputer | `release`, di komputer Windows |
| step | satu langkah pekerjaan | membuat file ZIP |

Repository ini punya dua daftar tugas:

| Nama | Dipicu oleh | Hasilnya | Lama |
|---|---|---|---|
| Rilis | tag yang diawali `v` | dua file ZIP di halaman rilis | 1 menit 1 detik |
| Halaman web | perubahan folder `site` di `main` | halaman web diperbarui | 24 detik |

Pemicunya ditulis di awal file:
```yaml
on:
  push:
    tags: ["v*"]
```
Tag seperti `tahap-16` tidak diawali `v`, jadi tidak membuat rilis baru.

Pekerjaan utamanya hanya memanggil skrip yang tadi:
```yaml
- name: Membuat file ZIP
  run: ./release/package.ps1 -Version $env:GITHUB_REF_NAME
```
Skrip yang sama bisa dijalankan di laptop, sehingga langkahnya tidak ditulis dua kali.

### Kenapa tidak dibuat di laptop saja
Bisa, tetapi laptop kita penuh dengan file dan pengaturan yang tidak ada di repository. Komputer GitHub selalu mulai dari kosong. Jika di sana berhasil, berarti isi repository memang sudah lengkap.

### Jika tandanya merah
Klik run yang merah, klik job-nya, lalu baca pesan di langkah yang gagal. Caranya sama seperti membaca pesan exception.

Halaman web ini pun gagal saat pertama kali diterbitkan. Ini awal pesannya:
```
Get Pages site failed. Please verify that the repository has Pages enabled and configured to build using GitHub Actions
```
Artinya kodenya tidak salah, tetapi GitHub Pages belum diaktifkan. Setelah **Settings > Pages > Source** diubah menjadi **GitHub Actions**, run yang sama diulang dan berhasil tanpa mengubah kode.

## Halaman web
![Ujung halaman web](../screenshots/tahap-16_selesai.png)

Java Swing tidak berjalan di browser, jadi halaman ini **bukan** game-nya. Halaman ini dibuat dengan HTML, CSS, dan JavaScript untuk mengenalkan game dan menyediakan unduhannya. Aturannya sengaja meniru game:

| Di halaman web | Di game |
|---|---|
| pemain berjalan saat halaman digulir | pemain bergerak dan kamera mengikutinya (Tahap 13) |
| 10 koin bernilai 100 | nilai 100 dibagi rata ke semua koin (Tahap 13) |
| musuh yang diklik kalah, lalu kembali setelah 15 detik | `RESPAWN_SECONDS` di `Enemy` (Tahap 15) |
| gambar bergerak memakai `requestAnimationFrame` | game loop (Tahap 03) |
| gambar karakter | hasil method `draw` milik game |

## File
| File | Isi |
|---|---|
| `release/package.ps1` | membuat kedua file ZIP |
| `release/NOTES.md` | tulisan di halaman rilis |
| `release/BACA-DULU.txt`, `release/icon.ico` | petunjuk di dalam ZIP dan ikon program |
| `.github/workflows/release.yml` | daftar tugas untuk rilis |
| `.github/workflows/pages.yml` | daftar tugas untuk halaman web |
| `site/` | halaman web |
| `.gitignore` | folder `dist` tidak ikut di-push |

## Menjalankan
**Bermain:** unduh dari [halaman rilis](https://github.com/illhammf/java-2d-game/releases/latest), ekstrak ZIP-nya, lalu buka `Java 2D Game.exe`.

**Membuat file ZIP sendiri**, dari folder utama repository. Hasilnya ada di folder `dist`:
```powershell
powershell -ExecutionPolicy Bypass -File release/package.ps1 -Version 1.0.0
```

**Melihat halaman web di laptop:** buka `site/index.html` dengan browser.

### Menerbitkan versi baru
Hanya bisa dilakukan pemilik repository. Perbarui `release/NOTES.md`, push kodenya, lalu:
```powershell
git tag v1.0.1
git push origin v1.0.1
```
Tautan unduhan tidak perlu diganti, karena selalu menuju versi terbaru.

## Latihan
1. Unduh versi JAR, ekstrak, lalu jalankan `jar tf java-2d-game.jar` di foldernya. Temukan `game/Player.class`. Kenapa tidak ada `Player.java`?
2. Ganti nama folder `maps` di sebelah game menjadi `maps2`, lalu pilih Peta 5. Apa yang terjadi, dan materi tahap berapa yang bekerja? Kembalikan namanya setelah selesai.
3. ZIP versi JAR berukuran 106 KB, sedangkan versi Windows 25,5 MB. Kenapa selisihnya sejauh itu, padahal game-nya sama?
4. Di repository milikmu sendiri, buat workflow yang mengompilasi kode setiap kali ada push ke `main`. Petunjuk: contoh `release.yml`, lalu ganti pemicunya dan cukup jalankan `javac`.
