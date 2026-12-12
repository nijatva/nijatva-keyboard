package com.nijatva.keyboard;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

/**
 * Draws a {@link KeyboardDef} and turns touches into keys.
 *
 * <p>One view for every layout: it measures rows, paints rounded keys, shows the
 * long-press strip, repeats the delete key while it is held, and deletes a whole word
 * when the delete key is dragged to the left. Layout data lives in {@link Layouts};
 * nothing here knows what a "Hinglish" keyboard is.
 */
final class KeyboardView extends View {

    interface Listener {
        /** A character (or a whole popup string) to insert. */
        void onText(String text);

        /** An action key was tapped. */
        void onKey(Key key);

        /** An action key was held. */
        void onKeyLongPress(Key key);

        /** The delete key was dragged left: remove the word before the cursor. */
        void onDeleteWord();
    }

    private static final long LONG_PRESS_MS = 380;
    private static final long REPEAT_MS = 60;
    /** How far left the delete key must be dragged to mean "a word, not a letter". */
    private static final float WORD_DELETE_RATIO = 1.1f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float density;
    private final float gap;
    private final float pad;
    private final float radius;

    private KeyboardDef def;
    private Theme theme;
    private Prefs prefs;
    private Listener listener;

    private int keyHeightPx;
    private boolean shiftActive;

    private RectF[][] rects = new RectF[0][];
    private int pressedRow = -1;
    private int pressedCol = -1;
    private float downX;
    private float downY;

    private boolean popupShowing;
    private int popupIndex;
    private boolean wordDeleteArmed;

    private final Runnable longPress = new Runnable() {
        @Override
        public void run() {
            Key key = pressedKey();
            if (key == null) {
                return;
            }
            if (key.hasPopups()) {
                popupShowing = true;
                popupIndex = 0;
                performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                invalidate();
            } else if (key.type == Key.DELETE) {
                listener.onKey(key);
                handler.postDelayed(repeat, REPEAT_MS);
            } else {
                listener.onKeyLongPress(key);
            }
        }
    };

    private final Runnable repeat = new Runnable() {
        @Override
        public void run() {
            Key key = pressedKey();
            if (key != null && key.type == Key.DELETE && !popupShowing && !wordDeleteArmed) {
                listener.onKey(key);
                handler.postDelayed(this, REPEAT_MS);
            }
        }
    };

