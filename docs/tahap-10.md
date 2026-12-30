# Tahap 10: Java Collections Framework

**Materi:** Pertemuan 12 (sudah dipelajari)

> Di daftar pertemuan, materi ini bernama *Standard Template Library* (STL). STL adalah istilah C++. Padanannya di Java adalah **Java Collections Framework**.

## Tujuan
Mengganti array yang merepotkan dengan `List`, lalu membuat inventory pemain dengan `Map`.

![Ramuan tersimpan di inventory](../screenshots/tahap-10.png)

Pada gambar di atas pemain masih punya 1 ramuan, tetapi energinya sudah 0. Ramuan tidak bisa dipakai setelah kalah, jadi SPASI harus ditekan **sebelum** energi habis.

## Masalah dari tahap sebelumnya
- **Tahap 06:** koin yang diambil meninggalkan kotak `null`, sehingga setiap loop harus memeriksanya.
- **Tahap 09:** ukuran array harus diketahui lebih dulu, sehingga isi peta dibaca dua kali: menghitung, lalu mengisi.

## Konsep
Collection adalah object yang menampung banyak object lain dan mengurus tempatnya sendiri.

| Jenis | Analogi | Class yang dipakai | Contoh di game |
|---|---|---|---|
| `List` | daftar belanja: berurutan, bisa ditambah dan dicoret | `ArrayList`, `CopyOnWriteArrayList` | isi peta, semua entity |
| `Map` | kamus: dicari lewat kata, bukan nomor halaman | `HashMap` | inventory pemain |
| `Queue` | antrean loket: yang datang dulu dilayani dulu | `ArrayDeque` | pencarian jalan musuh |

`List`, `Map`, dan `Queue` adalah **interface**: daftar kemampuan. Class seperti `ArrayList` adalah yang mengerjakannya. Karena variabel ditulis dengan tipe interface, class-nya bisa diganti tanpa mengubah kode lain. Ini polymorphism dari Tahap 08.

Tulisan di dalam `< >` adalah **generics**: jenis object yang boleh masuk. `List<Entity>` menolak `String` sejak kompilasi.

### Array dan `ArrayList`
| | Array | `ArrayList` |
|---|---|---|
| Ukuran | tetap sejak dibuat | bertambah dan berkurang sendiri |
| Menambah isi | mengurus nomor kotak sendiri | `add(...)` |
| Menghapus isi | mengisi `null` | `remove(...)`, `removeIf(...)` |
| Isi | tipe primitif dan object | object saja (`Integer`, bukan `int`) |

Array tetap cocok untuk data yang ukurannya pasti. Karena itu petak peta masih memakai `int[][]`.

## File
| File | Perubahan |
|---|---|
| `MapLoader.java`, `MapData.java` | array diganti `ArrayList`, simbol baru `R` (ramuan) |
| `GamePanel.java` | `Entity[]` diganti `List<Entity>`, baris Ramuan di HUD |
| `Player.java` | inventory `HashMap` dan method `addItem`, `getItemCount`, `useItem` |
| `Potion.java` | baru, ramuan yang disimpan di inventory |
| `KeyHandler.java` | tombol SPASI |
| `PathFinder.java` | baru, pencarian jalan (materi tantangan) |
| `ChaserEnemy.java` | memakai `PathFinder` |
| `CollectionsDemo.java` | baru, di folder `src/demo`, contoh collection di terminal |
| `maps/map01.txt` | ditambah dua ramuan |

## `ArrayList`: peta cukup dibaca sekali
Di Tahap 09, koin dihitung dulu, lalu dimasukkan dengan nomor kotak yang dinaikkan sendiri:
```java
case COIN -> {
    coins[nextCoin] = new EntitySpawn(symbol, col, row);
    nextCoin++;
}
```
Sekarang tidak ada yang perlu dihitung:
```java
case COIN -> coins.add(new EntitySpawn(symbol, col, row));
```

## `List<Entity>`: tidak ada lagi `null`
```java
private void removeEntities() {
    entities.removeIf(e -> e.isRemoved());
}
```
`removeIf` menghapus semua entity yang memenuhi syarat, dan daftarnya memendek. Bagian `e -> e.isRemoved()` adalah **lambda**: method pendek tanpa nama, dibaca "untuk setiap `e`, periksa apakah `e` harus dihapus".

### Mengapa tidak menghapus di dalam for-each?
Mengubah isi `ArrayList` ketika for-each masih membacanya bisa memicu `ConcurrentModificationException`. Hasil `CollectionsDemo` nomor 2:
```
Isi awal              : [Koin, Ramuan, Koin, Kunci]
Ditangkap             : ConcurrentModificationException
Isi setelah gagal     : [Ramuan, Koin, Kunci] (baru terhapus sebagian)
Dengan removeIf       : [Ramuan, Kunci]
```

