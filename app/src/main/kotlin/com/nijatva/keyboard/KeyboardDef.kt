package com.nijatva.keyboard

/** One keyboard: a stack of rows, plus the flags the input method service needs. */
internal class KeyboardDef(
    /**
     * True when the labels are Latin but the output must go through the transliterator
     * (the "Hinglish" layout).
     */
    val transliterate: Boolean,
    /** True when the layout has letters and therefore shift/caps state. */
    val letters: Boolean,
    /** True when the layout is a phone-style pad rather than a keyboard. */
    val pad: Boolean,
    vararg val rows: Row,
) {
    /** A single row of keys. */
    class Row(vararg val keys: Key)
}
