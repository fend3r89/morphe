package com.morphebridge.app.appfunctions

import androidx.appfunctions.AppFunctionSerializable

/**
 * Result returned by the playSong AppFunction after building and dispatching
 * an explicit YouTube Music search intent to Morphe.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlaySongResult(
    /** Execution status summary, such as LAUNCHED. */
    val status: String,
    /** The exact https://music.youtube.com/search?q=... URL opened in Morphe. */
    val launchedUrl: String,
    /** The explicit Android package name that received the intent. */
    val targetPackage: String,
    /** Human-readable confirmation or diagnostic message. */
    val message: String
)

/**
 * Result returned by playback transport AppFunctions (pausePlayback, resumePlayback,
 * skipNext, skipPrevious).
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlaybackControlResult(
    /** The transport action name that was requested. */
    val action: String,
    /** Whether the media key event was dispatched to the Android audio subsystem. */
    val dispatched: Boolean,
    /** The Android API mechanism used to dispatch the transport command. */
    val mechanism: String,
    /** Diagnostic note including verification status. */
    val message: String
)
