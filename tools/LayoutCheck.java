package com.nijatva.keyboard;

/** Plain-JVM checks for the layout tables — no device, no Android SDK. */
public final class LayoutCheck {
    static int fails = 0;

    static void check(boolean ok, String what) {
        if (!ok) { fails++; System.out.println("FAIL  " + what); }
        else System.out.println("ok    " + what);
    }

    static void noNulls(KeyboardDef def, String name) {
        for (KeyboardDef.Row row : def.rows) {
            for (Key key : row.keys) {
                if (key == null || key.label == null || key.weight <= 0) {
                    fails++;
                    System.out.println("FAIL  " + name + " has a broken key");
                    return;
                }
            }
        }
    }

    static boolean has(KeyboardDef def, int type) {
        for (KeyboardDef.Row row : def.rows) {
            for (Key key : row.keys) if (key.type == type) return true;
        }
        return false;
    }

    public static void main(String[] a) {
        KeyboardDef en = Layouts.english(false, false, "Send");
        KeyboardDef enShift = Layouts.english(true, false, "Send");
        KeyboardDef enNum = Layouts.english(false, true, "Enter");
        KeyboardDef hi = Layouts.hinglish(false, false, "Enter");
        KeyboardDef dev = Layouts.hindi(false, "Enter");
        KeyboardDef sym0 = Layouts.symbols(0, "Enter");
        KeyboardDef sym1 = Layouts.symbols(1, "Enter");

        check(en.rows.length == 4, "english: 4 rows without a number row");
        check(enNum.rows.length == 5, "english: 5 rows with a number row");
        check(hi.transliterate, "hinglish is marked as transliterating");
        check(!en.transliterate && !dev.transliterate, "english and hindi do not transliterate");

        for (KeyboardDef d : new KeyboardDef[]{en, enShift, enNum, hi, dev, sym0, sym1}) noNulls(d, "layout");
        check(true, "no null labels or weights");

        // every letter layout can reach emoji, symbols, language and enter
        for (KeyboardDef d : new KeyboardDef[]{en, hi, dev, sym0, sym1}) {
            check(has(d, Key.EMOJI) && has(d, Key.ENTER) && has(d, Key.SPACE)
                    && has(d, Key.SYMBOLS) == (d != sym0 && d != sym1), "bottom row reachable");
        }

        // the emoji board
        int pages = Layouts.emojiPages();
        check(pages == 5, "emoji: 5 pages (got " + pages + ")");
        KeyboardDef e0 = Layouts.emoji(0, "Enter");
        check(e0.rows.length == 6, "emoji: 5 rows plus the bottom row");
        check(e0.rows[0].keys.length == 8, "emoji: 8 columns");
        check(has(e0, Key.EMOJI_PAGE) && has(e0, Key.ALPHA) && has(e0, Key.DELETE),
                "emoji board can get back and delete");
        check(Layouts.emoji(pages + 1, "Enter").rows.length == 6, "emoji: page index wraps");
        check(Layouts.emoji(-1, "Enter").rows.length == 6, "emoji: negative page wraps");
        int total = 0;
        for (int p = 0; p < pages; p++) {
            for (int r = 0; r < 5; r++) {
                for (Key k : Layouts.emoji(p, "Enter").rows[r].keys) {
                    if (!k.label.equals(" ")) total++;
                }
            }
        }
        check(total == 200, "emoji: 200 glyphs in total (got " + total + ")");

        // shift and delete live on the letter rows
        check(has(en, Key.SHIFT) && has(hi, Key.SHIFT), "shift on the letter layouts");
        check(has(en, Key.DELETE) && has(sym1, Key.DELETE), "delete on letters and symbols");
        check(has(sym1, Key.PASTE) && has(sym1, Key.COPY) && has(sym1, Key.SELECT_ALL),
                "clipboard actions on symbol page 2");
        check(has(Layouts.numberPad("Enter"), Key.ENTER), "number pad keeps enter");
        check(has(Layouts.phonePad("Enter"), Key.DELETE), "phone pad keeps delete");

        System.out.println(fails == 0 ? "all layout checks pass" : fails + " layout check(s) failed");
        if (fails > 0) System.exit(1);
    }
}
