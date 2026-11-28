package com.morphebridge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphebridge.app.ui.MainViewModel
import com.morphebridge.app.ui.MorpheBridgeScreen
import com.morphebridge.app.ui.theme.MorpheBridgeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MorpheBridgeTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val commandLog by viewModel.commandLog.collectAsStateWithLifecycle()

                MorpheBridgeScreen(
                    uiState = uiState,
                    commandLog = commandLog,
                    onSongTitleChange = viewModel::onSongTitleChange,
                    onArtistNameChange = viewModel::onArtistNameChange,
                    onPlayClicked = viewModel::onPlayClicked,
                    onMediaControlClicked = viewModel::onMediaControlClicked,
                    onRefreshClicked = viewModel::refreshDiagnostics,
                    onClearLogsClicked = viewModel::onClearLogsClicked
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDiagnostics()
    }
}
