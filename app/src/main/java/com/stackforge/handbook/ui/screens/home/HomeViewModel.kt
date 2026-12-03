package com.stackforge.handbook.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stackforge.handbook.domain.handbook.HandbookEngine
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L

private data class HomeNote(
    val message: String,
    val success: Boolean
)

/**
 * Home floor state: rank, the next lesson, and the once-a-day language forge.
 */
class HomeViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val epochDay: () -> Long = { LocalDate.now().toEpochDay() }
) : ViewModel() {

    private val noteState = MutableStateFlow<HomeNote?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        preferencesRepository.preferencesFlow,
        noteState
    ) { preferences, note ->
        val day = epochDay()
        val daily = HandbookEngine.dailyChallenge(day)
        val next = HandbookEngine.nextLesson(preferences.completedLessonIds)
        val rank = HandbookEngine.rankFor(preferences.xp)
        val claimed = preferences.dailyClaimKey == daily.dateKey
        HomeUiState(
            isLoading = false,
            xp = preferences.xp,
            rankTitle = rank.title,
            rankFlavor = rank.flavor,
            rankProgress = HandbookEngine.rankProgress(preferences.xp),
            lessonCount = preferences.completedLessonIds.size,
            quizCount = preferences.solvedQuizIds.size,
            bookmarkCount = preferences.bookmarkedLanguageIds.size,
            nextTrackId = next?.trackId,
            nextTrackTitle = next?.trackTitle.orEmpty(),
            nextLessonTitle = next?.lessonTitle.orEmpty(),
            nextLessonMinutes = next?.minutes ?: 0,
            tip = HandbookEngine.tipFor(day),
            spotlight = HandbookEngine.spotlight(day),
            dailyCode = daily.code,
            dailyOptions = daily.options,
            dailyClaimed = claimed,
            revealedLanguageName = if (claimed) daily.languageName else "",
            feedback = note?.message,
            feedbackSuccess = note?.success == true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = HomeUiState()
    )

    /** Grades the daily snippet. Wrong answers can be retried; a correct claim is stored once. */
    fun onDailyChoice(languageId: String) {
        val day = epochDay()
        val challenge = HandbookEngine.dailyChallenge(day)
        if (languageId != challenge.languageId) {
            noteState.value = HomeNote("还不是这门。看看声明和调用长什么样。", false)
            return
        }
        viewModelScope.launch {
            try {
                val granted = preferencesRepository.claimDaily(challenge.dateKey, challenge.xp)
                noteState.value = if (granted) {
                    HomeNote("锻造成功，+${challenge.xp} XP", true)
                } else {
                    HomeNote("今天的火候已经记过了", true)
                }
            } catch (exception: IOException) {
                noteState.value = HomeNote("进度没写进去，请再试一次", false)
            }
        }
    }
}
