package com.nijatva.keyboard

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

/**
 * A few small builders for the two screens, so the activities stay about content.
 *
 * Plain framework views and plain `Theme.Material` widgets — the same rule the rest of the suite
 * follows: no AndroidX, no Material Components, no dependency that has to be downloaded at build
 * time.
 */
internal object Ui {

    fun dp(context: Context, value: Float): Int =
        Math.round(value * context.resources.displayMetrics.density)

    fun screen(context: Context, theme: Theme): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(theme.background)
    }

    fun heading(context: Context, theme: Theme, text: String): TextView = TextView(context).apply {
        setText(text)
        textSize = 26f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(theme.text)
        setPadding(dp(context, 20f), dp(context, 24f), dp(context, 20f), dp(context, 8f))
    }

    fun body(context: Context, theme: Theme, text: String): TextView = TextView(context).apply {
        setText(text)
        textSize = 14f
        setTextColor(theme.textDim)
        setLineSpacing(dp(context, 3f).toFloat(), 1f)
        setPadding(dp(context, 20f), dp(context, 4f), dp(context, 20f), dp(context, 16f))
    }

    fun section(context: Context, theme: Theme, text: String): TextView = TextView(context).apply {
        // nijatva-design/wording.md: no ALL CAPS anywhere. The accent colour and the small
        // size carry the hierarchy instead.
        setText(text)
        textSize = 12f
        letterSpacing = 0.04f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(theme.accent)
        setPadding(dp(context, 20f), dp(context, 22f), dp(context, 20f), dp(context, 6f))
    }

    /** A tappable row: title, optional subtitle, chevron. */
    fun row(
        context: Context,
        theme: Theme,
        title: String,
        subtitle: String?,
        click: View.OnClickListener,
    ): View = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 20f), dp(context, 14f), dp(context, 20f), dp(context, 14f))
        background = rounded(if (theme.dark) 0xFF1B2029.toInt() else 0xFFFFFFFF.toInt(), context)
        isClickable = true
        setOnClickListener(click)

        addView(TextView(context).apply {
            setText(title)
            textSize = 16f
            setTextColor(theme.text)
        })

        if (subtitle != null) {
            addView(TextView(context).apply {
                setText(subtitle)
                textSize = 13f
                setTextColor(theme.textDim)
            })
        }
    }

    /** A switch row: same shape, with a toggle on the right. */
    fun toggle(
        context: Context,
        theme: Theme,
        title: String,
        subtitle: String?,
        checked: Boolean,
        change: CompoundButton.OnCheckedChangeListener,
    ): View {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 20f), dp(context, 10f), dp(context, 16f), dp(context, 10f))
            background = rounded(if (theme.dark) 0xFF1B2029.toInt() else 0xFFFFFFFF.toInt(), context)
        }

        val texts = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(TextView(context).apply {
            setText(title)
            textSize = 16f
            setTextColor(theme.text)
        })
        if (subtitle != null) {
            texts.addView(TextView(context).apply {
                setText(subtitle)
                textSize = 13f
                setTextColor(theme.textDim)
            })
        }
        row.addView(
            texts,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
        )

        row.addView(Switch(context).apply {
            isChecked = checked
            setOnCheckedChangeListener(change)
        })
        return row
    }

    /** A filled button, for the one action a screen is really about. */
    fun button(
        context: Context,
        theme: Theme,
        text: String,
        click: View.OnClickListener,
    ): TextView = TextView(context).apply {
        setText(text)
        textSize = 15f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(0xFF12161C.toInt())
        gravity = Gravity.CENTER
        setPadding(dp(context, 20f), dp(context, 14f), dp(context, 20f), dp(context, 14f))
        background = rounded(theme.accent, context)
        setOnClickListener(click)
    }

    /** A quiet button, for secondary actions. */
    fun quietButton(
        context: Context,
        theme: Theme,
        text: String,
        click: View.OnClickListener,
    ): TextView = TextView(context).apply {
        setText(text)
        textSize = 15f
        setTextColor(theme.accent)
        gravity = Gravity.CENTER
        setPadding(dp(context, 20f), dp(context, 14f), dp(context, 20f), dp(context, 14f))
        background = rounded(if (theme.dark) 0xFF1B2029.toInt() else 0xFFFFFFFF.toInt(), context)
        setOnClickListener(click)
    }

    fun rounded(color: Int, context: Context): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(context, 14f).toFloat()
    }

    fun fill(context: Context, topMarginDp: Int): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply {
            topMargin = dp(context, topMarginDp.toFloat())
            leftMargin = dp(context, 14f)
            rightMargin = dp(context, 14f)
        }
}
