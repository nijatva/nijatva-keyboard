package com.nijatva.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Everything the keyboard remembers, in one place.
 *
 * <p>Plain {@link SharedPreferences} — no AndroidX, no dependency, no sync. The
 * keyboard has no network permission, so these values never leave the device.
 */
final class Prefs {

    static final String FILE = "nijatva_keyboard";

    static final String KEY_MODE = "mode";
    static final String KEY_NUMBER_ROW = "number_row";
    static final String KEY_PREVIEW = "key_preview";
    static final String KEY_SOUND = "sound";
    static final String KEY_VIBRATE = "vibrate";
    static final String KEY_HEIGHT = "key_height";
    static final String KEY_THEME = "theme";
    static final String KEY_AUTO_CAP = "auto_cap";
    static final String KEY_DOUBLE_SPACE = "double_space";
    static final String KEY_LEARN_WORDS = "learn_words";
    static final String KEY_AUTO_SPACE = "auto_space";

    static final int THEME_SYSTEM = 0;
    static final int THEME_LIGHT = 1;
    static final int THEME_DARK = 2;

    /** Key heights in dp: compact, normal, tall. */
    static final int[] HEIGHTS = {48, 56, 64};
    static final String[] HEIGHT_NAMES = {"Compact", "Normal", "Tall"};

    private final SharedPreferences sp;

    Prefs(Context context) {
        sp = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    int mode() {
        return sp.getInt(KEY_MODE, Layouts.MODE_ENGLISH);
    }

    void setMode(int mode) {
        sp.edit().putInt(KEY_MODE, mode).apply();
    }

    boolean numberRow() {
        return sp.getBoolean(KEY_NUMBER_ROW, false);
    }

    boolean preview() {
        return sp.getBoolean(KEY_PREVIEW, true);
    }

    boolean sound() {
        return sp.getBoolean(KEY_SOUND, true);
    }

    boolean vibrate() {
        return sp.getBoolean(KEY_VIBRATE, true);
    }

    int heightIndex() {
        int index = sp.getInt(KEY_HEIGHT, 1);
        return index < 0 || index >= HEIGHTS.length ? 1 : index;
    }

    void setHeightIndex(int index) {
        sp.edit().putInt(KEY_HEIGHT, index).apply();
    }

    int keyHeightDp() {
        return HEIGHTS[heightIndex()];
    }

    /** Capital after a full stop, and at the start of an empty field. */
    boolean autoCap() {
        return sp.getBoolean(KEY_AUTO_CAP, true);
    }

    /** Two taps of space make a full stop and a space. */
    boolean doubleSpace() {
        return sp.getBoolean(KEY_DOUBLE_SPACE, true);
    }

    /** Keep the words that are typed, so the strip can suggest them later. */
    boolean learnWords() {
        return sp.getBoolean(KEY_LEARN_WORDS, true);
    }

    /** Add a space when a suggestion is picked. */
    boolean autoSpace() {
        return sp.getBoolean(KEY_AUTO_SPACE, true);
    }

    int themeMode() {
        return sp.getInt(KEY_THEME, THEME_SYSTEM);
    }

    void setThemeMode(int mode) {
        sp.edit().putInt(KEY_THEME, mode).apply();
    }

    void putBoolean(String key, boolean value) {
        sp.edit().putBoolean(key, value).apply();
    }

    SharedPreferences raw() {
        return sp;
    }
}
