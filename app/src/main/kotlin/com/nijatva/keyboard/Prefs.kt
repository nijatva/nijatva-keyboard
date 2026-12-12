package com.nijatva.keyboard

import android.content.Context
import android.content.SharedPreferences

/**
 * Everything the keyboard remembers, in one place.
 *
 * Plain [SharedPreferences] — no AndroidX, no dependency, no sync. The keyboard has no network
 * permission, so these values never leave the device.
 */
internal class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun mode(): Int = sp.getInt(KEY_MODE, Layouts.MODE_ENGLISH)

    fun setMode(mode: Int) = sp.edit().putInt(KEY_MODE, mode).apply()

    fun numberRow(): Boolean = sp.getBoolean(KEY_NUMBER_ROW, false)

    fun preview(): Boolean = sp.getBoolean(KEY_PREVIEW, true)

    fun sound(): Boolean = sp.getBoolean(KEY_SOUND, true)

    fun vibrate(): Boolean = sp.getBoolean(KEY_VIBRATE, true)

    fun heightIndex(): Int {
        val index = sp.getInt(KEY_HEIGHT, 1)
        return if (index < 0 || index >= HEIGHTS.size) 1 else index
    }

    fun setHeightIndex(index: Int) = sp.edit().putInt(KEY_HEIGHT, index).apply()

    fun keyHeightDp(): Int = HEIGHTS[heightIndex()]

    /** Capital after a full stop, and at the start of an empty field. */
    fun autoCap(): Boolean = sp.getBoolean(KEY_AUTO_CAP, true)

    /** Two taps of space make a full stop and a space. */
    fun doubleSpace(): Boolean = sp.getBoolean(KEY_DOUBLE_SPACE, true)

    /** Keep the words that are typed, so the strip can suggest them later. */
    fun learnWords(): Boolean = sp.getBoolean(KEY_LEARN_WORDS, true)

    /** Add a space when a suggestion is picked. */
    fun autoSpace(): Boolean = sp.getBoolean(KEY_AUTO_SPACE, true)

    fun themeMode(): Int = sp.getInt(KEY_THEME, THEME_SYSTEM)

    fun setThemeMode(mode: Int) = sp.edit().putInt(KEY_THEME, mode).apply()

    fun putBoolean(key: String, value: Boolean) = sp.edit().putBoolean(key, value).apply()

    fun raw(): SharedPreferences = sp

    companion object {
        const val FILE = "nijatva_keyboard"

        const val KEY_MODE = "mode"
        const val KEY_NUMBER_ROW = "number_row"
        const val KEY_PREVIEW = "key_preview"
        const val KEY_SOUND = "sound"
        const val KEY_VIBRATE = "vibrate"
        const val KEY_HEIGHT = "key_height"
        const val KEY_THEME = "theme"
        const val KEY_AUTO_CAP = "auto_cap"
        const val KEY_DOUBLE_SPACE = "double_space"
        const val KEY_LEARN_WORDS = "learn_words"
        const val KEY_AUTO_SPACE = "auto_space"

        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2

        /** Key heights in dp: compact, normal, tall. */
        val HEIGHTS = intArrayOf(48, 56, 64)
        val HEIGHT_NAMES = arrayOf("Compact", "Normal", "Tall")
    }
}
