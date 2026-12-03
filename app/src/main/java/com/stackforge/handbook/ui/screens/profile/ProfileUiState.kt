package com.stackforge.handbook.ui.screens.profile

import com.stackforge.handbook.domain.handbook.LanguageEntry

data class ProfileUiState(
    val isLoading: Boolean = true,
    val xp: Int = 0,
    val rankTitle: String = "学徒",
    val rankFlavor: String = "",
    val rankProgress: Float = 0f,
    val bookmarks: List<LanguageEntry> = emptyList(),
    val lessonCount: Int = 0,
    val lessonTotal: Int = 0,
    val quizCount: Int = 0,
    val quizTotal: Int = 0,
    val errorMessage: String? = null
)
