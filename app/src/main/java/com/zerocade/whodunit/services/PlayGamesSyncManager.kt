package com.zerocade.whodunit.services

import android.app.Activity
import android.content.Context
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.SnapshotsClient
import com.google.android.gms.games.snapshot.SnapshotMetadataChange
import com.zerocade.whodunit.R
import com.zerocade.whodunit.data.PlayerProgressState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlayGamesUiState(
    val isConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val playerName: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String = "Save & sync your 500-case progress with Google Play Games."
)

class PlayGamesSyncManager(context: Context) {
    private val appContext = context.applicationContext
    private val projectId = appContext.getString(R.string.game_services_project_id)
    private val configured = projectId.isNotBlank() && projectId != "000000000000"

    private val _state = MutableStateFlow(
        PlayGamesUiState(
            isConfigured = configured,
            statusMessage = if (configured) {
                "Sign in with Google Play Games to back up your solved cases."
            } else {
                "Local save active · Add Play Games Project ID in strings.xml to enable cloud sync."
            }
        )
    )
    val state: StateFlow<PlayGamesUiState> = _state.asStateFlow()

    fun checkSignIn(activity: Activity) {
        if (!configured) return
        runCatching {
            val signInClient = PlayGames.getGamesSignInClient(activity)
            signInClient.isAuthenticated.addOnCompleteListener { task ->
                val isAuth = task.isSuccessful && task.result?.isAuthenticated == true
                if (isAuth) {
                    fetchPlayerInfo(activity)
                } else {
                    _state.value = _state.value.copy(
                        isSignedIn = false,
                        playerName = null,
                        statusMessage = "Not signed in to Google Play Games."
                    )
                }
            }
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isSignedIn = false,
                statusMessage = "Play Games unavailable on this device (${err.localizedMessage ?: "error"})."
            )
        }
    }

    fun signIn(activity: Activity, onAuthenticated: () -> Unit = {}) {
        if (!configured) {
            _state.value = _state.value.copy(
                statusMessage = "Set your Google Play Console Project ID in res/values/strings.xml (game_services_project_id) to enable Play Games sign-in."
            )
            return
        }
        _state.value = _state.value.copy(isSyncing = true, statusMessage = "Connecting to Google Play Games...")
        runCatching {
            PlayGames.getGamesSignInClient(activity).signIn().addOnCompleteListener { task ->
                val ok = task.isSuccessful && task.result?.isAuthenticated == true
                if (ok) {
                    // Sync only after isSignedIn is set, otherwise syncWithCloud() starts sign-in again.
                    fetchPlayerInfo(activity, onAuthenticated)
                } else {
                    _state.value = _state.value.copy(
                        isSyncing = false,
                        isSignedIn = false,
                        statusMessage = "Sign-in cancelled or Play Games account unavailable."
                    )
                }
            }
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isSyncing = false,
                statusMessage = "Unable to start Play Games sign-in: ${err.localizedMessage ?: "unknown error"}"
            )
        }
    }

    private fun fetchPlayerInfo(activity: Activity, onReady: () -> Unit = {}) {
        runCatching {
            PlayGames.getPlayersClient(activity).currentPlayer.addOnCompleteListener { task ->
                val name = if (task.isSuccessful) task.result?.displayName else null
                _state.value = _state.value.copy(
                    isSignedIn = true,
                    isSyncing = false,
                    playerName = name ?: "Detective",
                    statusMessage = "Connected to Google Play Games as ${name ?: "Detective"}."
                )
                onReady()
            }
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isSyncing = false,
                statusMessage = "Could not load your Play Games profile: ${err.localizedMessage ?: "unknown error"}"
            )
        }
    }

    fun syncWithCloud(
        activity: Activity,
        localState: PlayerProgressState,
        onMerged: (PlayerProgressState) -> Unit
    ) {
        if (!configured) {
            _state.value = _state.value.copy(
                statusMessage = "Progress saved locally. Add Play Console Project ID to sync to Google Play Cloud."
            )
            return
        }
        if (!_state.value.isSignedIn) {
            signIn(activity) {
                syncWithCloud(activity, localState, onMerged)
            }
            return
        }
        _state.value = _state.value.copy(isSyncing = true, statusMessage = "Syncing with Google Play Cloud...")
        runCatching {
            val snapshotsClient = PlayGames.getSnapshotsClient(activity)
            snapshotsClient.open(
                SNAPSHOT_NAME,
                true,
                SnapshotsClient.RESOLUTION_POLICY_MOST_RECENTLY_MODIFIED
            ).addOnSuccessListener { dataOrConflict ->
                val snapshot = dataOrConflict.data
                if (snapshot == null) {
                    _state.value = _state.value.copy(
                        isSyncing = false,
                        statusMessage = "Cloud snapshot conflict occurred; keeping local progress."
                    )
                    return@addOnSuccessListener
                }
                val cloudBytes = runCatching { snapshot.snapshotContents.readFully() }.getOrNull()
                val cloudState = cloudBytes?.let { bytes ->
                    val str = bytes.decodeToString()
                    if (str.isNotBlank()) runCatching { PlayerProgressState.fromJson(str) }.getOrNull() else null
                }

                val merged = if (cloudState != null) {
                    PlayerProgressState.merge(localState, cloudState)
                } else {
                    localState.copy(lastCloudSyncMs = System.currentTimeMillis())
                }

                snapshot.snapshotContents.writeBytes(merged.toJson().encodeToByteArray())
                val metadataChange = SnapshotMetadataChange.Builder()
                    .setDescription("Whodunit · ${merged.totalSolvedCount}/500 cases")
                    .build()

                snapshotsClient.commitAndClose(snapshot, metadataChange)
                    .addOnSuccessListener {
                        onMerged(merged)
                        _state.value = _state.value.copy(
                            isSyncing = false,
                            statusMessage = "Synced to Google Play (${merged.totalSolvedCount}/500 cases)."
                        )
                    }
                    .addOnFailureListener { err ->
                        _state.value = _state.value.copy(
                            isSyncing = false,
                            statusMessage = "Cloud commit failed: ${err.localizedMessage ?: "try again"}"
                        )
                    }
            }.addOnFailureListener { err ->
                _state.value = _state.value.copy(
                    isSyncing = false,
                    statusMessage = "Could not open cloud save: ${err.localizedMessage ?: "network error"}"
                )
            }
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isSyncing = false,
                statusMessage = "Sync error: ${err.localizedMessage ?: "unavailable"}"
            )
        }
    }

    companion object {
        private const val SNAPSHOT_NAME = "whodunit_progress_v1"
    }
}
