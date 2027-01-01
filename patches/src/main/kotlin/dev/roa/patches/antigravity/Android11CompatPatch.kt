package dev.roa.patches.antigravity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import dev.roa.patches.shared.Constants.COMPATIBILITY_ANTIGRAVITY

private const val COMPAT_CLASS = "Ldev/roa/extension/antigravity/ApiCompat;"

private data class MethodKey(
    val definingClass: String,
    val name: String,
    val paramTypes: List<String>,
    val returnType: String,
)

private fun MethodReference.toKey(): MethodKey = MethodKey(
    definingClass = definingClass,
    name = name,
    paramTypes = parameterTypes.map { it.toString() },
    returnType = returnType,
)

private fun staticShim(name: String, paramTypes: List<String>, returnType: String): ImmutableMethodReference =
    ImmutableMethodReference(COMPAT_CLASS, name, paramTypes, returnType)

private data class FieldKey(
    val definingClass: String,
    val name: String,
    val type: String,
)

private fun FieldReference.toKey(): FieldKey = FieldKey(
    definingClass = definingClass,
    name = name,
    type = type,
)

private val STATIC_FIELD_SHIMS: Map<FieldKey, ImmutableFieldReference> = mapOf(
    FieldKey(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "ACTION_DRAG_START",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ) to ImmutableFieldReference(
        COMPAT_CLASS,
        "ACTION_DRAG_START",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ),
    FieldKey(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "ACTION_DRAG_DROP",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ) to ImmutableFieldReference(
        COMPAT_CLASS,
        "ACTION_DRAG_DROP",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ),
    FieldKey(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "ACTION_DRAG_CANCEL",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ) to ImmutableFieldReference(
        COMPAT_CLASS,
        "ACTION_DRAG_CANCEL",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ),
    FieldKey(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "ACTION_SHOW_TEXT_SUGGESTIONS",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ) to ImmutableFieldReference(
        COMPAT_CLASS,
        "ACTION_SHOW_TEXT_SUGGESTIONS",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ),
    FieldKey(
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
        "ACTION_SCROLL_IN_DIRECTION",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ) to ImmutableFieldReference(
        COMPAT_CLASS,
        "ACTION_SCROLL_IN_DIRECTION",
        "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;",
    ),
    FieldKey("Landroid/os/Build;", "SOC_MANUFACTURER", "Ljava/lang/String;") to
        ImmutableFieldReference(COMPAT_CLASS, "SOC_MANUFACTURER", "Ljava/lang/String;"),
    FieldKey("Landroid/os/Build;", "SOC_MODEL", "Ljava/lang/String;") to
        ImmutableFieldReference(COMPAT_CLASS, "SOC_MODEL", "Ljava/lang/String;"),
)

private val FONT_WEIGHT_FIELD = FieldKey("Landroid/content/res/Configuration;", "fontWeightAdjustment", "I")

