package dev.roa.patches.github.privacy

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

@Suppress("unused")
val removeTrackingPermissionsPatch = patch(
    name = "Remove tracking permissions",
    description = "Removes advertising ID, AdServices attribution, and Play install referrer permissions from AndroidManifest.xml.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val targets = manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in TRACKING_PERMISSIONS }
                .toList()
            targets.forEach { it.remove() }
        }
    }
}
