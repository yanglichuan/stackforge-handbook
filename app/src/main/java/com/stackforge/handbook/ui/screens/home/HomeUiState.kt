package com.stackforge.handbook.ui.screens.home

import com.stackforge.handbook.domain.handbook.LanguageEntry

/**
 * Immutable state for the forge floor: rank, daily challenge, and the next lesson.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val xp: Int = 0,
    val rankTitle: String = "学徒",
    val rankFlavor: String = "",
    val rankProgress: Float = 0f,
    val lessonCount: Int = 0,
    val quizCount: Int = 0,
    val bookmarkCount: Int = 0,
    val nextTrackId: String? = null,
    val nextTrackTitle: String = "",
    val nextLessonTitle: String = "",
    val nextLessonMinutes: Int = 0,
    val tip: String = "",
    val spotlight: List<LanguageEntry> = emptyList(),
    val dailyCode: String = "",
    val dailyOptions: List<LanguageEntry> = emptyList(),
    val dailyClaimed: Boolean = false,
    val revealedLanguageName: String = "",
    val feedback: String? = null,
    val feedbackSuccess: Boolean = false
)
