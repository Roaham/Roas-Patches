package dev.roa.patches.github.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import dev.roa.patches.github.misc.extension.sharedExtensionPatch

private const val ENTRY_POINTS_CLASS = "Ldev/roa/extension/github/RoaEntryPoints;"

private val includedSettings = linkedSetOf<String>()

internal fun addSetting(featureKey: String) {
    includedSettings.add(featureKey)
}

internal fun MutableMethod.injectBeforeLastReturnVoid(smali: String) {
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex == -1) {
        throw PatchException("No return-void instruction found in $definingClass->$name")
    }
    addInstructions(returnIndex, smali)
}

internal val settingsPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        val mainCall = "invoke-static { p0 }, $ENTRY_POINTS_CLASS->onMainActivityReady(Landroid/app/Activity;)V"
        MainActivityOnCreateFingerprint.method.injectBeforeLastReturnVoid(mainCall)
        MainActivityOnResumeFingerprint.method.injectBeforeLastReturnVoid(mainCall)

        SettingsActivityOnCreateFingerprint.method.injectBeforeLastReturnVoid(
            "invoke-static { p0 }, $ENTRY_POINTS_CLASS->onSettingsActivityCreated(Landroid/app/Activity;)V"
        )
    }

    finalize {
        GetIncludedSettingsExtensionFingerprint.method.returnEarly(
            includedSettings.joinToString(",")
        )
        includedSettings.clear()
    }
}
