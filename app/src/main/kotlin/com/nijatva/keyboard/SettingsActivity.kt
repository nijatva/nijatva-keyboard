package com.nijatva.keyboard

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.ScrollView
import com.nijatva.signature.Signature

/**
 * Keyboard settings, plus the two screens every Nijatva app carries.
 *
 * Rows rebuild themselves on every change so the subtitles never lie about the current value.
 * Theme and accent are read from the shared Appearance screen, so a change there shows up here
 * the next time the keyboard opens.
 */
class SettingsActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var theme: Theme
    private lateinit var wordStore: WordStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        wordStore = WordStore(this)
        render()
    }

    private fun render() {
        theme = Theme.of(this, prefs)

        val content = Ui.screen(this, theme).apply {
            setPadding(0, Ui.dp(this@SettingsActivity, 16f), 0, Ui.dp(this@SettingsActivity, 28f))
        }

        content.addView(Ui.heading(this, theme, "Keyboard settings"))

        // ---- Layout
        content.addView(Ui.section(this, theme, "Layout"))
        content.addView(
            Ui.row(
                this, theme, "Language layout",
                "${Layouts.MODE_NAMES[prefs.mode()]} — tap to change",
                View.OnClickListener {
                    prefs.setMode((prefs.mode() + 1) % 3)
                    render()
                },
            ),
            Ui.fill(this, 2),
        )
        content.addView(
            toggle("Number row", "Digits above the letters", prefs.numberRow(), Prefs.KEY_NUMBER_ROW),
            Ui.fill(this, 8),
        )

        // ---- Typing
        content.addView(Ui.section(this, theme, "Typing"))
        content.addView(
            toggle("Auto-capitalise", "Capital at the start of a sentence", prefs.autoCap(), Prefs.KEY_AUTO_CAP),
            Ui.fill(this, 2),
        )
        content.addView(
            toggle(
                "Double-space full stop",
                "Two taps of space give a full stop and a space",
                prefs.doubleSpace(), Prefs.KEY_DOUBLE_SPACE,
            ),
            Ui.fill(this, 8),
        )
        content.addView(
            toggle(
                "Learn words",
                "Suggest words you have already typed. Stays on this device.",
                prefs.learnWords(), Prefs.KEY_LEARN_WORDS,
            ),
            Ui.fill(this, 8),
        )
        content.addView(
            toggle(
                "Space after a suggestion",
                "Add a space when a suggestion is picked",
                prefs.autoSpace(), Prefs.KEY_AUTO_SPACE,
            ),
            Ui.fill(this, 8),
        )
        content.addView(
            Ui.row(
                this, theme, "Learned words",
                "${wordStore.size()} words — tap to clear",
                View.OnClickListener {
                    wordStore.clear()
                    render()
                },
            ),
            Ui.fill(this, 8),
        )

        // ---- Feedback
        content.addView(Ui.section(this, theme, "Feedback"))
        content.addView(
            toggle(
                "Key preview", "Show the letter above the key you press",
                prefs.preview(), Prefs.KEY_PREVIEW,
            ),
            Ui.fill(this, 2),
        )
        content.addView(
            toggle("Sound", "A click on every key", prefs.sound(), Prefs.KEY_SOUND),
            Ui.fill(this, 8),
        )
        content.addView(
            toggle("Vibration", "A short tap on every key", prefs.vibrate(), Prefs.KEY_VIBRATE),
            Ui.fill(this, 8),
        )

        // ---- Look
        content.addView(Ui.section(this, theme, "Look"))
        content.addView(
            Ui.row(
                this, theme, "Key height",
                "${Prefs.HEIGHT_NAMES[prefs.heightIndex()]} — tap to change",
                View.OnClickListener {
                    prefs.setHeightIndex((prefs.heightIndex() + 1) % Prefs.HEIGHTS.size)
                    render()
                },
            ),
            Ui.fill(this, 2),
        )
        content.addView(
            Ui.row(
                this, theme, "Theme",
                "${themeName()} — tap to change",
                View.OnClickListener {
                    prefs.setThemeMode((prefs.themeMode() + 1) % 3)
                    render()
                },
            ),
            Ui.fill(this, 8),
        )

        // ---- Nijatva
        content.addView(Ui.section(this, theme, "Nijatva"))
        content.addView(
            Ui.row(
                this, theme, "Appearance",
                "Theme, accent colour, dynamic colour",
                View.OnClickListener { startActivity(Signature.appearance(this)) },
            ),
            Ui.fill(this, 2),
        )
        content.addView(
            Ui.row(
                this, theme, "Developer",
                "Who made this, and the rest of the suite",
                View.OnClickListener { startActivity(Signature.developer(this)) },
            ),
            Ui.fill(this, 8),
        )

        content.addView(
            Ui.body(
                this, theme,
                "Nijatva Keyboard 1.2 · com.nijatva.keyboard\n" +
                    "No internet permission. Nothing typed here leaves the device.\n" +
                    "GPL-3.0-only · Vasudev Dangaya, India",
            )
        )

        setContentView(ScrollView(this).apply {
            setBackgroundColor(theme.background)
            addView(content)
        })
    }

    /** One toggle row, wired to one preference key. */
    private fun toggle(
        title: String,
        subtitle: String,
        checked: Boolean,
        key: String,
    ): View = Ui.toggle(
        this, theme, title, subtitle, checked,
        CompoundButton.OnCheckedChangeListener { _, isChecked -> prefs.putBoolean(key, isChecked) },
    )

    private fun themeName(): String = when (prefs.themeMode()) {
        Prefs.THEME_LIGHT -> "Light"
        Prefs.THEME_DARK -> "Dark"
        else -> "Follow system"
    }
}
