package dev.roa.extension.github;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Mejora la WebViewActivity nativa de GitHub con barra de controles TUI (system24),
 * modo escritorio opcional, descargas externas e inyección opcional de CSS Catppuccin Mocha.
 */
@SuppressWarnings("unused")
public final class WebBridgeExtension {
    private static final String BAR_TAG = "roa_web_bridge_bar";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final int MAX_RETRIES = 8;
    private static final long RETRY_DELAY_MS = 120L;
    private static final String DESKTOP_UA =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private static final String MOCHA_CSS_JS =
            "(function(){try{" +
            "if(document.getElementById('roa-mocha-css'))return;" +
            "var s=document.createElement('style');s.id='roa-mocha-css';" +
            "s.textContent='html,body,.application-main,.Header,header,footer{background:#11111b!important;color:#cdd6f4!important;}" +
            ".Box,.Box-header,.Box-row,.border,.card,.color-bg-default,.color-bg-subtle,.subnav-item,input,textarea,select{" +
            "background:#181825!important;border-color:#313244!important;border-radius:0px!important;color:#cdd6f4!important;}" +
            "a,.Link--primary{color:#cba6f7!important;}.color-fg-muted{color:#a6adc8!important;}" +
            ".btn,.Button,.Label,.topic-tag{border-radius:0px!important;border-color:#313244!important;}';" +
            "document.head&&document.head.appendChild(s);" +
            "}catch(e){}})();";

    public static void enhanceWebViewActivity(Activity activity) {
        try {
            if (activity == null) return;
            RoaSettings.init(activity);
            MAIN_HANDLER.post(() -> enhanceWithRetry(activity, 0));
        } catch (Throwable ex) {
            Logger.printException(() -> "enhanceWebViewActivity failure", ex);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private static void enhanceWithRetry(Activity activity, int attempt) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (!RoaSettings.isFeaturePatched(RoaSettings.FEATURE_WEB_BRIDGE)
                    || !RoaSettings.WEB_BRIDGE_ENABLED.get()) {
                return;
            }
            if (activity.getWindow() == null) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> enhanceWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }

            int webViewId = activity.getResources().getIdentifier("web_view", "id", activity.getPackageName());
            int rootId = activity.getResources().getIdentifier("root_view", "id", activity.getPackageName());
            WebView webView = webViewId != 0 ? activity.findViewById(webViewId) : null;
            if (webView == null) {
                if (attempt < MAX_RETRIES) {
                    MAIN_HANDLER.postDelayed(() -> enhanceWithRetry(activity, attempt + 1), RETRY_DELAY_MS);
                }
                return;
            }

            View rootView = rootId != 0 ? activity.findViewById(rootId) : null;
            if (!(rootView instanceof LinearLayout)) {
                return;
            }
            LinearLayout root = (LinearLayout) rootView;
            if (root.findViewWithTag(BAR_TAG) != null) {
                return;
            }

            webView.setBackgroundColor(MochaUi.CRUST);
            WebSettings ws = webView.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            ws.setLoadWithOverviewMode(true);
            ws.setUseWideViewPort(true);
            ws.setSupportZoom(true);
            ws.setBuiltInZoomControls(true);
            ws.setDisplayZoomControls(false);
            String defaultUa = ws.getUserAgentString();
            if (RoaSettings.WEB_DESKTOP_UA.get()) {
                ws.setUserAgentString(DESKTOP_UA);
            }

            try {
                CookieManager cm = CookieManager.getInstance();
                cm.setAcceptCookie(true);
                cm.setAcceptThirdPartyCookies(webView, true);
            } catch (Throwable ignored) {
            }

            webView.setDownloadListener((url, ua, cd, mime, len) ->
                    GitHubNavigator.openInExternalBrowser(activity, url));

            WebViewClient existingClient = Build.VERSION.SDK_INT >= 26 ? webView.getWebViewClient() : null;
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                    if (existingClient != null) {
                        try {
                            return existingClient.shouldOverrideUrlLoading(view, request);
                        } catch (Throwable ignored) {
                        }
                    }
                    return false;
                }

