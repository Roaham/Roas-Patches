package dev.roa.extension.github;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Preferencias de Roa's Patches guardadas en las preferencias de la propia app.
 */
@SuppressWarnings("unused")
public final class RoaSettings {
    // Claves de parches que se inyectan en getIncludedSettings() durante finalize.
    public static final String FEATURE_DOCK = "roa_dock_enabled";
    public static final String FEATURE_TRENDING = "roa_trending_enabled";
    public static final String FEATURE_WEB_BRIDGE = "roa_web_bridge_enabled";
    public static final String FEATURE_DEVTOOLS = "roa_devtools_enabled";

    // Dock flotante TUI (system24)
    public static final BooleanSetting DOCK_ENABLED = new BooleanSetting(FEATURE_DOCK, TRUE);
    public static final BooleanSetting DOCK_COMPACT = new BooleanSetting("roa_dock_compact", TRUE);
    public static final StringSetting DOCK_POSITION = new StringSetting("roa_dock_position", "bottom_right");

    // Feed Trending & Discovery diario
    public static final BooleanSetting TRENDING_ENABLED = new BooleanSetting(FEATURE_TRENDING, TRUE);
    public static final StringSetting TRENDING_SOURCE = new StringSetting("roa_trending_source", "github_trending");
    public static final StringSetting TRENDING_PERIOD = new StringSetting("roa_trending_period", "daily");
    public static final StringSetting TRENDING_LANGUAGE = new StringSetting("roa_trending_language", "all");

    // Puente a funciones web de navegador
    public static final BooleanSetting WEB_BRIDGE_ENABLED = new BooleanSetting(FEATURE_WEB_BRIDGE, TRUE);
    public static final BooleanSetting WEB_MOCHA_CSS = new BooleanSetting("roa_web_mocha_css", TRUE);
    public static final BooleanSetting WEB_DESKTOP_UA = new BooleanSetting("roa_web_desktop_ua", FALSE);
    public static final StringSetting LAST_REPO = new StringSetting("roa_last_repo", "torvalds/linux", false, false);

    // Acceso rápido a Developer / Testing Settings internos
    public static final BooleanSetting DEVTOOLS_ENABLED = new BooleanSetting(FEATURE_DEVTOOLS, FALSE);

    /**
     * Reescrito en tiempo de parcheo (finalize) con la lista separada por comas de
     * las claves de los parches realmente aplicados.
     */
    private static String getIncludedSettings() {
        return "";
    }

    public static boolean isFeaturePatched(String featureKey) {
        String raw = getIncludedSettings();
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        List<String> keys = Arrays.asList(raw.split(","));
        return keys.contains(featureKey);
    }

    public static String nextValue(String current, String[] options) {
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(current)) {
                return options[(i + 1) % options.length];
            }
        }
        return options[0];
    }

    private RoaSettings() {
    }
}
