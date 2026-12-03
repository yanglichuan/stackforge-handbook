package com.stackforge.handbook.ui.screens.lab

import com.stackforge.handbook.domain.handbook.CompareConcept
import com.stackforge.handbook.domain.handbook.GlossaryTerm
import com.stackforge.handbook.domain.handbook.LanguageEntry
import com.stackforge.handbook.domain.handbook.QuizQuestion
import com.stackforge.handbook.domain.handbook.StackRecipe

enum class LabSegment(val label: String) {
    Compare("对照"),
    Quiz("测验"),
    Recipe("配方"),
    Glossary("词典")
}

data class LabUiState(
    val isLoading: Boolean = true,
    val segment: LabSegment = LabSegment.Compare,
    val concepts: List<CompareConcept> = emptyList(),
    val conceptId: String = "",
    val compareLanguages: List<LanguageEntry> = emptyList(),
    val leftLanguageId: String = "",
    val rightLanguageId: String = "",
    val leftName: String = "",
    val rightName: String = "",
    val leftCode: String = "",
    val rightCode: String = "",
    val conceptHint: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    val quizIndex: Int = 0,
    val selectedChoice: Int? = null,
    val revealed: Boolean = false,
    val answerCorrect: Boolean? = null,
    val quizMessage: String? = null,
    val streak: Int = 0,
    val solvedQuizIds: Set<String> = emptySet(),
    val recipes: List<StackRecipe> = emptyList(),
    val recipe: StackRecipe? = null,
    val glossaryQuery: String = "",
    val terms: List<GlossaryTerm> = emptyList(),
    val errorMessage: String? = null
)