                @Override
                public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                    if (existingClient != null) {
                        try {
                            existingClient.onPageStarted(view, url, favicon);
                        } catch (Throwable ignored) {
                        }
                    } else {
                        super.onPageStarted(view, url, favicon);
                    }
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (existingClient != null) {
                        try {
                            existingClient.onPageFinished(view, url);
                        } catch (Throwable ignored) {
                        }
                    } else {
                        super.onPageFinished(view, url);
                    }
                    if (RoaSettings.WEB_MOCHA_CSS.get()
                            && url != null
                            && url.contains("github.com")) {
                        try {
                            view.evaluateJavascript(MOCHA_CSS_JS, null);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            });

            // Hace que el WebView ocupe el espacio restante sobre la barra inferior TUI.
            ViewGroup.LayoutParams wlp = webView.getLayoutParams();
            if (wlp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) wlp;
                lp.height = 0;
                lp.weight = 1f;
                webView.setLayoutParams(lp);
            }

            LinearLayout bar = new LinearLayout(activity);
            bar.setTag(BAR_TAG);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setBackground(MochaUi.box(MochaUi.MANTLE, MochaUi.SURFACE0, 1f, activity));
            int pad = MochaUi.dp(activity, 4);
            bar.setPadding(pad, pad, pad, pad);

            TextView backBtn = navBtn(activity, "←", MochaUi.TEXT, v -> {
                if (webView.canGoBack()) webView.goBack();
                else activity.finish();
            });
            TextView fwdBtn = navBtn(activity, "→", MochaUi.TEXT, v -> {
                if (webView.canGoForward()) webView.goForward();
            });
            TextView reloadBtn = navBtn(activity, "↻", MochaUi.BLUE, v -> webView.reload());
            TextView uaBtn = navBtn(activity, RoaSettings.WEB_DESKTOP_UA.get() ? "pc" : "mob", MochaUi.YELLOW, v -> {
                boolean next = !RoaSettings.WEB_DESKTOP_UA.get();
                RoaSettings.WEB_DESKTOP_UA.save(next);
                ws.setUserAgentString(next ? DESKTOP_UA : defaultUa);
                ((TextView) v).setText(next ? "pc" : "mob");
                webView.reload();
            });
            TextView cssBtn = navBtn(activity, RoaSettings.WEB_MOCHA_CSS.get() ? "css" : "raw", MochaUi.MAUVE, v -> {
                boolean next = !RoaSettings.WEB_MOCHA_CSS.get();
                RoaSettings.WEB_MOCHA_CSS.save(next);
                ((TextView) v).setText(next ? "css" : "raw");
                webView.reload();
            });
            TextView extBtn = navBtn(activity, "ext", MochaUi.GREEN, v -> {
                String current = webView.getUrl();
                if (current != null) GitHubNavigator.openInExternalBrowser(activity, current);
            });
            TextView copyBtn = navBtn(activity, "url", MochaUi.SUBTEXT0, v -> {
                String current = webView.getUrl();
                if (current != null) GitHubNavigator.copyToClipboard(activity, "url", current);
            });

            for (TextView btn : new TextView[]{backBtn, fwdBtn, reloadBtn, uaBtn, cssBtn, extBtn, copyBtn}) {
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                blp.setMargins(MochaUi.dp(activity, 2), 0, MochaUi.dp(activity, 2), 0);
                btn.setLayoutParams(blp);
                bar.addView(btn);
            }

            root.addView(bar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        } catch (Throwable ex) {
            Logger.printException(() -> "enhanceWebViewActivity failure", ex);
        }
    }

    private static TextView navBtn(Activity activity, String label, int color, View.OnClickListener onClick) {
        TextView btn = MochaUi.button(activity, label, Color.TRANSPARENT, color, MochaUi.SURFACE0, onClick);
        btn.setPadding(MochaUi.dp(activity, 4), MochaUi.dp(activity, 7), MochaUi.dp(activity, 4), MochaUi.dp(activity, 7));
        return btn;
    }

    private WebBridgeExtension() {
    }
}
