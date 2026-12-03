package com.stackforge.handbook.ui.screens.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stackforge.handbook.domain.handbook.HandbookEngine
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L

private data class TrackNote(val message: String, val success: Boolean)

class TrackViewModel(
    private val trackId: String,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val noteState = MutableStateFlow<TrackNote?>(null)

    val uiState: StateFlow<TrackUiState> = combine(
        preferencesRepository.preferencesFlow,
        noteState
    ) { preferences, note ->
        TrackUiState(
            isLoading = false,
            track = HandbookEngine.track(trackId),
            completedIds = preferences.completedLessonIds,
            message = note?.message,
            messageSuccess = note?.success == true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = TrackUiState()
    )

    fun onMarkRead(lessonId: String, xpReward: Int) {
        viewModelScope.launch {
            try {
                val granted = preferencesRepository.markLessonRead(lessonId, xpReward)
                noteState.value = if (granted) {
                    TrackNote("这篇进炉了，+$xpReward XP", true)
                } else {
                    TrackNote("这篇已经记过经验", true)
                }
            } catch (exception: IOException) {
                noteState.value = TrackNote("进度没写进去，请再试一次", false)
            }
        }
    }
}
