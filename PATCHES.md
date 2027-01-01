# Patches

> Generated from `patches-list.json` — **v1.3.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## GitHub (com.github.android)

**Supported versions:** `1.289.1`

| Patch | Details |
|---|---|
| **Browser Features Bridge** | Enhances GitHub's built-in WebView with a system24 action bar, optional Catppuccin Mocha CSS, desktop UA toggle, external downloads, and shortcuts to web-only tools (github.dev, Code Search, Settings, Insights, DeepWiki, Star History). |
| **Catppuccin Mocha Theme** | Applies the Catppuccin Mocha color palette to GitHub Mobile's dark theme XML resources with configurable accent color.<br><sub>Options: Accent color, AMOLED pure black background, system24 sharp corners (0dp)</sub> |
| **Remove tracking permissions** | Removes advertising ID, AdServices attribution, and Play install referrer permissions from AndroidManifest.xml. |
| **TUI Quick Dock** | Adds a collapsible Catppuccin Mocha system24 floating dock ([gh+]) to quickly open Trending, Web Hub, and Roa's Patches settings. |
| **Trending &amp; Discovery Feed** | Adds a daily/weekly/monthly trending repositories feed (GitHub Trending, OSS Insight, GitHub Search, Hacker News) with Catppuccin Mocha UI. |
| **Unlock developer settings shortcut** | Adds shortcuts inside Roa's Patches settings to launch GitHub's hidden DeveloperSettingsActivity and TestingSettingsActivity. |

---

## Google Antigravity (com.google.android.apps.antigravity)

**Supported versions:** `2026.12.18.1048586977`

| Patch | Details |
|---|---|
| **Android 11 compatibility** | Lowers minSdkVersion to Android 11 (API 30) and shims Android 12-14 (API 31-34) framework calls so Google Antigravity runs on Android 11, 12, and 13 devices. |
| **MicroG support** | Routes Google Play Services and Google account auth calls in Google Antigravity to Morphe MicroG (8.0.2+ recommended for GoogleAuthAangService) with package signature spoofing.<br><sub>Options: MicroG / GmsCore vendor, Target package name</sub> |

---
