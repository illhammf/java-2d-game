# Tahap 11: Java GUI

**Materi:** Pertemuan 13 (sudah dipelajari)

## Tujuan
Membuat menu, HUD dengan hati, dan layar jeda, kalah, serta menang memakai komponen Swing.

![Hasil Tahap 11](../screenshots/tahap-11.png)

## Masalah dari Tahap 10
- Setelah kalah atau menang, game harus ditutup dan dijalankan lagi.
- Peta hanya bisa dipilih lewat terminal.
- HUD digambar huruf demi huruf di kanvas. Petunjuk "(tekan SPASI)" tetap muncul walaupun ramuan tidak bisa dipakai.

## Konsep
GUI tersusun dari **komponen** yang dimasukkan ke dalam **wadah**. Posisinya diatur **layout manager**, dan kliknya ditangani **listener**.

Analoginya **menata kamar**: jendela adalah kamarnya, panel adalah raknya, tombol dan label adalah barangnya. Layout manager adalah aturan menata rak, sehingga kita tidak perlu mengukur posisi setiap barang.

| Komponen | Fungsi | Contoh di game |
|---|---|---|
| `JFrame` | jendela aplikasi | `Main` |
| `JPanel` | wadah komponen, atau kanvas | `MenuPanel`, `GamePanel` |
| `JLabel` | teks | skor, koin, judul |
| `JButton` | tombol | Mulai, Lanjut |
| `JComboBox` | daftar pilihan | pilihan peta |
| `JOptionPane` | dialog siap pakai | Cara Bermain, konfirmasi Keluar |
| `JComponent` | induk untuk membuat komponen sendiri | `HeartsBar` |

| Layout | Cara menata | Dipakai di |
|---|---|---|
| `CardLayout` | tumpukan kartu, hanya satu yang terlihat | `ScreenManager`: menu dan game |
| `BorderLayout` | atas, bawah, kiri, kanan, tengah | `GameScreen` |
| `GridLayout` | kotak-kotak berukuran sama | tombol di menu |
| `FlowLayout` | berurutan seperti kata dalam kalimat | label di HUD |
| `GridBagLayout` | di sini hanya untuk menaruh satu komponen di tengah | menu dan overlay |

## Susunan layar
```
JFrame
  ScreenManager (CardLayout)
    MenuPanel                 kartu "menu"
    GameScreen (BorderLayout) kartu "game"
      NORTH  : HudPanel       label dan HeartsBar
      CENTER : GamePanel      kanvas, di dalamnya ada OverlayPanel
      SOUTH  : bilah status   nama peta atau pesan error, dan petunjuk tombol
```

## File
| File | Perubahan |
|---|---|
| `ScreenManager.java` | baru, berpindah antara menu dan game |
| `MenuPanel.java`, `MapChoice.java` | baru, menu dan pilihan peta |
| `GameScreen.java` | baru, menyatukan HUD, kanvas, overlay, dan bilah status |
| `HudPanel.java`, `HeartsBar.java` | baru, informasi pemain dan 5 hati |
| `OverlayPanel.java` | baru, layar jeda, kalah, dan menang |
| `GameState.java` | baru, enum keadaan permainan |
| `Theme.java` | baru, warna yang dipakai bersama |
| `GamePanel.java` | keadaan permainan, `stopGame()`, HUD lama dihapus |
| `KeyHandler.java` | F untuk ramuan, P atau ESC untuk jeda |
| `Player.java` | method `canUseItem` |
| `Main.java` | memasang `ScreenManager` dan tampilan sistem operasi |

## Membedah kerangka `Main.java`
Di Tahap 01, kode jendela diberikan sebagai kerangka siap pakai. Sekarang setiap barisnya bisa dijelaskan.

| Kode Tahap 01 | Arti |
|---|---|
| `SwingUtilities.invokeLater(() -> {` | menitipkan pekerjaan ke thread tampilan. Isinya adalah lambda |
| `new JFrame("Java 2D Game")` | membuat object jendela beserta judulnya |
| `setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)` | tombol X menghentikan program. Bawaannya hanya menyembunyikan jendela |
| `setResizable(false)` | ukuran jendela dikunci, karena ukuran kanvas tetap |
| `window.add(gamePanel)` | memasang kanvas. Sekarang yang dipasang adalah `ScreenManager` |
| `window.pack()` | ukuran jendela mengikuti ukuran isinya. Dipanggil lagi setelah jendela tampil, supaya isinya tidak terpotong oleh bingkai |
| `setLocationRelativeTo(null)` | menaruh jendela di tengah layar |
| `setVisible(true)` | menampilkan jendela |

Yang baru di `Main` adalah **look and feel**, yaitu gaya gambar komponen. Method-nya melempar checked exception (Tahap 09). Jika gagal, game tetap berjalan dengan tampilan bawaan Java.

