package com.morphebridge.app.appfunctions

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.morphebridge.app.MorpheConstants

data class AppFunctionsRegistrationStatus(
    val isAndroid16OrAbove: Boolean,
    val sdkInt: Int,
    val serviceDeclaredInManifest: Boolean,
    val serviceEnabled: Boolean,
    val bindPermissionProtected: Boolean,
    val systemAppFunctionsServicePresent: Boolean,
    val declaredFunctions: List<String>,
    val statusHeadline: String,
    val statusDetail: String
)

/**
 * Inspects local manifest registration, component enabled state, and Android 16
 * platform AppFunctions service availability.
 *
 * Note: Local manifest & OS registry presence does not imply Gemini / Connected Apps
 * end-to-end invocation has been verified; Connected Apps Developer Console linking
 * and on-device assistant testing are required.
 */
class AppFunctionsRegistryChecker(private val context: Context) {

    fun checkStatus(): AppFunctionsRegistrationStatus {
        val sdkInt = Build.VERSION.SDK_INT
        val isAndroid16OrAbove = sdkInt >= 36
        val pm = context.packageManager
        val component = ComponentName(context.packageName, MorpheConstants.APP_FUNCTION_SERVICE_NAME)

        val serviceInfo = try {
            pm.getServiceInfo(
                component,
                PackageManager.ComponentInfoFlags.of(PackageManager.GET_META_DATA.toLong())
            )
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }

        val serviceDeclared = serviceInfo != null
        val componentSetting = pm.getComponentEnabledSetting(component)
        val serviceEnabled = serviceInfo != null && when (componentSetting) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> false
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            else -> serviceInfo.enabled
        }

        val bindPermissionProtected =
            serviceInfo?.permission == "android.permission.BIND_APP_FUNCTION_SERVICE"

        val systemServicePresent = if (isAndroid16OrAbove) {
            context.getSystemService("app_function") != null
        } else {
            false
        }

        val headline = when {
            !isAndroid16OrAbove -> "Android 16 (API 36) Required"
            serviceDeclared && serviceEnabled && bindPermissionProtected && systemServicePresent ->
                "Manifest Registered (OS API 36 Ready)"
            serviceDeclared && serviceEnabled && bindPermissionProtected ->
                "Manifest Registered (System Service Unavailable)"
            else -> "Service Registration Incomplete"
        }

        val detail = buildString {
            append("Device SDK: API $sdkInt. ")
            if (!isAndroid16OrAbove) {
                append("Platform AppFunctions execution requires Android 16 (API 36+). ")
            }
            if (serviceDeclared && bindPermissionProtected) {
                append("MorpheAppFunctionService is declared with BIND_APP_FUNCTION_SERVICE. ")
            } else {
                append("MorpheAppFunctionService manifest declaration or permission check failed. ")
            }
            append(
                if (systemServicePresent) {
                    "System AppFunction service handle is reachable. "
                } else {
                    "System AppFunction service handle not detected on this OS build. "
                }
            )
            append("Gemini / Connected Apps invocation is unverified until tested on device with Connected Console.")
        }

        return AppFunctionsRegistrationStatus(
            isAndroid16OrAbove = isAndroid16OrAbove,
            sdkInt = sdkInt,
            serviceDeclaredInManifest = serviceDeclared,
            serviceEnabled = serviceEnabled,
            bindPermissionProtected = bindPermissionProtected,
            systemAppFunctionsServicePresent = systemServicePresent,
            declaredFunctions = listOf(
                "playSong(songTitle, artistName?)",
                "pausePlayback()",
                "resumePlayback()",
                "skipNext()",
                "skipPrevious()"
            ),
            statusHeadline = headline,
            statusDetail = detail
        )
    }
}
