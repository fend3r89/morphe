package com.morphebridge.app.playback

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.SharedPreferences
import com.morphebridge.app.MorpheConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class CommandSource {
    UI,
    APP_FUNCTION
}

data class CommandLogEntry(
    val id: Long,
    val timestampLabel: String,
    val source: CommandSource,
    val commandName: String,
    val detail: String,
    val success: Boolean
)

sealed interface PlaySongDispatchResult {
    data class Launched(
        val launchedUrl: String,
        val targetPackage: String,
        val message: String
    ) : PlaySongDispatchResult

    data class Failure(
        val reason: FailureReason,
        val message: String
    ) : PlaySongDispatchResult
}

enum class FailureReason {
    INVALID_ARGUMENT,
    MORPHE_NOT_INSTALLED,
    INTENT_RESOLUTION_FAILED
}

class BridgeCommandRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val packageChecker = MorphePackageChecker(context)
    private val mediaControlDispatcher = MediaControlDispatcher(context)

    private val _commandLog = MutableStateFlow(loadPersistedLogs())
    val commandLog: StateFlow<List<CommandLogEntry>> = _commandLog.asStateFlow()

    fun getMorpheStatus(): MorpheInstallationStatus = packageChecker.checkStatus()

    fun playSong(
        songTitle: String,
        artistName: String?,
        source: CommandSource
    ): PlaySongDispatchResult {
        val cleanTitle = songTitle.trim()
        if (cleanTitle.isEmpty()) {
            val msg = "songTitle must not be blank."
            appendLog(source, "playSong", msg, success = false)
            return PlaySongDispatchResult.Failure(FailureReason.INVALID_ARGUMENT, msg)
        }

        val status = packageChecker.checkStatus()
        if (!status.isInstalled) {
            val msg = "Morphe (${MorpheConstants.MORPHE_PACKAGE_NAME}) is not installed. Install Morphe before launching playback."
            appendLog(source, "playSong", msg, success = false)
            return PlaySongDispatchResult.Failure(FailureReason.MORPHE_NOT_INSTALLED, msg)
        }

        val searchUrl = MorpheUrlBuilder.buildSearchUrl(cleanTitle, artistName)
        val intent = MorpheIntentFactory.createPlaySearchUrlIntent(searchUrl)

        return try {
            context.startActivity(intent)
            val msg = "Launched explicit VIEW intent in ${MorpheConstants.MORPHE_PACKAGE_NAME}: $searchUrl"
            appendLog(source, "playSong", msg, success = true)
            PlaySongDispatchResult.Launched(
                launchedUrl = searchUrl,
                targetPackage = MorpheConstants.MORPHE_PACKAGE_NAME,
                message = msg
            )
        } catch (e: ActivityNotFoundException) {
            val msg = "Morphe is installed, but no activity handled explicit VIEW intent for $searchUrl (${e.message ?: "ActivityNotFoundException"})."
            appendLog(source, "playSong", msg, success = false)
            PlaySongDispatchResult.Failure(FailureReason.INTENT_RESOLUTION_FAILED, msg)
        } catch (e: SecurityException) {
            val msg = "Unable to start Morphe activity: ${e.message ?: "SecurityException"}"
            appendLog(source, "playSong", msg, success = false)
            PlaySongDispatchResult.Failure(FailureReason.INTENT_RESOLUTION_FAILED, msg)
        }
    }

    fun dispatchMediaControl(
        action: PlaybackControlAction,
        source: CommandSource
    ): MediaControlOutcome {
        val outcome = mediaControlDispatcher.dispatch(action)
        appendLog(source, action.label, outcome.message, success = outcome.dispatched)
        return outcome
    }

    fun clearLogs() {
        prefs.edit().remove(KEY_LOGS).apply()
        _commandLog.value = emptyList()
    }

    @Synchronized
    private fun appendLog(
        source: CommandSource,
        commandName: String,
        detail: String,
        success: Boolean
    ) {
        val now = Instant.now()
        val entry = CommandLogEntry(
            id = now.toEpochMilli(),
            timestampLabel = TIME_FORMATTER.format(now.atZone(ZoneId.systemDefault())),
            source = source,
            commandName = commandName,
            detail = detail,
            success = success
        )
        val updated = (listOf(entry) + _commandLog.value).take(MAX_LOG_ENTRIES)
        _commandLog.value = updated
        persistLogs(updated)
    }

    private fun persistLogs(entries: List<CommandLogEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("timestampLabel", entry.timestampLabel)
                    put("source", entry.source.name)
                    put("commandName", entry.commandName)
                    put("detail", entry.detail)
                    put("success", entry.success)
                }
            )
        }
        prefs.edit().putString(KEY_LOGS, array.toString()).apply()
    }

    private fun loadPersistedLogs(): List<CommandLogEntry> {
        val raw = prefs.getString(KEY_LOGS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        CommandLogEntry(
                            id = obj.getLong("id"),
                            timestampLabel = obj.getString("timestampLabel"),
                            source = CommandSource.valueOf(obj.getString("source")),
                            commandName = obj.getString("commandName"),
                            detail = obj.getString("detail"),
                            success = obj.getBoolean("success")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private companion object {
        const val PREFS_NAME = "morphe_bridge_logs"
        const val KEY_LOGS = "command_log_entries"
        const val MAX_LOG_ENTRIES = 25
        val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
