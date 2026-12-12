package com.nijatva.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * The input method service: state, text insertion, and the Hinglish buffer.
 *
 * <p>Everything visible is one {@link KeyboardView} plus a suggestion strip above it.
 * The interesting part is {@link #buffer}: in Hinglish mode the roman letters stay in
 * a composing region, and every keystroke re-renders the whole word as Devanagari —
 * so the text under the cursor is always the Hindi you meant, not a roman string you
 * have to convert afterwards. Space, enter or punctuation closes the word.
 *
 * <p>Three behaviours are worth naming because every keyboard has them and they are
 * easy to get wrong:
 * <ul>
 *   <li>a composing region can be taken away at any time — by the app, by the user
 *       tapping elsewhere — so {@link #onUpdateSelection} drops the buffer the moment
 *       the region is gone instead of writing into the wrong place;</li>
 *   <li>switching layout has to <i>finish</i> the word first, otherwise the next
 *       character silently replaces it;</li>
 *   <li>the enter key should say what it will do (Send, Search, Done), because that is
 *       what the editor asked for.</li>
 * </ul>
 */
public class NijatvaIme extends InputMethodService implements KeyboardView.Listener {

    private Prefs prefs;
    private Theme theme;
    private WordStore wordStore;

    private LinearLayout root;
    private LinearLayout strip;
    private KeyboardView keyboardView;

    private int mode = Layouts.MODE_ENGLISH;
    private boolean shift;
    private boolean caps;
    private boolean symbols;
    private int symbolPage;
    private boolean emojiBoard;
    private int emojiPage;
    private boolean numeric;

    /** Roman letters typed so far in the current word, Hinglish mode only. */
    private final StringBuilder buffer = new StringBuilder();
    /** Latin letters typed so far in the current word, English mode only. */
    private final StringBuilder latinWord = new StringBuilder();

    private long lastSpaceAt;
    private boolean lastWasSpace;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = new Prefs(this);
        theme = Theme.of(this, prefs);
        wordStore = new WordStore(this);
    }

    // ------------------------------------------------------------ the view

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.background);

        strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(10), 0, dp(10), 0);
        strip.setBackgroundColor(theme.strip);
        root.addView(strip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));

        keyboardView = new KeyboardView(this);
        keyboardView.setListener(this);
        keyboardView.setPrefs(prefs);
        keyboardView.setTheme(theme);
        root.addView(keyboardView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        mode = prefs.mode();
        refreshKeyboard();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        prefs = new Prefs(this);
        theme = Theme.of(this, prefs);
        mode = prefs.mode();
        shift = false;
        caps = false;
        symbols = false;
        symbolPage = 0;
        emojiBoard = false;
        emojiPage = 0;
        numeric = isNumericField(info);
        buffer.setLength(0);
        latinWord.setLength(0);
        lastWasSpace = false;
        if (root != null) {
            root.setBackgroundColor(theme.background);
        }
        if (strip != null) {
            strip.setBackgroundColor(theme.strip);
        }
        if (keyboardView != null) {
            keyboardView.setPrefs(prefs);
            keyboardView.setTheme(theme);
        }
        // An empty field with auto-capitalisation on starts shifted, like every other
        // keyboard: the first letter of a message is a capital.
        if (mode == Layouts.MODE_ENGLISH && prefs.autoCap() && !numeric) {
            InputConnection ic = getCurrentInputConnection();
            CharSequence before = ic == null ? null : ic.getTextBeforeCursor(1, 0);
            if (before == null || before.length() == 0) {
                shift = true;
            }
        }
        refreshKeyboard();
    }

    @Override
    public void onFinishInput() {
        buffer.setLength(0);
        latinWord.setLength(0);
        lastWasSpace = false;
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.finishComposingText();
        }
        super.onFinishInput();
    }

    /**
     * The composing region is the app's to take away. If it is gone while we still hold
     * roman letters, writing them back would land in the wrong place — drop them.
     */
    @Override
    public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart,
                                  int newSelEnd, int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd,
                candidatesStart, candidatesEnd);
        if (buffer.length() > 0 && candidatesStart < 0) {
            buffer.setLength(0);
            refreshStrip();
        }
    }

    private boolean isNumericField(EditorInfo info) {
        if (info == null) {
            return false;
        }
        int type = info.inputType & InputType.TYPE_MASK_CLASS;
        return type == InputType.TYPE_CLASS_NUMBER
                || type == InputType.TYPE_CLASS_PHONE
                || type == InputType.TYPE_CLASS_DATETIME;
    }

    /** What the enter key will do, in the word the editor used for it. */
    private String enterLabel() {
        EditorInfo info = getCurrentInputEditorInfo();
        if (info == null) {
            return "Enter";
        }
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        boolean noEnterAction = (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        if (noEnterAction) {
            return "Enter";
        }
        switch (action) {
            case EditorInfo.IME_ACTION_SEND:
                return "Send";
            case EditorInfo.IME_ACTION_SEARCH:
                return "Search";
            case EditorInfo.IME_ACTION_GO:
                return "Go";
            case EditorInfo.IME_ACTION_NEXT:
                return "Next";
            case EditorInfo.IME_ACTION_DONE:
                return "Done";
            default:
                return "Enter";
        }
    }

    private void refreshKeyboard() {
        if (keyboardView == null) {
            return;
        }
        String enter = enterLabel();
        KeyboardDef def;
        if (numeric) {
            def = Layouts.numberPad(enter);
        } else if (emojiBoard) {
            def = Layouts.emoji(emojiPage, enter);
        } else if (symbols) {
            def = Layouts.symbols(symbolPage, enter);
        } else if (mode == Layouts.MODE_HINGLISH) {
            def = Layouts.hinglish(shift || caps, prefs.numberRow(), enter);
        } else if (mode == Layouts.MODE_HINDI) {
            def = Layouts.hindi(prefs.numberRow(), enter);
        } else {
            def = Layouts.english(shift || caps, prefs.numberRow(), enter);
        }
        keyboardView.setShiftActive(shift || caps);
        keyboardView.setDef(def);
        refreshStrip();
    }

    // ------------------------------------------------------------- typing

    @Override
    public void onText(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        lastWasSpace = false;

        if (emojiBoard) {
            // Emoji are not part of a word: commit and stay on the board.
            ic.commitText(text, 1);
            return;
        }

        boolean hinglish = mode == Layouts.MODE_HINGLISH && !numeric && !symbols;
        if (hinglish && isRoman(text)) {
            buffer.append(text);
            ic.setComposingText(Transliterator.convert(buffer.toString()), 1);
            refreshStrip();
        } else if (hinglish) {
            commitBuffer(ic, "");
            ic.commitText(text, 1);
            afterSeparator(text);
        } else {
            ic.commitText(text, 1);
            if (mode == Layouts.MODE_ENGLISH && isLetter(text)) {
                latinWord.append(text);
                refreshStrip();
            } else {
                afterSeparator(text);
            }
        }
        consumeShift();
    }

    @Override
    public void onKey(Key key) {
        switch (key.type) {
            case Key.SHIFT:
                if (caps) {
                    caps = false;
                    shift = false;
                } else {
                    shift = !shift;
                }
                refreshKeyboard();
                break;
            case Key.DELETE:
                lastWasSpace = false;
                deleteOne();
                break;
            case Key.ENTER:
                enter();
                break;
            case Key.SPACE:
                space();
                break;
            case Key.LANGUAGE:
                cycleMode();
                break;
            case Key.SYMBOLS:
                flush();
                symbols = true;
                symbolPage = 0;
                emojiBoard = false;
                refreshKeyboard();
                break;
            case Key.SYMBOLS_PAGE:
                symbolPage = 1 - symbolPage;
                refreshKeyboard();
                break;
            case Key.EMOJI:
                flush();
                emojiBoard = true;
                symbols = false;
                refreshKeyboard();
                break;
            case Key.EMOJI_PAGE:
                emojiPage = (emojiPage + 1) % Layouts.emojiPages();
                refreshKeyboard();
                break;
            case Key.ALPHA:
                symbols = false;
                emojiBoard = false;
                refreshKeyboard();
                break;
            case Key.PASTE:
                paste();
                break;
            case Key.COPY:
                performEditorAction(android.R.id.copy);
                break;
            case Key.SELECT_ALL:
                performEditorAction(android.R.id.selectAll);
                break;
            default:
                break;
        }
    }

    @Override
    public void onKeyLongPress(Key key) {
        if (key.type == Key.LANGUAGE) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showInputMethodPicker();
            }
        } else if (key.type == Key.SHIFT) {
            caps = true;
            shift = false;
            refreshKeyboard();
        }
    }

    /** A leftward drag on the delete key: remove the whole word before the cursor. */
    @Override
    public void onDeleteWord() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        lastWasSpace = false;
        if (buffer.length() > 0) {
            buffer.setLength(0);
            ic.setComposingText("", 1);
            ic.finishComposingText();
            refreshStrip();
            return;
        }
        latinWord.setLength(0);
        CharSequence before = ic.getTextBeforeCursor(48, 0);
        if (before == null || before.length() == 0) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
            return;
        }
        int count = 0;
        int i = before.length() - 1;
        while (i >= 0 && Character.isWhitespace(before.charAt(i))) {
            i--;
            count++;
        }
        while (i >= 0 && !Character.isWhitespace(before.charAt(i))) {
            i--;
            count++;
        }
        if (count == 0) {
            count = 1;
        }
        ic.deleteSurroundingText(count, 0);
    }

    private void consumeShift() {
        if (shift && !caps) {
            shift = false;
            refreshKeyboard();
        }
    }

    /** Turns the next letter into a capital, if this layout has capitals at all. */
    private void capitaliseNext() {
        if (mode == Layouts.MODE_ENGLISH && !caps) {
            shift = true;
            refreshKeyboard();
        }
    }

    private void deleteOne() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        if (buffer.length() > 0) {
            buffer.deleteCharAt(buffer.length() - 1);
            if (buffer.length() > 0) {
                ic.setComposingText(Transliterator.convert(buffer.toString()), 1);
            } else {
                ic.setComposingText("", 1);
                ic.finishComposingText();
            }
            refreshStrip();
            return;
        }
        if (latinWord.length() > 0) {
            latinWord.deleteCharAt(latinWord.length() - 1);
            refreshStrip();
        }
        CharSequence selected = ic.getSelectedText(0);
        if (selected != null && selected.length() > 0) {
            ic.commitText("", 1);
            return;
        }
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
    }

    private void space() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean secondTap = prefs.doubleSpace()
                && lastWasSpace
                && now - lastSpaceAt < 600
                && buffer.length() == 0
                && latinWord.length() == 0;

        if (secondTap) {
            // Two taps of space make a full stop — the shortcut every phone keyboard has.
            ic.deleteSurroundingText(1, 0);
            ic.commitText(". ", 1);
            lastWasSpace = false;
            lastSpaceAt = now;
            if (prefs.autoCap()) {
                capitaliseNext();
            }
            return;
        }

        lastSpaceAt = now;
        lastWasSpace = true;
        if (buffer.length() > 0) {
            commitBuffer(ic, " ");
        } else {
            finishLatinWord();
            ic.commitText(" ", 1);
        }
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        lastWasSpace = false;
        if (buffer.length() > 0) {
            commitBuffer(ic, "");
        }
        finishLatinWord();
        EditorInfo info = getCurrentInputEditorInfo();
        int action = info == null ? EditorInfo.IME_ACTION_NONE
                : info.imeOptions & EditorInfo.IME_MASK_ACTION;
        boolean noEnterAction = info != null
                && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        if (action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED
                && !noEnterAction) {
            sendDefaultEditorAction(true);
        } else {
            ic.commitText("\n", 1);
            if (prefs.autoCap()) {
                capitaliseNext();
            }
        }
    }

    private void cycleMode() {
        flush();
        mode = (mode + 1) % 3;
        prefs.setMode(mode);
        shift = false;
        caps = false;
        symbols = false;
        emojiBoard = false;
        refreshKeyboard();
    }

    /** Finishes whatever word is in progress — used before any layout switch. */
    private void flush() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null && buffer.length() > 0) {
            commitBuffer(ic, "");
        }
        finishLatinWord();
    }

    private void finishLatinWord() {
        if (latinWord.length() > 0) {
            if (prefs.learnWords()) {
                wordStore.record(latinWord.toString());
            }
            latinWord.setLength(0);
            refreshStrip();
        }
    }

    /** Records the word and decides whether the next letter is a capital. */
    private void afterSeparator(String text) {
        finishLatinWord();
        if (prefs.autoCap() && mode == Layouts.MODE_ENGLISH && text.length() > 0) {
            char last = text.charAt(text.length() - 1);
            if (last == '.' || last == '!' || last == '?' || last == '\n') {
                capitaliseNext();
            }
        }
    }

    private void commitBuffer(InputConnection ic, String suffix) {
        if (buffer.length() == 0) {
            if (!suffix.isEmpty()) {
                ic.commitText(suffix, 1);
            }
            return;
        }
        String devanagari = Transliterator.convert(buffer.toString());
        buffer.setLength(0);
        ic.commitText(devanagari + suffix, 1);
        refreshStrip();
    }

    // ------------------------------------------------------------ clipboard

    private void paste() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null || !clipboard.hasPrimaryClip()) {
            return;
        }
        ClipData clip = clipboard.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) {
            return;
        }
        CharSequence text = clip.getItemAt(0).coerceToText(this);
        if (text != null && text.length() > 0) {
            ic.commitText(text, 1);
        }
    }

    private void performEditorAction(int actionId) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.performContextMenuAction(actionId);
        }
    }

    private static boolean isRoman(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean letter = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
            if (!letter) {
                return false;
            }
        }
        return true;
    }

    private static boolean isLetter(String text) {
        return text.length() == 1 && Character.isLetter(text.charAt(0));
    }

    // ---------------------------------------------------- suggestion strip

    private void refreshStrip() {
        if (strip == null || theme == null) {
            return;
        }
        strip.removeAllViews();
        if (numeric || symbols || emojiBoard) {
            strip.setVisibility(View.GONE);
            return;
        }
        if (mode == Layouts.MODE_HINGLISH) {
            hinglishStrip();
        } else if (mode == Layouts.MODE_ENGLISH) {
            englishStrip();
        } else {
            strip.setVisibility(View.GONE);
        }
    }

    private void hinglishStrip() {
        strip.setVisibility(View.VISIBLE);
        if (buffer.length() == 0) {
            addHint("Hinglish · namaste → नमस्ते");
            return;
        }
        for (final String candidate : Transliterator.candidates(buffer.toString())) {
            addChip(candidate, true, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    commitCandidate(candidate);
                }
            });
        }
    }

    private void englishStrip() {
        if (latinWord.length() < 2) {
            strip.setVisibility(View.GONE);
            return;
        }
        List<String> suggestions = wordStore.suggest(latinWord.toString(), 3);
        if (suggestions.isEmpty()) {
            strip.setVisibility(View.GONE);
            return;
        }
        strip.setVisibility(View.VISIBLE);
        for (final String word : suggestions) {
            addChip(word, false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    commitSuggestion(word);
                }
            });
        }
    }

    private void addHint(String text) {
        TextView hint = new TextView(this);
        hint.setText(text);
        hint.setTextSize(12f);
        hint.setTextColor(theme.textDim);
        strip.addView(hint);
    }

    private void addChip(final String text, boolean accent, View.OnClickListener click) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setTextSize(18f);
        chip.setTextColor(accent ? theme.stripText : theme.text);
        chip.setPadding(dp(12), dp(4), dp(12), dp(4));
        chip.setOnClickListener(click);
        strip.addView(chip);
    }

    private void commitCandidate(String candidate) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        buffer.setLength(0);
        ic.commitText(candidate, 1);
        refreshStrip();
    }

    /** Replaces the word being typed with a suggestion, then adds a space. */
    private void commitSuggestion(String word) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        int length = latinWord.length();
        CharSequence before = length == 0 ? null : ic.getTextBeforeCursor(length, 0);
        boolean intact = before != null && before.length() == length
                && before.toString().equalsIgnoreCase(latinWord.toString());
        if (intact) {
            ic.deleteSurroundingText(length, 0);
        }
        String suffix = prefs.autoSpace() ? " " : "";
        ic.commitText(word + suffix, 1);
        latinWord.setLength(0);
        lastWasSpace = false;
        refreshStrip();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
