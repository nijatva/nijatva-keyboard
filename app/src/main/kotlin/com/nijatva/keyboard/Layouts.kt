package com.nijatva.keyboard

/**
 * Every keyboard the app ships, as plain data.
 *
 * A layout is a list of rows of [Key]s, and [KeyboardView] draws whatever it is given. Four input
 * styles, one engine:
 *
 *  - **English** — QWERTY, commits Latin text, suggests from learned words.
 *  - **Hinglish** — QWERTY labels, Devanagari output, converted live as you type. Long-press the
 *    key for the spelling variants (t → T for ट, etc.).
 *  - **हिन्दी** — a direct Devanagari keyboard; the vowel keys carry their matras on long press.
 *  - **Emoji** — five pages of them, reachable from every letter layout.
 */
internal object Layouts {

    const val MODE_ENGLISH = 0
    const val MODE_HINGLISH = 1
    const val MODE_HINDI = 2

    val MODE_NAMES = arrayOf("English", "Hinglish", "हिन्दी")

    private val QWERTY_1 = arrayOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    private val QWERTY_2 = arrayOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    private val QWERTY_3 = arrayOf("z", "x", "c", "v", "b", "n", "m")

    private val DIGITS = arrayOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    private val DIGIT_SYMBOLS = arrayOf("!", "@", "#", "$", "%", "&", "*", "(", ")", "\"")

    private val HINDI_DIGITS = arrayOf("१", "२", "३", "४", "५", "६", "७", "८", "९", "०")

    private const val EMOJI_COLUMNS = 8
    private const val EMOJI_ROWS = 5
    private const val EMOJI_PER_PAGE = EMOJI_COLUMNS * EMOJI_ROWS

    /** Five pages, forty each. Faces, hands and hearts, then everything else. */
    private val EMOJI = arrayOf(
"😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂"
            "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩"
            "😘", "😗", "😋", "😛", "😜", "🤪", "😝", "🤗"
            "🤭", "🤫", "🤔", "🤨", "😐", "😑", "😶", "😏"
            "😒", "🙄", "😬", "😌", "😔", "😪", "😴", "🤤"

            "😷", "🤒", "🤕", "🤢", "🤮", "🥵", "🥶", "😵"
            "🤯", "🤠", "🥳", "😎", "🤓", "🧐", "😕", "😟"
            "🙁", "😮", "😯", "😲", "😳", "🥺", "😦", "😧"
            "😨", "😰", "😥", "😢", "😭", "😱", "😖", "😣"
            "😞", "😓", "😩", "😫", "🥱", "😤", "😡", "😠"

            "👍", "👎", "👌", "✌️", "🤞", "🤟", "🤘", "🤙"
            "👈", "👉", "👆", "👇", "☝️", "✋", "🤚", "🖐️"
            "🖖", "👋", "🤝", "🙏", "💪", "🦾", "❤️", "🧡"
            "💛", "💚", "💙", "💜", "🖤", "🤍", "💔", "❣️"
            "💕", "💞", "💓", "💗", "💖", "💘", "💝", "🎉"

            "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼"
            "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔"
            "🐧", "🐦", "🦆", "🦅", "🦉", "🐴", "🦄", "🐝"
            "🦋", "🐌", "🐢", "🐍", "🐙", "🦀", "🐟", "🐬"
            "🐳", "🦈", "🐘", "🦒", "🦓", "🌵", "🌳", "🌻"

            "🍎", "🍌", "🍇", "🍓", "🍉", "🍊", "🍋", "🍍"
            "🥭", "🍑", "🍒", "🍕", "🍔", "🍟", "🌭", "🍿"
            "🍩", "🍪", "🎂", "🍰", "☕", "🍵", "🍺", "🥤"
            "🍚", "🍛", "🍜", "🥘", "🍲", "🥗", "🚗", "🚕"
            "🚌", "🚲", "✈️", "🚀", "🏠", "🏢", "🏫", "⭐"
    )

    // ---------------------------------------------------------------- English

