package game;

import java.util.Random;

// ToneMaker: mengubah data nada di Sound menjadi suara digital.
//
// Suara adalah getaran udara. Komputer menyimpannya sebagai deretan angka: posisi membran speaker yang
// dicatat 44100 kali per detik. Satu catatan disebut SAMPLE. Jadi membuat suara = menghitung deretan angka
public class ToneMaker {

    static final int SAMPLE_RATE = 44100; // jumlah sample per detik, sama dengan CD musik
    private static final int BYTES_PER_SAMPLE = 2;
    private static final double FADE_IN = 180; // sample. Tanpa ini, awal nada terdengar "klik"

    private ToneMaker() {
    }

    public static byte[] create(Sound sound) {
        int total = 0;
        for (int[] note : sound.getNotes()) {
            total += countSamples(note);
        }

        byte[] data = new byte[total * BYTES_PER_SAMPLE];
        Random random = new Random();
        int index = 0;
        double phase = 0; // posisi di dalam satu gelombang: 0 = awal, mendekati 1 = akhir
        double noise = 0; // angka acak terakhir, untuk Wave.NOISE
        for (int[] note : sound.getNotes()) {
            int count = countSamples(note);
            for (int i = 0; i < count; i++) {
                double progress = (double) i / count; // 0 di awal nada, mendekati 1 di akhirnya
                double frequency = note[0] + (note[1] - note[0]) * progress;
                phase += frequency / SAMPLE_RATE;
                if (phase >= 1) { // satu gelombang selesai, mulai gelombang berikutnya
                    phase--;
                    noise = random.nextDouble() * 2 - 1;
                }

                // Setiap nada muncul cepat, lalu memudar sampai hening, seperti senar yang dipetik
                double loudness = sound.getVolume() * Math.min(1, i / FADE_IN) * (1 - progress);
                if (frequency == 0) {
                    loudness = 0; // frekuensi 0 dipakai sebagai jeda
                }
                int sample = (int) (getHeight(sound.getWave(), phase, noise) * loudness * Short.MAX_VALUE);

                // Satu sample = 16 bit, sedangkan satu byte = 8 bit. Karena itu disimpan dalam dua potong:
                // 8 bit bawah dulu, lalu 8 bit atas. ">> 8" menggeser bit ke kanan sebanyak 8 tempat
                data[index] = (byte) sample;
                data[index + 1] = (byte) (sample >> 8);
                index += BYTES_PER_SAMPLE;
            }
        }
        return data;
    }

    private static int countSamples(int[] note) {
        return SAMPLE_RATE * note[2] / 1000; // note[2] dalam milidetik
    }

    // Tinggi gelombang antara -1 dan 1 pada posisi phase
    private static double getHeight(Wave wave, double phase, double noise) {
        return switch (wave) {
            case SINE -> Math.sin(2 * Math.PI * phase);
            case TRIANGLE -> 1 - 4 * Math.abs(phase - 0.5); // naik lurus, lalu turun lurus
            case SQUARE -> Math.signum(phase - 0.5);        // hanya dua nilai: -1 atau 1
            case NOISE -> noise;
        };
    }
}
