package dev.roa.patches.github.misc.settings

import app.morphe.patcher.Fingerprint

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/main/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/main/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal object SettingsActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/settings/SettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object SimplifiedLoginActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/auth/SimplifiedLoginActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object GetIncludedSettingsExtensionFingerprint : Fingerprint(
    definingClass = "Ldev/roa/extension/github/RoaSettings;",
    name = "getIncludedSettings",
    returnType = "Ljava/lang/String;",
)
