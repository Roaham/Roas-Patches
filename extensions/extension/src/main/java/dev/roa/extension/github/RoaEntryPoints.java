package dev.roa.extension.github;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Puntos de entrada llamados por los hooks de bytecode en MainActivity y SettingsActivity.
 */
@SuppressWarnings("unused")
public final class RoaEntryPoints {
    private static final String DOCK_TAG = "roa_tui_dock";
    private static final String SETTINGS_BAR_TAG = "roa_settings_bar";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final int MAX_RETRIES = 6;
    private static final long RETRY_DELAY_MS = 150L;

    private static boolean dockExpanded = false;

    public static void onMainActivityReady(Activity activity) {
        try {
            if (activity == null) return;
            RoaSettings.init(activity);
            MAIN_HANDLER.post(() -> attachOrRefreshDockWithRetry(activity, 0));
        } catch (Throwable ex) {
            Logger.printException(() -> "onMainActivityReady failure", ex);
        }
    }

    public static void onSettingsActivityCreated(Activity activity) {
        try {
            if (activity == null) return;
            RoaSettings.init(activity);
            MAIN_HANDLER.post(() -> attachSettingsBarWithRetry(activity, 0));
        } catch (Throwable ex) {
            Logger.printException(() -> "onSettingsActivityCreated failure", ex);
        }
    }

