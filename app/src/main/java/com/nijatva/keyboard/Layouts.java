package com.nijatva.keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Every keyboard the app ships, as plain data.
 *
 * <p>Indic Keyboard puts each of its 54 layouts in an XML file and feeds them to one
 * view. This is the same idea with the file format dropped: a layout is a list of
 * rows of {@link Key}s, and {@link KeyboardView} draws whatever it is given.
 *
 * <p>Four input styles, one engine:
 * <ul>
 *   <li><b>English</b> — QWERTY, commits Latin text, suggests from learned words.</li>
 *   <li><b>Hinglish</b> — QWERTY labels, Devanagari output, converted live as you
 *       type. Long-press the key for the spelling variants (t → T for ट, etc.).</li>
 *   <li><b>हिन्दी</b> — a direct Devanagari keyboard; the vowel keys carry their
 *       matras on long press, the way a compact Indic layout does.</li>
 *   <li><b>Emoji</b> — five pages of them, reachable from every letter layout.</li>
 * </ul>
 */
final class Layouts {

    static final int MODE_ENGLISH = 0;
    static final int MODE_HINGLISH = 1;
    static final int MODE_HINDI = 2;

    static final String[] MODE_NAMES = {"English", "Hinglish", "हिन्दी"};

    private static final String[] QWERTY_1 = {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"};
    private static final String[] QWERTY_2 = {"a", "s", "d", "f", "g", "h", "j", "k", "l"};
    private static final String[] QWERTY_3 = {"z", "x", "c", "v", "b", "n", "m"};

    private static final String[] DIGITS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"};
    private static final String[] DIGIT_SYMBOLS = {"!", "@", "#", "$", "%", "&", "*", "(", ")", "\""};

    private static final String[] HINDI_DIGITS = {"१", "२", "३", "४", "५", "६", "७", "८", "९", "०"};

    private static final int EMOJI_COLUMNS = 8;
    private static final int EMOJI_ROWS = 5;
    private static final int EMOJI_PER_PAGE = EMOJI_COLUMNS * EMOJI_ROWS;

    /** Five pages, forty each. Faces, hands and hearts, then everything else. */
    private static final String[] EMOJI = {
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
            "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩",
            "😘", "😗", "😋", "😛", "😜", "🤪", "😝", "🤗",
            "🤭", "🤫", "🤔", "🤨", "😐", "😑", "😶", "😏",
            "😒", "🙄", "😬", "😌", "😔", "😪", "😴", "🤤",

            "😷", "🤒", "🤕", "🤢", "🤮", "🥵", "🥶", "😵",
            "🤯", "🤠", "🥳", "😎", "🤓", "🧐", "😕", "😟",
            "🙁", "😮", "😯", "😲", "😳", "🥺", "😦", "😧",
            "😨", "😰", "😥", "😢", "😭", "😱", "😖", "😣",
            "😞", "😓", "😩", "😫", "🥱", "😤", "😡", "😠",

            "👍", "👎", "👌", "✌️", "🤞", "🤟", "🤘", "🤙",
            "👈", "👉", "👆", "👇", "☝️", "✋", "🤚", "🖐️",
            "🖖", "👋", "🤝", "🙏", "💪", "🦾", "❤️", "🧡",
            "💛", "💚", "💙", "💜", "🖤", "🤍", "💔", "❣️",
            "💕", "💞", "💓", "💗", "💖", "💘", "💝", "🎉",

            "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼",
            "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔",
            "🐧", "🐦", "🦆", "🦅", "🦉", "🐴", "🦄", "🐝",
            "🦋", "🐌", "🐢", "🐍", "🐙", "🦀", "🐟", "🐬",
            "🐳", "🦈", "🐘", "🦒", "🦓", "🌵", "🌳", "🌻",

            "🍎", "🍌", "🍇", "🍓", "🍉", "🍊", "🍋", "🍍",
            "🥭", "🍑", "🍒", "🍕", "🍔", "🍟", "🌭", "🍿",
            "🍩", "🍪", "🎂", "🍰", "☕", "🍵", "🍺", "🥤",
            "🍚", "🍛", "🍜", "🥘", "🍲", "🥗", "🚗", "🚕",
            "🚌", "🚲", "✈️", "🚀", "🏠", "🏢", "🏫", "⭐",
    };

    private Layouts() {
    }

    // ---------------------------------------------------------------- English

    static KeyboardDef english(boolean shifted, boolean numberRow, String enterLabel) {
        List<KeyboardDef.Row> rows = new ArrayList<>();
        if (numberRow) {
            rows.add(digitRow(DIGITS, DIGIT_SYMBOLS));
        }
        rows.add(letterRow(QWERTY_1, shifted, false));
        rows.add(letterRow(QWERTY_2, shifted, false));
        rows.add(thirdRow(shifted, false));
        rows.add(bottomRow(false, enterLabel));
        return new KeyboardDef(false, true, false, rows.toArray(new KeyboardDef.Row[0]));
    }

    // --------------------------------------------------------------- Hinglish

    static KeyboardDef hinglish(boolean shifted, boolean numberRow, String enterLabel) {
        List<KeyboardDef.Row> rows = new ArrayList<>();
        if (numberRow) {
            rows.add(digitRow(DIGITS, DIGIT_SYMBOLS));
        }
        rows.add(letterRow(QWERTY_1, shifted, true));
        rows.add(letterRow(QWERTY_2, shifted, true));
        rows.add(thirdRow(shifted, true));
        rows.add(bottomRow(true, enterLabel));
        return new KeyboardDef(true, true, false, rows.toArray(new KeyboardDef.Row[0]));
    }

    // ----------------------------------------------------------------- हिन्दी

    static KeyboardDef hindi(boolean numberRow, String enterLabel) {
        List<KeyboardDef.Row> rows = new ArrayList<>();
        if (numberRow) {
            rows.add(digitRow(HINDI_DIGITS, null));
        }
        rows.add(new KeyboardDef.Row(
                Key.ch("अ", "अ", new String[]{"ा"}),
                Key.ch("आ", "आ", new String[]{"ा"}),
                Key.ch("इ", "इ", new String[]{"ि"}),
                Key.ch("ई", "ई", new String[]{"ी"}),
                Key.ch("उ", "उ", new String[]{"ु"}),
                Key.ch("ऊ", "ऊ", new String[]{"ू"}),
                Key.ch("ए", "ए", new String[]{"े"}),
                Key.ch("ऐ", "ऐ", new String[]{"ै"}),
                Key.ch("ओ", "ओ", new String[]{"ो"}),
                Key.ch("औ", "औ", new String[]{"ौ"})));
        rows.add(new KeyboardDef.Row(
                Key.ch("क", "क", new String[]{"क़", "क्ष"}),
                Key.ch("ख", "ख", new String[]{"ख़"}),
                Key.ch("ग", "ग", new String[]{"ग़"}),
                Key.ch("घ", "घ"),
                Key.ch("च", "च"),
                Key.ch("छ", "छ"),
                Key.ch("ज", "ज", new String[]{"ज़", "ज्ञ"}),
                Key.ch("झ", "झ"),
                Key.ch("ट", "ट"),
                Key.ch("ठ", "ठ")));
        rows.add(new KeyboardDef.Row(
                Key.ch("ड", "ड", new String[]{"ड़"}),
                Key.ch("ढ", "ढ", new String[]{"ढ़"}),
                Key.ch("ण", "ण"),
                Key.ch("त", "त", new String[]{"त्र"}),
                Key.ch("थ", "थ"),
                Key.ch("द", "द"),
                Key.ch("ध", "ध"),
                Key.ch("न", "न", new String[]{"ङ", "ञ"}),
                Key.ch("प", "प"),
                Key.ch("फ", "फ", new String[]{"फ़"})));
        rows.add(new KeyboardDef.Row(
                Key.ch("्", "्", new String[]{"ं", "ः", "ँ"}),
                Key.ch("ब", "ब"),
                Key.ch("भ", "भ"),
                Key.ch("म", "म"),
                Key.ch("य", "य"),
                Key.ch("र", "र"),
                Key.ch("ल", "ल", new String[]{"ळ"}),
                Key.ch("व", "व"),
                Key.ch("श", "श", new String[]{"श्र"}),
                Key.ch("ष", "ष"),
                Key.ch("स", "स")));
        rows.add(new KeyboardDef.Row(
                Key.action(Key.SYMBOLS, "?123", 1.4f),
                Key.action(Key.LANGUAGE, "A"),
                Key.ch(",", ","),
                Key.action(Key.SPACE, "space", 3.2f),
                Key.ch("।", "।", new String[]{"."}),
                Key.action(Key.EMOJI, "☺"),
                Key.action(Key.ENTER, enterLabel, 1.4f)));
        return new KeyboardDef(false, false, false, rows.toArray(new KeyboardDef.Row[0]));
    }

    // --------------------------------------------------------------- Symbols

    static KeyboardDef symbols(int page, String enterLabel) {
        KeyboardDef.Row[] rows;
        if (page == 0) {
            rows = new KeyboardDef.Row[]{
                    new KeyboardDef.Row(
                            Key.ch("1", "1", "!"), Key.ch("2", "2", "@"), Key.ch("3", "3", "#"),
                            Key.ch("4", "4", "$"), Key.ch("5", "5", "%"), Key.ch("6", "6", "&"),
                            Key.ch("7", "7", "*"), Key.ch("8", "8", "("), Key.ch("9", "9", ")"),
                            Key.ch("0", "0", "\"")),
                    new KeyboardDef.Row(
                            Key.ch("@", "@"), Key.ch("#", "#"), Key.ch("$", "$"),
                            Key.ch("_", "_", "~"), Key.ch("&", "&"), Key.ch("-", "-", "–"),
                            Key.ch("+", "+", "="), Key.ch("(", "("), Key.ch(")", ")"),
                            Key.ch("/", "/", "\\")),
                    new KeyboardDef.Row(
                            Key.action(Key.SYMBOLS_PAGE, "=\\<"),
                            Key.ch("*", "*"), Key.ch("\"", "\"", "“"), Key.ch("'", "'", "‘"),
                            Key.ch(":", ":", ";"), Key.ch("!", "!", "¡"), Key.ch("?", "?", "¿"),
                            Key.action(Key.DELETE, "⌫")),
                    symbolBottomRow(enterLabel)};
        } else {
            rows = new KeyboardDef.Row[]{
                    new KeyboardDef.Row(
                            Key.ch("~", "~"), Key.ch("`", "`"), Key.ch("|", "|"),
                            Key.ch("•", "•"), Key.ch("√", "√"), Key.ch("π", "π"),
                            Key.ch("÷", "÷"), Key.ch("×", "×"), Key.ch("¶", "¶"),
                            Key.ch("∆", "∆")),
                    new KeyboardDef.Row(
                            Key.ch("₹", "₹"), Key.ch("$", "$"), Key.ch("€", "€"),
                            Key.ch("£", "£"), Key.ch("¢", "¢"), Key.ch("^", "^"),
                            Key.ch("°", "°"), Key.ch("{", "{"), Key.ch("}", "}"),
                            Key.ch("=", "=")),
                    new KeyboardDef.Row(
                            Key.action(Key.SYMBOLS_PAGE, "=\\<"),
                            Key.action(Key.PASTE, "Paste", 1.4f),
                            Key.action(Key.COPY, "Copy", 1.2f),
                            Key.action(Key.SELECT_ALL, "All", 1f),
                            Key.ch("[", "["), Key.ch("]", "]"),
                            Key.ch("<", "<"), Key.ch(">", ">"),
                            Key.action(Key.DELETE, "⌫")),
                    symbolBottomRow(enterLabel)};
        }
        return new KeyboardDef(false, false, false, rows);
    }

    // ----------------------------------------------------------------- Emoji

    static int emojiPages() {
        return (EMOJI.length + EMOJI_PER_PAGE - 1) / EMOJI_PER_PAGE;
    }

    static KeyboardDef emoji(int page, String enterLabel) {
        int pages = emojiPages();
        int safePage = ((page % pages) + pages) % pages;
        int start = safePage * EMOJI_PER_PAGE;

        List<KeyboardDef.Row> rows = new ArrayList<>();
        for (int r = 0; r < EMOJI_ROWS; r++) {
            Key[] keys = new Key[EMOJI_COLUMNS];
            for (int c = 0; c < EMOJI_COLUMNS; c++) {
                int index = start + r * EMOJI_COLUMNS + c;
                keys[c] = index < EMOJI.length ? Key.ch(EMOJI[index], EMOJI[index]) : Key.ch(" ", " ");
            }
            rows.add(new KeyboardDef.Row(keys));
        }
        rows.add(new KeyboardDef.Row(
                Key.action(Key.ALPHA, "ABC", 1.4f),
                Key.action(Key.EMOJI_PAGE, (safePage + 1) + "/" + pages),
                Key.ch(",", ","),
                Key.action(Key.SPACE, "space", 3.2f),
                Key.action(Key.DELETE, "⌫"),
                Key.action(Key.ENTER, enterLabel, 1.4f)));
        return new KeyboardDef(false, false, false, rows.toArray(new KeyboardDef.Row[0]));
    }

    // ------------------------------------------------------------------ Pads

    /** 3×4 number pad for number fields. */
    static KeyboardDef numberPad(String enterLabel) {
        return new KeyboardDef(false, false, true,
                new KeyboardDef.Row(Key.ch("1", "1"), Key.ch("2", "2"), Key.ch("3", "3")),
                new KeyboardDef.Row(Key.ch("4", "4"), Key.ch("5", "5"), Key.ch("6", "6")),
                new KeyboardDef.Row(Key.ch("7", "7"), Key.ch("8", "8"), Key.ch("9", "9")),
                new KeyboardDef.Row(Key.ch(".", "."), Key.ch("0", "0"),
                        Key.action(Key.DELETE, "⌫", 1f)),
                new KeyboardDef.Row(Key.action(Key.SPACE, "space", 3f),
                        Key.action(Key.ENTER, enterLabel, 2f)));
    }

    /** Phone pad for dialler-style fields. */
    static KeyboardDef phonePad(String enterLabel) {
        return new KeyboardDef(false, false, true,
                new KeyboardDef.Row(Key.ch("1", "1", " "), Key.ch("2", "2", "ABC"),
                        Key.ch("3", "3", "DEF")),
                new KeyboardDef.Row(Key.ch("4", "4", "GHI"), Key.ch("5", "5", "JKL"),
                        Key.ch("6", "6", "MNO")),
                new KeyboardDef.Row(Key.ch("7", "7", "PQRS"), Key.ch("8", "8", "TUV"),
                        Key.ch("9", "9", "WXYZ")),
                new KeyboardDef.Row(Key.ch("+", "+", "*"), Key.ch("0", "0", "+"),
                        Key.action(Key.DELETE, "⌫", 1f)),
                new KeyboardDef.Row(Key.action(Key.SPACE, "space", 3f),
                        Key.action(Key.ENTER, enterLabel, 2f)));
    }

    // -------------------------------------------------------------- internals

    private static KeyboardDef.Row symbolBottomRow(String enterLabel) {
        return new KeyboardDef.Row(
                Key.action(Key.ALPHA, "ABC", 1.4f),
                Key.action(Key.LANGUAGE, "अ"),
                Key.ch(",", ","),
                Key.action(Key.SPACE, "space", 3.2f),
                Key.ch(".", ".", new String[]{"…", "।"}),
                Key.action(Key.EMOJI, "☺"),
                Key.action(Key.ENTER, enterLabel, 1.4f));
    }

    private static KeyboardDef.Row digitRow(String[] digits, String[] popups) {
        Key[] keys = new Key[digits.length];
        for (int i = 0; i < digits.length; i++) {
            String popup = popups == null || i >= popups.length ? null : popups[i];
            keys[i] = popup == null
                    ? Key.ch(digits[i], digits[i])
                    : Key.ch(digits[i], digits[i], new String[]{popup});
        }
        return new KeyboardDef.Row(keys);
    }

    private static KeyboardDef.Row letterRow(String[] letters, boolean shifted, boolean hinglish) {
        Key[] keys = new Key[letters.length];
        for (int i = 0; i < letters.length; i++) {
            String lower = letters[i];
            String label = shifted ? lower.toUpperCase() : lower;
            String[] popups = hinglish ? hinglishPopups(lower, shifted) : latinPopups(lower);
            keys[i] = popups == null ? Key.ch(label, label) : Key.ch(label, label, popups);
        }
        return new KeyboardDef.Row(keys);
    }

    private static KeyboardDef.Row thirdRow(boolean shifted, boolean hinglish) {
        String shiftLabel = shifted ? "⇪" : "⇧";
        List<Key> keys = new ArrayList<>();
        keys.add(Key.action(Key.SHIFT, shiftLabel, 1.5f));
        for (String letter : QWERTY_3) {
            String label = shifted ? letter.toUpperCase() : letter;
            String[] popups = hinglish ? hinglishPopups(letter, shifted) : latinPopups(letter);
            keys.add(popups == null ? Key.ch(label, label) : Key.ch(label, label, popups));
        }
        keys.add(Key.action(Key.DELETE, "⌫", 1.5f));
        return new KeyboardDef.Row(keys.toArray(new Key[0]));
    }

    private static KeyboardDef.Row bottomRow(boolean hinglish, String enterLabel) {
        return new KeyboardDef.Row(
                Key.action(Key.SYMBOLS, "?123", 1.4f),
                Key.action(Key.LANGUAGE, hinglish ? "A" : "अ"),
                Key.ch(",", ","),
                Key.action(Key.SPACE, "space", 3.2f),
                Key.action(Key.EMOJI, "☺"),
                Key.ch(".", ".", new String[]{"?", "!"}),
                Key.action(Key.ENTER, enterLabel, 1.4f));
    }

    /** Accented forms of a Latin letter — the usual long-press extras. */
    private static String[] latinPopups(String letter) {
        switch (letter) {
            case "a": return new String[]{"á", "à", "â", "ä", "ã", "å"};
            case "e": return new String[]{"é", "è", "ê", "ë"};
            case "i": return new String[]{"í", "ì", "î", "ï"};
            case "o": return new String[]{"ó", "ò", "ô", "ö", "õ"};
            case "u": return new String[]{"ú", "ù", "û", "ü"};
            case "n": return new String[]{"ñ"};
            case "c": return new String[]{"ç"};
            case "s": return new String[]{"ś", "š", "ß"};
            case "y": return new String[]{"ý", "ÿ"};
            case "z": return new String[]{"ž"};
            case "l": return new String[]{"ł"};
            default: return null;
        }
    }

    /**
     * The long-press extras on the Hinglish layout: the roman spellings that need a
     * capital to reach a different Devanagari letter, so the scheme is discoverable
     * without a manual. t → T is ट, d → D is ड, n → N is ण, s → S is ष, r → R is ड़.
     */
    private static String[] hinglishPopups(String letter, boolean shifted) {
        if (shifted) {
            return null;
        }
        switch (letter) {
            case "a": return new String[]{"A", "aa"};
            case "i": return new String[]{"I", "ee"};
            case "u": return new String[]{"U", "oo"};
            case "e": return new String[]{"E", "ai"};
            case "o": return new String[]{"O", "au"};
            case "k": return new String[]{"K", "kh"};
            case "g": return new String[]{"G", "gh"};
            case "c": return new String[]{"ch", "chh"};
            case "j": return new String[]{"jh", "jny"};
            case "t": return new String[]{"T", "th"};
            case "d": return new String[]{"D", "dh"};
            case "n": return new String[]{"N", "ng"};
            case "s": return new String[]{"S", "sh"};
            case "r": return new String[]{"R", "Rh", "Ri"};
            case "p": return new String[]{"ph"};
            case "b": return new String[]{"bh"};
            case "m": return new String[]{"M"};
            case "h": return new String[]{"H"};
            case "v": return new String[]{"w", "W"};
            case "l": return new String[]{"L"};
            case "y": return new String[]{"Y"};
            case "f": return new String[]{"F"};
            case "z": return new String[]{"Z"};
            case "q": return new String[]{"Q"};
            default: return null;
        }
    }
}
