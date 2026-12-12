package com.nijatva.keyboard;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

import com.nijatva.signature.SignatureTheme;

/**
 * The keyboard's palette.
 *
 * <p>Two fixed palettes and an accent the rest of the suite already owns: when
 * nijatva-core is on the classpath the accent and the light/dark choice come from
 * the shared Appearance screen, so the keyboard matches the other Nijatva apps
 * instead of inventing a third look.
 */
final class Theme {

    /** Saffron, used when the signature kit has no accent of its own. */
    static final int DEFAULT_ACCENT = 0xFFE8A33D;

    final boolean dark;
    final int accent;
    final int background;
    final int key;
    final int keyPressed;
    final int keyFunction;
    final int keyFunctionPressed;
    final int text;
    final int textDim;
    final int strip;
    final int stripText;

    private Theme(boolean dark, int accent) {
        this.dark = dark;
        this.accent = accent;
        if (dark) {
            background = 0xFF12161C;
            key = 0xFF272D36;
            keyPressed = 0xFF3D4552;
            keyFunction = 0xFF1B2029;
            keyFunctionPressed = 0xFF323A46;
            text = 0xFFF3F5F8;
            textDim = 0xFF8A93A3;
            strip = 0xFF181D25;
            stripText = 0xFFE8A33D;
        } else {
            background = 0xFFEFF2F7;
            key = 0xFFFFFFFF;
            keyPressed = 0xFFD5DCE7;
            keyFunction = 0xFFDDE3EC;
            keyFunctionPressed = 0xFFC3CCD9;
            text = 0xFF14181F;
            textDim = 0xFF6B7482;
            strip = 0xFFE4E9F1;
            stripText = 0xFF9A5B00;
        }
    }

    static Theme of(Context context, Prefs prefs) {
        int mode = prefs.themeMode();
        boolean dark;
        if (mode == Prefs.THEME_LIGHT) {
            dark = false;
        } else if (mode == Prefs.THEME_DARK) {
            dark = true;
        } else {
            int night = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            dark = night == Configuration.UI_MODE_NIGHT_YES;
        }
        return new Theme(dark, accentOf(context));
    }

    /** The suite's accent, or saffron when the signature kit is not answering. */
    static int accentOf(Context context) {
        try {
            int accent = SignatureTheme.accent(context);
            if (Color.alpha(accent) == 255 && accent != 0) {
                return accent;
            }
        } catch (Throwable ignored) {
            // Older signature builds, or a broken preference: fall through.
        }
        return DEFAULT_ACCENT;
    }

    /** A dimmed version of a colour, for pressed states. */
    static int fade(int color, float amount) {
        int alpha = Math.round(Color.alpha(color) * amount);
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