    fun english(shifted: Boolean, numberRow: Boolean, enterLabel: String): KeyboardDef {
        val rows = mutableListOf<KeyboardDef.Row>()
        if (numberRow) rows.add(digitRow(DIGITS, DIGIT_SYMBOLS))
        rows.add(letterRow(QWERTY_1, shifted, false))
        rows.add(letterRow(QWERTY_2, shifted, false))
        rows.add(thirdRow(shifted, false))
        rows.add(bottomRow(false, enterLabel))
        return KeyboardDef(false, true, false, *rows.toTypedArray())
    }

    // --------------------------------------------------------------- Hinglish

    fun hinglish(shifted: Boolean, numberRow: Boolean, enterLabel: String): KeyboardDef {
        val rows = mutableListOf<KeyboardDef.Row>()
        if (numberRow) rows.add(digitRow(DIGITS, DIGIT_SYMBOLS))
        rows.add(letterRow(QWERTY_1, shifted, true))
        rows.add(letterRow(QWERTY_2, shifted, true))
        rows.add(thirdRow(shifted, true))
        rows.add(bottomRow(true, enterLabel))
        return KeyboardDef(true, true, false, *rows.toTypedArray())
    }

    // ----------------------------------------------------------------- हिन्दी

    fun hindi(numberRow: Boolean, enterLabel: String): KeyboardDef {
        val rows = mutableListOf<KeyboardDef.Row>()
        if (numberRow) rows.add(digitRow(HINDI_DIGITS, null))

        rows.add(
            KeyboardDef.Row(
                Key.ch("अ", "अ", arrayOf("ा")),
                Key.ch("आ", "आ", arrayOf("ा")),
                Key.ch("इ", "इ", arrayOf("ि")),
                Key.ch("ई", "ई", arrayOf("ी")),
                Key.ch("उ", "उ", arrayOf("ु")),
                Key.ch("ऊ", "ऊ", arrayOf("ू")),
                Key.ch("ए", "ए", arrayOf("े")),
                Key.ch("ऐ", "ऐ", arrayOf("ै")),
                Key.ch("ओ", "ओ", arrayOf("ो")),
                Key.ch("औ", "औ", arrayOf("ौ")),
            )
        )
        rows.add(
            KeyboardDef.Row(
                Key.ch("क", "क", arrayOf("क़", "क्ष")),
                Key.ch("ख", "ख", arrayOf("ख़")),
                Key.ch("ग", "ग", arrayOf("ग़")),
                Key.ch("घ", "घ"),
                Key.ch("च", "च"),
                Key.ch("छ", "छ"),
                Key.ch("ज", "ज", arrayOf("ज़", "ज्ञ")),
                Key.ch("झ", "झ"),
                Key.ch("ट", "ट"),
                Key.ch("ठ", "ठ"),
            )
        )
        rows.add(
            KeyboardDef.Row(
                Key.ch("ड", "ड", arrayOf("ड़")),
                Key.ch("ढ", "ढ", arrayOf("ढ़")),
                Key.ch("ण", "ण"),
                Key.ch("त", "त", arrayOf("त्र")),
                Key.ch("थ", "थ"),
                Key.ch("द", "द"),
                Key.ch("ध", "ध"),
                Key.ch("न", "न", arrayOf("ङ", "ञ")),
                Key.ch("प", "प"),
                Key.ch("फ", "फ", arrayOf("फ़")),
            )
        )
        rows.add(
            KeyboardDef.Row(
                Key.ch("्", "्", arrayOf("ं", "ः", "ँ")),
                Key.ch("ब", "ब"),
                Key.ch("भ", "भ"),
                Key.ch("म", "म"),
                Key.ch("य", "य"),
                Key.ch("र", "र"),
                Key.ch("ल", "ल", arrayOf("ळ")),
                Key.ch("व", "व"),
                Key.ch("श", "श", arrayOf("श्र")),
                Key.ch("ष", "ष"),
                Key.ch("स", "स"),
            )
        )
        rows.add(
            KeyboardDef.Row(
                Key.action(Key.SYMBOLS, "?123", 1.4f),
                Key.action(Key.LANGUAGE, "A"),
                Key.ch(",", ","),
                Key.action(Key.SPACE, "space", 3.2f),
                Key.ch("।", "।", arrayOf(".")),
                Key.action(Key.EMOJI, "☺"),
                Key.action(Key.ENTER, enterLabel, 1.4f),
            )
        )
        return KeyboardDef(false, false, false, *rows.toTypedArray())
    }

