package com.stackforge.handbook.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.stackforge.handbook.domain.handbook.GlossaryTerm
import com.stackforge.handbook.domain.handbook.LanguageEntry
import com.stackforge.handbook.domain.handbook.QuizQuestion
import com.stackforge.handbook.domain.handbook.StackRecipe
import com.stackforge.handbook.ui.components.AppEmptyState
import com.stackforge.handbook.ui.components.AppLoadingState
import com.stackforge.handbook.ui.components.AppSectionCard
import com.stackforge.handbook.ui.components.CodeCard
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.theme.LocalAppColors

@Composable
fun LabScreen(
    viewModel: LabViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LabScaffold(
        uiState = uiState,
        onSegment = viewModel::onSegment,
        onConcept = viewModel::onConcept,
        onLeftLanguage = viewModel::onLeftLanguage,
        onRightLanguage = viewModel::onRightLanguage,
        onSwapLanguages = viewModel::onSwapLanguages,
        onSelectChoice = viewModel::onSelectChoice,
        onSubmitQuiz = viewModel::onSubmitQuiz,
        onNextQuiz = viewModel::onNextQuiz,
        onRecipe = viewModel::onRecipe,
        onGlossaryQuery = viewModel::onGlossaryQuery,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabScaffold(
    uiState: LabUiState,
    onSegment: (LabSegment) -> Unit,
    onConcept: (String) -> Unit,
    onLeftLanguage: (String) -> Unit,
    onRightLanguage: (String) -> Unit,
    onSwapLanguages: () -> Unit,
    onSelectChoice: (Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onNextQuiz: () -> Unit,
    onRecipe: (String) -> Unit,
    onGlossaryQuery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val segments = LabSegment.entries
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = "实验室") }
    ) { innerPadding ->
        if (uiState.isLoading) {
            AppLoadingState("摆开实验台...", Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                segments.forEachIndexed { index, segment ->
                    SegmentedButton(
                        selected = uiState.segment == segment,
                        onClick = { onSegment(segment) },
                        shape = SegmentedButtonDefaults.itemShape(index, segments.size),
                        icon = {},
                        label = { Text(segment.label, maxLines = 1) }
                    )
                }
            }
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = colors.danger,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            when (uiState.segment) {
                LabSegment.Compare -> ComparePane(
                    uiState = uiState,
                    onConcept = onConcept,
                    onLeftLanguage = onLeftLanguage,
                    onRightLanguage = onRightLanguage,
                    onSwapLanguages = onSwapLanguages,
                    modifier = Modifier.weight(1f)
                )
                LabSegment.Quiz -> QuizPane(
                    uiState = uiState,
                    onSelectChoice = onSelectChoice,
                    onSubmitQuiz = onSubmitQuiz,
                    onNextQuiz = onNextQuiz,
                    modifier = Modifier.weight(1f)
                )
                LabSegment.Recipe -> RecipePane(
                    uiState = uiState,
                    onRecipe = onRecipe,
                    modifier = Modifier.weight(1f)
                )
                LabSegment.Glossary -> GlossaryPane(
                    uiState = uiState,
                    onGlossaryQuery = onGlossaryQuery,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ComparePane(
    uiState: LabUiState,
    onConcept: (String) -> Unit,
    onLeftLanguage: (String) -> Unit,
    onRightLanguage: (String) -> Unit,
    onSwapLanguages: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = uiState.conceptHint, style = MaterialTheme.typography.bodyMedium, color = LocalAppColors.current.inkSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.concepts.forEach { concept ->
                FilterChip(
                    selected = concept.id == uiState.conceptId,
                    onClick = { onConcept(concept.id) },
                    label = { Text(concept.title) }
                )
            }
        }
        Text(text = "左侧 · ${uiState.leftName}", style = MaterialTheme.typography.labelMedium, color = LocalAppColors.current.inkSecondary)
        LanguageChips(uiState.compareLanguages, uiState.leftLanguageId, onLeftLanguage)
        Text(text = "右侧 · ${uiState.rightName}", style = MaterialTheme.typography.labelMedium, color = LocalAppColors.current.inkSecondary)
        LanguageChips(uiState.compareLanguages, uiState.rightLanguageId, onRightLanguage)
        OutlinedButton(onClick = onSwapLanguages, modifier = Modifier.fillMaxWidth()) { Text("左右对调") }
        CodeCard(title = uiState.leftName, code = uiState.leftCode)
        CodeCard(title = uiState.rightName, code = uiState.rightCode)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun LanguageChips(
    languages: List<LanguageEntry>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        languages.forEach { language ->
            FilterChip(
                selected = language.id == selectedId,
                onClick = { onSelect(language.id) },
                label = { Text(language.name) }
            )
        }
    }
}

@Composable
private fun QuizPane(
    uiState: LabUiState,
    onSelectChoice: (Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onNextQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = uiState.questions.getOrNull(uiState.quizIndex)
    if (question == null) {
        AppEmptyState(title = "题库是空的", subtitle = "这次没有可以锻造的题目。", modifier = modifier)
        return
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "第 ${uiState.quizIndex + 1} / ${uiState.questions.size} 题 · 连续答对 ${uiState.streak}",
            style = MaterialTheme.typography.labelMedium,
            color = LocalAppColors.current.accent
        )
        QuestionCard(
            question = question,
            selectedChoice = uiState.selectedChoice,
            revealed = uiState.revealed,
            solved = question.id in uiState.solvedQuizIds,
            onSelectChoice = onSelectChoice
        )
        if (uiState.quizMessage != null) {
            Text(
                text = uiState.quizMessage,
                color = if (uiState.answerCorrect == false) LocalAppColors.current.warning else LocalAppColors.current.success,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (uiState.revealed) {
            AppSectionCard {
                Text(text = "解释", style = MaterialTheme.typography.titleMedium, color = LocalAppColors.current.inkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = question.explain, style = MaterialTheme.typography.bodyMedium, color = LocalAppColors.current.inkSecondary)
            }
            Button(onClick = onNextQuiz, modifier = Modifier.fillMaxWidth()) { Text("下一题") }
        } else {
            Button(
                onClick = onSubmitQuiz,
                enabled = uiState.selectedChoice != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("提交答案") }
        }
    }
}

@Composable
private fun QuestionCard(
    question: QuizQuestion,
    selectedChoice: Int?,
    revealed: Boolean,
    solved: Boolean,
    onSelectChoice: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        if (solved) {
            Text(text = "这题已经进过经验", style = MaterialTheme.typography.labelMedium, color = colors.success)
        }
        Text(text = question.prompt, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        question.choices.forEachIndexed { index, choice ->
            val selected = selectedChoice == index
            val showAnswer = revealed && index == question.answerIndex
            val borderColor = when {
                showAnswer -> colors.success
                selected -> colors.accent
                else -> colors.cardBorder
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clickable(enabled = !revealed) { onSelectChoice(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) colors.accentSoft else colors.elevatedSurface,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = choice,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun RecipePane(
    uiState: LabUiState,
    onRecipe: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val recipe = uiState.recipe
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.recipes.forEach { item ->
                FilterChip(
                    selected = item.id == recipe?.id,
                    onClick = { onRecipe(item.id) },
                    label = { Text(item.scene, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
        if (recipe == null) {
            AppEmptyState(
                title = "没有配方",
                subtitle = "场景列表是空的。",
                modifier = Modifier.height(220.dp)
            )
        } else {
            RecipeCard(recipe)
        }
    }
}

@Composable
private fun RecipeCard(recipe: StackRecipe) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(text = recipe.scene, style = MaterialTheme.typography.headlineMedium, color = colors.inkPrimary)
        Text(text = recipe.pitch, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        RecipeLine("界面", recipe.client)
        RecipeLine("服务", recipe.server)
        RecipeLine("数据", recipe.data)
        RecipeLine("交付", recipe.delivery)
        Spacer(modifier = Modifier.height(8.dp))
        recipe.reasons.forEach { reason ->
            Text(text = "· $reason", style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary, modifier = Modifier.padding(bottom = 6.dp))
        }
    }
}

@Composable
private fun RecipeLine(label: String, value: String) {
    val colors = LocalAppColors.current
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.accent)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
    }
}

@Composable
private fun GlossaryPane(
    uiState: LabUiState,
    onGlossaryQuery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = uiState.glossaryQuery,
            onValueChange = onGlossaryQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("查术语") }
        )
        Text(text = "${uiState.terms.size} 条", style = MaterialTheme.typography.labelMedium, color = LocalAppColors.current.inkSecondary)
        if (uiState.terms.isEmpty()) {
            AppEmptyState(
                title = "词典里没有",
                subtitle = "试试 API、索引、幂等或事务。",
                modifier = Modifier.height(220.dp)
            )
        } else {
            uiState.terms.forEach { term -> TermCard(term) }
        }
    }
}

@Composable
private fun TermCard(term: GlossaryTerm) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = term.name, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
            Text(text = term.category, style = MaterialTheme.typography.labelMedium, color = colors.accent)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = term.definition, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
    }
}
