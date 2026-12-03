package com.stackforge.handbook.testutil

import com.stackforge.handbook.domain.model.AppPreferences
import com.stackforge.handbook.domain.model.ThemeMode
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [PreferencesRepository] test double with configurable write-failure injection.
 */
class FakePreferencesRepository(
    initialPreferences: AppPreferences = AppPreferences()
) : PreferencesRepository {

    private val backingFlow = MutableStateFlow(initialPreferences)
    var shouldThrowOnWrite: Boolean = false

    override val preferencesFlow: Flow<AppPreferences> = backingFlow

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        ensureWritable()
        backingFlow.update { current -> current.copy(themeMode = themeMode) }
    }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) {
        ensureWritable()
        backingFlow.update { current -> current.copy(isHapticsEnabled = isEnabled) }
    }

    override suspend fun toggleBookmark(languageId: String) {
        ensureWritable()
        backingFlow.update { current ->
            current.withProgress(current.toProgress().toggleBookmark(languageId))
        }
    }

    override suspend fun markLessonRead(lessonId: String, xpReward: Int): Boolean {
        ensureWritable()
        var granted = false
        backingFlow.update { current ->
            val progress = current.toProgress()
            val updated = progress.markLesson(lessonId, xpReward)
            granted = updated != progress
            current.withProgress(updated)
        }
        return granted
    }

    override suspend fun markQuizSolved(questionId: String, xpReward: Int): Boolean {
        ensureWritable()
        var granted = false
        backingFlow.update { current ->
            val progress = current.toProgress()
            val updated = progress.markQuiz(questionId, xpReward)
            granted = updated != progress
            current.withProgress(updated)
        }
        return granted
    }

    override suspend fun claimDaily(dateKey: String, xpReward: Int): Boolean {
        ensureWritable()
        var granted = false
        backingFlow.update { current ->
            val (updated, didGrant) = current.toProgress().claimDaily(dateKey, xpReward)
            granted = didGrant
            current.withProgress(updated)
        }
        return granted
    }

    override suspend fun resetProgress() {
        ensureWritable()
        backingFlow.update { current -> current.withProgress(current.toProgress().reset()) }
    }

    private fun ensureWritable() {
        if (shouldThrowOnWrite) {
            throw IOException("Simulated write failure")
        }
    }
}
