package com.nijatva.keyboard

/**
 * Roman → Devanagari, the way a person actually types Hindi on a phone.
 *
 * The scheme is a trimmed ITRANS: type *namaste* and you get नमस्ते, type *bharat* and you get
 * भरत. Capitals reach the letters Latin does not have — T ट, D ड, N ण, S ष, R ड़ — which is why
 * the Hinglish layout puts them on long press.
 *
 * Two rules make it feel like typing Hindi rather than transliterating a document: an *a* after
 * a consonant is the inherent vowel and disappears, and two consonants in a row get a virama
 * (नमस्ते, not नमसते). A nasal before a stop becomes anusvara — *hindi* is हिंदी, *chandra* is
 * चंद्र — and the other reading stays one tap away in the suggestion strip.
 *
 * One pass over the string, longest match wins across both tables. No dictionary, no network, no
 * per-language data files.
 */
internal object Transliterator {

    /** Roman vowel → {key, independent form, matra}. The matra of "a" is empty. */
    private val VOWELS = arrayOf(
        arrayOf("ai", "ऐ", "ै"),
        arrayOf("au", "औ", "ौ"),
        arrayOf("aa", "आ", "ा"),
        arrayOf("ee", "ई", "ी"),
        arrayOf("ii", "ई", "ी"),
        arrayOf("oo", "ऊ", "ू"),
        arrayOf("uu", "ऊ", "ू"),
        arrayOf("RRi", "ऋ", "ृ"),
        arrayOf("Ri", "ऋ", "ृ"),
        arrayOf("A", "आ", "ा"),
        arrayOf("I", "ई", "ी"),
        arrayOf("U", "ऊ", "ू"),
        arrayOf("a", "अ", ""),
        arrayOf("i", "इ", "ि"),
        arrayOf("u", "उ", "ु"),
        arrayOf("e", "ए", "े"),
        arrayOf("o", "ओ", "ो"),
    )

    /** Roman consonant → Devanagari letter. */
    private val CONSONANTS = arrayOf(
        arrayOf("chh", "छ"),
        arrayOf("C", "छ"),
        arrayOf("ksh", "क्ष"),
        arrayOf("jny", "ज्ञ"),
        arrayOf("shr", "श्र"),
        arrayOf("Rh", "ढ़"),
        arrayOf("Th", "ठ"),
        arrayOf("Dh", "ढ"),
        arrayOf("kh", "ख"),
        arrayOf("gh", "घ"),
        arrayOf("ch", "च"),
        arrayOf("jh", "झ"),
        arrayOf("th", "थ"),
        arrayOf("dh", "ध"),
        arrayOf("ph", "फ"),
        arrayOf("bh", "भ"),
        arrayOf("sh", "श"),
        arrayOf("Sh", "ष"),
        arrayOf("tr", "त्र"),
        arrayOf("ng", "ङ"),
        arrayOf("k", "क"),
        arrayOf("K", "ख़"),
        arrayOf("g", "ग"),
        arrayOf("G", "ग़"),
        arrayOf("c", "च"),
        arrayOf("j", "ज"),
        arrayOf("T", "ट"),
        arrayOf("D", "ड"),
        arrayOf("N", "ण"),
        arrayOf("t", "त"),
        arrayOf("d", "द"),
        arrayOf("n", "न"),
        arrayOf("p", "प"),
        arrayOf("b", "ब"),
        arrayOf("m", "म"),
        arrayOf("y", "य"),
        arrayOf("r", "र"),
        arrayOf("l", "ल"),
        arrayOf("L", "ळ"),
        arrayOf("v", "व"),
        arrayOf("w", "व"),
        arrayOf("S", "ष"),
        arrayOf("s", "स"),
        arrayOf("h", "ह"),
        arrayOf("q", "क़"),
        arrayOf("f", "फ़"),
        arrayOf("z", "ज़"),
        arrayOf("R", "ड़"),
        arrayOf("x", "क्स"),
    )

