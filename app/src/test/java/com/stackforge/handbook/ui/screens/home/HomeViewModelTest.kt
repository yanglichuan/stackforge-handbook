package com.stackforge.handbook.ui.screens.home

import com.stackforge.handbook.domain.model.AppPreferences
import com.stackforge.handbook.testutil.FakePreferencesRepository
import com.stackforge.handbook.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `correct daily answer grants xp once and wrong answers stay retryable`() = runTest {
        val repository = FakePreferencesRepository(AppPreferences(xp = 40))
        val viewModel = HomeViewModel(repository, epochDay = { 10L })
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("工匠", viewModel.uiState.value.rankTitle)
        val answerId = com.stackforge.handbook.domain.handbook.HandbookEngine.dailyChallenge(10L).languageId
        val wrong = viewModel.uiState.value.dailyOptions.first { option -> option.id != answerId }
        viewModel.onDailyChoice(wrong.id)
        assertEquals(40, viewModel.uiState.value.xp)
        assertFalse(viewModel.uiState.value.dailyClaimed)

        viewModel.onDailyChoice(answerId)
        assertEquals(55, viewModel.uiState.value.xp)
        assertTrue(viewModel.uiState.value.dailyClaimed)
        assertTrue(viewModel.uiState.value.feedbackSuccess)

        viewModel.onDailyChoice(answerId)
        assertEquals(55, viewModel.uiState.value.xp)
        collectJob.cancel()
    }
}
