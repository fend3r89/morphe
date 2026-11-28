package com.morphebridge.app.appfunctions

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionAppUnknownException
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.morphebridge.app.MorpheBridgeApplication
import com.morphebridge.app.MorpheConstants
import com.morphebridge.app.playback.BridgeCommandRepository
import com.morphebridge.app.playback.CommandSource
import com.morphebridge.app.playback.FailureReason
import com.morphebridge.app.playback.PlaySongDispatchResult
import com.morphebridge.app.playback.PlaybackControlAction

/**
 * AndroidX AppFunctions entry point for MorpheBridge.
 *
 * KSP (androidx.appfunctions:appfunctions-compiler) generates the concrete
 * [MorpheAppFunctionService] class and `morphe_app_function_service.xml` schema
 * declared in AndroidManifest.xml.
 */
@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "MorpheAppFunctionService",
    appFunctionXmlFileName = MorpheConstants.APP_FUNCTION_XML_FILE_NAME
)
abstract class BaseMorpheAppFunctionService : AppFunctionService() {

    private val repository: BridgeCommandRepository by lazy {
        val app = applicationContext as? MorpheBridgeApplication
        app?.bridgeCommandRepository ?: BridgeCommandRepository(applicationContext)
    }

    /**
     * Searches for a song on YouTube Music and opens the search query URL explicitly
     * in Morphe (app.morphe.android.apps.youtube.music).
     *
     * @param songTitle The song title to search for in Morphe. Must not be blank.
     * @param artistName Optional artist name to narrow down the search query.
     * @return Details of the launched Morphe intent and constructed search URL.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun playSong(
        songTitle: String,
        artistName: String? = null
    ): PlaySongResult {
        return when (val result = repository.playSong(songTitle, artistName, CommandSource.APP_FUNCTION)) {
            is PlaySongDispatchResult.Launched -> PlaySongResult(
                status = "LAUNCHED",
                launchedUrl = result.launchedUrl,
                targetPackage = result.targetPackage,
                message = result.message
            )

            is PlaySongDispatchResult.Failure -> when (result.reason) {
                FailureReason.INVALID_ARGUMENT ->
                    throw AppFunctionInvalidArgumentException(result.message)

                FailureReason.MORPHE_NOT_INSTALLED ->
                    throw AppFunctionElementNotFoundException(result.message)

                FailureReason.INTENT_RESOLUTION_FAILED ->
                    throw AppFunctionAppUnknownException(result.message)
            }
        }
    }

    /**
     * Pauses active media playback by dispatching a standard Android KEYCODE_MEDIA_PAUSE
     * event through AudioManager to the current system media session.
     *
     * @return Dispatch status and mechanism details.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun pausePlayback(): PlaybackControlResult {
        return dispatchControl(PlaybackControlAction.PAUSE)
    }

    /**
     * Resumes media playback by dispatching a standard Android KEYCODE_MEDIA_PLAY
     * event through AudioManager to the current system media session.
     *
     * @return Dispatch status and mechanism details.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun resumePlayback(): PlaybackControlResult {
        return dispatchControl(PlaybackControlAction.RESUME)
    }

    /**
     * Skips to the next track by dispatching a standard Android KEYCODE_MEDIA_NEXT
     * event through AudioManager to the current system media session.
     *
     * @return Dispatch status and mechanism details.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun skipNext(): PlaybackControlResult {
        return dispatchControl(PlaybackControlAction.SKIP_NEXT)
    }

    /**
     * Skips to the previous track by dispatching a standard Android KEYCODE_MEDIA_PREVIOUS
     * event through AudioManager to the current system media session.
     *
     * @return Dispatch status and mechanism details.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun skipPrevious(): PlaybackControlResult {
        return dispatchControl(PlaybackControlAction.SKIP_PREVIOUS)
    }

    private fun dispatchControl(action: PlaybackControlAction): PlaybackControlResult {
        val outcome = repository.dispatchMediaControl(action, CommandSource.APP_FUNCTION)
        if (!outcome.dispatched) {
            throw AppFunctionAppUnknownException(outcome.message)
        }
        return PlaybackControlResult(
            action = outcome.action.label,
            dispatched = outcome.dispatched,
            mechanism = outcome.mechanism,
            message = outcome.message
        )
    }
}
