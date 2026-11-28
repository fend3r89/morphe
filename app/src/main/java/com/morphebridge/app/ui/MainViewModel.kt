package com.morphebridge.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.morphebridge.app.MorpheBridgeApplication
import com.morphebridge.app.appfunctions.AppFunctionsRegistrationStatus
import com.morphebridge.app.appfunctions.AppFunctionsRegistryChecker
import com.morphebridge.app.playback.BridgeCommandRepository
import com.morphebridge.app.playback.CommandLogEntry
import com.morphebridge.app.playback.CommandSource
import com.morphebridge.app.playback.MorpheInstallationStatus
import com.morphebridge.app.playback.MorpheUrlBuilder
import com.morphebridge.app.playback.PlaySongDispatchResult
import com.morphebridge.app.playback.PlaybackControlAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MorpheBridgeUiState(
    val songTitle: String = "",
    val artistName: String = "",
    val previewUrl: String? = null,
    val morpheStatus: MorpheInstallationStatus,
    val appFunctionsStatus: AppFunctionsRegistrationStatus,
    val feedbackBanner: String? = null,
    val feedbackIsError: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BridgeCommandRepository =
        (application as MorpheBridgeApplication).bridgeCommandRepository
    private val appFunctionsChecker = AppFunctionsRegistryChecker(application)

    val commandLog: StateFlow<List<CommandLogEntry>> = repository.commandLog

    private val _uiState = MutableStateFlow(
        MorpheBridgeUiState(
            morpheStatus = repository.getMorpheStatus(),
            appFunctionsStatus = appFunctionsChecker.checkStatus()
        )
    )
    val uiState: StateFlow<MorpheBridgeUiState> = _uiState.asStateFlow()

    fun refreshDiagnostics() {
        _uiState.update {
            it.copy(
                morpheStatus = repository.getMorpheStatus(),
                appFunctionsStatus = appFunctionsChecker.checkStatus()
            )
        }
    }

    fun onSongTitleChange(value: String) {
        _uiState.update { state ->
            state.copy(
                songTitle = value,
                previewUrl = computePreviewUrl(value, state.artistName),
                feedbackBanner = null
            )
        }
    }

    fun onArtistNameChange(value: String) {
        _uiState.update { state ->
            state.copy(
                artistName = value,
                previewUrl = computePreviewUrl(state.songTitle, value),
                feedbackBanner = null
            )
        }
    }

    fun onPlayClicked() {
        val current = _uiState.value
        val result = repository.playSong(
            songTitle = current.songTitle,
            artistName = current.artistName,
            source = CommandSource.UI
        )
        when (result) {
            is PlaySongDispatchResult.Launched -> {
                _uiState.update {
                    it.copy(
                        morpheStatus = repository.getMorpheStatus(),
                        feedbackBanner = result.message,
                        feedbackIsError = false
                    )
                }
            }

            is PlaySongDispatchResult.Failure -> {
                _uiState.update {
                    it.copy(
                        morpheStatus = repository.getMorpheStatus(),
                        feedbackBanner = result.message,
                        feedbackIsError = true
                    )
                }
            }
        }
    }

    fun onMediaControlClicked(action: PlaybackControlAction) {
        val outcome = repository.dispatchMediaControl(action, CommandSource.UI)
        _uiState.update {
            it.copy(
                feedbackBanner = outcome.message,
                feedbackIsError = !outcome.dispatched
            )
        }
    }

    fun onClearLogsClicked() {
        repository.clearLogs()
    }

    private fun computePreviewUrl(songTitle: String, artistName: String): String? {
        return if (songTitle.isBlank()) {
            null
        } else {
            MorpheUrlBuilder.buildSearchUrl(songTitle, artistName)
        }
    }
}
