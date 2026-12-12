package com.nijatva.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.nijatva.signature.Signature;

import java.util.List;

/**
 * First run: enable the keyboard, pick it, then try it in a field on this screen.
 *
 * <p>Two taps, no wizard pages, no "next" buttons to page through. The system owns
 * both steps (Android does not let an app switch itself on), so this screen explains
 * them and then reports back whether they happened.
 *
 * <p>The screen is built once and the two status lines are refreshed on resume — that
 * way coming back from system settings does not wipe whatever was typed in the test
 * field.
 */
public class SetupActivity extends Activity {

    private Theme theme;
    private Prefs prefs;
    private EditText testField;
    private TextView stepOne;
    private TextView stepTwo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        theme = Theme.of(this, prefs);
        setContentView(build());
        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Theme updated = Theme.of(this, prefs);
        if (updated.accent != theme.accent || updated.dark != theme.dark) {
            theme = updated;
            String typed = testField == null ? "" : testField.getText().toString();
            setContentView(build());
            if (testField != null) {
                testField.setText(typed);
            }
        }
        updateStatus();
    }

    private void updateStatus() {
        if (stepOne != null) {
            stepOne.setText(stepOneText());
        }
        if (stepTwo != null) {
            stepTwo.setText(stepTwoText());
        }
    }

    private View build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(theme.background);

        LinearLayout content = Ui.screen(this, theme);
        content.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 28));

        content.addView(Ui.heading(this, theme, "Nijatva Keyboard"));
        content.addView(Ui.body(this, theme,
                "A quiet keyboard for English and Hindi. Hinglish turns what you type in "
                        + "roman letters into Devanagari as you go — namaste becomes नमस्ते. "
                        + "No internet permission, no accounts, no analytics, no dictionary "
                        + "downloads."));

        content.addView(Ui.section(this, theme, "Set up"));
        stepOne = Ui.body(this, theme, stepOneText());
        content.addView(stepOne);
        content.addView(button("1 · Enable Nijatva Keyboard", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            }
        }));
        stepTwo = Ui.body(this, theme, stepTwoText());
        content.addView(stepTwo);
        content.addView(button("2 · Choose Nijatva Keyboard", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                InputMethodManager imm =
                        (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showInputMethodPicker();
                }
            }
        }));

        content.addView(Ui.section(this, theme, "Try it"));
        content.addView(Ui.body(this, theme,
                "Tap the field and type. Switch layouts with the अ / A key on the bottom row; "
                        + "hold it for the system keyboard picker. Drag left on ⌫ to delete a "
                        + "whole word, and tap ☺ for emoji."));
        testField = new EditText(this);
        testField.setHint("Type here — namaste, bharat, hindi …");
        testField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        testField.setTextSize(16f);
        testField.setTextColor(theme.text);
        testField.setHintTextColor(theme.textDim);
        testField.setBackground(Ui.rounded(theme.dark ? 0xFF1B2029 : 0xFFFFFFFF, this));
        testField.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        testField.setMinLines(3);
        testField.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        content.addView(testField, Ui.fill(this, 4));

        content.addView(Ui.section(this, theme, "Settings"));
        content.addView(Ui.row(this, theme, "Keyboard settings",
                "Layout, suggestions, key height, sound, vibration", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(SetupActivity.this, SettingsActivity.class));
                    }
                }), Ui.fill(this, 2));

        content.addView(Ui.section(this, theme, "Nijatva"));
        content.addView(Ui.row(this, theme, "Appearance",
                "Theme, accent colour, dynamic colour", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(Signature.appearance(SetupActivity.this));
                    }
                }), Ui.fill(this, 2));
        content.addView(Ui.row(this, theme, "Developer",
                "Who made this, and the rest of the suite", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(Signature.developer(SetupActivity.this));
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.body(this, theme,
                "Package com.nijatva.keyboard · part of the Nijatva suite · "
                        + "Apache License 2.0"));

        scroll.addView(content);
        return scroll;
    }

    private String stepOneText() {
        return isEnabled()
                ? "Enabled ✓ — Android knows about this keyboard."
                : "Android does not let an app switch itself on. This opens the system list; "
                + "turn Nijatva Keyboard on there.";
    }

    private String stepTwoText() {
        return isCurrent()
                ? "Selected ✓ — this is your keyboard right now."
                : "Then pick it as the active keyboard.";
    }

    private View button(String text, View.OnClickListener click) {
        LinearLayout padded = new LinearLayout(this);
        padded.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 14), Ui.dp(this, 6));
        padded.addView(Ui.button(this, theme, text, click),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        return padded;
    }

    private boolean isEnabled() {
        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) {
            return false;
        }
        List<InputMethodInfo> enabled = imm.getEnabledInputMethodList();
        String id = imeId();
        for (InputMethodInfo info : enabled) {
            if (id.equals(info.getId())) {
                return true;
            }
        }
        return false;
    }

    private boolean isCurrent() {
        String current = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.DEFAULT_INPUT_METHOD);
        return imeId().equals(current);
    }

    private String imeId() {
        return getPackageName() + "/" + NijatvaIme.class.getName();
    }
}