## Event handling
Program terminal berjalan dari atas ke bawah. Program GUI **menunggu kejadian**: kita menitipkan kode, lalu Swing memanggilnya saat tombol diklik.
```java
helpButton.addActionListener(e -> showHelp());
```
Lambda itu adalah isi method `actionPerformed` milik interface `ActionListener`. Untuk keyboard, `KeyHandler` memakai `KeyListener`.

### Fokus keyboard
Tombol keyboard hanya dikirim ke komponen yang memegang **fokus**. Tombol yang diklik biasanya mengambil fokus, sehingga pemain tidak bisa bergerak lagi. Karena itu tombol di overlay diberi:
```java
button.setFocusable(false);
```

## Enum `GameState`
Enum adalah tipe data yang nilainya hanya boleh salah satu dari daftar.

| Keadaan | Entity bergerak? | Tombol di overlay |
|---|---|---|
| `PLAYING` | ya | overlay disembunyikan |
| `PAUSED` | tidak | Lanjut, Main Lagi, Menu Utama |
| `GAME_OVER` | tidak | Main Lagi, Menu Utama |
| `WON` | tidak | Main Lagi, Menu Utama |

Selain `PLAYING`, `updateEntities()` tidak dipanggil. Jadi setelah semua koin terkumpul, musuh berhenti dan pemain tidak bisa kalah lagi.

## Dua thread dan aturan Swing
Komponen Swing hanya aman diubah dari satu thread, yaitu **Event Dispatch Thread** (EDT). Game loop berjalan di thread lain, jadi ia tidak boleh menyentuh label atau tombol secara langsung.

Bayangkan EDT sebagai **satu-satunya petugas papan pengumuman**. Orang lain tidak boleh menulis di papan, tetapi boleh menitipkan catatan.

**Cara 1: `invokeLater`**, untuk kejadian sesekali seperti kalah atau menang. Game loop menitipkan pekerjaan ke EDT:
```java
private void changeState(GameState newState) {
    state = newState;
    if (onStateChanged != null) {
        SwingUtilities.invokeLater(onStateChanged);
    }
}
```

**Cara 2: Swing Timer**, untuk pekerjaan berkala. Setiap 100 milidetik, EDT membaca data pemain dan memperbarui HUD:
```java
hudTimer = new Timer(HUD_DELAY, e -> hudPanel.refresh());
```

## Komponen buatan sendiri: `HeartsBar`
`HeartsBar extends JComponent`, lalu menimpa `paintComponent`. Setelah itu ia bisa dipasang di panel mana pun seperti `JLabel`. Satu hati bernilai 20 energi.

| Energi | 100 | 50 | 10 | 0 |
|---|---|---|---|---|
| Hati | 5 | 2 setengah | setengah | kosong semua |

`Player` tetap menyimpan energi sebagai angka. Yang berubah hanya cara menampilkannya.

## Main Lagi dan Menu Utama
Main Lagi membuat object `GameScreen` baru. Skor, energi, inventory, dan posisi musuh pasti kembali ke awal, tanpa mengatur ulang atributnya satu per satu.

Sebelum layar lama dibuang, game loop-nya harus dihentikan:
```java
public void stopGame() {
    Thread thread = gameThread;
    gameThread = null;
    if (thread != null) {
        thread.interrupt();
    }
}
```
Tanpa ini, thread lama tetap berjalan dan masih menunjuk layarnya, sehingga garbage collector tidak bisa membuangnya (Tahap 06).

## Menjalankan
Jalankan dari folder utama repository.
```powershell
javac -d out src/game/*.java src/demo/*.java
java -cp out game.Main
java -cp out game.Main maps/rusak/simbol-salah.txt
```
Argumen peta menjadi pilihan awal di menu. Enter menekan tombol Mulai.

| Tombol | Fungsi |
|---|---|
| WASD atau panah | bergerak |
| SPASI atau F | memakai ramuan |
| P atau ESC | jeda dan lanjut |

## Latihan
1. Di `GameScreen`, tukar `BorderLayout.NORTH` milik HUD dengan `BorderLayout.SOUTH` milik bilah status. Kenapa tidak ada koordinat yang perlu diubah?
2. Ubah `HUD_DELAY` menjadi 2000, lalu ambil satu koin. Apa yang terlambat, dan kenapa gerakan musuh tidak ikut melambat?
3. Tambahkan `System.out.println(Thread.activeCount());` di akhir method `startGame` milik `ScreenManager`. Klik Mulai lalu Menu Utama beberapa kali dan catat angkanya. Ulangi setelah menghapus baris `gameScreen.stop();` di `closeGame`. Apa bedanya, dan kenapa?
4. Tambahkan tombol **Tentang** di menu yang menampilkan namamu lewat `JOptionPane`.
