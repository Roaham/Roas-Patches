package dev.roa.patches.github.webbridge

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

private const val EXTENSION_CLASS = "Ldev/roa/extension/github/WebBridgeExtension;"

internal object WebViewActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/activities/WebViewActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val webBridgePatch = patch(
    name = "Browser Features Bridge",
    description = "Enhances GitHub's built-in WebView with a system24 action bar, optional Catppuccin Mocha CSS, desktop UA toggle, external downloads, and shortcuts to web-only tools (github.dev, Code Search, Settings, Insights, DeepWiki, Star History).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_web_bridge_enabled")

        WebViewActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->enhanceWebViewActivity(Landroid/app/Activity;)V",
        )
    }
}
