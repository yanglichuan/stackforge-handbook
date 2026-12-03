package com.stackforge.handbook.ui.screens.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stackforge.handbook.domain.handbook.HandbookEngine
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L

class LanguageDetailViewModel(
    private val languageId: String,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LanguageDetailUiState> = combine(
        preferencesRepository.preferencesFlow,
        errorState
    ) { preferences, errorMessage ->
        LanguageDetailUiState(
            isLoading = false,
            language = HandbookEngine.language(languageId),
            bookmarked = languageId in preferences.bookmarkedLanguageIds,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = LanguageDetailUiState()
    )

    fun onToggleBookmark() {
        if (HandbookEngine.language(languageId) == null) return
        viewModelScope.launch {
            try {
                preferencesRepository.toggleBookmark(languageId)
                errorState.value = null
            } catch (exception: IOException) {
                errorState.value = "收藏没保存下来"
            }
        }
    }
}