private val SHIM_TABLE: Map<MethodKey, ImmutableMethodReference> = buildMap {
    fun instanceShim(
        targetClass: String,
        targetName: String,
        targetParams: List<String>,
        targetReturn: String,
        shimName: String = targetName,
        shimParams: List<String> = listOf(targetClass) + targetParams,
        shimReturn: String = targetReturn,
    ) {
        put(
            MethodKey(targetClass, targetName, targetParams, targetReturn),
            staticShim(shimName, shimParams, shimReturn),
        )
    }

    fun staticMethodShim(
        targetClass: String,
        targetName: String,
        targetParams: List<String>,
        targetReturn: String,
        shimName: String = targetName,
        shimParams: List<String> = targetParams,
        shimReturn: String = targetReturn,
    ) {
        put(
            MethodKey(targetClass, targetName, targetParams, targetReturn),
            staticShim(shimName, shimParams, shimReturn),
        )
    }

    // API 34 shims
    instanceShim(
        "Landroid/app/ActivityOptions;",
        "setPendingIntentBackgroundActivityStartMode",
        listOf("I"),
        "Landroid/app/ActivityOptions;",
    )
    instanceShim(
        "Landroid/app/ActivityOptions;",
        "setShareIdentityEnabled",
        listOf("Z"),
        "Landroid/app/ActivityOptions;",
    )
    staticMethodShim(
        "Landroid/app/BroadcastOptions;",
        "makeBasic",
        emptyList(),
        "Landroid/app/BroadcastOptions;",
        shimName = "broadcastOptionsMakeBasic",
        shimReturn = "Ljava/lang/Object;",
    )
    instanceShim(
        "Landroid/app/BroadcastOptions;",
        "setShareIdentityEnabled",
        listOf("Z"),
        "Landroid/app/BroadcastOptions;",
        shimName = "broadcastOptionsSetShareIdentityEnabled",
        shimParams = listOf("Ljava/lang/Object;", "Z"),
        shimReturn = "Ljava/lang/Object;",
    )
    instanceShim(
        "Landroid/app/BroadcastOptions;",
        "toBundle",
        emptyList(),
        "Landroid/os/Bundle;",
        shimName = "broadcastOptionsToBundle",
        shimParams = listOf("Ljava/lang/Object;"),
    )
    instanceShim(
        "Landroid/content/Context;",
        "sendBroadcast",
        listOf("Landroid/content/Intent;", "Ljava/lang/String;", "Landroid/os/Bundle;"),
        "V",
    )
    instanceShim(
        "Landroid/app/PendingIntent;",
        "send",
        listOf("Landroid/os/Bundle;"),
        "V",
        shimName = "pendingIntentSend",
    )
    instanceShim(
        "Landroid/app/job/JobScheduler;",
        "forNamespace",
        listOf("Ljava/lang/String;"),
        "Landroid/app/job/JobScheduler;",
        shimName = "jobSchedulerForNamespace",
    )
    instanceShim(
        "Landroid/content/Context;",
        "createDeviceContext",
        listOf("I"),
        "Landroid/content/Context;",
    )
    instanceShim(
        "Landroid/content/Context;",
        "getDeviceId",
        emptyList(),
        "I",
    )
    instanceShim(
        "Landroid/content/Context;",
        "registerDeviceIdChangeListener",
        listOf("Ljava/util/concurrent/Executor;", "Ljava/util/function/IntConsumer;"),
        "V",
    )
    instanceShim(
        "Landroid/content/Context;",
        "unregisterDeviceIdChangeListener",
        listOf("Ljava/util/function/IntConsumer;"),
        "V",
    )
    instanceShim(
        "Landroid/service/quicksettings/TileService;",
        "startActivityAndCollapse",
        listOf("Landroid/app/PendingIntent;"),
        "V",
    )
    instanceShim(
        "Landroid/view/SurfaceView;",
        "setSurfaceLifecycle",
        listOf("I"),
        "V",
    )
    instanceShim(
        "Landroid/view/VelocityTracker;",
        "getAxisVelocity",
        listOf("I"),
        "F",
    )
    instanceShim(
        "Landroid/view/ViewConfiguration;",
        "getScaledMaximumFlingVelocity",
        listOf("I", "I", "I"),
        "I",
    )
    instanceShim(
        "Landroid/view/ViewConfiguration;",
        "getScaledMinimumFlingVelocity",
        listOf("I", "I", "I"),
        "I",
    )
    instanceShim(
        "Landroid/view/ViewConfiguration;",
        "getScaledHandwritingSlop",
        emptyList(),
        "I",
    )
    instanceShim(
        "Landroid/view/ViewConfiguration;",
        "getScaledHandwritingGestureLineMargin",
        emptyList(),
        "I",
    )
    staticMethodShim(
        "Landroid/view/WindowInsets\$Type;",
        "systemOverlays",
        emptyList(),
        "I",
        shimName = "windowInsetsSystemOverlays",
    )
    instanceShim(
        "Landroid/view/WindowMetrics;",
        "getDensity",
        emptyList(),
        "F",
        shimName = "windowMetricsGetDensity",
    )
    instanceShim(
        "Landroid/view/accessibility/AccessibilityEvent;",
        "setAccessibilityDataSensitive",
        listOf("Z"),
        "V",
    )
    instanceShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo;",
        "setAccessibilityDataSensitive",
        listOf("Z"),
        "V",
    )
    instanceShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo;",
        "isAccessibilityDataSensitive",
        emptyList(),
        "Z",
    )
    instanceShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo;",
        "getContainerTitle",
        emptyList(),
        "Ljava/lang/CharSequence;",
    )
    instanceShim(
        "Landroid/view/accessibility/AccessibilityNodeInfo;",
        "getBoundsInWindow",
        listOf("Landroid/graphics/Rect;"),
        "V",
    )
    instanceShim(
        "Landroid/view/accessibility/AccessibilityManager;",
        "isRequestFromAccessibilityTool",
        emptyList(),
        "Z",
    )
    instanceShim(
        "Landroid/view/inputmethod/EditorInfo;",
        "setSupportedHandwritingGestures",
        listOf("Ljava/util/List;"),
        "V",
    )
    instanceShim(
        "Landroid/view/inputmethod/EditorInfo;",
        "setSupportedHandwritingGesturePreviews",
        listOf("Ljava/util/Set;"),
        "V",
    )
    instanceShim(
        "Landroid/view/inputmethod/CursorAnchorInfo\$Builder;",
        "addVisibleLineBounds",
        listOf("F", "F", "F", "F"),
        "Landroid/view/inputmethod/CursorAnchorInfo\$Builder;",
    )
    instanceShim(
        "Landroid/widget/TextView;",
        "setLineHeight",
        listOf("I", "F"),
        "V",
    )
    instanceShim(
        "Landroid/media/AudioTrack\$Builder;",
        "setContext",
        listOf("Landroid/content/Context;"),
        "Landroid/media/AudioTrack\$Builder;",
        shimName = "audioTrackSetContext",
    )
    instanceShim(
        "Landroid/graphics/Bitmap;",
        "hasGainmap",
        emptyList(),
        "Z",
        shimName = "bitmapHasGainmap",
    )
    instanceShim(
        "Landroid/graphics/Typeface;",
        "getSystemFontFamilyName",
        emptyList(),
        "Ljava/lang/String;",
    )

    // API 33 shims
    instanceShim(
        "Landroid/content/Intent;",
        "getParcelableExtra",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "Ljava/lang/Object;",
        shimName = "intentGetParcelableExtra",
    )
    instanceShim(
        "Landroid/content/Intent;",
        "getSerializableExtra",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "Ljava/io/Serializable;",
        shimName = "intentGetSerializableExtra",
    )
    instanceShim(
        "Landroid/content/Intent;",
        "getParcelableArrayListExtra",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "Ljava/util/ArrayList;",
        shimName = "intentGetParcelableArrayListExtra",
    )
    instanceShim(
        "Landroid/os/Bundle;",
        "getParcelable",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "Ljava/lang/Object;",
        shimName = "bundleGetParcelable",
    )
    instanceShim(
        "Landroid/os/Bundle;",
        "getParcelableArray",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "[Ljava/lang/Object;",
        shimName = "bundleGetParcelableArray",
    )
    instanceShim(
        "Landroid/os/Bundle;",
        "getParcelableArrayList",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "Ljava/util/ArrayList;",
        shimName = "bundleGetParcelableArrayList",
    )
    instanceShim(
        "Landroid/os/Bundle;",
        "getSerializable",
        listOf("Ljava/lang/String;", "Ljava/lang/Class;"),
        "Ljava/io/Serializable;",
        shimName = "bundleGetSerializable",
    )
    instanceShim(
        "Landroid/os/Parcel;",
        "readParcelable",
        listOf("Ljava/lang/ClassLoader;", "Ljava/lang/Class;"),
        "Ljava/lang/Object;",
        shimName = "parcelReadParcelable",
    )
    staticMethodShim(
        "Landroid/content/pm/PackageManager\$PackageInfoFlags;",
        "of",
        listOf("J"),
        "Landroid/content/pm/PackageManager\$PackageInfoFlags;",
        shimName = "packageInfoFlagsOf",
        shimReturn = "Ljava/lang/Object;",
    )
    instanceShim(
        "Landroid/content/pm/PackageManager;",
        "getPackageInfo",
        listOf("Ljava/lang/String;", "Landroid/content/pm/PackageManager\$PackageInfoFlags;"),
        "Landroid/content/pm/PackageInfo;",
        shimParams = listOf("Landroid/content/pm/PackageManager;", "Ljava/lang/String;", "Ljava/lang/Object;"),
    )
    staticMethodShim(
        "Landroid/content/pm/PackageManager\$ResolveInfoFlags;",
        "of",
        listOf("J"),
        "Landroid/content/pm/PackageManager\$ResolveInfoFlags;",
        shimName = "resolveInfoFlagsOf",
        shimReturn = "Ljava/lang/Object;",
    )
    instanceShim(
        "Landroid/content/pm/PackageManager;",
        "queryIntentActivities",
        listOf("Landroid/content/Intent;", "Landroid/content/pm/PackageManager\$ResolveInfoFlags;"),
        "Ljava/util/List;",
        shimParams = listOf("Landroid/content/pm/PackageManager;", "Landroid/content/Intent;", "Ljava/lang/Object;"),
    )
    staticMethodShim(
        "Landroid/content/pm/PackageManager\$ApplicationInfoFlags;",
        "of",
        listOf("J"),
        "Landroid/content/pm/PackageManager\$ApplicationInfoFlags;",
        shimName = "applicationInfoFlagsOf",
        shimReturn = "Ljava/lang/Object;",
    )
    instanceShim(
        "Landroid/content/pm/PackageManager;",
        "getApplicationInfo",
        listOf("Ljava/lang/String;", "Landroid/content/pm/PackageManager\$ApplicationInfoFlags;"),
        "Landroid/content/pm/ApplicationInfo;",
        shimParams = listOf("Landroid/content/pm/PackageManager;", "Ljava/lang/String;", "Ljava/lang/Object;"),
    )
    instanceShim(
        "Landroid/content/Context;",
        "registerReceiver",
        listOf("Landroid/content/BroadcastReceiver;", "Landroid/content/IntentFilter;", "I"),
        "Landroid/content/Intent;",
    )
    instanceShim(
        "Landroid/content/Context;",
        "registerReceiver",
        listOf(
            "Landroid/content/BroadcastReceiver;",
            "Landroid/content/IntentFilter;",
            "Ljava/lang/String;",
            "Landroid/os/Handler;",
            "I",
        ),
        "Landroid/content/Intent;",
    )
    instanceShim(
        "Landroid/widget/AbsListView;",
        "isSelectedChildViewEnabled",
        emptyList(),
        "Z",
    )
    instanceShim(
        "Landroid/widget/AbsListView;",
        "setSelectedChildViewEnabled",
        listOf("Z"),
        "V",
    )
    instanceShim(
        "Landroid/text/StaticLayout\$Builder;",
        "setLineBreakConfig",
        listOf("Landroid/graphics/text/LineBreakConfig;"),
        "Landroid/text/StaticLayout\$Builder;",
        shimParams = listOf("Landroid/text/StaticLayout\$Builder;", "Ljava/lang/Object;"),
    )
    staticMethodShim(
        "Landroid/text/BoringLayout;",
        "isBoring",
        listOf(
            "Ljava/lang/CharSequence;",
            "Landroid/text/TextPaint;",
            "Landroid/text/TextDirectionHeuristic;",
            "Z",
            "Landroid/text/BoringLayout\$Metrics;",
        ),
        "Landroid/text/BoringLayout\$Metrics;",
        shimName = "boringLayoutIsBoring",
    )

    // API 31 shims
    instanceShim(
        "Landroid/app/job/JobInfo\$Builder;",
        "setExpedited",
        listOf("Z"),
        "Landroid/app/job/JobInfo\$Builder;",
    )
    instanceShim(
        "Landroid/app/job/JobParameters;",
        "getStopReason",
        emptyList(),
        "I",
    )
}

