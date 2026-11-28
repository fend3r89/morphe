package com.morphebridge.app.playback

import android.content.Context
import android.content.pm.PackageManager
import com.morphebridge.app.MorpheConstants

data class MorpheInstallationStatus(
    val isInstalled: Boolean,
    val targetPackage: String = MorpheConstants.MORPHE_PACKAGE_NAME,
    val versionName: String? = null,
    val versionCode: Long? = null,
    val handlesSearchIntent: Boolean = false,
    val detailMessage: String
)

class MorphePackageChecker(private val context: Context) {

    fun checkStatus(): MorpheInstallationStatus {
        val pm = context.packageManager
        val packageInfo = try {
            pm.getPackageInfo(
                MorpheConstants.MORPHE_PACKAGE_NAME,
                PackageManager.PackageInfoFlags.of(0)
            )
        } catch (_: PackageManager.NameNotFoundException) {
            return MorpheInstallationStatus(
                isInstalled = false,
                detailMessage = "Morphe (${MorpheConstants.MORPHE_PACKAGE_NAME}) is not installed on this device."
            )
        }

        val probeIntent = MorpheIntentFactory.createPlaySongIntent("test")
        val resolvedActivity = pm.resolveActivity(
            probeIntent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
        )
        val handlesSearch = resolvedActivity != null

        val detail = if (handlesSearch) {
            "Morphe ${packageInfo.versionName ?: "installed"} is installed and resolves YouTube Music search URLs."
        } else {
            "Morphe ${packageInfo.versionName ?: "installed"} is installed, but no default VIEW handler matched https://music.youtube.com/search. Check Open by default / supported links in HyperOS App Info."
        }

        return MorpheInstallationStatus(
            isInstalled = true,
            versionName = packageInfo.versionName,
            versionCode = packageInfo.longVersionCode,
            handlesSearchIntent = handlesSearch,
            detailMessage = detail
        )
    }
}
