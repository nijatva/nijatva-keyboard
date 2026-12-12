package com.nijatva.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.nijatva.signature.Signature;

/**
 * Keyboard settings, plus the two screens every Nijatva app carries.
 *
 * <p>Rows rebuild themselves on every change so the subtitles never lie about the
 * current value. Theme and accent are read from the shared Appearance screen, so a
 * change there shows up here the next time the keyboard opens.
 */
public class SettingsActivity extends Activity {

    private Prefs prefs;
    private Theme theme;
    private WordStore wordStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        wordStore = new WordStore(this);
        render();
    }

    private void render() {
        theme = Theme.of(this, prefs);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(theme.background);
        LinearLayout content = Ui.screen(this, theme);
        content.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 28));

        content.addView(Ui.heading(this, theme, "Keyboard settings"));

        content.addView(Ui.section(this, theme, "Layout"));
        content.addView(Ui.row(this, theme, "Language layout",
                Layouts.MODE_NAMES[prefs.mode()] + " — tap to change",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        prefs.setMode((prefs.mode() + 1) % 3);
                        render();
                    }
                }), Ui.fill(this, 2));

        content.addView(Ui.toggle(this, theme, "Number row",
                "Digits above the letters",
                prefs.numberRow(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_NUMBER_ROW, isChecked);
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.section(this, theme, "Typing"));
        content.addView(Ui.toggle(this, theme, "Auto-capitalise",
                "Capital at the start of a sentence",
                prefs.autoCap(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_AUTO_CAP, isChecked);
                    }
                }), Ui.fill(this, 2));

        content.addView(Ui.toggle(this, theme, "Double-space full stop",
                "Two taps of space give a full stop and a space",
                prefs.doubleSpace(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_DOUBLE_SPACE, isChecked);
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.toggle(this, theme, "Learn words",
                "Suggest words you have already typed. Stays on this device.",
                prefs.learnWords(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_LEARN_WORDS, isChecked);
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.toggle(this, theme, "Space after a suggestion",
                "Add a space when a suggestion is picked",
                prefs.autoSpace(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_AUTO_SPACE, isChecked);
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.row(this, theme, "Learned words",
                wordStore.size() + " words — tap to clear", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        wordStore.clear();
                        render();
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.section(this, theme, "Feedback"));
        content.addView(Ui.toggle(this, theme, "Key preview",
                "Show the letter above the key you press",
                prefs.preview(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_PREVIEW, isChecked);
                    }
                }), Ui.fill(this, 2));

        content.addView(Ui.toggle(this, theme, "Sound",
                "A click on every key",
                prefs.sound(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_SOUND, isChecked);
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.toggle(this, theme, "Vibration",
                "A short tap on every key",
                prefs.vibrate(), new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.putBoolean(Prefs.KEY_VIBRATE, isChecked);
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.section(this, theme, "Look"));
        content.addView(Ui.row(this, theme, "Key height",
                Prefs.HEIGHT_NAMES[prefs.heightIndex()] + " — tap to change",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        prefs.setHeightIndex((prefs.heightIndex() + 1) % Prefs.HEIGHTS.length);
                        render();
                    }
                }), Ui.fill(this, 2));

        content.addView(Ui.row(this, theme, "Theme",
                themeName() + " — tap to change",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        prefs.setThemeMode((prefs.themeMode() + 1) % 3);
                        render();
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.section(this, theme, "Nijatva"));
        content.addView(Ui.row(this, theme, "Appearance",
                "Theme, accent colour, dynamic colour", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(Signature.appearance(SettingsActivity.this));
                    }
                }), Ui.fill(this, 2));
        content.addView(Ui.row(this, theme, "Developer",
                "Who made this, and the rest of the suite", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(Signature.developer(SettingsActivity.this));
                    }
                }), Ui.fill(this, 8));

        content.addView(Ui.body(this, theme,
                "Nijatva Keyboard 1.1 · com.nijatva.keyboard\n"
                        + "No internet permission. Nothing typed here leaves the device.\n"
                        + "Apache License 2.0 · Vasudev Dangaya, India"));

        scroll.addView(content);
        setContentView(scroll);
    }

    private String themeName() {
        switch (prefs.themeMode()) {
            case Prefs.THEME_LIGHT:
                return "Light";
            case Prefs.THEME_DARK:
                return "Dark";
            default:
                return "Follow system";
        }
    }
}
