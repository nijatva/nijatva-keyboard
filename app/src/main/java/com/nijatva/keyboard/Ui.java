package com.nijatva.keyboard;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/**
 * A few small builders for the two screens, so the activities stay about content.
 *
 * <p>Plain framework views and plain {@code Theme.Material} widgets — the same rule
 * the rest of the suite follows: no AndroidX, no Material Components, no dependency
 * that has to be downloaded at build time.
 */
final class Ui {

    private Ui() {
    }

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static LinearLayout screen(Context context, Theme theme) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(theme.background);
        return layout;
    }

    static TextView heading(Context context, Theme theme, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(26f);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(theme.text);
        view.setPadding(dp(context, 20), dp(context, 24), dp(context, 20), dp(context, 8));
        return view;
    }

    static TextView body(Context context, Theme theme, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(14f);
        view.setTextColor(theme.textDim);
        view.setLineSpacing(dp(context, 3), 1f);
        view.setPadding(dp(context, 20), dp(context, 4), dp(context, 20), dp(context, 16));
        return view;
    }

    static TextView section(Context context, Theme theme, String text) {
        TextView view = new TextView(context);
        // nijatva-design/wording.md: no ALL CAPS anywhere. The accent colour and the
        // small size carry the hierarchy instead.
        view.setText(text);
        view.setTextSize(12f);
        view.setLetterSpacing(0.04f);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(theme.accent);
        view.setPadding(dp(context, 20), dp(context, 22), dp(context, 20), dp(context, 6));
        return view;
    }

    /** A tappable row: title, optional subtitle, chevron. */
    static View row(Context context, Theme theme, String title, String subtitle,
                    View.OnClickListener click) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(context, 20), dp(context, 14), dp(context, 20), dp(context, 14));
        layout.setBackground(rounded(theme.dark ? 0xFF1B2029 : 0xFFFFFFFF, context));
        layout.setClickable(true);
        layout.setOnClickListener(click);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(16f);
        titleView.setTextColor(theme.text);
        layout.addView(titleView);

        if (subtitle != null) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(13f);
            subView.setTextColor(theme.textDim);
            layout.addView(subView);
        }
        return layout;
    }

    /** A switch row: same shape, with a toggle on the right. */
    static View toggle(Context context, Theme theme, String title, String subtitle,
                       boolean checked, CompoundButton.OnCheckedChangeListener change) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 20), dp(context, 10), dp(context, 16), dp(context, 10));
        row.setBackground(rounded(theme.dark ? 0xFF1B2029 : 0xFFFFFFFF, context));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(16f);
        titleView.setTextColor(theme.text);
        texts.addView(titleView);
        if (subtitle != null) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(13f);
            subView.setTextColor(theme.textDim);
            texts.addView(subView);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(context);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener(change);
        row.addView(toggle);
        return row;
    }

    /** A filled button, for the one action a screen is really about. */
    static TextView button(Context context, Theme theme, String text,
                           View.OnClickListener click) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(15f);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setTextColor(0xFF12161C);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(context, 20), dp(context, 14), dp(context, 20), dp(context, 14));
        view.setBackground(rounded(theme.accent, context));
        view.setOnClickListener(click);
        return view;
    }

    /** A quiet button, for secondary actions. */
    static TextView quietButton(Context context, Theme theme, String text,
                                View.OnClickListener click) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(15f);
        view.setTextColor(theme.accent);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(context, 20), dp(context, 14), dp(context, 20), dp(context, 14));
        view.setBackground(rounded(theme.dark ? 0xFF1B2029 : 0xFFFFFFFF, context));
        view.setOnClickListener(click);
        return view;
    }

    static GradientDrawable rounded(int color, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, 14));
        return drawable;
    }

    static LinearLayout.LayoutParams fill(Context context, int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, topMarginDp);
        params.leftMargin = dp(context, 14);
        params.rightMargin = dp(context, 14);
        return params;
    }
}
