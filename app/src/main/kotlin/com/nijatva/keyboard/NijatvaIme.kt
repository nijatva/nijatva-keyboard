package com.nijatva.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * The input method service: state, text insertion, and the Hinglish buffer.
 *
 * Everything visible is one [KeyboardView] plus a suggestion strip above it. The interesting
 * part is [buffer]: in Hinglish mode the roman letters stay in a composing region, and every
 * keystroke re-renders the whole word as Devanagari — so the text under the cursor is always the
 * Hindi you meant, not a roman string you have to convert afterwards. Space, enter or
 * punctuation closes the word.
 *
 * Three behaviours are worth naming because every keyboard has them and they are easy to get
 * wrong:
 *
 *  - a composing region can be taken away at any time — by the app, by the user tapping
 *    elsewhere — so [onUpdateSelection] drops the buffer the moment the region is gone instead of
 *    writing into the wrong place;
 *  - switching layout has to *finish* the word first, otherwise the next character silently
 *    replaces it;
 *  - the enter key should say what it will do (Send, Search, Done), because that is what the
 *    editor asked for.
 */
class NijatvaIme : InputMethodService(), KeyboardView.Listener {

    private lateinit var prefs: Prefs
    private lateinit var theme: Theme
    private lateinit var wordStore: WordStore

    private var root: LinearLayout? = null
    private var strip: LinearLayout? = null
    private var keyboardView: KeyboardView? = null

    private var mode = Layouts.MODE_ENGLISH
    private var shift = false
    private var caps = false
    private var symbols = false
    private var symbolPage = 0
    private var emojiBoard = false
    private var emojiPage = 0
    private var numeric = false

    /** Roman letters typed so far in the current word, Hinglish mode only. */
    private val buffer = StringBuilder()

    /** Latin letters typed so far in the current word, English mode only. */
    private val latinWord = StringBuilder()

