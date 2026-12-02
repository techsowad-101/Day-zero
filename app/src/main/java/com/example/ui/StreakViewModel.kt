package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StreakRepository
import com.example.model.RingAppearance
import com.example.model.Streak
import com.example.model.StreakColor
import com.example.model.StreakHistoryEntry
import com.example.model.StreakIcon
import com.example.model.UiState
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StreakViewModel(
    private val repository: StreakRepository,
    private val currentUserId: String,
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            Log.w(TAG, "Error observing profile", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val streaksState: StateFlow<UiState<List<Streak>>> = repository.observeStreaks(currentUserId)
        .map<List<Streak>, UiState<List<Streak>>> { UiState.Success(it) }
        .catch { error ->
            Log.w(TAG, "Error observing streaks", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load streaks"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val historyState: StateFlow<UiState<List<StreakHistoryEntry>>> = repository.observeHistory(currentUserId)
        .map<List<StreakHistoryEntry>, UiState<List<StreakHistoryEntry>>> { UiState.Success(it) }
        .catch { error ->
            Log.w(TAG, "Error observing history", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureInitializedAndSeeded(currentUserId).onFailure { err ->
                _statusMessage.value = err.message ?: "Unable to initialize streaks"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectFeaturedStreak(streak: Streak) {
        val current = (streaksState.value as? UiState.Success)?.data ?: return
        if (streak.featured) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.setFeaturedStreak(currentUserId, streak.id, current)
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Could not focus streak"
                }
        }
    }

    fun createStreak(
        title: String,
        description: String = "",
        color: StreakColor,
        icon: StreakIcon,
        milestoneDays: Long,
        startedAtMillis: Long,
        onSuccess: () -> Unit,
    ) {
        val current = (streaksState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.createStreak(
                userId = currentUserId,
                title = title,
                description = description,
                color = color,
                icon = icon,
                milestoneDays = milestoneDays,
                startedAtMillis = startedAtMillis,
                currentStreaks = current,
                makeFeatured = true,
            )
            _isMutating.value = false
            result.onSuccess {
                _statusMessage.value = "Started \"$title\"!"
                onSuccess()
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Failed to create streak"
            }
        }
    }

    fun restartStreak(streak: Streak, note: String?) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.restartStreak(
                userId = currentUserId,
                streak = streak,
                nowMillis = System.currentTimeMillis(),
                note = note,
            )
            _isMutating.value = false
            result.onSuccess {
                _statusMessage.value = "\"${streak.title}\" logged to History & reset"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Failed to restart streak"
            }
        }
    }

    fun deleteStreak(streak: Streak) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.deleteStreak(currentUserId, streak.id)
            _isMutating.value = false
            result.onSuccess {
                _statusMessage.value = "Deleted \"${streak.title}\""
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Failed to delete streak"
            }
        }
    }

    fun deleteHistoryEntry(entryId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteHistoryEntry(currentUserId, entryId)
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Failed to delete history entry"
                }
        }
    }

    fun updatePreferences(showSeconds: Boolean, defaultMilestoneDays: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePreferences(currentUserId, showSeconds, defaultMilestoneDays)
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Failed to save settings"
                }
        }
    }

    fun updateRingAppearance(ringAppearance: RingAppearance) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateRingAppearance(ringAppearance)
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Failed to save ring appearance"
                }
        }
    }

    fun restoreStarterStreaks() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.restoreStarterStreaks(currentUserId)
            _isMutating.value = false
            result.onSuccess {
                _statusMessage.value = "Starter streaks added!"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Failed to restore starter streaks"
            }
        }
    }

    private companion object {
        const val TAG = "StreakVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
