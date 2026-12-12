package com.nijatva.keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Roman → Devanagari, the way a person actually types Hindi on a phone.
 *
 * <p>The scheme is a trimmed ITRANS: type <i>namaste</i> and you get नमस्ते, type
 * <i>bharat</i> and you get भरत. Capitals reach the letters Latin does not have —
 * T ट, D ड, N ण, S ष, R ड़ — which is why the Hinglish layout puts them on long
 * press.
 *
 * <p>Two rules make it feel like typing Hindi rather than transliterating a document:
 * an <i>a</i> after a consonant is the inherent vowel and disappears, and two
 * consonants in a row get a virama (नमस्ते, not नमसते). A nasal before a stop becomes
 * anusvara — <i>hindi</i> is हिंदी, <i>chandra</i> is चंद्र — and the other reading
 * stays one tap away in the suggestion strip.
 *
 * <p>One pass over the string, longest match wins across both tables. No dictionary,
 * no network, no per-language data files.
 */
final class Transliterator {

    /** Roman vowel → {independent form, matra}. The matra of "a" is empty. */
    private static final String[][] VOWELS = {
            {"ai", "ऐ", "ै"},
            {"au", "औ", "ौ"},
            {"aa", "आ", "ा"},
            {"ee", "ई", "ी"},
            {"ii", "ई", "ी"},
            {"oo", "ऊ", "ू"},
            {"uu", "ऊ", "ू"},
            {"RRi", "ऋ", "ृ"},
            {"Ri", "ऋ", "ृ"},
            {"A", "आ", "ा"},
            {"I", "ई", "ी"},
            {"U", "ऊ", "ू"},
            {"a", "अ", ""},
            {"i", "इ", "ि"},
            {"u", "उ", "ु"},
            {"e", "ए", "े"},
            {"o", "ओ", "ो"},
    };

    /** Roman consonant → Devanagari letter. */
    private static final String[][] CONSONANTS = {
            {"chh", "छ"},
            {"C", "छ"},
            {"ksh", "क्ष"},
            {"jny", "ज्ञ"},
            {"shr", "श्र"},
            {"Rh", "ढ़"},
            {"Th", "ठ"},
            {"Dh", "ढ"},
            {"kh", "ख"},
            {"gh", "घ"},
            {"ch", "च"},
            {"jh", "झ"},
            {"th", "थ"},
            {"dh", "ध"},
            {"ph", "फ"},
            {"bh", "भ"},
            {"sh", "श"},
            {"Sh", "ष"},
            {"tr", "त्र"},
            {"ng", "ङ"},
            {"k", "क"},
            {"K", "ख़"},
            {"g", "ग"},
            {"G", "ग़"},
            {"c", "च"},
            {"j", "ज"},
            {"T", "ट"},
            {"D", "ड"},
            {"N", "ण"},
            {"t", "त"},
            {"d", "द"},
            {"n", "न"},
            {"p", "प"},
            {"b", "ब"},
            {"m", "म"},
            {"y", "य"},
            {"r", "र"},
            {"l", "ल"},
            {"L", "ळ"},
            {"v", "व"},
            {"w", "व"},
            {"S", "ष"},
            {"s", "स"},
            {"h", "ह"},
            {"q", "क़"},
            {"f", "फ़"},
            {"z", "ज़"},
            {"R", "ड़"},
            {"x", "क्स"},
    };

    /** Standalone signs. */
    private static final String[][] SIGNS = {
            {"M", "ं"},
            {"H", "ः"},
            {"~", "ँ"},
    };

    private static final int MAX_KEY_LENGTH = 3;

    private Transliterator() {
    }

    /** The primary reading of a roman word. */
    static String convert(String roman) {
        return convert(roman, true);
    }

    /**
     * Converts a roman word.
     *
     * @param assimilateNasals true to write a nasal before a stop as anusvara
     *                         (हिंदी), false to keep the nasal letter (हिन्दि).
     */
    static String convert(String roman, boolean assimilateNasals) {
        if (roman == null || roman.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(roman.length() + 4);
        int i = 0;
        boolean afterConsonant = false;
        while (i < roman.length()) {
            boolean matched = false;
            int max = Math.min(MAX_KEY_LENGTH, roman.length() - i);
            for (int length = max; length >= 1 && !matched; length--) {
                String slice = roman.substring(i, i + length);

                String consonant = lookup(CONSONANTS, slice);
                if (consonant != null) {
                    if (assimilateNasals && (consonant.equals("न") || consonant.equals("म"))
                            && nasalisesBefore(roman, i + length)) {
                        if (afterConsonant) {
                            out.append('्');
                        }
                        out.append('ं');
                        afterConsonant = false;
                    } else {
                        if (afterConsonant) {
                            out.append('्');
                        }
                        out.append(consonant);
                        afterConsonant = true;
                    }
                    i += length;
                    matched = true;
                    continue;
                }

                String[] vowel = lookupRow(VOWELS, slice);
                if (vowel != null) {
                    out.append(afterConsonant ? vowel[2] : vowel[1]);
                    afterConsonant = false;
                    i += length;
                    matched = true;
                    continue;
                }

                String sign = lookup(SIGNS, slice);
                if (sign != null) {
                    out.append(sign);
                    afterConsonant = false;
                    i += length;
                    matched = true;
                }
            }
            if (!matched) {
                out.append(roman.charAt(i));
                afterConsonant = false;
                i++;
            }
        }
        return out.toString();
    }

    /**
     * What the suggestion strip offers for a half-typed word: the normal reading, the
     * long form when the word ends in "a" (mera → मेरा), the anusvara form when it
     * ends in a nasal (main → मैं), and the roman word itself for anyone who wanted
     * English after all.
     */
    static String[] candidates(String roman) {
        if (roman == null || roman.isEmpty()) {
            return new String[0];
        }
        List<String> list = new ArrayList<>(4);
        list.add(convert(roman, true));

        if (roman.endsWith("a")) {
            add(list, convert(roman + "a", true));
        }
        if (roman.endsWith("n") || roman.endsWith("m")) {
            add(list, convert(roman.substring(0, roman.length() - 1), true) + "ं");
        }
        String literal = convert(roman, false);
        if (list.size() < 3) {
            add(list, literal);
        }
        if (list.size() < 3) {
            add(list, roman);
        }
        return list.toArray(new String[0]);
    }

    private static void add(List<String> list, String value) {
        if (list.size() < 3 && !list.contains(value)) {
            list.add(value);
        }
    }

    /** True when the character at {@code index} is a stop a nasal would merge into. */
    private static boolean nasalisesBefore(String roman, int index) {
        if (index >= roman.length()) {
            return false;
        }
        String rest = roman.substring(index);
        // Letters that keep their own shape after a nasal: y r l v h and the nasals.
        String[] keep = {"y", "r", "l", "v", "w", "h", "n", "m", "N", "M"};
        for (String k : keep) {
            if (rest.startsWith(k)) {
                return false;
            }
        }
        // Only a following consonant triggers the anusvara; a vowel does not.
        int max = Math.min(MAX_KEY_LENGTH, rest.length());
        for (int length = max; length >= 1; length--) {
            if (lookup(CONSONANTS, rest.substring(0, length)) != null) {
                return true;
            }
        }
        return false;
    }

    private static String lookup(String[][] table, String key) {
        for (String[] entry : table) {
            if (entry[0].equals(key)) {
                return entry[1];
            }
        }
        return null;
    }

    private static String[] lookupRow(String[][] table, String key) {
        for (String[] entry : table) {
            if (entry[0].equals(key)) {
                return entry;
            }
        }
        return null;
    }
}
