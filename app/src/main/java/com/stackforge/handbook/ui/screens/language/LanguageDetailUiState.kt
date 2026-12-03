package com.stackforge.handbook.ui.screens.language

import com.stackforge.handbook.domain.handbook.LanguageEntry

data class LanguageDetailUiState(
    val isLoading: Boolean = true,
    val language: LanguageEntry? = null,
    val bookmarked: Boolean = false,
    val errorMessage: String? = null
)
