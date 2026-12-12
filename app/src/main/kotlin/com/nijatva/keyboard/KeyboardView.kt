package com.nijatva.keyboard

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Draws a [KeyboardDef] and turns touches into keys.
 *
 * One view for every layout: it measures rows, paints rounded keys, shows the long-press strip,
 * repeats the delete key while it is held, and deletes a whole word when the delete key is
 * dragged to the left. Layout data lives in [Layouts]; nothing here knows what a "Hinglish"
 * keyboard is.
 */
internal class KeyboardView(context: Context) : View(context) {

    interface Listener {
        /** A character (or a whole popup string) to insert. */
        fun onText(text: String)

        /** An action key was tapped. */
        fun onKey(key: Key)

        /** An action key was held. */
        fun onKeyLongPress(key: Key)

        /** The delete key was dragged left: remove the word before the cursor. */
        fun onDeleteWord()
    }

    private val handler = Handler(Looper.getMainLooper())
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val density: Float = resources.displayMetrics.density
    private val gap: Float = 3f * density
    private val pad: Float = 3f * density
    private val radius: Float = 7f * density

    private var def: KeyboardDef? = null
    private var theme: Theme? = null
    private var prefs: Prefs? = null
    private var listener: Listener? = null

    private var keyHeightPx: Int = 0
    private var shiftActive: Boolean = false

    private var rects: Array<Array<RectF>> = emptyArray()
    private var pressedRow = -1
    private var pressedCol = -1
    private var downX = 0f
    private var downY = 0f

    private var popupShowing = false
    private var popupIndex = 0
    private var wordDeleteArmed = false

    private val longPress = Runnable {
        val key = pressedKey() ?: return@Runnable
        if (key.hasPopups) {
            popupShowing = true
            popupIndex = 0
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            invalidate()
        } else if (key.type == Key.DELETE) {
            listener?.onKey(key)
            handler.postDelayed(repeat, REPEAT_MS)
        } else {
            listener?.onKeyLongPress(key)
        }
    }

    private val repeat = object : Runnable {
        override fun run() {
            val key = pressedKey()
            if (key != null && key.type == Key.DELETE && !popupShowing && !wordDeleteArmed) {
                listener?.onKey(key)
                handler.postDelayed(this, REPEAT_MS)
            }
        }
    }

    init {
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        hintPaint.textAlign = Paint.Align.RIGHT
        hintPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        borderPaint.style = Paint.Style.STROKE
        borderPaint.strokeWidth = 1.5f * density
        isHapticFeedbackEnabled = true
    }

    fun setListener(listener: Listener) {
        this.listener = listener
    }

    fun setPrefs(prefs: Prefs) {
        this.prefs = prefs
        keyHeightPx = keyHeightPx()
        requestLayout()
    }

    fun setTheme(theme: Theme) {
        this.theme = theme
        invalidate()
    }

    fun setShiftActive(active: Boolean) {
        if (shiftActive != active) {
            shiftActive = active
            invalidate()
        }
    }

    fun setDef(def: KeyboardDef) {
        this.def = def
        cancelPending()
        requestLayout()
        invalidate()
    }

    /** Keys are shorter in landscape, where height is the scarce axis. */
    private fun keyHeightPx(): Int {
        var dp = prefs?.keyHeightDp() ?: 56
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (landscape) dp = (dp * 0.78f).roundToInt()
        return (dp * density).roundToInt()
    }

