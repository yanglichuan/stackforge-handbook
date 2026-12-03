package com.stackforge.handbook.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stackforge.handbook.domain.handbook.HandbookCatalog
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

class ProfileViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesRepository.preferencesFlow,
        errorState
    ) { preferences, errorMessage ->
        val rank = HandbookEngine.rankFor(preferences.xp)
        ProfileUiState(
            isLoading = false,
            xp = preferences.xp,
            rankTitle = rank.title,
            rankFlavor = rank.flavor,
            rankProgress = HandbookEngine.rankProgress(preferences.xp),
            bookmarks = HandbookCatalog.languages.filter { language ->
                language.id in preferences.bookmarkedLanguageIds
            },
            lessonCount = preferences.completedLessonIds.size,
            lessonTotal = HandbookCatalog.tracks.sumOf { track -> track.lessons.size },
            quizCount = preferences.solvedQuizIds.size,
            quizTotal = HandbookCatalog.questions.size,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = ProfileUiState()
    )

    fun onResetProgress() {
        viewModelScope.launch {
            try {
                preferencesRepository.resetProgress()
                errorState.value = null
            } catch (exception: IOException) {
                errorState.value = "进度没有清掉，请再试一次"
            }
        }
    }
}
