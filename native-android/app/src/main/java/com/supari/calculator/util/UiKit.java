package com.supari.calculator.util;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class UiKit {
    // Exact Supari Calculator Web palette
    public static final int PRIMARY = Color.parseColor("#10B981");
    public static final int PRIMARY_DARK = Color.parseColor("#059669");
    public static final int PRIMARY_DEEP = Color.parseColor("#065F46");
    public static final int PRIMARY_LIGHT = Color.parseColor("#ECFDF5");
    public static final int PRIMARY_BORDER = Color.parseColor("#A7F3D0");
    public static final int BG_PAGE = Color.parseColor("#FFFFFF");
    public static final int BG_SOFT = Color.parseColor("#F8FAFC");
    public static final int BG_SLATE = Color.parseColor("#F1F5F9");
    public static final int TEXT_DARK = Color.parseColor("#0F172A");
    public static final int TEXT_BODY = Color.parseColor("#334155");
    public static final int TEXT_MUTED = Color.parseColor("#64748B");
    public static final int BORDER = Color.parseColor("#E2E8F0");
    public static final int DANGER = Color.parseColor("#EF4444");
    public static final int DANGER_BG = Color.parseColor("#FEF2F2");
    public static final int DANGER_BORDER = Color.parseColor("#FECACA");
    public static final int WARNING = Color.parseColor("#D97706");
    public static final int WARNING_BG = Color.parseColor("#FFFBEB");
    public static final int WARNING_BORDER = Color.parseColor("#FDE68A");
    public static final int ACCENT = Color.parseColor("#0EA5E9");
    public static final int PURPLE = Color.parseColor("#7C3AED");

    private static Typeface cachedFont;
    private static boolean fontLoaded = false;

    private UiKit() {}

    public static int dp(Context ctx, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static Typeface getFont(Context ctx) {
        if (!fontLoaded) {
            fontLoaded = true;
            try {
                cachedFont = Typeface.createFromAsset(ctx.getAssets(), "fonts/NotoSansBengali.ttf");
            } catch (Exception ignored) {
                cachedFont = Typeface.DEFAULT;
            }
        }
        return cachedFont != null ? cachedFont : Typeface.DEFAULT;
    }

    public static GradientDrawable roundedBg(Context ctx, int fillColor, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    public static GradientDrawable roundedBorder(Context ctx, int fillColor, int strokeColor, float strokeDp, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setStroke(dp(ctx, strokeDp), strokeColor);
        d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    public static GradientDrawable emeraldGradient(Context ctx, float radiusDp) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{PRIMARY_DARK, PRIMARY}
        );
        if (radiusDp > 0) d.setCornerRadius(dp(ctx, radiusDp));
        return d;
    }

    public static TextView label(Context ctx, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(getFont(ctx), bold ? Typeface.BOLD : Typeface.NORMAL);
        return tv;
    }

    public static TextView pillButton(Context ctx, String text, int bgColor, int textColor, int borderColor, float radiusDp) {
        TextView btn = label(ctx, text, 13.5f, textColor, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        if (borderColor != 0) {
            btn.setBackground(roundedBorder(ctx, bgColor, borderColor, 1.2f, radiusDp));
        } else {
            btn.setBackground(roundedBg(ctx, bgColor, radiusDp));
        }
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    public static TextView primaryButton(Context ctx, String text) {
        TextView btn = label(ctx, text, 14f, Color.WHITE, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        btn.setBackground(emeraldGradient(ctx, 12));
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    public static EditText bnNumberInput(Context ctx, String hint, boolean decimal) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(Color.parseColor("#94A3B8"));
        et.setTextColor(TEXT_DARK);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        et.setTypeface(getFont(ctx), Typeface.BOLD);
        et.setGravity(Gravity.CENTER);
        et.setSingleLine(true);
        et.setInputType(decimal
                ? (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL)
                : InputType.TYPE_CLASS_NUMBER);
        et.setBackground(roundedBorder(ctx, BG_SOFT, BORDER, 1.5f, 12));
        et.setPadding(dp(ctx, 10), dp(ctx, 10), dp(ctx, 10), dp(ctx, 10));
        et.addTextChangedListener(new TextWatcher() {
            private boolean selfChange = false;
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (selfChange) return;
                String orig = s.toString();
                String cleaned = BnFormat.cleanBnInput(orig);
                if (!orig.equals(cleaned)) {
                    selfChange = true;
                    int pos = et.getSelectionStart();
                    s.replace(0, s.length(), cleaned);
                    et.setSelection(Math.min(pos, cleaned.length()));
                    selfChange = false;
                }
            }
        });
        return et;
    }

    public static EditText textInput(Context ctx, String hint) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(Color.parseColor("#94A3B8"));
        et.setTextColor(TEXT_DARK);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        et.setTypeface(getFont(ctx), Typeface.NORMAL);
        et.setSingleLine(true);
        et.setBackground(roundedBorder(ctx, BG_SOFT, BORDER, 1.5f, 12));
        et.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        return et;
    }

    public static LinearLayout labeledInputBox(Context ctx, String labelText, EditText input) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView lbl = label(ctx, labelText, 12f, TEXT_BODY, true);
        lbl.setGravity(Gravity.CENTER);
        lbl.setPadding(0, 0, 0, dp(ctx, 4));
        box.addView(lbl, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        box.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return box;
    }

    public interface RuleSelectListener {
        void onSelect(int value);
    }

    public static LinearLayout ruleDropdownBar(Context ctx, String barLabel, String[] labels, int[] values, int currentVal, RuleSelectListener listener) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(roundedBorder(ctx, BG_SOFT, BORDER, 1f, 12));
        bar.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));

        TextView lbl = label(ctx, barLabel, 13f, TEXT_BODY, true);
        LinearLayout.LayoutParams lpLbl = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(lbl, lpLbl);

        TextView dropBtn = compactRuleDropdown(ctx, labels, values, currentVal, listener);
        bar.addView(dropBtn);
        return bar;
    }

    public static TextView compactRuleDropdown(Context ctx, String[] labels, int[] values, int currentVal, RuleSelectListener listener) {
        String selectedLabel = labels[0];
        for (int i = 0; i < values.length; i++) {
            if (values[i] == currentVal) {
                selectedLabel = labels[i];
                break;
            }
        }
        TextView dropBtn = label(ctx, selectedLabel + " ▾", 12.5f, PRIMARY_DEEP, true);
        dropBtn.setBackground(roundedBorder(ctx, Color.WHITE, BORDER, 1.5f, 10));
        dropBtn.setPadding(dp(ctx, 12), dp(ctx, 7), dp(ctx, 12), dp(ctx, 7));
        dropBtn.setGravity(Gravity.CENTER);
        dropBtn.setClickable(true);
        dropBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(ctx)
                    .setTitle("হিসাবের নিয়ম নির্বাচন করুন")
                    .setItems(labels, (dialog, which) -> {
                        dropBtn.setText(labels[which] + " ▾");
                        listener.onSelect(values[which]);
                    })
                    .show();
        });
        return dropBtn;
    }

    public static LinearLayout summaryRow(Context ctx, String left, String right, boolean isTotal, int rightColor) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(ctx, isTotal ? 8 : 4), 0, dp(ctx, isTotal ? 4 : 4));

        TextView l = label(ctx, left, isTotal ? 15f : 13.5f, isTotal ? TEXT_DARK : TEXT_BODY, isTotal);
        TextView r = label(ctx, right, isTotal ? 18f : 14f, rightColor, true);
        r.setGravity(Gravity.END);

        row.addView(l, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(r, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return row;
    }

    public static View divider(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(BORDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        lp.topMargin = dp(ctx, 6);
        lp.bottomMargin = dp(ctx, 6);
        v.setLayoutParams(lp);
        return v;
    }

    public static TextView creatorBadge(Context ctx) {
        TextView tv = label(ctx, "Created by Rahat Sharif", 11f, TEXT_MUTED, false);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, dp(ctx, 10), 0, dp(ctx, 4));
        return tv;
    }
}
