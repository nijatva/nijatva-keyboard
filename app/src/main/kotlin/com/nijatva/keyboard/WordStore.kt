package com.nijatva.keyboard

import android.content.Context
import android.content.SharedPreferences

/**
 * The words this keyboard has seen you type.
 *
 * AOSP keyboards keep a personal dictionary and grow it as you type; that is the cheapest way to
 * make suggestions useful without shipping megabytes of language data. This is the same idea,
 * capped hard: the 400 most-used words, stored in the app's own preferences, never sent anywhere,
 * and switched off entirely by the "Learn words" setting.
 *
 * Suggestions are plain prefix matches ordered by how often the word was used. No stemming, no
 * spell correction — that needs a real dictionary, and a wrong correction is worse than none.
 */
internal class WordStore(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Remembers a finished word. Ignores anything that is not a plain word. */
    fun record(word: String?) {
        val clean = word?.trim() ?: return
        if (clean.length < MIN_LENGTH || clean.length > MAX_LENGTH) return
        if (clean.any { !it.isLetter() }) return

        val key = clean.lowercase()
        val count = sp.getInt(key, 0)
        if (count == 0 && sp.all.size >= MAX_WORDS) prune()
        sp.edit().putInt(key, (count + 1).coerceAtMost(99)).apply()
    }

    /** Words that start with [prefix], most used first. */
    fun suggest(prefix: String?, limit: Int): List<String> {
        if (prefix.isNullOrEmpty()) return emptyList()

        val needle = prefix.lowercase()
        val all = sp.all
        val learned = all.keys.filter { it.startsWith(needle) && it != needle }

        val out = learned
            .sortedWith(compareByDescending<String> { count(all, it) }.thenBy { it })
            .toMutableList()

        if (out.size < limit) {
            for (word in SEED) {
                if (out.size >= limit) break
                if (word.startsWith(needle) && word != needle && word !in out) out.add(word)
            }
        }
        return out.take(limit)
    }

    /** Keeps the 200 most-used words when the store is full. */
    private fun prune() {
        val all = sp.all
        val words = all.keys.sortedByDescending { count(all, it) }
        val editor = sp.edit()
        for (i in 200 until words.size) editor.remove(words[i])
        editor.apply()
    }

    fun clear() = sp.edit().clear().apply()

    fun size(): Int = sp.all.size

    private fun count(counts: Map<String, *>, word: String): Int =
        counts[word] as? Int ?: 0

    companion object {
        private const val FILE = "nijatva_keyboard_words"
        private const val MAX_WORDS = 400
        private const val MIN_LENGTH = 3
        private const val MAX_LENGTH = 24

        /** Enough to make the strip useful on the first day, before anything is learned. */
        private val SEED = arrayOf(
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
        )
    }
}
