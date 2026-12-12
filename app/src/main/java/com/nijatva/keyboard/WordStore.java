package com.nijatva.keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The words this keyboard has seen you type.
 *
 * <p>AOSP keyboards keep a personal dictionary and grow it as you type; that is the
 * cheapest way to make suggestions useful without shipping megabytes of language data.
 * This is the same idea, capped hard: the 400 most-used words, stored in the app's own
 * preferences, never sent anywhere, and switched off entirely by the "Learn words"
 * setting.
 *
 * <p>Suggestions are plain prefix matches ordered by how often the word was used. No
 * stemming, no spell correction — that needs a real dictionary, and a wrong correction
 * is worse than none.
 */
final class WordStore {

    private static final String FILE = "nijatva_keyboard_words";
    private static final int MAX_WORDS = 400;
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 24;

    /** Enough to make the strip useful on the first day, before anything is learned. */
    private static final String[] SEED = {
            "the", "and", "for", "you", "that", "with", "have", "this", "not", "are",
            "but", "from", "they", "will", "what", "when", "your", "can", "all", "been",
            "there", "their", "about", "would", "make", "just", "like", "time", "know",
            "take", "people", "into", "year", "good", "some", "could", "them", "see",
            "other", "than", "then", "now", "look", "only", "come", "over", "think",
            "also", "back", "after", "use", "two", "how", "our", "work", "first", "well",
            "way", "even", "new", "want", "because", "any", "these", "give", "day", "most",
            "thanks", "please", "hello", "sorry", "yes", "message", "phone", "today",
            "tomorrow", "morning", "evening", "night", "home", "office", "friend",
            "family", "money", "water", "food", "school", "college", "india", "delhi",
            "mumbai", "bengaluru", "namaste", "dhanyavaad", "bharat", "hindi", "keyboard",
    };

    private final SharedPreferences sp;

    WordStore(Context context) {
        sp = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Remembers a finished word. Ignores anything that is not a plain word. */
    void record(String word) {
        if (word == null) {
            return;
        }
        String clean = word.trim();
        if (clean.length() < MIN_LENGTH || clean.length() > MAX_LENGTH) {
            return;
        }
        for (int i = 0; i < clean.length(); i++) {
            if (!Character.isLetter(clean.charAt(i))) {
                return;
            }
        }
        String key = clean.toLowerCase();
        int count = sp.getInt(key, 0);
        if (count == 0 && sp.getAll().size() >= MAX_WORDS) {
            prune();
        }
        sp.edit().putInt(key, Math.min(count + 1, 99)).apply();
    }

    /** Words that start with {@code prefix}, most used first. */
    List<String> suggest(String prefix, int limit) {
        List<String> out = new ArrayList<>(limit);
        if (prefix == null || prefix.isEmpty()) {
            return out;
        }
        String needle = prefix.toLowerCase();
        List<String> learned = new ArrayList<>();
        Map<String, ?> all = sp.getAll();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String word = entry.getKey();
            if (word.startsWith(needle) && !word.equals(needle)) {
                learned.add(word);
            }
        }
        final Map<String, ?> counts = all;
        Collections.sort(learned, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                int ca = count(counts, a);
                int cb = count(counts, b);
                if (ca != cb) {
                    return cb - ca;
                }
                return a.compareTo(b);
            }
        });
        for (String word : learned) {
            if (out.size() >= limit) {
                break;
            }
            if (!out.contains(word)) {
                out.add(word);
            }
        }
        if (out.size() < limit) {
            for (String word : SEED) {
                if (out.size() >= limit) {
                    break;
                }
                if (word.startsWith(needle) && !word.equals(needle) && !out.contains(word)) {
                    out.add(word);
                }
            }
        }
        return out;
    }

    private static int count(Map<String, ?> counts, String word) {
        Object value = counts.get(word);
        return value instanceof Integer ? (Integer) value : 0;
    }

    /** Keeps the 200 most-used words when the store is full. */
    private void prune() {
        Map<String, ?> all = sp.getAll();
        List<String> words = new ArrayList<>(all.keySet());
        Collections.sort(words, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return count(all, b) - count(all, a);
            }
        });
        SharedPreferences.Editor editor = sp.edit();
        for (int i = 200; i < words.size(); i++) {
            editor.remove(words.get(i));
        }
        editor.apply();
    }

    void clear() {
        sp.edit().clear().apply();
    }

    int size() {
        return sp.getAll().size();
    }
}
