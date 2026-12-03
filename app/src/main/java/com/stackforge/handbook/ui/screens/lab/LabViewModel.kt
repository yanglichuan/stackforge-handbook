package com.stackforge.handbook.ui.screens.lab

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

private data class LabInteraction(
    val segment: LabSegment = LabSegment.Compare,
    val conceptId: String = HandbookCatalog.concepts.firstOrNull()?.id.orEmpty(),
    val leftLanguageId: String = HandbookCatalog.compareLanguageIds.getOrElse(0) { "" },
    val rightLanguageId: String = HandbookCatalog.compareLanguageIds.getOrElse(1) { "" },
    val quizIndex: Int = 0,
    val selectedChoice: Int? = null,
    val revealed: Boolean = false,
    val answerCorrect: Boolean? = null,
    val quizMessage: String? = null,
    val streak: Int = 0,
    val recipeId: String = HandbookCatalog.recipes.firstOrNull()?.id.orEmpty(),
    val glossaryQuery: String = "",
    val errorMessage: String? = null
)

class LabViewModel(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val interactionState = MutableStateFlow(LabInteraction())

    val uiState: StateFlow<LabUiState> = combine(
        preferencesRepository.preferencesFlow,
        interactionState
    ) { preferences, interaction ->
        val questions = HandbookCatalog.questions
        val quizIndex = if (questions.isEmpty()) 0 else interaction.quizIndex.coerceIn(0, questions.lastIndex)
        val left = HandbookEngine.language(interaction.leftLanguageId)
        val right = HandbookEngine.language(interaction.rightLanguageId)
        val concept = HandbookCatalog.concepts.firstOrNull { item -> item.id == interaction.conceptId }
        LabUiState(
            isLoading = false,
            segment = interaction.segment,
            concepts = HandbookCatalog.concepts,
            conceptId = interaction.conceptId,
            compareLanguages = HandbookCatalog.compareLanguages,
            leftLanguageId = interaction.leftLanguageId,
            rightLanguageId = interaction.rightLanguageId,
            leftName = left?.name ?: "左侧",
            rightName = right?.name ?: "右侧",
            leftCode = HandbookEngine.snippet(interaction.conceptId, interaction.leftLanguageId),
            rightCode = HandbookEngine.snippet(interaction.conceptId, interaction.rightLanguageId),
            conceptHint = concept?.hint.orEmpty(),
            questions = questions,
            quizIndex = quizIndex,
            selectedChoice = interaction.selectedChoice,
            revealed = interaction.revealed,
            answerCorrect = interaction.answerCorrect,
            quizMessage = interaction.quizMessage,
            streak = interaction.streak,
            solvedQuizIds = preferences.solvedQuizIds,
            recipes = HandbookCatalog.recipes,
            recipe = HandbookCatalog.recipes.firstOrNull { recipe -> recipe.id == interaction.recipeId }
                ?: HandbookCatalog.recipes.firstOrNull(),
            glossaryQuery = interaction.glossaryQuery,
            terms = HandbookEngine.searchTerms(interaction.glossaryQuery),
            errorMessage = interaction.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = LabUiState()
    )

    fun onSegment(segment: LabSegment) {
        interactionState.update { current -> current.copy(segment = segment, errorMessage = null) }
    }

    fun onConcept(conceptId: String) {
        interactionState.update { current -> current.copy(conceptId = conceptId) }
    }

    fun onLeftLanguage(languageId: String) {
        interactionState.update { current ->
            val right = if (current.rightLanguageId == languageId) {
                HandbookEngine.otherLanguageId(languageId, languageId)
            } else {
                current.rightLanguageId
            }
            current.copy(leftLanguageId = languageId, rightLanguageId = right)
        }
    }

    fun onRightLanguage(languageId: String) {
        interactionState.update { current ->
            val left = if (current.leftLanguageId == languageId) {
                HandbookEngine.otherLanguageId(languageId, languageId)
            } else {
                current.leftLanguageId
            }
            current.copy(leftLanguageId = left, rightLanguageId = languageId)
        }
    }

    fun onSwapLanguages() {
        interactionState.update { current ->
            current.copy(
                leftLanguageId = current.rightLanguageId,
                rightLanguageId = current.leftLanguageId
            )
        }
    }

    fun onSelectChoice(index: Int) {
        interactionState.update { current ->
            if (current.revealed) current else current.copy(selectedChoice = index)
        }
    }

    fun onSubmitQuiz() {
        val snapshot = interactionState.value
        if (snapshot.revealed) return
        val question = HandbookCatalog.questions.getOrNull(snapshot.quizIndex) ?: return
        val selected = snapshot.selectedChoice ?: return
        if (selected !in question.choices.indices) return
        val correct = selected == question.answerIndex
        if (!correct) {
            interactionState.value = snapshot.copy(
                revealed = true,
                answerCorrect = false,
                streak = 0,
                quizMessage = "差一次。看完解释再走下一题。"
            )
            return
        }
        val locked = snapshot.copy(
            revealed = true,
            answerCorrect = true,
            streak = snapshot.streak + 1,
            quizMessage = "正在把经验放进锻炉..."
        )
        interactionState.value = locked
        viewModelScope.launch {
            try {
                val granted = preferencesRepository.markQuizSolved(question.id, question.xp)
                interactionState.update { current ->
                    if (current.quizIndex != snapshot.quizIndex) {
                        current
                    } else {
                        current.copy(
                            errorMessage = null,
                            quizMessage = if (granted) "漂亮，+${question.xp} XP" else "这题的经验之前收下了"
                        )
                    }
                }
            } catch (exception: IOException) {
                interactionState.update { current ->
                    if (current.quizIndex != snapshot.quizIndex) {
                        current.copy(errorMessage = "成绩没写进去")
                    } else {
                        current.copy(
                            revealed = false,
                            answerCorrect = null,
                            streak = (current.streak - 1).coerceAtLeast(0),
                            quizMessage = null,
                            errorMessage = "成绩没写进去，请再交一次"
                        )
                    }
                }
            }
        }
    }

    fun onNextQuiz() {
        val count = HandbookCatalog.questions.size
        if (count == 0) return
        interactionState.update { current ->
            current.copy(
                quizIndex = (current.quizIndex + 1) % count,
                selectedChoice = null,
                revealed = false,
                answerCorrect = null,
                quizMessage = null
            )
        }
    }

    fun onRecipe(recipeId: String) {
        interactionState.update { current -> current.copy(recipeId = recipeId) }
    }

    fun onGlossaryQuery(query: String) {
        interactionState.update { current -> current.copy(glossaryQuery = query) }
    }
}