internal object MobileMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/antigravity/mobile/MobileMainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val apiCompatBytecodePatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Guard MobileMainActivity.onCreate's SplashScreen setup (API 31+).
        val onCreateMethod = MobileMainActivityOnCreateFingerprint.method
        val insns = onCreateMethod.instructions
        val getSplashIdx = insns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).name == "getSplashScreen"
        }
        val setListenerIdx = insns.indexOfFirst { insn ->
            insn is ReferenceInstruction &&
                insn.reference is MethodReference &&
                (insn.reference as MethodReference).name == "setOnExitAnimationListener"
        }
        if (getSplashIdx == -1 || setListenerIdx <= getSplashIdx) {
            throw PatchException("Could not locate SplashScreen block in MobileMainActivity.onCreate")
        }
        val moveResultInsn = insns[getSplashIdx + 1]
        if (moveResultInsn.opcode != Opcode.MOVE_RESULT_OBJECT || moveResultInsn !is OneRegisterInstruction) {
            throw PatchException("Expected move-result-object after getSplashScreen() in MobileMainActivity.onCreate")
        }
        val scratchReg = moveResultInsn.registerA
        val afterListenerInsn = insns[setListenerIdx + 1]
        onCreateMethod.addInstructionsWithLabels(
            getSplashIdx,
            """
                invoke-static { }, $COMPAT_CLASS->isAtLeastApi31()Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :skip_splash_screen
            """.trimIndent(),
            ExternalLabel("skip_splash_screen", afterListenerInsn),
        )

        // 2. Rewrite API 31-34 framework invocations to ApiCompat shims across all DEX classes.
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Ldev/roa/extension/antigravity/")) {
                return@classDefForEach
            }
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                // Guard any method calling Bitmap.getGainmap() (API 34+) so Gainmap is never touched on API < 34.
                val callsGetGainmap = method.returnType == "Landroid/graphics/Bitmap;" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == "Landroid/graphics/Bitmap;" &&
                    impl.instructions.any { insn ->
                        insn is ReferenceInstruction &&
                            insn.reference is MethodReference &&
                            (insn.reference as MethodReference).let { r ->
                                r.definingClass == "Landroid/graphics/Bitmap;" && r.name == "getGainmap"
                            }
                    }
                if (callsGetGainmap) {
                    val mutableClass = mutableClassDefBy(classDef)
                    val mutableMethod = mutableClass.methods.first { m ->
                        m.name == method.name &&
                            m.returnType == method.returnType &&
                            m.parameterTypes == method.parameterTypes
                    }
                    val firstOriginal = mutableMethod.instructions.first()
                    mutableMethod.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $COMPAT_CLASS->isAtLeastApi34()Z
                            move-result v0
                            if-nez v0, :api34_gainmap
                            invoke-static { p0 }, $COMPAT_CLASS->copyHardwareBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                            move-result-object v0
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel("api34_gainmap", firstOriginal),
                    )
                    continue
                }
                val methodMatches = mutableListOf<Pair<Int, ImmutableMethodReference>>()
                val fieldMatches = mutableListOf<Pair<Int, ImmutableFieldReference>>()
                val fontWeightIndices = mutableListOf<Int>()
                impl.instructions.forEachIndexed { idx, insn ->
                    if (insn !is ReferenceInstruction) return@forEachIndexed
                    val ref = insn.reference
                    when (ref) {
                        is MethodReference -> {
                            val shim = SHIM_TABLE[ref.toKey()] ?: return@forEachIndexed
                            val op = insn.opcode
                            if (op == Opcode.INVOKE_VIRTUAL ||
                                op == Opcode.INVOKE_INTERFACE ||
                                op == Opcode.INVOKE_DIRECT ||
                                op == Opcode.INVOKE_STATIC ||
                                op == Opcode.INVOKE_VIRTUAL_RANGE ||
                                op == Opcode.INVOKE_INTERFACE_RANGE ||
                                op == Opcode.INVOKE_DIRECT_RANGE ||
                                op == Opcode.INVOKE_STATIC_RANGE
                            ) {
                                methodMatches.add(idx to shim)
                            }
                        }
                        is FieldReference -> {
                            val fKey = ref.toKey()
                            if (insn.opcode == Opcode.SGET_OBJECT) {
                                val shimField = STATIC_FIELD_SHIMS[fKey] ?: return@forEachIndexed
                                fieldMatches.add(idx to shimField)
                            } else if (insn.opcode == Opcode.IGET && fKey == FONT_WEIGHT_FIELD) {
                                fontWeightIndices.add(idx)
                            }
                        }
                    }
                }
                if (methodMatches.isEmpty() && fieldMatches.isEmpty() && fontWeightIndices.isEmpty()) continue

                val mutableClass = mutableClassDefBy(classDef)
                val mutableMethod = mutableClass.methods.first { m ->
                    m.name == method.name &&
                        m.returnType == method.returnType &&
                        m.parameterTypes == method.parameterTypes
                }
                val mutableInsns = mutableMethod.instructions
                for ((idx, shim) in methodMatches) {
                    val original = mutableInsns[idx]
                    val replacement = when (original) {
                        is FiveRegisterInstruction -> BuilderInstruction35c(
                            Opcode.INVOKE_STATIC,
                            original.registerCount,
                            original.registerC,
                            original.registerD,
                            original.registerE,
                            original.registerF,
                            original.registerG,
                            shim,
                        )
                        is RegisterRangeInstruction -> BuilderInstruction3rc(
                            Opcode.INVOKE_STATIC_RANGE,
                            original.startRegister,
                            original.registerCount,
                            shim,
                        )
                        else -> continue
                    }
                    mutableMethod.replaceInstruction(idx, replacement)
                }
                for ((idx, shimField) in fieldMatches) {
                    val original = mutableInsns[idx]
                    if (original is OneRegisterInstruction) {
                        mutableMethod.replaceInstruction(
                            idx,
                            BuilderInstruction21c(Opcode.SGET_OBJECT, original.registerA, shimField),
                        )
                    }
                }
                // Apply index-shifting replacements in descending order.
                for (idx in fontWeightIndices.sortedDescending()) {
                    val original = mutableInsns[idx]
                    if (original is TwoRegisterInstruction) {
                        val destReg = original.registerA
                        val objReg = original.registerB
                        mutableMethod.addInstructions(
                            idx,
                            """
                                invoke-static { v$objReg }, $COMPAT_CLASS->getFontWeightAdjustment(Landroid/content/res/Configuration;)I
                                move-result v$destReg
                            """.trimIndent(),
                        )
                        mutableMethod.removeInstruction(idx + 2)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val android11CompatPatch = patch(
    name = "Android 11 compatibility",
    description = "Lowers minSdkVersion to Android 11 (API 30) and shims Android 12-14 (API 31-34) framework calls so Google Antigravity runs on Android 11, 12, and 13 devices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANTIGRAVITY)

    dependsOn(apiCompatBytecodePatch)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val usesSdk = manifest.elements("uses-sdk").firstOrNull()
                ?: throw PatchException("No <uses-sdk> element found in AndroidManifest.xml")
            usesSdk.setAttribute("android:minSdkVersion", "30")
        }
    }
}
