package dev.roa.patches.github.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import dev.roa.patches.github.misc.extension.sharedExtensionPatch

private const val ENTRY_POINTS_CLASS = "Ldev/roa/extension/github/RoaEntryPoints;"

private val includedSettings = linkedSetOf<String>()

internal fun addSetting(featureKey: String) {
    includedSettings.add(featureKey)
}

internal val settingsPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        val mainCall = "invoke-static { p0 }, $ENTRY_POINTS_CLASS->onMainActivityReady(Landroid/app/Activity;)V"
        MainActivityOnCreateFingerprint.method.addInstructions(0, mainCall)
        MainActivityOnResumeFingerprint.method.addInstructions(0, mainCall)
        SimplifiedLoginActivityOnCreateFingerprint.matchOrNull()?.method?.addInstructions(0, mainCall)

        SettingsActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $ENTRY_POINTS_CLASS->onSettingsActivityCreated(Landroid/app/Activity;)V",
        )
    }

    finalize {
        GetIncludedSettingsExtensionFingerprint.method.returnEarly(
            includedSettings.joinToString(",")
        )
        includedSettings.clear()
    }
}