    // --------------------------------------------------------------- Symbols

    fun symbols(page: Int, enterLabel: String): KeyboardDef {
        val rows: Array<KeyboardDef.Row> = if (page == 0) {
            arrayOf(
                KeyboardDef.Row(
                    Key.ch("1", "1", "!"), Key.ch("2", "2", "@"), Key.ch("3", "3", "#"),
                    Key.ch("4", "4", "$"), Key.ch("5", "5", "%"), Key.ch("6", "6", "&"),
                    Key.ch("7", "7", "*"), Key.ch("8", "8", "("), Key.ch("9", "9", ")"),
                    Key.ch("0", "0", "\""),
                ),
                KeyboardDef.Row(
                    Key.ch("@", "@"), Key.ch("#", "#"), Key.ch("$", "$"),
                    Key.ch("_", "_", "~"), Key.ch("&", "&"), Key.ch("-", "-", "–"),
                    Key.ch("+", "+", "="), Key.ch("(", "("), Key.ch(")", ")"),
                    Key.ch("/", "/", "\\"),
                ),
                KeyboardDef.Row(
                    Key.action(Key.SYMBOLS_PAGE, "=\\<"),
                    Key.ch("*", "*"), Key.ch("\"", "\"", "“"), Key.ch("'", "'", "‘"),
                    Key.ch(":", ":", ";"), Key.ch("!", "!", "¡"), Key.ch("?", "?", "¿"),
                    Key.action(Key.DELETE, "⌫"),
                ),
                symbolBottomRow(enterLabel),
            )
        } else {
            arrayOf(
                KeyboardDef.Row(
                    Key.ch("~", "~"), Key.ch("`", "`"), Key.ch("|", "|"),
                    Key.ch("•", "•"), Key.ch("√", "√"), Key.ch("π", "π"),
                    Key.ch("÷", "÷"), Key.ch("×", "×"), Key.ch("¶", "¶"),
                    Key.ch("∆", "∆"),
                ),
                KeyboardDef.Row(
                    Key.ch("₹", "₹"), Key.ch("$", "$"), Key.ch("€", "€"),
                    Key.ch("£", "£"), Key.ch("¢", "¢"), Key.ch("^", "^"),
                    Key.ch("°", "°"), Key.ch("{", "{"), Key.ch("}", "}"),
                    Key.ch("=", "="),
                ),
                KeyboardDef.Row(
                    Key.action(Key.SYMBOLS_PAGE, "=\\<"),
                    Key.action(Key.PASTE, "Paste", 1.4f),
                    Key.action(Key.COPY, "Copy", 1.2f),
                    Key.action(Key.SELECT_ALL, "All", 1f),
                    Key.ch("[", "["), Key.ch("]", "]"),
                    Key.ch("<", "<"), Key.ch(">", ">"),
                    Key.action(Key.DELETE, "⌫"),
                ),
                symbolBottomRow(enterLabel),
            )
        }
        return KeyboardDef(false, false, false, *rows)
    }

    // ----------------------------------------------------------------- Emoji

    fun emojiPages(): Int = (EMOJI.size + EMOJI_PER_PAGE - 1) / EMOJI_PER_PAGE

