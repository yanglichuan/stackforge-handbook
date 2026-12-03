package com.stackforge.handbook.domain.model

/**
 * Pure learning record. Screen state and DataStore both apply these transitions
 * so experience, bookmarks, and one-time rewards stay consistent.
 */
data class LearningProgress(
    val xp: Int = 0,
    val bookmarks: Set<String> = emptySet(),
    val lessons: Set<String> = emptySet(),
    val quizzes: Set<String> = emptySet(),
    val dailyClaimKey: String = ""
) {
    /** Adds or removes a language from the forge shelf. */
    fun toggleBookmark(languageId: String): LearningProgress {
        if (languageId.isBlank()) return this
        val updated = if (languageId in bookmarks) bookmarks - languageId else bookmarks + languageId
        return copy(bookmarks = updated)
    }

    /** Grants lesson experience once per lesson id. */
    fun markLesson(lessonId: String, reward: Int): LearningProgress {
        if (lessonId.isBlank() || lessonId in lessons) return this
        return copy(lessons = lessons + lessonId, xp = xp + reward.coerceAtLeast(0))
    }

    /** Grants quiz experience once per question id. */
    fun markQuiz(questionId: String, reward: Int): LearningProgress {
        if (questionId.isBlank() || questionId in quizzes) return this
        return copy(quizzes = quizzes + questionId, xp = xp + reward.coerceAtLeast(0))
    }

    /**
     * Claims the daily forge for [dateKey].
     * Returns the next record and whether experience was newly granted.
     */
    fun claimDaily(dateKey: String, reward: Int): Pair<LearningProgress, Boolean> {
        if (dateKey.isBlank() || dailyClaimKey == dateKey) return this to false
        val next = copy(dailyClaimKey = dateKey, xp = xp + reward.coerceAtLeast(0))
        return next to true
    }

    /** Clears learning records and keeps appearance preferences untouched. */
    fun reset(): LearningProgress = LearningProgress()
}
