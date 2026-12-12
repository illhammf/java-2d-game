# Persiapan

## Perangkat
| Perangkat | Kegunaan | Unduh |
|---|---|---|
| JDK 25 (LTS) | mengompilasi dan menjalankan Java | https://www.oracle.com/java/technologies/downloads/ |
| Git | mengambil dan menyimpan riwayat kode | https://git-scm.com/downloads/win |
| VS Code | editor kode | https://code.visualstudio.com/ |

Panduan ini ditulis untuk **Windows** dengan **PowerShell**.

## Langkah pemasangan
1. Unduh **JDK 25** versi Windows x64 Installer, lalu jalankan sampai selesai.
2. Pasang **Git** dengan pilihan bawaan.
3. Pasang **VS Code**. Ekstensi *Extension Pack for Java* bersifat opsional.
4. Tutup lalu buka kembali PowerShell.

## Periksa hasil pemasangan
```powershell
java -version
javac -version
git --version
```
Versi `java` dan `javac` sebaiknya sama. Jika muncul pesan "not recognized", folder `bin` milik JDK belum terdaftar di environment variable `Path`.

## Mengambil project
```powershell
git clone https://github.com/illhammf/java-2d-game.git
cd java-2d-game
```