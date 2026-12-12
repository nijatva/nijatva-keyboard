package com.nijatva.keyboard;

/** One keyboard: a stack of rows, plus the flags the input method service needs. */
final class KeyboardDef {

    /** A single row of keys. */
    static final class Row {
        final Key[] keys;

        Row(Key... keys) {
            this.keys = keys;
        }
    }

    final Row[] rows;
    /**
     * True when the labels are Latin but the output must go through the
     * transliterator (the "Hinglish" layout).
     */
    final boolean transliterate;
    /** True when the layout has letters and therefore shift/caps state. */
    final boolean letters;
    /** True when the layout is a phone-style pad rather than a keyboard. */
    final boolean pad;

    KeyboardDef(boolean transliterate, boolean letters, boolean pad, Row... rows) {
        this.transliterate = transliterate;
        this.letters = letters;
        this.pad = pad;
        this.rows = rows;
    }
}