    KeyboardView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        gap = 3f * density;
        pad = 3f * density;
        radius = 7f * density;

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        hintPaint.setTextAlign(Paint.Align.RIGHT);
        hintPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.5f * density);

        setHapticFeedbackEnabled(true);
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setPrefs(Prefs prefs) {
        this.prefs = prefs;
        keyHeightPx = keyHeightPx();
        requestLayout();
    }

    void setTheme(Theme theme) {
        this.theme = theme;
        invalidate();
    }

    void setShiftActive(boolean active) {
        if (shiftActive != active) {
            shiftActive = active;
            invalidate();
        }
    }

    void setDef(KeyboardDef def) {
        this.def = def;
        cancelPending();
        requestLayout();
        invalidate();
    }

    /** Keys are shorter in landscape, where height is the scarce axis. */
    private int keyHeightPx() {
        int dp = prefs == null ? 56 : prefs.keyHeightDp();
        boolean landscape = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        if (landscape) {
            dp = Math.round(dp * 0.78f);
        }
        return Math.round(dp * density);
    }

    // ------------------------------------------------------------ measuring

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        if (width <= 0) {
            width = getResources().getDisplayMetrics().widthPixels;
        }
        keyHeightPx = keyHeightPx();
        int rows = def == null ? 1 : def.rows.length;
        int height = rows * keyHeightPx + Math.round(2 * pad);
        setMeasuredDimension(width, height);
        buildRects(width, height);
    }

    private void buildRects(int width, int height) {
        if (def == null) {
            rects = new RectF[0][];
            return;
        }
        int rows = def.rows.length;
        float rowHeight = (height - 2 * pad) / rows;
        rects = new RectF[rows][];
        for (int r = 0; r < rows; r++) {
            Key[] keys = def.rows[r].keys;
            float totalWeight = 0f;
            for (Key key : keys) {
                totalWeight += key.weight;
            }
            float usable = width - 2 * gap - (keys.length - 1) * gap;
            float x = gap;
            rects[r] = new RectF[keys.length];
            for (int c = 0; c < keys.length; c++) {
                float keyWidth = usable * keys[c].weight / totalWeight;
                float top = pad + r * rowHeight + gap / 2f;
                float bottom = pad + (r + 1) * rowHeight - gap / 2f;
                rects[r][c] = new RectF(x, top, x + keyWidth, bottom);
                x += keyWidth + gap;
            }
        }
    }

    // -------------------------------------------------------------- drawing

    @Override
    protected void onDraw(Canvas canvas) {
        if (def == null || theme == null) {
            return;
        }
        canvas.drawColor(theme.background);
        for (int r = 0; r < rects.length; r++) {
            Key[] keys = def.rows[r].keys;
            for (int c = 0; c < rects[r].length; c++) {
                drawKey(canvas, rects[r][c], keys[c], r == pressedRow && c == pressedCol);
            }
        }
        if (popupShowing) {
            drawBubble(canvas, pressedKey(), popupLabels(), popupIndex);
        } else if (pressedRow >= 0 && prefs != null && prefs.preview()) {
            Key key = pressedKey();
            if (key != null && key.isChar()) {
                drawBubble(canvas, key, new String[]{key.label}, -1);
            }
        }
    }

    private void drawKey(Canvas canvas, RectF rect, Key key, boolean pressed) {
        int color;
        if (key.isChar()) {
            color = pressed ? theme.keyPressed : theme.key;
        } else if (key.type == Key.SHIFT && shiftActive) {
            color = pressed ? Theme.fade(theme.accent, 0.75f) : theme.accent;
        } else {
            color = pressed ? theme.keyFunctionPressed : theme.keyFunction;
        }
        fillPaint.setColor(color);
        canvas.drawRoundRect(rect, radius, radius, fillPaint);

        boolean smallLabel = key.type == Key.SPACE || key.type == Key.ENTER
                || key.type == Key.ALPHA || key.type == Key.SYMBOLS
                || key.type == Key.SYMBOLS_PAGE || key.type == Key.PASTE
                || key.type == Key.COPY || key.type == Key.SELECT_ALL;
        if (smallLabel) {
            textPaint.setTextSize(fitSize(key.label, rect, rect.height() * 0.28f));
            textPaint.setColor(theme.textDim);
        } else {
            textPaint.setTextSize(fitSize(key.label, rect, rect.height() * 0.40f));
            textPaint.setColor(theme.text);
        }
        float baseline = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(key.label, rect.centerX(), baseline, textPaint);

        if (key.hint != null && !key.hint.isEmpty()) {
            float hintSize = rect.height() * 0.24f;
            hintPaint.setTextSize(hintSize);
            hintPaint.setColor(theme.textDim);
            canvas.drawText(key.hint, rect.right - 5f * density, rect.top + hintSize + 3f * density,
                    hintPaint);
        }
    }

    /** Shrinks the label until it fits the key. */
    private float fitSize(String label, RectF rect, float preferred) {
        textPaint.setTextSize(preferred);
        float available = rect.width() - 8f * density;
        float measured = textPaint.measureText(label);
        if (measured > available && measured > 0f) {
            return Math.max(preferred * available / measured, 8f * density);
        }
        return preferred;
    }

    private String[] popupLabels() {
        Key key = pressedKey();
        return key == null || !key.hasPopups() ? new String[0] : key.popups;
    }

    /** The long-press strip: a row of alternatives floating above (or below) the key. */
    private void drawBubble(Canvas canvas, Key key, String[] labels, int selected) {
        if (key == null || labels.length == 0 || pressedRow < 0) {
            return;
        }
        RectF anchor = rects[pressedRow][pressedCol];
        float cell = Math.max(anchor.width(), 30f * density);
        float width = cell * labels.length;
        float height = anchor.height();
        float left = anchor.centerX() - width / 2f;
        left = Math.max(gap, Math.min(left, getWidth() - width - gap));
        float top = anchor.top - height - 4f * density;
        if (top < 0) {
            top = anchor.bottom + 4f * density;
        }
        RectF box = new RectF(left, top, left + width, top + height);

        fillPaint.setColor(theme.key);
        canvas.drawRoundRect(box, radius, radius, fillPaint);
        borderPaint.setColor(theme.accent);
        canvas.drawRoundRect(box, radius, radius, borderPaint);

        for (int i = 0; i < labels.length; i++) {
            float cellLeft = box.left + i * cell;
            RectF cellRect = new RectF(cellLeft, box.top, cellLeft + cell, box.bottom);
            if (i == selected) {
                fillPaint.setColor(theme.accent);
                canvas.drawRoundRect(cellRect, radius, radius, fillPaint);
            }
            textPaint.setTextSize(fitSize(labels[i], cellRect, height * 0.42f));
            textPaint.setColor(i == selected ? theme.background : theme.text);
            float baseline = cellRect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
            canvas.drawText(labels[i], cellRect.centerX(), baseline, textPaint);
        }
    }

    // --------------------------------------------------------------- touch

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (def == null || listener == null) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                int[] hit = keyAt(event.getX(), event.getY());
                if (hit == null) {
                    return false;
                }
                pressedRow = hit[0];
                pressedCol = hit[1];
                downX = event.getX();
                downY = event.getY();
                popupShowing = false;
                popupIndex = 0;
                wordDeleteArmed = false;
                feedback();
                invalidate();
                handler.postDelayed(longPress, LONG_PRESS_MS);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                Key key = pressedKey();
                if (popupShowing) {
                    updatePopupSelection(event.getX());
                } else if (key != null && key.type == Key.DELETE
                        && event.getX() - downX < -keyHeightPx * WORD_DELETE_RATIO) {
                    // Dragged left off the delete key: this is a word, not a letter.
                    if (!wordDeleteArmed) {
                        wordDeleteArmed = true;
                        handler.removeCallbacks(repeat);
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        invalidate();
                    }
                } else if (pressedRow >= 0
                        && Math.abs(event.getY() - downY) > keyHeightPx * 0.9f) {
                    cancelPress();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                handler.removeCallbacks(longPress);
                handler.removeCallbacks(repeat);
                Key key = pressedKey();
                if (key == null) {
                    cancelPress();
                    return true;
                }
                if (wordDeleteArmed) {
                    listener.onDeleteWord();
                } else if (popupShowing) {
                    String[] labels = popupLabels();
                    int index = Math.max(0, Math.min(popupIndex, labels.length - 1));
                    if (labels.length > 0) {
                        listener.onText(labels[index]);
                    }
                } else if (key.isChar()) {
                    listener.onText(key.output);
                } else {
                    listener.onKey(key);
                }
                cancelPress();
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                cancelPress();
                return true;
            }
            default:
                return super.onTouchEvent(event);
        }
    }

    private void updatePopupSelection(float x) {
        Key key = pressedKey();
        if (key == null || !key.hasPopups()) {
            return;
        }
        RectF anchor = rects[pressedRow][pressedCol];
        float cell = Math.max(anchor.width(), 30f * density);
        float width = cell * key.popups.length;
        float left = Math.max(gap, Math.min(anchor.centerX() - width / 2f, getWidth() - width - gap));
        int index = (int) ((x - left) / cell);
        popupIndex = Math.max(0, Math.min(index, key.popups.length - 1));
        invalidate();
    }

    private void cancelPending() {
        handler.removeCallbacks(longPress);
        handler.removeCallbacks(repeat);
    }

    private void cancelPress() {
        cancelPending();
        pressedRow = -1;
        pressedCol = -1;
        popupShowing = false;
        wordDeleteArmed = false;
        invalidate();
    }

    /** A pending long press must never outlive the view. */
    @Override
    protected void onDetachedFromWindow() {
        cancelPending();
        super.onDetachedFromWindow();
    }

    private Key pressedKey() {
        if (def == null || pressedRow < 0 || pressedRow >= def.rows.length) {
            return null;
        }
        Key[] keys = def.rows[pressedRow].keys;
        return pressedCol < 0 || pressedCol >= keys.length ? null : keys[pressedCol];
    }

    private int[] keyAt(float x, float y) {
        for (int r = 0; r < rects.length; r++) {
            for (int c = 0; c < rects[r].length; c++) {
                RectF rect = rects[r][c];
                if (x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.bottom) {
                    return new int[]{r, c};
                }
            }
        }
        return null;
    }

    private void feedback() {
        if (prefs != null && prefs.vibrate()) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
        if (prefs != null && prefs.sound()) {
            AudioManager audio = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            if (audio != null) {
                audio.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.7f);
            }
        }
    }
}
