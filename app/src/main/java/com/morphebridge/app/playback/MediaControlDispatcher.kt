package com.morphebridge.app.playback

import android.content.Context
import android.media.AudioManager
import android.media.session.MediaSessionManager
import android.os.SystemClock
import android.view.KeyEvent
import com.morphebridge.app.MorpheConstants

enum class PlaybackControlAction(val keyCode: Int, val label: String) {
    PAUSE(KeyEvent.KEYCODE_MEDIA_PAUSE, "pausePlayback"),
    RESUME(KeyEvent.KEYCODE_MEDIA_PLAY, "resumePlayback"),
    SKIP_NEXT(KeyEvent.KEYCODE_MEDIA_NEXT, "skipNext"),
    SKIP_PREVIOUS(KeyEvent.KEYCODE_MEDIA_PREVIOUS, "skipPrevious")
}

data class MediaControlOutcome(
    val action: PlaybackControlAction,
    val dispatched: Boolean,
    val mechanism: String,
    val targetSessionObserved: Boolean,
    val message: String
)

/**
 * Dispatches standard Android media transport controls without requiring root,
 * Shizuku, accessibility permissions, NotificationListener access, or a background service.
 *
 * Uses AudioManager.dispatchMediaKeyEvent() (ACTION_DOWN + ACTION_UP) to target the
 * system's active media session, and inspects MediaSessionManager only if permitted.
 * Because dispatchMediaKeyEvent does not return per-package delivery confirmation,
 * callers must not treat dispatch as verified Morphe execution without on-device testing.
 */
class MediaControlDispatcher(private val context: Context) {

    fun dispatch(action: PlaybackControlAction): MediaControlOutcome {
        val audioManager = context.getSystemService(AudioManager::class.java)
            ?: return MediaControlOutcome(
                action = action,
                dispatched = false,
                mechanism = "AudioManager unavailable",
                targetSessionObserved = false,
                message = "Android AudioManager system service is unavailable."
            )

        val morpheSessionObserved = tryCheckMorpheActiveSession()
        val now = SystemClock.uptimeMillis()

        val downEvent = KeyEvent(now, now, KeyEvent.ACTION_DOWN, action.keyCode, 0)
        val upEvent = KeyEvent(now, now, KeyEvent.ACTION_UP, action.keyCode, 0)

        audioManager.dispatchMediaKeyEvent(downEvent)
        audioManager.dispatchMediaKeyEvent(upEvent)

        val musicActive = audioManager.isMusicActive
        val sessionNote = when {
            morpheSessionObserved == true -> "Active Morphe media session observed."
            morpheSessionObserved == false -> "Morphe was not observed in active sessions; routed to current system media receiver."
            else -> "MediaSessionManager inspection requires Notification Listener or system MEDIA_CONTENT_CONTROL; routed via standard AudioManager media key dispatch."
        }

        return MediaControlOutcome(
            action = action,
            dispatched = true,
            mechanism = "AudioManager.dispatchMediaKeyEvent(${KeyEvent.keyCodeToString(action.keyCode)})",
            targetSessionObserved = morpheSessionObserved == true,
            message = "Dispatched ${action.label} (audioActive=$musicActive). $sessionNote Unverified on Morphe until tested on device."
        )
    }

    /**
     * Best-effort read-only check. On non-privileged apps without NotificationListenerService,
     * MediaSessionManager.getActiveSessions throws SecurityException, which we handle gracefully.
     */
    private fun tryCheckMorpheActiveSession(): Boolean? {
        val sessionManager = context.getSystemService(MediaSessionManager::class.java) ?: return null
        return try {
            val controllers = sessionManager.getActiveSessions(null)
            controllers.any { it.packageName == MorpheConstants.MORPHE_PACKAGE_NAME }
        } catch (_: SecurityException) {
            null
        }
    }
}
