package com.nijatva.keyboard

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import com.nijatva.signature.SignatureTheme

/**
 * The keyboard's palette.
 *
 * Two fixed palettes and an accent the rest of the suite already owns: when the signature kit is
 * on the classpath the accent and the light/dark choice come from the shared Appearance screen,
 * so the keyboard matches the other Nijatva apps instead of inventing a third look.
 */
internal class Theme private constructor(val dark: Boolean, val accent: Int) {

    val background: Int
    val key: Int
    val keyPressed: Int
    val keyFunction: Int
    val keyFunctionPressed: Int
    val text: Int
    val textDim: Int
    val strip: Int
    val stripText: Int

    init {
        if (dark) {
            background = 0xFF12161C.toInt()
            key = 0xFF272D36.toInt()
            keyPressed = 0xFF3D4552.toInt()
            keyFunction = 0xFF1B2029.toInt()
            keyFunctionPressed = 0xFF323A46.toInt()
            text = 0xFFF3F5F8.toInt()
            textDim = 0xFF8A93A3.toInt()
            strip = 0xFF181D25.toInt()
            stripText = 0xFFE8A33D.toInt()
        } else {
            background = 0xFFEFF2F7.toInt()
            key = 0xFFFFFFFF.toInt()
            keyPressed = 0xFFD5DCE7.toInt()
            keyFunction = 0xFFDDE3EC.toInt()
            keyFunctionPressed = 0xFFC3CCD9.toInt()
            text = 0xFF14181F.toInt()
            textDim = 0xFF6B7482.toInt()
            strip = 0xFFE4E9F1.toInt()
            stripText = 0xFF9A5B00.toInt()
        }
    }

    companion object {
        /** Saffron, used when the signature kit has no accent of its own. */
        const val DEFAULT_ACCENT: Int = 0xFFE8A33D.toInt()

        fun of(context: Context, prefs: Prefs): Theme {
            val dark = when (prefs.themeMode()) {
                Prefs.THEME_LIGHT -> false
                Prefs.THEME_DARK -> true
                else -> {
                    val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                    night == Configuration.UI_MODE_NIGHT_YES
                }
            }
            return Theme(dark, accentOf(context))
        }

        /** The suite's accent, or saffron when the signature kit is not answering. */
        fun accentOf(context: Context): Int = try {
            val accent = SignatureTheme.accent(context)
            if (Color.alpha(accent) == 255 && accent != 0) accent else DEFAULT_ACCENT
        } catch (ignored: Throwable) {
            // Older signature builds, or a broken preference: fall through.
            DEFAULT_ACCENT
        }

        /** A dimmed version of a colour, for pressed states. */
        fun fade(color: Int, amount: Float): Int {
            val alpha = Math.round(Color.alpha(color) * amount)
            return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
        }
    }
}