    fun emoji(page: Int, enterLabel: String): KeyboardDef {
        val pages = emojiPages()
        val safePage = ((page % pages) + pages) % pages
        val start = safePage * EMOJI_PER_PAGE

        val rows = mutableListOf<KeyboardDef.Row>()
        for (r in 0 until EMOJI_ROWS) {
            val keys = arrayOfNulls<Key>(EMOJI_COLUMNS)
            for (c in 0 until EMOJI_COLUMNS) {
                val index = start + r * EMOJI_COLUMNS + c
                keys[c] = if (index < EMOJI.size) Key.ch(EMOJI[index], EMOJI[index]) else Key.ch(" ", " ")
            }
            rows.add(KeyboardDef.Row(*keys.requireNoNulls()))
        }
        rows.add(
            KeyboardDef.Row(
                Key.action(Key.ALPHA, "ABC", 1.4f),
                Key.action(Key.EMOJI_PAGE, "${safePage + 1}/$pages"),
                Key.ch(",", ","),
                Key.action(Key.SPACE, "space", 3.2f),
                Key.action(Key.DELETE, "⌫"),
                Key.action(Key.ENTER, enterLabel, 1.4f),
            )
        )
        return KeyboardDef(false, false, false, *rows.toTypedArray())
    }

    // ------------------------------------------------------------------ Pads

    /** 3×4 number pad for number fields. */
    fun numberPad(enterLabel: String): KeyboardDef = KeyboardDef(
        false, false, true,
        KeyboardDef.Row(Key.ch("1", "1"), Key.ch("2", "2"), Key.ch("3", "3")),
        KeyboardDef.Row(Key.ch("4", "4"), Key.ch("5", "5"), Key.ch("6", "6")),
        KeyboardDef.Row(Key.ch("7", "7"), Key.ch("8", "8"), Key.ch("9", "9")),
        KeyboardDef.Row(Key.ch(".", "."), Key.ch("0", "0"), Key.action(Key.DELETE, "⌫", 1f)),
        KeyboardDef.Row(
            Key.action(Key.SPACE, "space", 3f),
            Key.action(Key.ENTER, enterLabel, 2f),
        ),
    )

    /** Phone pad for dialler-style fields. */
    fun phonePad(enterLabel: String): KeyboardDef = KeyboardDef(
        false, false, true,
        KeyboardDef.Row(Key.ch("1", "1", " "), Key.ch("2", "2", "ABC"), Key.ch("3", "3", "DEF")),
        KeyboardDef.Row(Key.ch("4", "4", "GHI"), Key.ch("5", "5", "JKL"), Key.ch("6", "6", "MNO")),
        KeyboardDef.Row(Key.ch("7", "7", "PQRS"), Key.ch("8", "8", "TUV"), Key.ch("9", "9", "WXYZ")),
        KeyboardDef.Row(Key.ch("+", "+", "*"), Key.ch("0", "0", "+"), Key.action(Key.DELETE, "⌫", 1f)),
        KeyboardDef.Row(
            Key.action(Key.SPACE, "space", 3f),
            Key.action(Key.ENTER, enterLabel, 2f),
        ),
    )

    // -------------------------------------------------------------- internals

    private fun symbolBottomRow(enterLabel: String): KeyboardDef.Row = KeyboardDef.Row(
        Key.action(Key.ALPHA, "ABC", 1.4f),
        Key.action(Key.LANGUAGE, "अ"),
        Key.ch(",", ","),
        Key.action(Key.SPACE, "space", 3.2f),
        Key.ch(".", ".", arrayOf("…", "।")),
        Key.action(Key.EMOJI, "☺"),
        Key.action(Key.ENTER, enterLabel, 1.4f),
    )

    private fun digitRow(digits: Array<String>, popups: Array<String>?): KeyboardDef.Row {
        val keys = Array(digits.size) { i ->
            val popup = if (popups == null || i >= popups.size) null else popups[i]
            if (popup == null) Key.ch(digits[i], digits[i])
            else Key.ch(digits[i], digits[i], arrayOf(popup))
        }
        return KeyboardDef.Row(*keys)
    }

