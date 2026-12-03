package com.stackforge.handbook.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.domain.handbook.HandbookCatalog
import com.stackforge.handbook.domain.handbook.LanguageEntry
import com.stackforge.handbook.ui.components.AppLoadingState
import com.stackforge.handbook.ui.components.AppSectionCard
import com.stackforge.handbook.ui.components.CodeCard
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.components.StatTile
import com.stackforge.handbook.ui.theme.LocalAppColors

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenTrack: (String) -> Unit,
    onOpenLanguage: (String) -> Unit,
    onOpenAtlas: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScaffold(
        uiState = uiState,
        onOpenTrack = onOpenTrack,
        onOpenLanguage = onOpenLanguage,
        onOpenAtlas = onOpenAtlas,
        onDailyChoice = viewModel::onDailyChoice,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScaffold(
    uiState: HomeUiState,
    onOpenTrack: (String) -> Unit,
    onOpenLanguage: (String) -> Unit,
    onOpenAtlas: () -> Unit,
    onDailyChoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = "全栈工坊") }
    ) { innerPadding ->
        if (uiState.isLoading) {
            AppLoadingState(message = "锻炉升温中...", modifier = Modifier.padding(innerPadding))
        } else {
            HomeContent(
                uiState = uiState,
                onOpenTrack = onOpenTrack,
                onOpenLanguage = onOpenLanguage,
                onOpenAtlas = onOpenAtlas,
                onDailyChoice = onDailyChoice,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onOpenTrack: (String) -> Unit,
    onOpenLanguage: (String) -> Unit,
    onOpenAtlas: () -> Unit,
    onDailyChoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RankCard(uiState = uiState)
        DailyCard(uiState = uiState, onDailyChoice = onDailyChoice)
        NextLessonCard(uiState = uiState, onOpenTrack = onOpenTrack)
        TrackShelf(onOpenTrack = onOpenTrack)
        SpotlightShelf(languages = uiState.spotlight, onOpenLanguage = onOpenLanguage, onOpenAtlas = onOpenAtlas)
        if (uiState.tip.isNotBlank()) {
            AppSectionCard {
                Text(text = "炉边一句", style = MaterialTheme.typography.titleMedium, color = LocalAppColors.current.inkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = uiState.tip, style = MaterialTheme.typography.bodyMedium, color = LocalAppColors.current.inkSecondary)
            }
        }
    }
}

@Composable
private fun RankCard(uiState: HomeUiState) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(text = "今日段位", style = MaterialTheme.typography.labelMedium, color = colors.accent)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = uiState.rankTitle, style = MaterialTheme.typography.headlineMedium, color = colors.inkPrimary)
        Text(text = uiState.rankFlavor, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { uiState.rankProgress },
            modifier = Modifier.fillMaxWidth(),
            color = colors.accent,
            trackColor = colors.elevatedSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "${uiState.xp} XP", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile(value = uiState.lessonCount.toString(), label = "已读课文", modifier = Modifier.weight(1f))
            StatTile(value = uiState.quizCount.toString(), label = "答对题", modifier = Modifier.weight(1f))
            StatTile(value = uiState.bookmarkCount.toString(), label = "收藏", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DailyCard(
    uiState: HomeUiState,
    onDailyChoice: (String) -> Unit
) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CodeCard(title = "每日锻造 · 这是哪门语言", code = uiState.dailyCode.ifBlank { "// 今天的片段还在炉里" })
        AppSectionCard {
            if (uiState.dailyClaimed) {
                Text(
                    text = "今天已经认出：${uiState.revealedLanguageName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.success
                )
            } else {
                Text(text = "选一门语言。认错可以再试。", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
            }
            if (uiState.feedback != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.feedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (uiState.feedbackSuccess) colors.success else colors.warning
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            uiState.dailyOptions.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { option ->
                        val selectedLook = uiState.dailyClaimed && option.name == uiState.revealedLanguageName
                        if (selectedLook) {
                            Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) {
                                Text(option.name)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onDailyChoice(option.id) },
                                enabled = !uiState.dailyClaimed,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(option.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun NextLessonCard(
    uiState: HomeUiState,
    onOpenTrack: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val trackId = uiState.nextTrackId
    AppSectionCard(
        modifier = if (trackId != null) Modifier.clickable { onOpenTrack(trackId) } else Modifier
    ) {
        Text(text = "接着锻造", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        if (trackId == null) {
            Text(text = "六条轨道都读完了。去实验室把对照和测验走一遍。", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        } else {
            Text(text = uiState.nextTrackTitle, style = MaterialTheme.typography.labelMedium, color = colors.accent)
            Text(text = uiState.nextLessonTitle, style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
            Text(text = "${uiState.nextLessonMinutes} 分钟", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        }
    }
}

@Composable
private fun TrackShelf(onOpenTrack: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "六条轨道", style = MaterialTheme.typography.titleMedium, color = LocalAppColors.current.inkPrimary)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HandbookCatalog.tracks.forEach { track ->
                Surface(
                    modifier = Modifier
                        .width(196.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenTrack(track.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = LocalAppColors.current.cardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalAppColors.current.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(modifier = Modifier.height(4.dp).fillMaxWidth(), color = Color(track.accentHex), shape = RoundedCornerShape(99.dp)) {}
                        Text(text = track.title, style = MaterialTheme.typography.titleMedium, color = LocalAppColors.current.inkPrimary)
                        Text(text = track.subtitle, style = MaterialTheme.typography.bodyMedium, color = LocalAppColors.current.inkSecondary)
                        Text(text = "${track.lessons.size} 篇", style = MaterialTheme.typography.labelMedium, color = LocalAppColors.current.accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightShelf(
    languages: List<LanguageEntry>,
    onOpenLanguage: (String) -> Unit,
    onOpenAtlas: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "今日语言架", style = MaterialTheme.typography.titleMedium, color = LocalAppColors.current.inkPrimary)
            Text(
                text = "全部图鉴",
                style = MaterialTheme.typography.labelMedium,
                color = LocalAppColors.current.accent,
                modifier = Modifier.clickable(onClick = onOpenAtlas)
            )
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            languages.forEach { language ->
                Surface(
                    modifier = Modifier
                        .width(168.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenLanguage(language.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = LocalAppColors.current.cardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, LocalAppColors.current.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = language.name, style = MaterialTheme.typography.titleMedium, color = Color(language.accentHex), maxLines = 1)
                        Text(text = language.family, style = MaterialTheme.typography.labelMedium, color = LocalAppColors.current.inkSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = language.blurb,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalAppColors.current.inkSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
