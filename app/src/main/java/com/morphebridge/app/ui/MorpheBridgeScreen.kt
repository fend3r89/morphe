package com.morphebridge.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.morphebridge.app.MorpheConstants
import com.morphebridge.app.playback.CommandLogEntry
import com.morphebridge.app.playback.PlaybackControlAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorpheBridgeScreen(
    uiState: MorpheBridgeUiState,
    commandLog: List<CommandLogEntry>,
    onSongTitleChange: (String) -> Unit,
    onArtistNameChange: (String) -> Unit,
    onPlayClicked: () -> Unit,
    onMediaControlClicked: (PlaybackControlAction) -> Unit,
    onRefreshClicked: () -> Unit,
    onClearLogsClicked: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "MorpheBridge",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Android 16 AppFunctions -> Morphe",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefreshClicked) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh status"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ConnectionStatusCard(uiState = uiState, onRefreshClicked = onRefreshClicked)

            PlaybackBridgeCard(
                uiState = uiState,
                onSongTitleChange = onSongTitleChange,
                onArtistNameChange = onArtistNameChange,
                onPlayClicked = onPlayClicked,
                onMediaControlClicked = onMediaControlClicked
            )

            AppFunctionsStatusCard(uiState = uiState)

            CommandLogCard(
                commandLog = commandLog,
                onClearLogsClicked = onClearLogsClicked
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ConnectionStatusCard(
    uiState: MorpheBridgeUiState,
    onRefreshClicked: () -> Unit
) {
    val status = uiState.morpheStatus
    val isReady = status.isInstalled && status.handlesSearchIntent
    val badgeColor = when {
        isReady -> MaterialTheme.colorScheme.tertiary
        status.isInstalled -> Color(0xFFFBBF24)
        else -> MaterialTheme.colorScheme.error
    }
    val headline = when {
        isReady -> "Connected to Morphe"
        status.isInstalled -> "Morphe Installed (Link Check Needed)"
        else -> "Morphe Not Installed"
    }

    SectionCard(title = "Connection Status") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Target: ${MorpheConstants.MORPHE_PACKAGE_NAME}",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.secondary
        )

        if (status.versionName != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Version: ${status.versionName} (${status.versionCode ?: 0})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = status.detailMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!status.isInstalled) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(onClick = onRefreshClicked) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Re-check Morphe installation")
            }
        }
    }
}

@Composable
private fun PlaybackBridgeCard(
    uiState: MorpheBridgeUiState,
    onSongTitleChange: (String) -> Unit,
    onArtistNameChange: (String) -> Unit,
    onPlayClicked: () -> Unit,
    onMediaControlClicked: (PlaybackControlAction) -> Unit
) {
    SectionCard(title = "Manual Playback & Bridge Test") {
        OutlinedTextField(
            value = uiState.songTitle,
            onValueChange = onSongTitleChange,
            label = { Text("Song title *") },
            placeholder = { Text("e.g. Midnight City") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = uiState.artistName,
            onValueChange = onArtistNameChange,
            label = { Text("Artist name (optional)") },
            placeholder = { Text("e.g. M83") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { onPlayClicked() }),
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.previewUrl != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.previewUrl,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(10.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onPlayClicked,
            enabled = uiState.songTitle.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Play in Morphe")
        }

        if (uiState.feedbackBanner != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val container = if (uiState.feedbackIsError) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
            }
            val icon = if (uiState.feedbackIsError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle
            val tint = if (uiState.feedbackIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary

            Surface(
                color = container,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = uiState.feedbackBanner,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Media Session Transport Controls",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Dispatches AudioManager media key events to the active media session (no root/Shizuku/accessibility). Behavior depends on Morphe holding active media focus.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { onMediaControlClicked(PlaybackControlAction.SKIP_PREVIOUS) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track")
            }
            FilledTonalButton(
                onClick = { onMediaControlClicked(PlaybackControlAction.RESUME) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Resume playback")
            }
            FilledTonalButton(
                onClick = { onMediaControlClicked(PlaybackControlAction.PAUSE) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Pause, contentDescription = "Pause playback")
            }
            FilledTonalButton(
                onClick = { onMediaControlClicked(PlaybackControlAction.SKIP_NEXT) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next track")
            }
        }
    }
}

@Composable
private fun AppFunctionsStatusCard(uiState: MorpheBridgeUiState) {
    val status = uiState.appFunctionsStatus
    val icon = if (status.isAndroid16OrAbove && status.serviceDeclaredInManifest && status.bindPermissionProtected) {
        Icons.Rounded.CheckCircle
    } else {
        Icons.Rounded.WarningAmber
    }
    val tint = if (status.isAndroid16OrAbove && status.serviceDeclaredInManifest && status.bindPermissionProtected) {
        MaterialTheme.colorScheme.tertiary
    } else {
        Color(0xFFFBBF24)
    }

    SectionCard(title = "AppFunctions Registration Status") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = status.statusHeadline,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = status.statusDetail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Declared AppFunctions (${status.declaredFunctions.size}):",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        status.declaredFunctions.forEach { fn ->
            Text(
                text = "• $fn",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun CommandLogCard(
    commandLog: List<CommandLogEntry>,
    onClearLogsClicked: () -> Unit
) {
    SectionCard(
        title = "Last Command Log",
        trailingAction = {
            if (commandLog.isNotEmpty()) {
                IconButton(
                    onClick = onClearLogsClicked,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear logs",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    ) {
        if (commandLog.isEmpty()) {
            Text(
                text = "No commands executed yet. Trigger Play in Morphe or invoke an AppFunction to record activity.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                commandLog.take(8).forEach { entry ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "[${entry.source.name}] ${entry.commandName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (entry.success) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                                Text(
                                    text = entry.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                trailingAction?.invoke()
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