    // ------------------------------------------------------------ measuring

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        var width = MeasureSpec.getSize(widthSpec)
        if (width <= 0) width = resources.displayMetrics.widthPixels
        keyHeightPx = keyHeightPx()
        val rows = def?.rows?.size ?: 1
        val height = rows * keyHeightPx + (2 * pad).roundToInt()
        setMeasuredDimension(width, height)
        buildRects(width, height)
    }

    private fun buildRects(width: Int, height: Int) {
        val current = def
        if (current == null) {
            rects = emptyArray()
            return
        }
        val rows = current.rows.size
        val rowHeight = (height - 2 * pad) / rows
        rects = Array(rows) { r ->
            val keys = current.rows[r].keys
            var totalWeight = 0f
            for (key in keys) totalWeight += key.weight
            val usable = width - 2 * gap - (keys.size - 1) * gap
            var x = gap
            Array(keys.size) { c ->
                val keyWidth = usable * keys[c].weight / totalWeight
                val top = pad + r * rowHeight + gap / 2f
                val bottom = pad + (r + 1) * rowHeight - gap / 2f
                RectF(x, top, x + keyWidth, bottom).also { x += keyWidth + gap }
            }
        }
    }

    // -------------------------------------------------------------- drawing

    override fun onDraw(canvas: Canvas) {
        val current = def ?: return
        val t = theme ?: return
        canvas.drawColor(t.background)

        for (r in rects.indices) {
            val keys = current.rows[r].keys
            for (c in rects[r].indices) {
                drawKey(canvas, rects[r][c], keys[c], r == pressedRow && c == pressedCol)
            }
        }

        if (popupShowing) {
            drawBubble(canvas, pressedKey(), popupLabels(), popupIndex)
        } else if (pressedRow >= 0 && prefs?.preview() == true) {
            val key = pressedKey()
            if (key != null && key.isChar) drawBubble(canvas, key, arrayOf(key.label), -1)
        }
    }

    private fun drawKey(canvas: Canvas, rect: RectF, key: Key, pressed: Boolean) {
        val t = theme ?: return
        val color = when {
            key.isChar -> if (pressed) t.keyPressed else t.key
            key.type == Key.SHIFT && shiftActive -> if (pressed) Theme.fade(t.accent, 0.75f) else t.accent
            else -> if (pressed) t.keyFunctionPressed else t.keyFunction
        }
        fillPaint.color = color
        canvas.drawRoundRect(rect, radius, radius, fillPaint)

        val smallLabel = key.type == Key.SPACE || key.type == Key.ENTER ||
            key.type == Key.ALPHA || key.type == Key.SYMBOLS ||
            key.type == Key.SYMBOLS_PAGE || key.type == Key.PASTE ||
            key.type == Key.COPY || key.type == Key.SELECT_ALL

        if (smallLabel) {
            textPaint.textSize = fitSize(key.label, rect, rect.height() * 0.28f)
            textPaint.color = t.textDim
        } else {
            textPaint.textSize = fitSize(key.label, rect, rect.height() * 0.40f)
            textPaint.color = t.text
        }
        val baseline = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(key.label, rect.centerX(), baseline, textPaint)

        val hint = key.hint
        if (!hint.isNullOrEmpty()) {
            val hintSize = rect.height() * 0.24f
            hintPaint.textSize = hintSize
            hintPaint.color = t.textDim
            canvas.drawText(hint, rect.right - 5f * density, rect.top + hintSize + 3f * density, hintPaint)
        }
    }

    /** Shrinks the label until it fits the key. */
    private fun fitSize(label: String, rect: RectF, preferred: Float): Float {
        textPaint.textSize = preferred
        val available = rect.width() - 8f * density
        val measured = textPaint.measureText(label)
        if (measured > available && measured > 0f) {
            return max(preferred * available / measured, 8f * density)
        }
        return preferred
    }

    private fun popupLabels(): Array<String> {
        val key = pressedKey()
        return if (key == null || !key.hasPopups) emptyArray() else key.popups ?: emptyArray()
    }

    /** The long-press strip: a row of alternatives floating above (or below) the key. */
    private fun drawBubble(canvas: Canvas, key: Key?, labels: Array<String>, selected: Int) {
        val t = theme ?: return
        if (key == null || labels.isEmpty() || pressedRow < 0) return

        val anchor = rects[pressedRow][pressedCol]
        val cell = max(anchor.width(), 30f * density)
        val width = cell * labels.size
        val height = anchor.height()
        var left = anchor.centerX() - width / 2f
        left = max(gap, min(left, width.toFloat() - width - gap))

        var top = anchor.top - height - 4f * density
        if (top < 0) top = anchor.bottom + 4f * density
        val box = RectF(left, top, left + width, top + height)

        fillPaint.color = t.key
        canvas.drawRoundRect(box, radius, radius, fillPaint)
        borderPaint.color = t.accent
        canvas.drawRoundRect(box, radius, radius, borderPaint)

        for (i in labels.indices) {
            val cellLeft = box.left + i * cell
            val cellRect = RectF(cellLeft, box.top, cellLeft + cell, box.bottom)
            if (i == selected) {
                fillPaint.color = t.accent
                canvas.drawRoundRect(cellRect, radius, radius, fillPaint)
            }
            textPaint.textSize = fitSize(labels[i], cellRect, height * 0.42f)
            textPaint.color = if (i == selected) t.background else t.text
            val baseline = cellRect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(labels[i], cellRect.centerX(), baseline, textPaint)
        }
    }

    // --------------------------------------------------------------- touch

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (def == null || listener == null) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val hit = keyAt(event.x, event.y) ?: return false
                pressedRow = hit[0]
                pressedCol = hit[1]
                downX = event.x
                downY = event.y
                popupShowing = false
                popupIndex = 0
                wordDeleteArmed = false
                feedback()
                invalidate()
                handler.postDelayed(longPress, LONG_PRESS_MS)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val key = pressedKey()
                if (popupShowing) {
                    updatePopupSelection(event.x)
                } else if (key != null && key.type == Key.DELETE &&
                    event.x - downX < -keyHeightPx * WORD_DELETE_RATIO
                ) {
                    // Dragged left off the delete key: this is a word, not a letter.
                    if (!wordDeleteArmed) {
                        wordDeleteArmed = true
                        handler.removeCallbacks(repeat)
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        invalidate()
                    }
                } else if (pressedRow >= 0 && abs(event.y - downY) > keyHeightPx * 0.9f) {
                    cancelPress()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(longPress)
                handler.removeCallbacks(repeat)
                val key = pressedKey()
                if (key == null) {
                    cancelPress()
                    return true
                }
                if (wordDeleteArmed) {
                    listener?.onDeleteWord()
                } else if (popupShowing) {
                    val labels = popupLabels()
                    if (labels.isNotEmpty()) {
                        val index = max(0, min(popupIndex, labels.size - 1))
                        listener?.onText(labels[index])
                    }
                } else if (key.isChar) {
                    key.output?.let { listener?.onText(it) }
                } else {
                    listener?.onKey(key)
                }
                cancelPress()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                cancelPress()
                return true
            }

            else -> return super.onTouchEvent(event)
        }
    }

    private fun updatePopupSelection(x: Float) {
        val key = pressedKey()
        if (key == null || !key.hasPopups) return
        val popups = key.popups ?: return

        val anchor = rects[pressedRow][pressedCol]
        val cell = max(anchor.width(), 30f * density)
        val width = cell * popups.size
        val left = max(gap, min(anchor.centerX() - width / 2f, width.toFloat() - width - gap))
        val index = ((x - left) / cell).toInt()
        popupIndex = max(0, min(index, popups.size - 1))
        invalidate()
    }

    private fun cancelPending() {
        handler.removeCallbacks(longPress)
        handler.removeCallbacks(repeat)
    }

    private fun cancelPress() {
        cancelPending()
        pressedRow = -1
        pressedCol = -1
        popupShowing = false
        wordDeleteArmed = false
        invalidate()
    }

    /** A pending long press must never outlive the view. */
    override fun onDetachedFromWindow() {
        cancelPending()
        super.onDetachedFromWindow()
    }

    private fun pressedKey(): Key? {
        val current = def ?: return null
        if (pressedRow < 0 || pressedRow >= current.rows.size) return null
        val keys = current.rows[pressedRow].keys
        if (pressedCol < 0 || pressedCol >= keys.size) return null
        return keys[pressedCol]
    }

    private fun keyAt(x: Float, y: Float): IntArray? {
        for (r in rects.indices) {
            for (c in rects[r].indices) {
                val rect = rects[r][c]
                if (x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.bottom) {
                    return intArrayOf(r, c)
                }
            }
        }
        return null
    }

    private fun feedback() {
        val p = prefs ?: return
        if (p.vibrate()) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (p.sound()) {
            (context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)
                ?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.7f)
        }
    }

    companion object {
        private const val LONG_PRESS_MS = 380L
        private const val REPEAT_MS = 60L

        /** How far left the delete key must be dragged to mean "a word, not a letter". */
        private const val WORD_DELETE_RATIO = 1.1f
    }
}
