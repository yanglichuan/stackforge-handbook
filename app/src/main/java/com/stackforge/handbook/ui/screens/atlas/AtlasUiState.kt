package com.stackforge.handbook.ui.screens.atlas

import com.stackforge.handbook.domain.handbook.LanguageEntry

data class AtlasUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val family: String = "全部",
    val families: List<String> = listOf("全部"),
    val languages: List<LanguageEntry> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val errorMessage: String? = null
)