### Mengapa `CopyOnWriteArrayList`?
```java
private final List<Entity> entities = new CopyOnWriteArrayList<>();
```
Daftar ini dipakai dua thread: game loop menghapus entity, sementara Swing membacanya untuk menggambar. Dengan `ArrayList` biasa, exception di atas bisa muncul secara acak. `CopyOnWriteArrayList` membuat salinan baru setiap kali isinya berubah, sehingga pembaca tetap aman. Cara memakainya sama, karena keduanya `List`.

## `HashMap`: inventory pemain
Inventory menyimpan pasangan **kunci -> nilai**, misalnya `"Ramuan" -> 1`.
```java
private final Map<String, Integer> inventory = new HashMap<>();
```
```java
public void addItem(String item) {
    inventory.merge(item, 1, Integer::sum);
}

public int getItemCount(String item) {
    return inventory.getOrDefault(item, 0);
}
```
| Method | Arti |
|---|---|
| `put(kunci, nilai)` | menyimpan, atau mengganti nilai jika kuncinya sudah ada |
| `getOrDefault(kunci, 0)` | membaca nilai, atau 0 jika kuncinya tidak ada |
| `merge(kunci, 1, Integer::sum)` | menyimpan 1, atau menambah 1 ke nilai lama |

- **Encapsulation tetap berlaku.** Tidak ada `getInventory()`, sehingga class lain tidak bisa mengubah isinya langsung.
- **Urutan `HashMap` tidak dijamin.** HUD menulis Koin dan Ramuan satu per satu supaya posisinya tetap.

### Memakai ramuan
Ramuan (botol ungu) masuk inventory saat disentuh, dan SPASI memakai satu (sejak Tahap 11 bisa juga F). Energi bertambah 30, paling banyak sampai 100.
```java
if (!alive || getItemCount(item) == 0) {
    return false;
}
if (!ITEM_POTION.equals(item) || energy >= MAX_ENERGY) { // equals, bukan == (Tahap 06)
    return false;
}
```
Ramuan tidak berkurang jika pemain sudah kalah atau energinya penuh. Menahan SPASI tetap dihitung satu kali.

## Tantangan: `Queue` untuk mencari jalan
Bagian ini boleh dilewati. Di Tahap 08, musuh pengejar tersangkut di balik pohon karena hanya mendekat lurus. `PathFinder` menyelesaikannya dengan **BFS** (Breadth-First Search).

Bayangkan air dituang di petak pemain. Air merembes ke petak terdekat dulu, lalu ke petak berikutnya, dan tidak menembus pohon. Saat air sampai ke musuh, arah datangnya air adalah jalan terpendek.

1. Masukkan petak pemain ke antrean.
2. Ambil petak paling depan dengan `poll()`.
3. Masukkan tetangganya yang bukan pohon dan belum pernah dikunjungi.
4. Ulangi sampai petak musuh ditemukan.

`Queue` menjaga urutannya, dan `Map<Point, Integer>` mencatat petak yang sudah dikunjungi beserta jaraknya.

Musuh hanya mengejar pemain dalam jarak 5 petak dan mencari jalan paling jauh 10 langkah. Jika jalan memutarnya lebih panjang, ia masih bisa tersangkut. Untuk membandingkan dengan perilaku lama, ubah `USE_PATHFINDING` di `ChaserEnemy` menjadi `false`.

## Yang belum ada
Setelah kalah atau menang, game harus ditutup dan dijalankan lagi. Menu, pause, dan layar game over dibuat di Tahap 11.

## Menjalankan
Jalankan dari folder utama repository.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
java -cp out demo.CollectionsDemo
```
Gerak: WASD atau tombol panah. Ramuan: SPASI (sejak Tahap 11 bisa juga F).

## Latihan
1. Ubah `POTION_ENERGY` menjadi 50, lalu pakai ramuan saat energi 70. Berapa energinya sekarang, dan method mana yang membatasinya?
2. Ganti `new CopyOnWriteArrayList<>()` di `GamePanel` dengan `new ArrayList<>()` (sesuaikan `import`). Kenapa baris lain tidak perlu diubah? Kenapa game bisa terlihat normal padahal kodenya tidak aman?
3. Buat method `getTotalItems()` di `Player` yang menjumlahkan semua item di inventory. Petunjuk: `inventory.values()` bisa dibaca dengan for-each.
4. Tantangan: ubah `USE_PATHFINDING` menjadi `false`, lalu berdiri di balik pohon dekat musuh pengejar. Apa bedanya, dan kenapa?
