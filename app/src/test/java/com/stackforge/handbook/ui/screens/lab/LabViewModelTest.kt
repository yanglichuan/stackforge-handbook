package com.stackforge.handbook.ui.screens.lab

import com.stackforge.handbook.domain.handbook.HandbookCatalog
import com.stackforge.handbook.testutil.FakePreferencesRepository
import com.stackforge.handbook.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LabViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `swap keeps two languages and a correct quiz grants xp once`() = runTest {
        val repository = FakePreferencesRepository()
        val viewModel = LabViewModel(repository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val beforeLeft = viewModel.uiState.value.leftLanguageId
        viewModel.onSwapLanguages()
        assertEquals(beforeLeft, viewModel.uiState.value.rightLanguageId)
        assertNotEquals(viewModel.uiState.value.leftLanguageId, viewModel.uiState.value.rightLanguageId)

        viewModel.onLeftLanguage(viewModel.uiState.value.rightLanguageId)
        assertNotEquals(viewModel.uiState.value.leftLanguageId, viewModel.uiState.value.rightLanguageId)

        val question = HandbookCatalog.questions.first()
        viewModel.onSelectChoice(question.answerIndex)
        viewModel.onSubmitQuiz()
        assertEquals(question.xp, viewModel.uiState.value.let { state ->
            if (state.answerCorrect == true) question.xp else -1
        })
        assertTrue(question.id in viewModel.uiState.value.solvedQuizIds)
        assertEquals(1, viewModel.uiState.value.streak)

        viewModel.onNextQuiz()
        viewModel.onSegment(LabSegment.Quiz)
        val revisit = HandbookCatalog.questions.first()
        while (viewModel.uiState.value.questions.getOrNull(viewModel.uiState.value.quizIndex)?.id != revisit.id) {
            viewModel.onNextQuiz()
        }
        viewModel.onSelectChoice(revisit.answerIndex)
        viewModel.onSubmitQuiz()
        assertTrue(viewModel.uiState.value.quizMessage.orEmpty().contains("之前"))
        var xp = -1
        val progressJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.preferencesFlow.collect { preferences -> xp = preferences.xp }
        }
        assertEquals(question.xp, xp)
        progressJob.cancel()
        collectJob.cancel()
    }
}