    private var lastSpaceAt = 0L
    private var lastWasSpace = false

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        theme = Theme.of(this, prefs)
        wordStore = WordStore(this)
    }

    // ------------------------------------------------------------ the view

    override fun onCreateInputView(): View {
        val newRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(theme.background)
        }

        val newStrip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), 0, dp(10), 0)
            setBackgroundColor(theme.strip)
        }
        newRoot.addView(
            newStrip,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38)),
        )

        val view = KeyboardView(this).apply {
            setListener(this@NijatvaIme)
            setPrefs(prefs)
            setTheme(theme)
        }
        newRoot.addView(
            view,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )

        root = newRoot
        strip = newStrip
        keyboardView = view

        mode = prefs.mode()
        refreshKeyboard()
        return newRoot
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        prefs = Prefs(this)
        theme = Theme.of(this, prefs)
        mode = prefs.mode()
        shift = false
        caps = false
        symbols = false
        symbolPage = 0
        emojiBoard = false
        emojiPage = 0
        numeric = isNumericField(info)
        buffer.setLength(0)
        latinWord.setLength(0)
        lastWasSpace = false

        root?.setBackgroundColor(theme.background)
        strip?.setBackgroundColor(theme.strip)
        keyboardView?.setPrefs(prefs)
        keyboardView?.setTheme(theme)

        // An empty field with auto-capitalisation on starts shifted, like every other keyboard:
        // the first letter of a message is a capital.
        if (mode == Layouts.MODE_ENGLISH && prefs.autoCap() && !numeric) {
            val before = currentInputConnection?.getTextBeforeCursor(1, 0)
            if (before == null || before.isEmpty()) shift = true
        }
        refreshKeyboard()
    }

    override fun onFinishInput() {
        buffer.setLength(0)
        latinWord.setLength(0)
        lastWasSpace = false
        currentInputConnection?.finishComposingText()
        super.onFinishInput()
    }

    /**
     * The composing region is the app's to take away. If it is gone while we still hold roman
     * letters, writing them back would land in the wrong place — drop them.
     */
    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(
            oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd,
        )
        if (buffer.isNotEmpty() && candidatesStart < 0) {
            buffer.setLength(0)
            refreshStrip()
        }
    }

    private fun isNumericField(info: EditorInfo?): Boolean {
        if (info == null) return false
        return when (info.inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE,
            InputType.TYPE_CLASS_DATETIME,
            -> true
            else -> false
        }
    }

    /** What the enter key will do, in the word the editor used for it. */
    private fun enterLabel(): String {
        val info = currentInputEditorInfo ?: return "Enter"
        if (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0) return "Enter"
        return when (info.imeOptions and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "Enter"
        }
    }

    private fun refreshKeyboard() {
        val view = keyboardView ?: return
        val enter = enterLabel()

        val def = when {
            numeric -> Layouts.numberPad(enter)
            emojiBoard -> Layouts.emoji(emojiPage, enter)
            symbols -> Layouts.symbols(symbolPage, enter)
            mode == Layouts.MODE_HINGLISH -> Layouts.hinglish(shift || caps, prefs.numberRow(), enter)
            mode == Layouts.MODE_HINDI -> Layouts.hindi(prefs.numberRow(), enter)
            else -> Layouts.english(shift || caps, prefs.numberRow(), enter)
        }

        view.setShiftActive(shift || caps)
        view.setDef(def)
        refreshStrip()
    }

    // ------------------------------------------------------------- typing

    override fun onText(text: String) {
        if (text.isEmpty()) return
        val ic = currentInputConnection ?: return
        lastWasSpace = false

        if (emojiBoard) {
            // Emoji are not part of a word: commit and stay on the board.
            ic.commitText(text, 1)
            return
        }

        val hinglish = mode == Layouts.MODE_HINGLISH && !numeric && !symbols
        when {
            hinglish && isRoman(text) -> {
                buffer.append(text)
                ic.setComposingText(Transliterator.convert(buffer.toString()), 1)
                refreshStrip()
            }
            hinglish -> {
                commitBuffer(ic, "")
                ic.commitText(text, 1)
                afterSeparator(text)
            }
            else -> {
                ic.commitText(text, 1)
                if (mode == Layouts.MODE_ENGLISH && isLetter(text)) {
                    latinWord.append(text)
                    refreshStrip()
                } else {
                    afterSeparator(text)
                }
            }
        }
        consumeShift()
    }

    override fun onKey(key: Key) {
        when (key.type) {
            Key.SHIFT -> {
                if (caps) {
                    caps = false
                    shift = false
                } else {
                    shift = !shift
                }
                refreshKeyboard()
            }
            Key.DELETE -> {
                lastWasSpace = false
                deleteOne()
            }
            Key.ENTER -> enter()
            Key.SPACE -> space()
            Key.LANGUAGE -> cycleMode()
            Key.SYMBOLS -> {
                flush()
                symbols = true
                symbolPage = 0
                emojiBoard = false
                refreshKeyboard()
            }
            Key.SYMBOLS_PAGE -> {
                symbolPage = 1 - symbolPage
                refreshKeyboard()
            }
            Key.EMOJI -> {
                flush()
                emojiBoard = true
                symbols = false
                refreshKeyboard()
            }
            Key.EMOJI_PAGE -> {
                emojiPage = (emojiPage + 1) % Layouts.emojiPages()
                refreshKeyboard()
            }
            Key.ALPHA -> {
                symbols = false
                emojiBoard = false
                refreshKeyboard()
            }
            Key.PASTE -> paste()
            Key.COPY -> performEditorAction(android.R.id.copy)
            Key.SELECT_ALL -> performEditorAction(android.R.id.selectAll)
            else -> Unit
        }
    }

    override fun onKeyLongPress(key: Key) {
        when (key.type) {
            Key.LANGUAGE -> {
                (getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager)
                    ?.showInputMethodPicker()
            }
            Key.SHIFT -> {
                caps = true
                shift = false
                refreshKeyboard()
            }
            else -> Unit
        }
    }

    /** A leftward drag on the delete key: remove the whole word before the cursor. */
    override fun onDeleteWord() {
        val ic = currentInputConnection ?: return
        lastWasSpace = false

        if (buffer.isNotEmpty()) {
            buffer.setLength(0)
            ic.setComposingText("", 1)
            ic.finishComposingText()
            refreshStrip()
            return
        }

        latinWord.setLength(0)
        val before = ic.getTextBeforeCursor(48, 0)
        if (before.isNullOrEmpty()) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        var count = 0
        var i = before.length - 1
        while (i >= 0 && before[i].isWhitespace()) {
            i--
            count++
        }
        while (i >= 0 && !before[i].isWhitespace()) {
            i--
            count++
        }
        if (count == 0) count = 1
        ic.deleteSurroundingText(count, 0)
    }

    private fun consumeShift() {
        if (shift && !caps) {
            shift = false
            refreshKeyboard()
        }
    }

    /** Turns the next letter into a capital, if this layout has capitals at all. */
    private fun capitaliseNext() {
        if (mode == Layouts.MODE_ENGLISH && !caps) {
            shift = true
            refreshKeyboard()
        }
    }

    private fun deleteOne() {
        val ic = currentInputConnection ?: return

        if (buffer.isNotEmpty()) {
            buffer.deleteCharAt(buffer.length - 1)
            if (buffer.isNotEmpty()) {
                ic.setComposingText(Transliterator.convert(buffer.toString()), 1)
            } else {
                ic.setComposingText("", 1)
                ic.finishComposingText()
            }
            refreshStrip()
            return
        }

        if (latinWord.isNotEmpty()) {
            latinWord.deleteCharAt(latinWord.length - 1)
            refreshStrip()
        }

        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
    }

    private fun space() {
        val ic = currentInputConnection ?: return
        val now = System.currentTimeMillis()
        val secondTap = prefs.doubleSpace() && lastWasSpace && now - lastSpaceAt < 600 &&
            buffer.isEmpty() && latinWord.isEmpty()

        if (secondTap) {
            // Two taps of space make a full stop — the shortcut every phone keyboard has.
            ic.deleteSurroundingText(1, 0)
            ic.commitText(". ", 1)
            lastWasSpace = false
            lastSpaceAt = now
            if (prefs.autoCap()) capitaliseNext()
            return
        }

        lastSpaceAt = now
        lastWasSpace = true
        if (buffer.isNotEmpty()) {
            commitBuffer(ic, " ")
        } else {
            finishLatinWord()
            ic.commitText(" ", 1)
        }
    }

    private fun enter() {
        val ic = currentInputConnection ?: return
        lastWasSpace = false
        if (buffer.isNotEmpty()) commitBuffer(ic, "")
        finishLatinWord()

        val info = currentInputEditorInfo
        val action = if (info == null) EditorInfo.IME_ACTION_NONE
        else info.imeOptions and EditorInfo.IME_MASK_ACTION
        val noEnterAction = info != null &&
            (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0

        if (action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED &&
            !noEnterAction
        ) {
            sendDefaultEditorAction(true)
        } else {
            ic.commitText("\n", 1)
            if (prefs.autoCap()) capitaliseNext()
        }
    }

    private fun cycleMode() {
        flush()
        mode = (mode + 1) % 3
        prefs.setMode(mode)
        shift = false
        caps = false
        symbols = false
        emojiBoard = false
        refreshKeyboard()
    }

    /** Finishes whatever word is in progress — used before any layout switch. */
    private fun flush() {
        val ic = currentInputConnection
        if (ic != null && buffer.isNotEmpty()) commitBuffer(ic, "")
        finishLatinWord()
    }

    private fun finishLatinWord() {
        if (latinWord.isNotEmpty()) {
            if (prefs.learnWords()) wordStore.record(latinWord.toString())
            latinWord.setLength(0)
            refreshStrip()
        }
    }

    /** Records the word and decides whether the next letter is a capital. */
    private fun afterSeparator(text: String) {
        finishLatinWord()
        if (prefs.autoCap() && mode == Layouts.MODE_ENGLISH && text.isNotEmpty()) {
            when (text.last()) {
                '.', '!', '?', '\n' -> capitaliseNext()
            }
        }
    }

    private fun commitBuffer(ic: InputConnection, suffix: String) {
        if (buffer.isEmpty()) {
            if (suffix.isNotEmpty()) ic.commitText(suffix, 1)
            return
        }
        val devanagari = Transliterator.convert(buffer.toString())
        buffer.setLength(0)
        ic.commitText(devanagari + suffix, 1)
        refreshStrip()
    }

    // ------------------------------------------------------------ clipboard

    private fun paste() {
        val ic = currentInputConnection ?: return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        if (!clipboard.hasPrimaryClip()) return
        val clip: ClipData = clipboard.primaryClip ?: return
        if (clip.itemCount == 0) return
        val text = clip.getItemAt(0).coerceToText(this)
        if (!text.isNullOrEmpty()) ic.commitText(text, 1)
    }

    private fun performEditorAction(actionId: Int) {
        currentInputConnection?.performContextMenuAction(actionId)
    }

    // ---------------------------------------------------- suggestion strip

    private fun refreshStrip() {
        val stripView = strip ?: return
        stripView.removeAllViews()

        if (numeric || symbols || emojiBoard) {
            stripView.visibility = View.GONE
            return
        }
        when (mode) {
            Layouts.MODE_HINGLISH -> hinglishStrip()
            Layouts.MODE_ENGLISH -> englishStrip()
            else -> stripView.visibility = View.GONE
        }
    }

    private fun hinglishStrip() {
        val stripView = strip ?: return
        stripView.visibility = View.VISIBLE
        if (buffer.isEmpty()) {
            addHint("Hinglish · namaste → नमस्ते")
            return
        }
        for (candidate in Transliterator.candidates(buffer.toString())) {
            addChip(candidate, accent = true) { commitCandidate(candidate) }
        }
    }

    private fun englishStrip() {
        val stripView = strip ?: return
        if (latinWord.length < 2) {
            stripView.visibility = View.GONE
            return
        }
        val suggestions = wordStore.suggest(latinWord.toString(), 3)
        if (suggestions.isEmpty()) {
            stripView.visibility = View.GONE
            return
        }
        stripView.visibility = View.VISIBLE
        for (word in suggestions) {
            addChip(word, accent = false) { commitSuggestion(word) }
        }
    }

    private fun addHint(text: String) {
        val hint = TextView(this).apply {
            setText(text)
            textSize = 12f
            setTextColor(theme.textDim)
        }
        strip?.addView(hint)
    }

    private fun addChip(text: String, accent: Boolean, click: () -> Unit) {
        val chip = TextView(this).apply {
            setText(text)
            textSize = 18f
            setTextColor(if (accent) theme.stripText else theme.text)
            setPadding(dp(12), dp(4), dp(12), dp(4))
            setOnClickListener { click() }
        }
        strip?.addView(chip)
    }

    private fun commitCandidate(candidate: String) {
        val ic = currentInputConnection ?: return
        buffer.setLength(0)
        ic.commitText(candidate, 1)
        refreshStrip()
    }

    /** Replaces the word being typed with a suggestion, then adds a space. */
    private fun commitSuggestion(word: String) {
        val ic = currentInputConnection ?: return
        val length = latinWord.length
        val before = if (length == 0) null else ic.getTextBeforeCursor(length, 0)
        val intact = before != null && before.length == length &&
            before.toString().equals(latinWord.toString(), ignoreCase = true)
        if (intact) ic.deleteSurroundingText(length, 0)

        val suffix = if (prefs.autoSpace()) " " else ""
        ic.commitText(word + suffix, 1)
        latinWord.setLength(0)
        lastWasSpace = false
        refreshStrip()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    companion object {
        private fun isRoman(text: String): Boolean =
            text.all { (it in 'a'..'z') || (it in 'A'..'Z') }

        private fun isLetter(text: String): Boolean =
            text.length == 1 && text[0].isLetter()
    }
}
