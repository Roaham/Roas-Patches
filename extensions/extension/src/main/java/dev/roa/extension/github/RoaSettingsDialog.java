package dev.roa.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Menú de ajustes de Roa's Patches (Catppuccin Mocha + system24).
 * Solo muestra opciones correspondientes a los parches realmente aplicados en el APK.
 */
public final class RoaSettingsDialog {
    private static final String[] DOCK_POSITIONS = {"bottom_right", "top_right", "bottom_left"};

    public static void show(Activity activity, Runnable onChanged) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            RoaSettings.init(activity);
            ScrollView scroll = new ScrollView(activity);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = MochaUi.dp(activity, 10);
        body.setPadding(pad, pad, pad, pad);
        scroll.addView(body);

        boolean hasTrending = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_TRENDING);
        boolean hasWeb = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE);
        boolean hasDock = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DOCK);
        boolean hasDev = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DEVTOOLS);

        if (hasTrending) {
            body.addView(MochaUi.sectionHeader(activity, "trending & feed"));
            body.addView(toggleRow(activity, "Activar feed Trending diario", RoaSettings.TRENDING_ENABLED, onChanged));
            body.addView(cycleRow(activity, "Fuente", RoaSettings.TRENDING_SOURCE, TrendingFetcher.SOURCES, onChanged));
            body.addView(cycleRow(activity, "Periodo", RoaSettings.TRENDING_PERIOD, TrendingFetcher.PERIODS, onChanged));
            body.addView(cycleRow(activity, "Lenguaje", RoaSettings.TRENDING_LANGUAGE, TrendingFetcher.LANGUAGES, onChanged));
        }

        if (hasWeb) {
            body.addView(MochaUi.sectionHeader(activity, "web bridge"));
            body.addView(toggleRow(activity, "Mejorar WebView interno", RoaSettings.WEB_BRIDGE_ENABLED, onChanged));
            body.addView(toggleRow(activity, "Inyectar CSS Catppuccin Mocha", RoaSettings.WEB_MOCHA_CSS, onChanged));
            body.addView(toggleRow(activity, "User-Agent de escritorio", RoaSettings.WEB_DESKTOP_UA, onChanged));
        }

        if (hasDock) {
            body.addView(MochaUi.sectionHeader(activity, "dock tui (system24)"));
            body.addView(toggleRow(activity, "Mostrar dock flotante [gh+]", RoaSettings.DOCK_ENABLED, onChanged));
            body.addView(toggleRow(activity, "Iniciar contraído", RoaSettings.DOCK_COMPACT, onChanged));
            body.addView(cycleRow(activity, "Posición", RoaSettings.DOCK_POSITION, DOCK_POSITIONS, onChanged));
        }

        if (hasDev) {
            body.addView(MochaUi.sectionHeader(activity, "developer tools"));
            body.addView(toggleRow(activity, "Activar accesos internos", RoaSettings.DEVTOOLS_ENABLED, onChanged));
            LinearLayout devRow = new LinearLayout(activity);
            devRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView devBtn = MochaUi.button(activity, "DeveloperSettings", MochaUi.YELLOW, MochaUi.SURFACE0,
                    v -> GitHubNavigator.launchInternalActivity(activity, "com.github.developersettings.DeveloperSettingsActivity"));
            TextView testBtn = MochaUi.button(activity, "TestingSettings", MochaUi.YELLOW, MochaUi.SURFACE0,
                    v -> GitHubNavigator.launchInternalActivity(activity, "com.github.testingsettings.TestingSettingsActivity"));
            devBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            testBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            devRow.addView(devBtn);
            MochaUi.addHorizontalGap(devRow, activity, 5);
            devRow.addView(testBtn);
            body.addView(devRow);
        }

        if (!hasTrending && !hasWeb && !hasDock && !hasDev) {
            body.addView(MochaUi.monoText(
                    activity,
                    "No hay parches de extensión activos en este APK.",
                    11.5f,
                    MochaUi.SUBTEXT0,
                    false
            ));
        } else {
            body.addView(MochaUi.sectionHeader(activity, "accesos rápidos"));
            LinearLayout quick = new LinearLayout(activity);
            quick.setOrientation(LinearLayout.HORIZONTAL);
            if (hasTrending) {
                TextView tBtn = MochaUi.button(activity, "abrir trending", MochaUi.MAUVE, MochaUi.MAUVE,
                        v -> TrendingFeedDialog.show(activity));
                tBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                quick.addView(tBtn);
            }
            if (hasTrending && hasWeb) {
                MochaUi.addHorizontalGap(quick, activity, 5);
            }
            if (hasWeb) {
                TextView wBtn = MochaUi.button(activity, "abrir web hub", MochaUi.BLUE, MochaUi.SURFACE0,
                        v -> WebHubDialog.show(activity));
                wBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                quick.addView(wBtn);
            }
            if (quick.getChildCount() > 0) {
                body.addView(quick);
            }
        }

            Dialog dialog = MochaUi.createMochaDialog(activity, "roa's patches :: ajustes", scroll, false);
            dialog.show();
        } catch (Throwable ex) {
            Logger.printException(() -> "RoaSettingsDialog.show failure", ex);
            if (activity != null) {
                GitHubNavigator.toast(activity, "[err] ajustes no disponibles");
            }
        }
    }

    private static View toggleRow(Activity activity, String label, RoaSettings.BoolPref setting, Runnable onChanged) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(MochaUi.box(MochaUi.MANTLE, MochaUi.SURFACE0, 1f, activity));
        int px = MochaUi.dp(activity, 9);
        int py = MochaUi.dp(activity, 7);
        row.setPadding(px, py, px, py);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = MochaUi.dp(activity, 5);
        row.setLayoutParams(lp);

        TextView text = MochaUi.monoText(activity, label, 11.5f, MochaUi.TEXT, false);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        Switch toggle = new Switch(activity);
        toggle.setChecked(setting.get());
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setting.save(isChecked);
            if (onChanged != null) {
                try {
                    onChanged.run();
                } catch (Throwable ignored) {
                }
            }
        });
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    private static View cycleRow(Activity activity, String label, RoaSettings.StringPref setting, String[] values, Runnable onChanged) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(MochaUi.box(MochaUi.MANTLE, MochaUi.SURFACE0, 1f, activity));
        int px = MochaUi.dp(activity, 9);
        int py = MochaUi.dp(activity, 7);
        row.setPadding(px, py, px, py);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = MochaUi.dp(activity, 5);
        row.setLayoutParams(lp);

        TextView text = MochaUi.monoText(activity, label, 11.5f, MochaUi.SUBTEXT0, false);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        TextView valBtn = MochaUi.button(activity, setting.get(), MochaUi.BASE, MochaUi.MAUVE, MochaUi.SURFACE0, null);
        valBtn.setPadding(MochaUi.dp(activity, 8), MochaUi.dp(activity, 4), MochaUi.dp(activity, 8), MochaUi.dp(activity, 4));
        View.OnClickListener cycle = v -> {
            String next = RoaSettings.nextValue(setting.get(), values);
            setting.save(next);
            valBtn.setText(next);
            if (onChanged != null) {
                try {
                    onChanged.run();
                } catch (Throwable ignored) {
                }
            }
        };
        valBtn.setOnClickListener(cycle);
        row.setOnClickListener(cycle);
        row.addView(valBtn);
        return row;
    }

    private RoaSettingsDialog() {
    }
}
