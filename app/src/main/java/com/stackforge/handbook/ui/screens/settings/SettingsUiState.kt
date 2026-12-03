package com.stackforge.handbook.ui.screens.settings

import com.stackforge.handbook.domain.model.ThemeMode

/**
 * Immutable UI state rendered by [SettingsScreen].
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isHapticsEnabled: Boolean = true,
    val errorMessage: String? = null
)
