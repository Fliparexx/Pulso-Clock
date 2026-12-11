package com.pulso.despertador;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class Ui {
    static final int BG = 0xff141220;
    static final int CARD = 0xff211d31;
    static final int BORDER = 0xff3a334b;
    static final int TEXT = 0xfff9f5fe;
    static final int MUTED = 0xffc5bdd4;
    static final int MINT = 0xffd6fa9d;
    static final int PURPLE = 0xffdfccff;
    static final int INK = 0xff202916;
    private final Activity activity;

    Ui(Activity activity) { this.activity = activity; }

    int dp(float value) {
        return Math.round(activity.getResources().getDisplayMetrics().density * value);
    }

    LinearLayout mount() {
        LinearLayout root = column();
        root.setBackgroundColor(BG);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (Build.VERSION.SDK_INT >= 30) {
            activity.getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                var area = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                var keyboard = insets.getInsets(WindowInsets.Type.ime());
                view.setPadding(area.left, area.top, area.right, Math.max(area.bottom, keyboard.bottom));
                return insets;
            });
        }
        activity.setContentView(root);
        root.requestApplyInsets();
        return root;
    }

    LinearLayout page(LinearLayout root) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout page = column();
        page.setPadding(dp(22), dp(18), dp(22), dp(22));
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));
        return page;
    }

    LinearLayout column() {
        var view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    LinearLayout row() {
        var view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    LinearLayout card(boolean hero) {
        var view = column();
        view.setPadding(dp(18), dp(17), dp(18), dp(17));
        if (hero) {
            var background = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff3b2d54, 0xff211b33, 0xff282238});
            background.setCornerRadius(dp(24));
            background.setStroke(dp(1), 0xff514367);
            view.setBackground(background);
        } else view.setBackground(shape(CARD, BORDER, 21));
        return view;
    }

    GradientDrawable shape(int fill, int stroke, int radius) {
        var drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radius));
        if (stroke != 0) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    TextView text(String value, int size, int color, boolean bold) {
        var view = new TextView(activity);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        view.setLineSpacing(dp(2), 1);
        return view;
    }

    TextView title(String value) {
        TextView heading = text(value, 31, TEXT, true);
        heading.setAccessibilityHeading(true);
        return heading;
    }

    TextView clock(String value, int size) {
        TextView clock = text(value, size, TEXT, false);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clock.setLetterSpacing(-0.035f);
        clock.setMaxLines(1);
        clock.setAutoSizeTextTypeUniformWithConfiguration(27, size, 1,
            android.util.TypedValue.COMPLEX_UNIT_SP);
        return clock;
    }

    Button button(String label, boolean primary, Runnable action) {
        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(15);
        button.setTextColor(primary ? INK : TEXT);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setMinHeight(dp(48));
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(11), dp(9), dp(11), dp(9));
        button.setBackground(new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(primary ? 0x22000000 : 0x33dfccff),
            shape(primary ? MINT : 0xff302842, primary ? 0 : BORDER, 15), null));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    Button choice(String label, boolean chosen, Runnable action) {
        Button button = button(label, chosen, action);
        button.setSelected(chosen);
        button.setTextSize(13);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(3), dp(9), dp(3), dp(9));
        button.setMaxLines(2);
        button.setEllipsize(TextUtils.TruncateAt.END);
        return button;
    }

    EditText input(String hint, String value, int maxLength) {
        var field = new EditText(activity);
        field.setHint(hint);
        field.setText(value);
        field.setTextSize(15);
        field.setTextColor(TEXT);
        field.setHintTextColor(MUTED);
        field.setContentDescription(hint);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(maxLength)});
        field.setPadding(dp(12), dp(10), dp(12), dp(10));
        field.setMinHeight(dp(48));
        field.setBackground(shape(BG, BORDER, 10));
        return field;
    }

    void add(LinearLayout parent, View child, int top) {
        var layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = dp(top);
        parent.addView(child, layout);
    }

    void equal(LinearLayout row, View child, int start) {
        var layout = new LinearLayout.LayoutParams(0, -2, 1);
        layout.setMarginStart(dp(start));
        row.addView(child, layout);
    }
}