    private fun letterRow(letters: Array<String>, shifted: Boolean, hinglish: Boolean): KeyboardDef.Row {
        val keys = Array(letters.size) { i ->
            val lower = letters[i]
            val label = if (shifted) lower.uppercase() else lower
            val popups = if (hinglish) hinglishPopups(lower, shifted) else latinPopups(lower)
            if (popups == null) Key.ch(label, label) else Key.ch(label, label, popups)
        }
        return KeyboardDef.Row(*keys)
    }

    private fun thirdRow(shifted: Boolean, hinglish: Boolean): KeyboardDef.Row {
        val keys = mutableListOf<Key>()
        keys.add(Key.action(Key.SHIFT, if (shifted) "⇪" else "⇧", 1.5f))
        for (letter in QWERTY_3) {
            val label = if (shifted) letter.uppercase() else letter
            val popups = if (hinglish) hinglishPopups(letter, shifted) else latinPopups(letter)
            keys.add(if (popups == null) Key.ch(label, label) else Key.ch(label, label, popups))
        }
        keys.add(Key.action(Key.DELETE, "⌫", 1.5f))
        return KeyboardDef.Row(*keys.toTypedArray())
    }

    private fun bottomRow(hinglish: Boolean, enterLabel: String): KeyboardDef.Row = KeyboardDef.Row(
        Key.action(Key.SYMBOLS, "?123", 1.4f),
        Key.action(Key.LANGUAGE, if (hinglish) "A" else "अ"),
        Key.ch(",", ","),
        Key.action(Key.SPACE, "space", 3.2f),
        Key.action(Key.EMOJI, "☺"),
        Key.ch(".", ".", arrayOf("?", "!")),
        Key.action(Key.ENTER, enterLabel, 1.4f),
    )

    /** Accented forms of a Latin letter — the usual long-press extras. */
    private fun latinPopups(letter: String): Array<String>? = when (letter) {
        "a" -> arrayOf("á", "à", "â", "ä", "ã", "å")
        "e" -> arrayOf("é", "è", "ê", "ë")
        "i" -> arrayOf("í", "ì", "î", "ï")
        "o" -> arrayOf("ó", "ò", "ô", "ö", "õ")
        "u" -> arrayOf("ú", "ù", "û", "ü")
        "n" -> arrayOf("ñ")
        "c" -> arrayOf("ç")
        "s" -> arrayOf("ś", "š", "ß")
        "y" -> arrayOf("ý", "ÿ")
        "z" -> arrayOf("ž")
        "l" -> arrayOf("ł")
        else -> null
    }

    /**
     * The long-press extras on the Hinglish layout: the roman spellings that need a capital to
     * reach a different Devanagari letter, so the scheme is discoverable without a manual.
     * t → T is ट, d → D is ड, n → N is ण, s → S is ष, r → R is ड़.
     */
    private fun hinglishPopups(letter: String, shifted: Boolean): Array<String>? {
        if (shifted) return null
        return when (letter) {
            "a" -> arrayOf("A", "aa")
            "i" -> arrayOf("I", "ee")
            "u" -> arrayOf("U", "oo")
            "e" -> arrayOf("E", "ai")
            "o" -> arrayOf("O", "au")
            "k" -> arrayOf("K", "kh")
            "g" -> arrayOf("G", "gh")
            "c" -> arrayOf("ch", "chh")
            "j" -> arrayOf("jh", "jny")
            "t" -> arrayOf("T", "th")
            "d" -> arrayOf("D", "dh")
            "n" -> arrayOf("N", "ng")
            "s" -> arrayOf("S", "sh")
            "r" -> arrayOf("R", "Rh", "Ri")
            "p" -> arrayOf("ph")
            "b" -> arrayOf("bh")
            "m" -> arrayOf("M")
            "h" -> arrayOf("H")
            "v" -> arrayOf("w", "W")
            "l" -> arrayOf("L")
            "y" -> arrayOf("Y")
            "f" -> arrayOf("F")
            "z" -> arrayOf("Z")
            "q" -> arrayOf("Q")
            else -> null
        }
    }
}
