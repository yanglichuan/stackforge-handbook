package com.stackforge.handbook.ui.screens.atlas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stackforge.handbook.domain.handbook.HandbookCatalog
import com.stackforge.handbook.domain.handbook.HandbookEngine
import com.stackforge.handbook.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L

class AtlasViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val queryState = MutableStateFlow("")
    private val familyState = MutableStateFlow("全部")
    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AtlasUiState> = combine(
        preferencesRepository.preferencesFlow,
        queryState,
        familyState,
        errorState
    ) { preferences, query, family, errorMessage ->
        AtlasUiState(
            isLoading = false,
            query = query,
            family = family,
            families = HandbookCatalog.families(),
            languages = HandbookEngine.filterLanguages(query, family),
            bookmarkedIds = preferences.bookmarkedLanguageIds,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = AtlasUiState()
    )

    fun onQueryChange(query: String) {
        queryState.value = query
    }

    fun onFamilySelected(family: String) {
        familyState.value = family
    }

    fun onToggleBookmark(languageId: String) {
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
