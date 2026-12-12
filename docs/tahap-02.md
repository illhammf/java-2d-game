# Tahap 02: Data Type, Variable, Method, Expression

**Materi:** Pertemuan 02 (sudah dipelajari)

## Tujuan
Menyimpan data game dalam variabel bertipe tepat, menghitung posisi karakter, lalu menampilkannya di layar.

![Hasil Tahap 02](../screenshots/tahap-02.png)

## Tipe data
| Tipe | Isi | Contoh di game |
|---|---|---|
| `int` | bilangan bulat | `x`, `y`, `size`, `speed` |
| `double` | bilangan desimal | `energy` |
| `boolean` | `true` atau `false` | `alive` |
| `String` | teks (berupa class, bukan tipe primitif) | `name` |

## Variabel dan konstanta
Variabel adalah "kotak berlabel" untuk menyimpan nilai.

| Jenis | Contoh | Berlaku di |
|---|---|---|
| Atribut (instance variable) | `int x;` | setiap object `Player` |
| Variabel lokal | `int startX` | hanya di dalam constructor |
| Konstanta | `static final int TILE_SIZE = 48;` | milik class, tidak bisa diubah |

Dengan konstanta, ukuran petak cukup diganti di satu tempat.

## Expression
```java
int startX = (WIDTH_PX - TILE_SIZE) / 2; // (768 - 48) / 2 = 360
```

### Pembagian bilangan bulat
```java
return x / size; // 360 / 48 = 7, bukan 7.5
```
`int` dibagi `int` menghasilkan `int`, angka di belakang koma dibuang. Jika butuh desimal, salah satu nilai harus `double`, misalnya `360 / 48.0`.

## Method
| Method | Return type | Tugas |
|---|---|---|
| `getColumn()` | `int` | menghitung petak ke samping |
| `getRow()` | `int` | menghitung petak ke bawah |
| `draw(g2)` | `void` | menggambar, tidak mengembalikan nilai |

Nomor petak dimulai dari **0**, dihitung dari pojok kiri atas karakter.

## Menjalankan
```powershell
javac -d out src/game/*.java
java -cp out game.Main
```

## Latihan
1. Ganti `TILE_SIZE` menjadi 36. Apa saja yang ikut berubah?
2. Ganti nama pemain dengan namamu.
3. Ubah `x / size` menjadi `x / 48.0`. Kenapa muncul error, dan bagaimana memperbaikinya?