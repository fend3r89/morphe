package com.morphebridge.app.playback

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.morphebridge.app.MorpheConstants

/**
 * Constructs explicit Android Intents targeting app.morphe.android.apps.youtube.music.
 * Never targets or impersonates com.google.android.apps.youtube.music.
 */
object MorpheIntentFactory {

    fun createPlaySearchUrlIntent(searchUrl: String): Intent {
        val trimmed = searchUrl.trim()
        val parsed = Uri.parse(trimmed)
        require(parsed.scheme.equals("https", ignoreCase = true)) {
            "Search URL must use https scheme"
        }
        require(parsed.host.equals(MorpheConstants.YOUTUBE_MUSIC_HOST, ignoreCase = true)) {
            "Search URL host must be ${MorpheConstants.YOUTUBE_MUSIC_HOST}"
        }
        require(parsed.path == "/search" && !parsed.getQueryParameter("q").isNullOrBlank()) {
            "Search URL must include /search path and non-blank q parameter"
        }

        return Intent(Intent.ACTION_VIEW, parsed).apply {
            setPackage(MorpheConstants.MORPHE_PACKAGE_NAME)
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
    }

    fun createPlaySongIntent(songTitle: String, artistName: String? = null): Intent {
        val searchUrl = MorpheUrlBuilder.buildSearchUrl(songTitle = songTitle, artistName = artistName)
        return createPlaySearchUrlIntent(searchUrl)
    }

    fun createLaunchMorpheIntent(packageManager: PackageManager): Intent? {
        return packageManager.getLaunchIntentForPackage(MorpheConstants.MORPHE_PACKAGE_NAME)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
