package com.nijatva.keyboard

/**
 * One key on the keyboard: what it draws, what it types, and what a long press offers.
 *
 * Layouts are data, not code — [Layouts] builds rows of these and [KeyboardView] draws whatever
 * it is handed. Adding a language means adding a table of keys, never touching the view or the
 * input method service.
 */
internal class Key(
    val type: Int,
    /** The glyph drawn on the key. */
    val label: String,
    /** The text committed when tapped — null for action keys. */
    val output: String?,
    /** Small label in the top-right corner, e.g. the digit above a letter. */
    val hint: String?,
    /** Long-press alternatives, committed on release. */
    val popups: Array<String>?,
    /** Relative width in its row. */
    val weight: Float,
) {
    val isChar: Boolean get() = type == CHAR

    val hasPopups: Boolean get() = !popups.isNullOrEmpty()

    companion object {
        /** Commits [output] as text. */
        const val CHAR = 0
        /** Turns shift on for one letter; a long press locks caps. */
        const val SHIFT = 1
        /** Deletes one character, repeating while held; a leftward drag deletes a word. */
        const val DELETE = 2
        /** Sends the editor action, or a newline when the field has none. */
        const val ENTER = 3
        /** A space — commits the transliteration buffer first. */
        const val SPACE = 4
        /** Cycles English → Hinglish → हिन्दी. Long press opens the system picker. */
        const val LANGUAGE = 5
        /** Switches to the symbol page. */
        const val SYMBOLS = 6
        /** Switches back to letters. */
        const val ALPHA = 7
        /** Switches between the two symbol pages. */
        const val SYMBOLS_PAGE = 8
        /** Switches to the emoji board. */
        const val EMOJI = 9
        /** Cycles the emoji pages. */
        const val EMOJI_PAGE = 10
        /** Pastes the clipboard at the cursor. */
        const val PASTE = 11
        /** Selects everything in the field. */
        const val SELECT_ALL = 12
        /** Copies the selection. */
        const val COPY = 13

        fun ch(label: String, output: String): Key =
            Key(CHAR, label, output, null, null, 1f)

        fun ch(label: String, output: String, hint: String?): Key =
            Key(CHAR, label, output, hint, null, 1f)

        fun ch(label: String, output: String, popups: Array<String>?): Key =
            Key(CHAR, label, output, null, popups, 1f)

        fun ch(label: String, output: String, hint: String?, popups: Array<String>?): Key =
            Key(CHAR, label, output, hint, popups, 1f)

        fun action(type: Int, label: String): Key =
            Key(type, label, null, null, null, 1.5f)

        fun action(type: Int, label: String, weight: Float): Key =
            Key(type, label, null, null, null, weight)
    }
}
