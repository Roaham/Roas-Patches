package dev.roa.patches.github.devtools

import app.morphe.patcher.patch.patch
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

@Suppress("unused")
val developerSettingsPatch = patch(
    name = "Unlock developer settings shortcut",
    description = "Adds shortcuts inside Roa's Patches settings to launch GitHub's hidden DeveloperSettingsActivity and TestingSettingsActivity.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_devtools_enabled")
    }
}
