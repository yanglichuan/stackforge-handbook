package com.stackforge.handbook.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.stackforge.handbook.domain.model.AppPreferences
import com.stackforge.handbook.domain.model.LearningProgress
import com.stackforge.handbook.domain.model.ThemeMode
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val PREFERENCES_STORE_NAME = "app_preferences"
private const val LOG_TAG = "PreferencesRepo"

private val Context.appPreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_STORE_NAME
)

/**
 * Jetpack DataStore implementation of [PreferencesRepository].
 */
class DataStorePreferencesRepository(
    private val context: Context
) : PreferencesRepository {

    override val preferencesFlow: Flow<AppPreferences> = context.appPreferencesStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(LOG_TAG, "Failed reading preferences; falling back to defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { storedPreferences -> storedPreferences.toAppPreferences() }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        editOrThrow("theme mode ${themeMode.storageKey}") { mutablePreferences ->
            mutablePreferences[KEY_THEME_MODE] = themeMode.storageKey
        }
    }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) {
        editOrThrow("haptics enabled $isEnabled") { mutablePreferences ->
            mutablePreferences[KEY_IS_HAPTICS_ENABLED] = isEnabled
        }
    }

    override suspend fun toggleBookmark(languageId: String) {
        editOrThrow("bookmark $languageId") { mutablePreferences ->
            mutablePreferences.writeProgress(mutablePreferences.readProgress().toggleBookmark(languageId))
        }
    }

    override suspend fun markLessonRead(lessonId: String, xpReward: Int): Boolean {
        var granted = false
        editOrThrow("lesson $lessonId") { mutablePreferences ->
            val current = mutablePreferences.readProgress()
            val updated = current.markLesson(lessonId, xpReward)
            granted = updated != current
            mutablePreferences.writeProgress(updated)
        }
        return granted
    }

    override suspend fun markQuizSolved(questionId: String, xpReward: Int): Boolean {
        var granted = false
        editOrThrow("quiz $questionId") { mutablePreferences ->
            val current = mutablePreferences.readProgress()
            val updated = current.markQuiz(questionId, xpReward)
            granted = updated != current
            mutablePreferences.writeProgress(updated)
        }
        return granted
    }

    override suspend fun claimDaily(dateKey: String, xpReward: Int): Boolean {
        var granted = false
        editOrThrow("daily $dateKey") { mutablePreferences ->
            val (progress, didGrant) = mutablePreferences.readProgress().claimDaily(dateKey, xpReward)
            granted = didGrant
            mutablePreferences.writeProgress(progress)
        }
        return granted
    }

    override suspend fun resetProgress() {
        editOrThrow("reset progress") { mutablePreferences ->
            mutablePreferences.writeProgress(mutablePreferences.readProgress().reset())
        }
    }

    private suspend fun editOrThrow(
        label: String,
        transform: (androidx.datastore.preferences.core.MutablePreferences) -> Unit
    ) {
        try {
            context.appPreferencesStore.edit(transform)
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Failed persisting $label", exception)
            throw exception
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_IS_HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val KEY_XP = intPreferencesKey("xp")
        val KEY_BOOKMARKS = stringSetPreferencesKey("bookmarked_language_ids")
        val KEY_LESSONS = stringSetPreferencesKey("completed_lesson_ids")
        val KEY_QUIZZES = stringSetPreferencesKey("solved_quiz_ids")
        val KEY_DAILY = stringPreferencesKey("daily_claim_key")

        fun Preferences.toAppPreferences(): AppPreferences {
            val progress = readProgress()
            return AppPreferences(
                themeMode = ThemeMode.fromStorageKey(this[KEY_THEME_MODE]),
                isHapticsEnabled = this[KEY_IS_HAPTICS_ENABLED] ?: true,
                xp = progress.xp,
                bookmarkedLanguageIds = progress.bookmarks,
                completedLessonIds = progress.lessons,
                solvedQuizIds = progress.quizzes,
                dailyClaimKey = progress.dailyClaimKey
            )
        }

        fun Preferences.readProgress(): LearningProgress = LearningProgress(
            xp = (this[KEY_XP] ?: 0).coerceAtLeast(0),
            bookmarks = this[KEY_BOOKMARKS].orEmpty(),
            lessons = this[KEY_LESSONS].orEmpty(),
            quizzes = this[KEY_QUIZZES].orEmpty(),
            dailyClaimKey = this[KEY_DAILY].orEmpty()
        )

        fun androidx.datastore.preferences.core.MutablePreferences.writeProgress(progress: LearningProgress) {
            this[KEY_XP] = progress.xp.coerceAtLeast(0)
            putSet(KEY_BOOKMARKS, progress.bookmarks)
            putSet(KEY_LESSONS, progress.lessons)
            putSet(KEY_QUIZZES, progress.quizzes)
            this[KEY_DAILY] = progress.dailyClaimKey
        }

        fun androidx.datastore.preferences.core.MutablePreferences.putSet(
            key: Preferences.Key<Set<String>>,
            values: Set<String>
        ) {
            if (values.isEmpty()) {
                remove(key)
            } else {
                this[key] = values
            }
        }
    }
}
