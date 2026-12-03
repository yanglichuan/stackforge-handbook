package com.stackforge.handbook.ui.screens.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stackforge.handbook.domain.model.ThemeMode
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L
private const val LOG_TAG = "SettingsViewModel"

/**
 * Coordinates preference mutations and surfaces persistence errors to [SettingsScreen].
 */
class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val errorMessageState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferencesFlow,
        errorMessageState
    ) { preferences, errorMessage ->
        SettingsUiState(
            themeMode = preferences.themeMode,
            isHapticsEnabled = preferences.isHapticsEnabled,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = SettingsUiState()
    )

    /** Persists a newly chosen [ThemeMode]. */
    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launch {
            try {
                preferencesRepository.updateThemeMode(themeMode)
                errorMessageState.value = null
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to update theme mode", exception)
                errorMessageState.value = "保存主题设置失败，请重试"
            }
        }
    }

    /** Persists tactile feedback toggle state. */
    fun onHapticsToggled(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                preferencesRepository.updateHapticsEnabled(isEnabled)
                errorMessageState.value = null
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to update haptics flag", exception)
                errorMessageState.value = "保存触感设置失败，请重试"
            }
        }
    }

    /** Dismisses the currently visible error message. */
    fun onDismissError() {
        errorMessageState.value = null
    }
}
