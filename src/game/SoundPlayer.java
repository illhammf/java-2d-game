package game;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;

// SoundPlayer: memutar efek suara. Semua anggotanya STATIC, karena speaker komputer hanya satu
// dan dipakai bersama oleh semua object.
//
// Mengapa butuh THREAD sendiri? Memutar ulang suara bisa menahan program puluhan milidetik, padahal satu frame
// hanya 16 milidetik. Jika dikerjakan game loop, permainan tersendat setiap kali koin diambil.
// Karena itu play hanya menaruh permintaan di antrean, dan thread ini yang memutarnya
public class SoundPlayer {

    // 16 bit, 1 kanal (mono), angkanya bisa negatif (signed), byte bawah lebih dulu (bukan big endian)
    private static final AudioFormat FORMAT = new AudioFormat(ToneMaker.SAMPLE_RATE, 16, 1, true, false);

    // BLOCKINGQUEUE: antrean (Tahap 10) yang aman dipakai beberapa thread. take() menunggu sampai ada isinya
    private static final BlockingQueue<Sound> QUEUE = new LinkedBlockingQueue<>();

    private static volatile boolean started;        // false = play tidak melakukan apa-apa, misalnya saat pengujian
    private static volatile boolean enabled = true; // tombol M dan tombol Suara di menu

    private SoundPlayer() {
    }

    // Dipanggil sekali oleh Main
    public static void start() {
        Thread thread = new Thread(() -> run());
        thread.setDaemon(true); // DAEMON: thread pembantu yang tidak menahan program saat jendela ditutup
        started = true;
        thread.start();
    }

    public static void play(Sound sound) {
        if (started && enabled) {
            QUEUE.add(sound);
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
        play(Sound.CLICK); // terdengar hanya jika suara baru saja dinyalakan
    }

    private static void run() {
        try {
            Map<Sound, Clip> clips = openClips();
            while (true) {
                Clip clip = clips.get(QUEUE.take());
                clip.stop();              // jika suara yang sama masih berbunyi, diulang dari awal
                clip.setFramePosition(0);
                clip.start();             // langsung kembali, suaranya berjalan di latar belakang
            }
        } catch (LineUnavailableException | IllegalArgumentException e) {
            // Komputer tanpa speaker tetap bisa bermain. Kegagalannya cukup dicatat (Tahap 09)
            started = false;
            System.err.println("Suara tidak bisa dipakai: " + e.getMessage());
        } catch (InterruptedException e) {
            started = false; // diminta berhenti
        }
    }

    // CLIP = suara pendek yang seluruh isinya sudah dimuat ke memori, jadi siap diputar kapan saja.
    // Semuanya disiapkan di awal, supaya permintaan pertama tidak terlambat
    private static Map<Sound, Clip> openClips() throws LineUnavailableException {
        Map<Sound, Clip> clips = new EnumMap<>(Sound.class);
        for (Sound sound : Sound.values()) {
            byte[] data = ToneMaker.create(sound);
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            clips.put(sound, clip);
        }
        return clips;
    }
}
