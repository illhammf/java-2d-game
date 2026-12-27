package demo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

// CollectionsDemo mencetak contoh Java Collections Framework ke terminal.
//
//   List  (ArrayList)  = daftar berurutan, boleh ada isi yang sama
//   Map   (HashMap)    = pasangan kunci -> nilai, kuncinya tidak boleh kembar
//   Queue (ArrayDeque) = antrean, yang masuk dulu keluar dulu
//
// List, Map, dan Queue adalah INTERFACE: daftar kemampuan. Yang di dalam kurung adalah class yang
// mengerjakannya. Variabel ditulis dengan tipe interface supaya class-nya mudah diganti
public class CollectionsDemo {

    public static void main(String[] args) {
        useArrayList();
        removeWhileLooping();
        useHashMap();
        showMapOrder();
        useQueue();
    }

    // 1. ArrayList: ukurannya berubah sendiri, berbeda dengan array
    private static void useArrayList() {
        printTitle("1. ArrayList");
        List<String> items = new ArrayList<>(); // <String> = hanya boleh berisi String
        System.out.println("Daftar baru           : " + items + ", size = " + items.size());

        items.add("Koin");
        items.add("Ramuan");
        items.add("Kunci");
        System.out.println("Setelah 3 kali add    : " + items + ", size = " + items.size());
        System.out.println("get(0)                : " + items.get(0)); // indeks mulai dari 0, sama seperti array
        System.out.println("contains(\"Ramuan\")    : " + items.contains("Ramuan"));

        items.remove("Ramuan"); // elemen di belakangnya otomatis maju, tidak meninggalkan null
        System.out.println("Setelah remove Ramuan : " + items + ", size = " + items.size());

        System.out.println("Isi daftar dengan for-each:");
        for (String item : items) {
            System.out.println("  - " + item);
        }
    }

    // 2. Kesalahan yang sering terjadi: menghapus isi daftar di dalam for-each
    private static void removeWhileLooping() {
        printTitle("2. Menghapus sambil mengulang");
        List<String> items = new ArrayList<>(List.of("Koin", "Ramuan", "Koin", "Kunci"));
        System.out.println("Isi awal              : " + items);

        // Exception ini SENGAJA dipicu. Ia termasuk UNCHECKED (Tahap 09): penyebabnya kesalahan di kode,
        // jadi perbaikannya adalah membetulkan kode, bukan menangkapnya
        try {
            for (String item : items) {
                if (item.equals("Koin")) {
                    items.remove(item); // daftar berubah, padahal for-each sedang membacanya
                }
            }
            System.out.println("Baris ini dilewati.");
        } catch (ConcurrentModificationException e) {
            System.out.println("Ditangkap             : " + e.getClass().getSimpleName());
            System.out.println("Isi setelah gagal     : " + items + " (baru terhapus sebagian)");
        }

        // Cara yang benar: serahkan penghapusan kepada daftarnya. Game memakai cara ini untuk koin
        items = new ArrayList<>(List.of("Koin", "Ramuan", "Koin", "Kunci"));
        items.removeIf(item -> item.equals("Koin")); // hapus setiap item yang memenuhi syarat
        System.out.println("Dengan removeIf       : " + items);
    }

    // 3. HashMap: mencari nilai lewat kunci, bukan lewat nomor
    private static void useHashMap() {
        printTitle("3. HashMap");
        Map<String, Integer> inventory = new HashMap<>();
        inventory.put("Koin", 5);
        inventory.put("Ramuan", 1);
        System.out.println("get(\"Koin\")                : " + inventory.get("Koin"));
        System.out.println("containsKey(\"Kunci\")       : " + inventory.containsKey("Kunci"));
        System.out.println("get(\"Kunci\")               : " + inventory.get("Kunci") + " (kunci tidak ada)");
        System.out.println("getOrDefault(\"Kunci\", 0)   : " + inventory.getOrDefault("Kunci", 0));

        inventory.put("Koin", 6); // kunci sudah ada: nilainya DIGANTI, bukan ditambah kunci kembar
        System.out.println("Setelah put(\"Koin\", 6)     : Koin = " + inventory.get("Koin"));

        inventory.merge("Koin", 1, Integer::sum);  // sudah ada: 6 + 1
        inventory.merge("Kunci", 1, Integer::sum); // belum ada: disimpan sebagai 1
        System.out.println("Setelah merge Koin, Kunci  : Koin = " + inventory.get("Koin")
                + ", Kunci = " + inventory.get("Kunci"));
        System.out.println("size                       : " + inventory.size());
    }

    // 4. HashMap tidak menjanjikan urutan apa pun
    private static void showMapOrder() {
        printTitle("4. Urutan isi HashMap");
        String[] names = {"Pedang", "Koin", "Ramuan", "Kunci", "Peta"};
        Map<String, Integer> items = new HashMap<>();
        for (String name : names) {
            items.put(name, 1);
        }
        System.out.println("Urutan memasukkan : " + String.join(", ", names));
        System.out.println("Urutan saat dibaca: " + String.join(", ", items.keySet()));
        System.out.println("=> Jangan bergantung pada urutan HashMap. HUD game menulis item satu per satu.");
    }

    // 5. Queue: FIFO (First In, First Out), seperti antrean loket
    private static void useQueue() {
        printTitle("5. Queue");
        Queue<String> queue = new ArrayDeque<>();
        queue.add("Ani");
        queue.add("Budi");
        queue.add("Citra");
        System.out.println("Antrean : " + queue);
        System.out.println("peek()  : " + queue.peek() + " (dilihat saja, masih di antrean)");
        while (!queue.isEmpty()) {
            System.out.println("poll()  : " + queue.poll() + ", sisa " + queue);
        }
        System.out.println("=> Yang masuk lebih dulu keluar lebih dulu. BFS di PathFinder memakai sifat ini.");
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }
}
