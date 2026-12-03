package com.stackforge.handbook.domain.model

/**
 * Immutable user preferences controlling appearance, feedback, and learning progress.
 */
data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isHapticsEnabled: Boolean = true,
    val xp: Int = 0,
    val bookmarkedLanguageIds: Set<String> = emptySet(),
    val completedLessonIds: Set<String> = emptySet(),
    val solvedQuizIds: Set<String> = emptySet(),
    val dailyClaimKey: String = ""
) {
    /** Projects the learning fields into a pure [LearningProgress]. */
    fun toProgress(): LearningProgress = LearningProgress(
        xp = xp,
        bookmarks = bookmarkedLanguageIds,
        lessons = completedLessonIds,
        quizzes = solvedQuizIds,
        dailyClaimKey = dailyClaimKey
    )

    /** Returns a copy with learning fields replaced by [progress]. */
    fun withProgress(progress: LearningProgress): AppPreferences = copy(
        xp = progress.xp,
        bookmarkedLanguageIds = progress.bookmarks,
        completedLessonIds = progress.lessons,
        solvedQuizIds = progress.quizzes,
        dailyClaimKey = progress.dailyClaimKey
    )
}
