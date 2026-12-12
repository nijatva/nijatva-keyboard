package com.nijatva.keyboard;

/**
 * One key on the keyboard: what it draws, what it types, and what a long press offers.
 *
 * <p>Layouts are data, not code — {@link Layouts} builds rows of these and
 * {@link KeyboardView} draws whatever it is handed. Adding a language means adding a
 * table of keys, never touching the view or the input method service. That split is
 * the one thing worth copying from Indic Keyboard's XML layouts.
 */
final class Key {

    /** Commits {@link #output} as text. */
    static final int CHAR = 0;
    /** Turns shift on for one letter; a long press locks caps. */
    static final int SHIFT = 1;
    /** Deletes one character, repeating while held; a leftward drag deletes a word. */
    static final int DELETE = 2;
    /** Sends the editor action, or a newline when the field has none. */
    static final int ENTER = 3;
    /** A space — commits the transliteration buffer first. */
    static final int SPACE = 4;
    /** Cycles English → Hinglish → हिन्दी. Long press opens the system picker. */
    static final int LANGUAGE = 5;
    /** Switches to the symbol page. */
    static final int SYMBOLS = 6;
    /** Switches back to letters. */
    static final int ALPHA = 7;
    /** Switches between the two symbol pages. */
    static final int SYMBOLS_PAGE = 8;
    /** Switches to the emoji board. */
    static final int EMOJI = 9;
    /** Cycles the emoji pages. */
    static final int EMOJI_PAGE = 10;
    /** Pastes the clipboard at the cursor. */
    static final int PASTE = 11;
    /** Selects everything in the field. */
    static final int SELECT_ALL = 12;
    /** Copies the selection. */
    static final int COPY = 13;

    final int type;
    /** The glyph drawn on the key. */
    final String label;
    /** The text committed when tapped — null for action keys. */
    final String output;
    /** Small label in the top-right corner, e.g. the digit above a letter. */
    final String hint;
    /** Long-press alternatives, committed on release. */
    final String[] popups;
    /** Relative width in its row. */
    final float weight;

    private Key(int type, String label, String output, String hint, String[] popups, float weight) {
        this.type = type;
        this.label = label;
        this.output = output;
        this.hint = hint;
        this.popups = popups;
        this.weight = weight;
    }

    static Key ch(String label, String output) {
        return new Key(CHAR, label, output, null, null, 1f);
    }

    static Key ch(String label, String output, String hint) {
        return new Key(CHAR, label, output, hint, null, 1f);
    }

    static Key ch(String label, String output, String[] popups) {
        return new Key(CHAR, label, output, null, popups, 1f);
    }

    static Key ch(String label, String output, String hint, String[] popups) {
        return new Key(CHAR, label, output, hint, popups, 1f);
    }

    static Key action(int type, String label) {
        return new Key(type, label, null, null, null, 1.5f);
    }

    static Key action(int type, String label, float weight) {
        return new Key(type, label, null, null, null, weight);
    }

    boolean isChar() {
        return type == CHAR;
    }

    boolean hasPopups() {
        return popups != null && popups.length > 0;
    }
}