    private static void attachOrRefreshDockWithRetry(Activity activity, int attempt) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (activity.getWindow() == null) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> attachOrRefreshDockWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof FrameLayout)) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> attachOrRefreshDockWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }
            attachOrRefreshDock(activity);
        } catch (Exception ex) {
            Logger.printException(() -> "attachOrRefreshDockWithRetry failure", ex);
        }
    }

    private static void attachSettingsBarWithRetry(Activity activity, int attempt) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (activity.getWindow() == null) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> attachSettingsBarWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof FrameLayout)) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> attachSettingsBarWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }
            FrameLayout content = (FrameLayout) root;
            int settingsId = activity.getResources().getIdentifier("settings_container", "id", activity.getPackageName());
            View settingsContainer = settingsId != 0 ? activity.findViewById(settingsId) : null;
            if (settingsContainer == null && content.getChildCount() == 0 && attempt < MAX_RETRIES) {
                MAIN_HANDLER.postDelayed(() -> attachSettingsBarWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                return;
            }
            attachSettingsBar(activity);
        } catch (Exception ex) {
            Logger.printException(() -> "attachSettingsBarWithRetry failure", ex);
        }
    }

    private static void attachOrRefreshDock(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof FrameLayout)) {
                return;
            }
            FrameLayout content = (FrameLayout) root;
            View existing = content.findViewWithTag(DOCK_TAG);
            if (existing != null) {
                content.removeView(existing);
            }

            boolean dockPatched = RoaSettings.isFeaturePatched(RoaSettings.FEATURE_DOCK);
            if (!dockPatched || !RoaSettings.DOCK_ENABLED.get()) {
                return;
            }

            boolean expanded = dockExpanded || !RoaSettings.DOCK_COMPACT.get();

            LinearLayout dock = new LinearLayout(activity);
            dock.setTag(DOCK_TAG);
            dock.setOrientation(LinearLayout.HORIZONTAL);
            dock.setGravity(Gravity.CENTER_VERTICAL);
            dock.setBackground(MochaUi.leftAccentBox(activity, MochaUi.CRUST, MochaUi.MAUVE, MochaUi.MAUVE));
            dock.setElevation(MochaUi.dp(activity, 10));

            int bp = MochaUi.dp(activity, 9);
            int by = MochaUi.dp(activity, 6);
            dock.setPadding(MochaUi.dp(activity, 3), 0, 0, 0);

            if (expanded) {
                if (RoaSettings.isFeaturePatched(RoaSettings.FEATURE_TRENDING) && RoaSettings.TRENDING_ENABLED.get()) {
                    TextView trendBtn = dockButton(activity, "trend", MochaUi.MAUVE, bp, by,
                            v -> TrendingFeedDialog.show(activity));
                    dock.addView(trendBtn);
                    dock.addView(dockDivider(activity));
                }
                if (RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE) && RoaSettings.WEB_BRIDGE_ENABLED.get()) {
                    TextView webBtn = dockButton(activity, "web", MochaUi.BLUE, bp, by,
                            v -> WebHubDialog.show(activity));
                    dock.addView(webBtn);
                    dock.addView(dockDivider(activity));
                }
                TextView cfgBtn = dockButton(activity, "cfg", MochaUi.SUBTEXT0, bp, by,
                        v -> RoaSettingsDialog.show(activity, () -> attachOrRefreshDock(activity)));
                dock.addView(cfgBtn);

                if (RoaSettings.DOCK_COMPACT.get()) {
                    dock.addView(dockDivider(activity));
                    TextView foldBtn = dockButton(activity, "×", MochaUi.OVERLAY0, bp, by, v -> {
                        dockExpanded = false;
                        attachOrRefreshDock(activity);
                    });
                    dock.addView(foldBtn);
                }
            } else {
                TextView pill = dockButton(activity, "gh+", MochaUi.MAUVE, bp, by, v -> {
                    dockExpanded = true;
                    attachOrRefreshDock(activity);
                });
                pill.setOnLongClickListener(v -> {
                    RoaSettingsDialog.show(activity, () -> attachOrRefreshDock(activity));
                    return true;
                });
                dock.addView(pill);
            }

            String pos = RoaSettings.DOCK_POSITION.get();
            boolean isLoginScreen = activity.getClass().getSimpleName().contains("Login");
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (isLoginScreen) {
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = MochaUi.dp(activity, 56);
                lp.rightMargin = MochaUi.dp(activity, 12);
            } else if ("top_right".equals(pos)) {
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = MochaUi.dp(activity, 92);
                lp.rightMargin = MochaUi.dp(activity, 10);
            } else if ("bottom_left".equals(pos)) {
                lp.gravity = Gravity.BOTTOM | Gravity.START;
                lp.bottomMargin = MochaUi.dp(activity, 96);
                lp.leftMargin = MochaUi.dp(activity, 10);
            } else {
                lp.gravity = Gravity.BOTTOM | Gravity.END;
                lp.bottomMargin = MochaUi.dp(activity, 96);
                lp.rightMargin = MochaUi.dp(activity, 10);
            }

            content.addView(dock, lp);
        } catch (Throwable ex) {
            Logger.printException(() -> "attachOrRefreshDock failure", ex);
        }
    }

    private static void attachSettingsBar(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            View root = activity.findViewById(android.R.id.content);
            if (!(root instanceof FrameLayout)) {
                return;
            }
            FrameLayout content = (FrameLayout) root;
            if (content.findViewWithTag(SETTINGS_BAR_TAG) != null) {
                return;
            }

            LinearLayout bar = new LinearLayout(activity);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            int px = MochaUi.dp(activity, 4);
            int py = MochaUi.dp(activity, 2);
            bar.setPadding(px, py, px, py);

            TextView label = MochaUi.monoText(activity, "catppuccin mocha · system24", 11.5f, MochaUi.TEXT, true);
            label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            bar.addView(label);

            TextView openBtn = MochaUi.monoText(activity, "[ abrir ]", 11f, MochaUi.MAUVE, true);
            bar.addView(openBtn);

            FrameLayout framed = MochaUi.framedPanel(activity, "roa's patches", bar, true, MochaUi.CRUST, MochaUi.MANTLE);
            framed.setTag(SETTINGS_BAR_TAG);
            framed.setElevation(MochaUi.dp(activity, 10));
            framed.setOnClickListener(v -> RoaSettingsDialog.show(activity, null));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.gravity = Gravity.BOTTOM;
            int margin = MochaUi.dp(activity, 12);
            lp.leftMargin = margin;
            lp.rightMargin = margin;
            lp.bottomMargin = MochaUi.dp(activity, 24);

            // Da margen inferior al contenedor de ajustes para no tapar la última fila.
            int settingsId = activity.getResources().getIdentifier("settings_container", "id", activity.getPackageName());
            View settingsContainer = settingsId != 0 ? activity.findViewById(settingsId) : null;
            if (settingsContainer != null) {
                settingsContainer.setPadding(
                        settingsContainer.getPaddingLeft(),
                        settingsContainer.getPaddingTop(),
                        settingsContainer.getPaddingRight(),
                        MochaUi.dp(activity, 94)
                );
                if (settingsContainer instanceof ViewGroup) {
                    ((ViewGroup) settingsContainer).setClipToPadding(false);
                }
            }

            content.addView(framed, lp);
        } catch (Throwable ex) {
            Logger.printException(() -> "attachSettingsBar failure", ex);
        }
    }

    private static TextView dockButton(Activity activity, String label, int color, int px, int py, View.OnClickListener onClick) {
        TextView tv = MochaUi.monoText(activity, label, 11f, color, true);
        tv.setPadding(px, py, px, py);
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setOnClickListener(onClick);
        return tv;
    }

    private static View dockDivider(Activity activity) {
        View div = new View(activity);
        div.setBackgroundColor(MochaUi.SURFACE0);
        div.setLayoutParams(new LinearLayout.LayoutParams(MochaUi.dp(activity, 1), MochaUi.dp(activity, 18)));
        return div;
    }

    private RoaEntryPoints() {
    }
}
