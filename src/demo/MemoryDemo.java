package demo; // package terpisah dari game, supaya demo ini bisa dijalankan sendiri

import game.Player; // memakai class Player yang sama dengan di game

// MemoryDemo mencetak bukti cara Java menyimpan data di memori.
//
// STACK = tempat variabel lokal. Setiap pemanggilan method punya bagiannya sendiri,
//         dan bagian itu hilang saat method selesai.
// HEAP  = tempat semua object yang dibuat dengan "new".
// Variabel object tidak berisi object, melainkan REFERENCE: alamat menuju object di heap.
public class MemoryDemo {

    public static void main(String[] args) {
        copyPrimitive();
        copyReference();
        compareString();
        compareObject();
        showNull();
        passToMethod();
    }

    // 1. Primitif: yang disalin adalah NILAINYA
    private static void copyPrimitive() {
        printTitle("1. Salinan primitif");
        int a = 10;
        int b = a;  // b mendapat salinan angka 10
        b = 99;     // hanya b yang berubah

        System.out.println("int a = 10;  int b = a;  b = 99;");
        System.out.println("a = " + a);
        System.out.println("b = " + b);
        System.out.println("=> a tidak ikut berubah, karena a dan b menyimpan nilai masing-masing.");
    }

    // 2. Reference: yang disalin adalah ALAMATNYA, object-nya tetap satu (ALIASING)
    private static void copyReference() {
        printTitle("2. Salinan reference (aliasing)");
        Player p1 = new Player("Ani", 0, 0, 48); // satu "new" = satu object di heap
        Player p2 = p1;                          // tidak ada "new", jadi tidak ada object baru
        p2.setEnergy(20);                        // diubah lewat p2

        System.out.println("Player p1 = new Player(...);  Player p2 = p1;  p2.setEnergy(20);");
        System.out.println("energi lewat p1 = " + p1.getEnergy());
        System.out.println("energi lewat p2 = " + p2.getEnergy());
        System.out.println("p1 == p2 : " + (p1 == p2));
        System.out.println("=> p1 ikut berubah, karena p1 dan p2 menunjuk ke object yang sama.");
    }

    // 3. String: == membandingkan ALAMAT, equals membandingkan ISI
    private static void compareString() {
        printTitle("3. == dan equals pada String");
        String s1 = "koin";
        String s2 = "koin";             // teks yang sama persis dipakai bersama oleh Java
        String s3 = new String("koin"); // "new" memaksa Java membuat object baru

        System.out.println("s1 = \"koin\";  s2 = \"koin\";  s3 = new String(\"koin\");");
        System.out.println("s1 == s2      : " + (s1 == s2));
        System.out.println("s1 == s3      : " + (s1 == s3));
        System.out.println("s1.equals(s3) : " + s1.equals(s3));
        System.out.println("=> Isi s1 dan s3 sama, tetapi object-nya berbeda.");
        System.out.println("   Untuk membandingkan isi String, selalu pakai equals.");
    }

    // 4. Object buatan sendiri: equals bawaan juga hanya membandingkan alamat
    private static void compareObject() {
        printTitle("4. == dan equals pada object Player");
        Player p1 = new Player("Ani", 0, 0, 48);
        Player p2 = new Player("Ani", 0, 0, 48); // data sama, tetapi object kedua

        System.out.println("p1 dan p2 dibuat dengan dua \"new\" dan data yang sama.");
        System.out.println("p1 == p2      : " + (p1 == p2));
        System.out.println("p1.equals(p2) : " + p1.equals(p2));
        System.out.println("=> equals pada String sudah dibuat untuk membandingkan isi.");
        System.out.println("   Class Player belum, sehingga hasilnya sama dengan ==.");
    }

    // 5. null: variabel yang tidak menunjuk ke object mana pun
    private static void showNull() {
        printTitle("5. null");
        Player p1 = new Player("Ani", 0, 0, 48);
        Player p2 = p1;

        p1 = null; // yang dikosongkan adalah variabel p1, bukan object-nya
        System.out.println("Player p2 = p1;  p1 = null;");
        System.out.println("p1 == null       : " + (p1 == null));
        System.out.println("nama lewat p2    : " + p2.getName());
        System.out.println("=> Object masih hidup, karena p2 masih menunjuk ke sana.");

        p2 = null; // tidak ada lagi yang menunjuk ke object
        System.out.println("p2 = null;");
        System.out.println("p2 == null       : " + (p2 == null));
        System.out.println("=> Sekarang object menjadi kandidat garbage collector.");
        System.out.println("   Kapan tepatnya dibersihkan, Java yang menentukan.");

        // Memanggil p2.getName() di sini menghentikan program dengan NullPointerException,
        // karena itu null harus diperiksa sebelum variabel dipakai
        if (p2 != null) {
            System.out.println(p2.getName());
        } else {
            System.out.println("p2 kosong, jadi getName() tidak dipanggil.");
        }
    }

    // 6. Java selalu mengirim SALINAN isi variabel ke method (PASS BY VALUE).
    //    Untuk object, yang disalin adalah reference-nya
    private static void passToMethod() {
        printTitle("6. Mengirim data ke method");
        int number = 10;
        changeNumber(number);
        System.out.println("setelah changeNumber(number)  : number = " + number);

        Player player = new Player("Ani", 0, 0, 48); // energi awal 50.0
        changeEnergy(player);
        System.out.println("setelah changeEnergy(player)  : energi = " + player.getEnergy());

        replacePlayer(player);
        System.out.println("setelah replacePlayer(player) : nama   = " + player.getName());
        System.out.println("=> Method bisa mengubah ISI object lewat salinan reference,");
        System.out.println("   tetapi tidak bisa mengganti variabel milik pemanggil.");
    }

    private static void changeNumber(int n) {
        n = 99; // hanya mengubah salinan di stack milik method ini
    }

    private static void changeEnergy(Player p) {
        p.setEnergy(100); // p menunjuk object yang sama dengan variabel player di pemanggil
    }

    private static void replacePlayer(Player p) {
        p = new Player("Budi", 0, 0, 48); // hanya p yang pindah menunjuk object baru
    }

    private static void printTitle(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }
}
