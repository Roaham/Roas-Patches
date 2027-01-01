package dev.roa.patches.github.dock

import app.morphe.patcher.patch.patch
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

@Suppress("unused")
val quickDockPatch = patch(
    name = "TUI Quick Dock",
    description = "Adds a collapsible Catppuccin Mocha system24 floating dock ([gh+]) to quickly open Trending, Web Hub, and Roa's Patches settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_dock_enabled")
    }
}
