package com.stackforge.handbook.domain.repository

import com.stackforge.handbook.domain.model.AppPreferences
import com.stackforge.handbook.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Contract for observing and persisting appearance preferences and learning progress.
 */
interface PreferencesRepository {
    val preferencesFlow: Flow<AppPreferences>

    /** Persists the selected [themeMode]. */
    suspend fun updateThemeMode(themeMode: ThemeMode)

    /** Persists whether tactile haptic feedback is active. */
    suspend fun updateHapticsEnabled(isEnabled: Boolean)

    /** Adds or removes one language bookmark. */
    suspend fun toggleBookmark(languageId: String)

    /**
     * Marks a lesson read and grants experience at most once.
     * Returns true when this call newly completed the lesson.
     */
    suspend fun markLessonRead(lessonId: String, xpReward: Int): Boolean

    /**
     * Marks a quiz question solved and grants experience at most once.
     * Returns true when this call newly solved the question.
     */
    suspend fun markQuizSolved(questionId: String, xpReward: Int): Boolean

    /**
     * Claims the daily challenge for [dateKey].
     * Returns true only when experience is newly granted.
     */
    suspend fun claimDaily(dateKey: String, xpReward: Int): Boolean

    /** Clears experience, bookmarks, lessons, quizzes, and the daily claim. */
    suspend fun resetProgress()
}
