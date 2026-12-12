package com.nijatva.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.nijatva.signature.Signature

/**
 * First run: enable the keyboard, pick it, then try it in a field on this screen.
 *
 * Two taps, no wizard pages, no "next" buttons to page through. The system owns both steps
 * (Android does not let an app switch itself on), so this screen explains them and then reports
 * back whether they happened.
 *
 * The screen is built once and the two status lines are refreshed on resume — that way coming
 * back from system settings does not wipe whatever was typed in the test field.
 */
class SetupActivity : Activity() {

    private lateinit var theme: Theme
    private lateinit var prefs: Prefs
    private var testField: EditText? = null
    private var stepOne: TextView? = null
    private var stepTwo: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        theme = Theme.of(this, prefs)
        setContentView(build())
        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        val updated = Theme.of(this, prefs)
        if (updated.accent != theme.accent || updated.dark != theme.dark) {
            theme = updated
            val typed = testField?.text?.toString() ?: ""
            setContentView(build())
            testField?.setText(typed)
        }
        updateStatus()
    }

    private fun updateStatus() {
        stepOne?.text = stepOneText()
        stepTwo?.text = stepTwoText()
    }

    private fun build(): View {
        val content = Ui.screen(this, theme).apply {
            setPadding(0, Ui.dp(this@SetupActivity, 16f), 0, Ui.dp(this@SetupActivity, 28f))
        }

        content.addView(Ui.heading(this, theme, "Nijatva Keyboard"))
        content.addView(
            Ui.body(
                this, theme,
                "A quiet keyboard for English and Hindi. Hinglish turns what you type in roman " +
                    "letters into Devanagari as you go — namaste becomes नमस्ते. No internet " +
                    "permission, no accounts, no analytics, no dictionary downloads.",
            )
        )

        content.addView(Ui.section(this, theme, "Set up"))

        stepOne = Ui.body(this, theme, stepOneText())
        content.addView(stepOne)
        content.addView(
            button("1 · Enable Nijatva Keyboard") {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        )

        stepTwo = Ui.body(this, theme, stepTwoText())
        content.addView(stepTwo)
        content.addView(
            button("2 · Choose Nijatva Keyboard") {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                    ?.showInputMethodPicker()
            }
        )

        content.addView(Ui.section(this, theme, "Try it"))
        content.addView(
            Ui.body(
                this, theme,
                "Tap the field and type. Switch layouts with the अ / A key on the bottom row; " +
                    "hold it for the system keyboard picker. Drag left on ⌫ to delete a whole " +
                    "word, and tap ☺ for emoji.",
            )
        )

        testField = EditText(this).apply {
            hint = "Type here — namaste, bharat, hindi …"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            textSize = 16f
            setTextColor(theme.text)
            setHintTextColor(theme.textDim)
            background = Ui.rounded(if (theme.dark) 0xFF1B2029.toInt() else 0xFFFFFFFF.toInt(), this@SetupActivity)
            setPadding(
                Ui.dp(this@SetupActivity, 16f), Ui.dp(this@SetupActivity, 14f),
                Ui.dp(this@SetupActivity, 16f), Ui.dp(this@SetupActivity, 14f),
            )
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
        }
        content.addView(testField, Ui.fill(this, 4))

        content.addView(Ui.section(this, theme, "Settings"))
        content.addView(
            Ui.row(
                this, theme, "Keyboard settings",
                "Layout, suggestions, key height, sound, vibration",
                View.OnClickListener {
                    startActivity(Intent(this@SetupActivity, SettingsActivity::class.java))
                },
            ),
            Ui.fill(this, 2),
        )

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
                "Package com.nijatva.keyboard · part of the Nijatva suite · GPL-3.0-only",
            )
        )

        return ScrollView(this).apply {
            setBackgroundColor(theme.background)
            addView(content)
        }
    }

    private fun stepOneText(): String = if (isEnabled()) {
        "Enabled ✓ — Android knows about this keyboard."
    } else {
        "Android does not let an app switch itself on. This opens the system list; turn Nijatva " +
            "Keyboard on there."
    }

    private fun stepTwoText(): String = if (isCurrent()) {
        "Selected ✓ — this is your keyboard right now."
    } else {
        "Then pick it as the active keyboard."
    }

    private fun button(text: String, click: View.OnClickListener): View {
        val padded = LinearLayout(this)
        padded.setPadding(
            Ui.dp(this, 14f), Ui.dp(this, 6f), Ui.dp(this, 14f), Ui.dp(this, 6f),
        )
        padded.addView(
            Ui.button(this, theme, text, click),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ),
        )
        return padded
    }

    private fun isEnabled(): Boolean {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return false
        val id = imeId()
        return imm.enabledInputMethodList.any { id == it.id }
    }

    private fun isCurrent(): Boolean {
        val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        return imeId() == current
    }

    private fun imeId(): String = "$packageName/${NijatvaIme::class.java.name}"
}
