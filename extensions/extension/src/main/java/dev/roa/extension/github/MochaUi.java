package dev.roa.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Utilidades de interfaz estilo Catppuccin Mocha + system24 (bordes 0px, monoespaciada, Mauve).
 */
public final class MochaUi {
    public static final int CRUST = Color.parseColor("#11111B");
    public static final int MANTLE = Color.parseColor("#181825");
    public static final int BASE = Color.parseColor("#1E1E2E");
    public static final int SURFACE0 = Color.parseColor("#313244");
    public static final int SURFACE1 = Color.parseColor("#45475A");
    public static final int OVERLAY0 = Color.parseColor("#6C7086");
    public static final int SUBTEXT0 = Color.parseColor("#A6ADC8");
    public static final int TEXT = Color.parseColor("#CDD6F4");
    public static final int MAUVE = Color.parseColor("#CBA6F7");
    public static final int BLUE = Color.parseColor("#89B4FA");
    public static final int GREEN = Color.parseColor("#A6E3A1");
    public static final int YELLOW = Color.parseColor("#F9E2AF");
    public static final int RED = Color.parseColor("#F38BA8");

    public static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    public static GradientDrawable box(int bgColor, int borderColor, float strokeDp, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(0f);
        drawable.setColor(bgColor);
        if (strokeDp > 0f) {
            drawable.setStroke(Math.max(1, Math.round(strokeDp * context.getResources().getDisplayMetrics().density)), borderColor);
        }
        return drawable;
    }

    public static TextView monoText(Context context, String text, float sizeSp, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.MONOSPACE, bold ? Typeface.BOLD : Typeface.NORMAL);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    public static TextView sectionHeader(Context context, String label) {
        TextView tv = monoText(context, "[ " + label + " ]", 11f, OVERLAY0, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = dp(context, 10);
        lp.bottomMargin = dp(context, 6);
        tv.setLayoutParams(lp);
        return tv;
    }

    public static TextView button(
            Context context,
            String label,
            int textColor,
            int borderColor,
            View.OnClickListener onClick
    ) {
        return button(context, label, MANTLE, textColor, borderColor, onClick);
    }

    public static TextView button(
            Context context,
            String label,
            int bgColor,
            int textColor,
            int borderColor,
            View.OnClickListener onClick
    ) {
        TextView btn = monoText(context, label, 11.5f, textColor, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(box(bgColor, borderColor, 1f, context));
        int px = dp(context, 10);
        int py = dp(context, 7);
        btn.setPadding(px, py, px, py);
        btn.setSingleLine(true);
        btn.setEllipsize(TextUtils.TruncateAt.END);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(onClick);
        return btn;
    }

    public static EditText input(Context context, String hint, String initialText) {
        EditText edit = new EditText(context);
        edit.setHint(hint);
        edit.setHintTextColor(OVERLAY0);
        edit.setTextColor(TEXT);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        edit.setTypeface(Typeface.MONOSPACE);
        edit.setSingleLine(true);
        edit.setBackground(box(CRUST, SURFACE0, 1f, context));
        int p = dp(context, 8);
        edit.setPadding(p, p, p, p);
        if (initialText != null) {
            edit.setText(initialText);
        }
        return edit;
    }

    public static Dialog createMochaDialog(Activity activity, String title, View body) {
        return createMochaDialog(activity, title, body, false);
    }

    public static Dialog createMochaDialog(Activity activity, String title, View body, boolean fixedHeight) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(box(BASE, MAUVE, 1.5f, activity));

        // Barra superior estilo system24
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(box(MANTLE, SURFACE0, 0f, activity));
        int hp = dp(activity, 10);
        header.setPadding(hp, dp(activity, 8), hp, dp(activity, 8));

        TextView titleView = monoText(activity, title, 12.5f, MAUVE, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleView.setLayoutParams(titleLp);
        header.addView(titleView);

        TextView closeBtn = button(activity, " x ", BASE, SUBTEXT0, SURFACE0, v -> {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        });
        closeBtn.setPadding(dp(activity, 6), dp(activity, 3), dp(activity, 6), dp(activity, 3));
        header.addView(closeBtn);

        View divider = new View(activity);
        divider.setBackgroundColor(SURFACE0);
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1)));

        body.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                fixedHeight ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT,
                fixedHeight ? 1f : 0f
        ));

        root.addView(header);
        root.addView(divider);
        root.addView(body);

        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        int dialogW = Math.round(screenW * 0.94f);
        int dialogH = fixedHeight ? Math.round(screenH * 0.84f) : ViewGroup.LayoutParams.WRAP_CONTENT;

        // ContentFrameLayout requires FrameLayout.LayoutParams (never raw ViewGroup.LayoutParams).
        dialog.setContentView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dialogH));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(dialogW, dialogH);
            WindowManager.LayoutParams attrs = window.getAttributes();
            attrs.dimAmount = 0.72f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(attrs);
        }
        return dialog;
    }

    public static void addHorizontalGap(LinearLayout row, Context context, int dpSize) {
        View spacer = new View(context);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(dp(context, dpSize), 1));
        row.addView(spacer);
    }

    private MochaUi() {
    }
}
