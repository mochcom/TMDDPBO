/***************************************************
 * Filename   : WordBank.java
 * Programmer : Moch Fadillah Pratama
 * Date       : 2026-12-17
 * Deskripsi  : Package util penyedia bank kata target tanpa spasi untuk
 *              mekanik ketikan A-Z dengan eskalasi panjang kata per gelombang
 *              (Wave 1: 1 huruf -> Wave 2: 3-4 huruf -> Wave 3+: 5-8 huruf).
 ***************************************************/

package util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Generator kata target tanpa spasi (huruf kecil a-z) yang menyesuaikan panjang
 * kata berdasarkan gelombang (wave) permainan dan selalu memprioritaskan huruf awal
 * yang unik agar pemain tidak bingung saat mengunci target.
 */
public final class WordBank {

    // Wave 1: 1 huruf tunggal (adaptasi cepat di awal permainan)
    private static final String[] WAVE1_SINGLE = {
            "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m",
            "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"
    };

    // Wave 1 akhir / transisi: kata sangat pendek 2-3 huruf
    private static final String[] WAVE1_TINY = {
            "air", "api", "abu", "bor", "gas", "las", "oli", "uap",
            "eko", "bio", "rim", "pak", "ban", "cat", "rel", "zat"
    };

    // Wave 2: kata pendek 4 huruf
    private static final String[] WAVE2_SHORT = {
            "bara", "asap", "besi", "kayu", "daun", "akar", "baja", "paku",
            "awan", "arus", "bumi", "flora", "bibit", "duri", "kota", "liar",
            "maju", "nyala", "padu", "ranting", "sejuk", "tunas", "uapan", "zona"
    };

    // Wave 3: kata menengah 5-6 huruf (termasuk contoh "kapan" dari konsep.md)
    private static final String[] WAVE3_MEDIUM = {
            "kapan", "hutan", "robot", "padam", "siram", "hijau", "badai", "petir",
            "embun", "logam", "bakar", "tanah", "mesin", "segar", "hujan", "pohon",
            "cahaya", "gledeg", "mendung", "rimbun", "tumbuh", "korslet", "energi",
            "solarp", "biopunk", "karat", "asapan", "rantai", "benih", "lestari"
    };

    // Wave 4+ & persiapan Boss: kata panjang 6-9 huruf
    private static final String[] WAVE4_LONG = {
            "penyamar", "ledakan", "ekosistem", "pelindung", "matahari", "oksigen",
            "pertahanan", "korsleting", "baterai", "dinamo", "tumbuhan", "penghijau",
            "kesejukan", "serangan", "kelestarian", "berkembang", "pemadam", "listrik",
            "teknologi", "harmoni", "konservasi", "perisai", "pengendali", "reboisasi"
    };

    private static final Random RANDOM = new Random();

    /**
     * Konstruktor private agar kelas utilitas tidak diinstansiasi.
     */
    private WordBank() {
        // Sengaja dikosongkan
    }

    /**
     * Memilih kata target baru sesuai tingkat kesulitan gelombang (waveNumber) dengan
     * memprioritaskan kata yang belum terpakai dan huruf awalnya unik di arena.
     *
     * @param activeWords        himpunan kata yang sedang aktif di layar
     * @param activeInitialChars himpunan huruf awal yang sedang aktif di layar
     * @param waveNumber         nomor gelombang saat ini (1, 2, 3, 4, ...)
     * @param spawnedInWave      urutan kemunculan target pada wave tersebut
     * @return kata target huruf kecil tanpa spasi
     */
    public static String pickUniqueWordForWave(
            Set<String> activeWords,
            Set<Character> activeInitialChars,
            int waveNumber,
            int spawnedInWave
    ) {
        String[] primaryPool;
        String[] secondaryPool;

        if (waveNumber <= 1) {
            // Wave 1: 5 target pertama murni 1 huruf, sisanya campuran 1 huruf & 3 huruf
            if (spawnedInWave < 5 || spawnedInWave % 2 == 0) {
                primaryPool = WAVE1_SINGLE;
                secondaryPool = WAVE1_TINY;
            } else {
                primaryPool = WAVE1_TINY;
                secondaryPool = WAVE1_SINGLE;
            }
        } else if (waveNumber == 2) {
            primaryPool = WAVE2_SHORT;
            secondaryPool = WAVE1_TINY;
        } else if (waveNumber == 3) {
            primaryPool = WAVE3_MEDIUM;
            secondaryPool = WAVE2_SHORT;
        } else {
            primaryPool = WAVE4_LONG;
            secondaryPool = WAVE3_MEDIUM;
        }

        // 1. Prioritas tertinggi: pool utama dengan huruf awal unik
        String chosen = pickFromPool(primaryPool, activeWords, activeInitialChars, true);
        if (chosen != null) {
            return chosen;
        }

        // 2. Pool cadangan dengan huruf awal unik
        chosen = pickFromPool(secondaryPool, activeWords, activeInitialChars, true);
        if (chosen != null) {
            return chosen;
        }

        // 3. Jika hampir semua huruf awal terpakai, cukup hindari kata duplikat
        chosen = pickFromPool(primaryPool, activeWords, activeInitialChars, false);
        if (chosen != null) {
            return chosen;
        }
        chosen = pickFromPool(WAVE3_MEDIUM, activeWords, activeInitialChars, false);
        if (chosen != null) {
            return chosen;
        }

        return WAVE1_SINGLE[RANDOM.nextInt(WAVE1_SINGLE.length)];
    }

    /**
     * Metode kompatibilitas lama untuk memilih kata 1 huruf atau pendek.
     *
     * @param activeWords        kata aktif
     * @param activeInitialChars huruf awal aktif
     * @param preferSingleLetter true jika memprioritaskan 1 huruf
     * @return kata target terpilih
     */
    public static String pickUniqueWord(
            Set<String> activeWords,
            Set<Character> activeInitialChars,
            boolean preferSingleLetter
    ) {
        return pickUniqueWordForWave(activeWords, activeInitialChars, preferSingleLetter ? 1 : 2, 0);
    }

    /**
     * Mengambil satu kata acak dari pool tertentu sesuai syarat keunikan.
     */
    private static String pickFromPool(
            String[] pool,
            Set<String> activeWords,
            Set<Character> activeInitialChars,
            boolean requireUniqueFirst
    ) {
        List<String> candidates = new ArrayList<>();
        for (String word : pool) {
            if (activeWords.contains(word)) {
                continue;
            }
            if (requireUniqueFirst && activeInitialChars.contains(word.charAt(0))) {
                continue;
            }
            candidates.add(word);
        }

        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(RANDOM.nextInt(candidates.size()));
    }
}