    /** Standalone signs. */
    private val SIGNS = arrayOf(
        arrayOf("M", "ं"),
        arrayOf("H", "ः"),
        arrayOf("~", "ँ"),
    )

    private const val MAX_KEY_LENGTH = 3

    /** The primary reading of a roman word. */
    fun convert(roman: String?): String = convert(roman, true)

    /**
     * Converts a roman word.
     *
     * @param assimilateNasals true to write a nasal before a stop as anusvara (हिंदी), false to
     *   keep the nasal letter (हिन्दि).
     */
    fun convert(roman: String?, assimilateNasals: Boolean): String {
        if (roman.isNullOrEmpty()) return ""

        val out = StringBuilder(roman.length + 4)
        var i = 0
        var afterConsonant = false

        while (i < roman.length) {
            var matched = false
            val max = minOf(MAX_KEY_LENGTH, roman.length - i)
            var length = max

            while (length >= 1 && !matched) {
                val slice = roman.substring(i, i + length)

                val consonant = lookup(CONSONANTS, slice)
                if (consonant != null) {
                    if (assimilateNasals &&
                        (consonant == "न" || consonant == "म") &&
                        nasalisesBefore(roman, i + length)
                    ) {
                        if (afterConsonant) out.append('्')
                        out.append('ं')
                        afterConsonant = false
                    } else {
                        if (afterConsonant) out.append('्')
                        out.append(consonant)
                        afterConsonant = true
                    }
                    i += length
                    matched = true
                    continue
                }

                val vowel = lookupRow(VOWELS, slice)
                if (vowel != null) {
                    out.append(if (afterConsonant) vowel[2] else vowel[1])
                    afterConsonant = false
                    i += length
                    matched = true
                    continue
                }

                val sign = lookup(SIGNS, slice)
                if (sign != null) {
                    out.append(sign)
                    afterConsonant = false
                    i += length
                    matched = true
                }
                length--
            }

            if (!matched) {
                out.append(roman[i])
                afterConsonant = false
                i++
            }
        }
        return out.toString()
    }

    /**
     * What the suggestion strip offers for a half-typed word: the normal reading, the long form
     * when the word ends in "a" (mera → मेरा), the anusvara form when it ends in a nasal
     * (main → मैं), and the roman word itself for anyone who wanted English after all.
     */
    fun candidates(roman: String?): Array<String> {
        if (roman.isNullOrEmpty()) return emptyArray()

        val list = mutableListOf<String>()
        add(list, convert(roman, true))

        if (roman.endsWith("a")) add(list, convert("$roman" + "a", true))
        if (roman.endsWith("n") || roman.endsWith("m")) {
            add(list, convert(roman.substring(0, roman.length - 1), true) + "ं")
        }
        if (list.size < 3) add(list, convert(roman, false))
        if (list.size < 3) add(list, roman)

        return list.toTypedArray()
    }

    private fun add(list: MutableList<String>, value: String) {
        if (list.size < 3 && value !in list) list.add(value)
    }

    /** True when the character at [index] is a stop a nasal would merge into. */
    private fun nasalisesBefore(roman: String, index: Int): Boolean {
        if (index >= roman.length) return false

        val rest = roman.substring(index)
        // Letters that keep their own shape after a nasal: y r l v h and the nasals.
        val keep = arrayOf("y", "r", "l", "v", "w", "h", "n", "m", "N", "M")
        if (keep.any { rest.startsWith(it) }) return false

        // Only a following consonant triggers the anusvara; a vowel does not.
        val max = minOf(MAX_KEY_LENGTH, rest.length)
        for (length in max downTo 1) {
            if (lookup(CONSONANTS, rest.substring(0, length)) != null) return true
        }
        return false
    }

    private fun lookup(table: Array<Array<String>>, key: String): String? {
        for (entry in table) if (entry[0] == key) return entry[1]
        return null
    }

    private fun lookupRow(table: Array<Array<String>>, key: String): Array<String>? {
        for (entry in table) if (entry[0] == key) return entry
        return null
    }
}
