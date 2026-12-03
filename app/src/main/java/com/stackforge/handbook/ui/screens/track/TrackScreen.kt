package com.stackforge.handbook.ui.screens.track

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.domain.handbook.Lesson
import com.stackforge.handbook.ui.components.AppEmptyState
import com.stackforge.handbook.ui.components.AppLoadingState
import com.stackforge.handbook.ui.components.AppSectionCard
import com.stackforge.handbook.ui.components.CodeCard
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.theme.LocalAppColors

@Composable
fun TrackScreen(
    viewModel: TrackViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    val track = uiState.track
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = track?.title ?: "轨道", onBack = onBack) }
    ) { innerPadding ->
        when {
            uiState.isLoading -> AppLoadingState("铺开轨道...", Modifier.padding(innerPadding))
            track == null -> AppEmptyState(
                title = "没有这条轨道",
                subtitle = "回到工坊重新选一条。",
                actionLabel = "返回",
                onActionClick = onBack,
                modifier = Modifier.padding(innerPadding)
            )
            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppSectionCard {
                    Text(text = track.subtitle, style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
                    Text(
                        text = "${track.lessons.count { it.id in uiState.completedIds }} / ${track.lessons.size} 已读",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                    uiState.message?.let { message ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = message,
                            color = if (uiState.messageSuccess) colors.success else colors.warning,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                track.lessons.forEach { lesson ->
                    LessonBlock(
                        lesson = lesson,
                        completed = lesson.id in uiState.completedIds,
                        onMarkRead = { viewModel.onMarkRead(lesson.id, lesson.xp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonBlock(
    lesson: Lesson,
    completed: Boolean,
    onMarkRead: () -> Unit
) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppSectionCard {
            Text(text = "${lesson.minutes} 分钟", style = MaterialTheme.typography.labelMedium, color = colors.accent)
            Text(text = lesson.title, style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = lesson.summary, style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = lesson.body, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        }
        CodeCard(title = "看一段", code = lesson.code)
        AppSectionCard {
            Text(text = "带走", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = lesson.takeaway, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
            Spacer(modifier = Modifier.height(12.dp))
            if (completed) {
                OutlinedButton(onClick = onMarkRead, modifier = Modifier.fillMaxWidth()) {
                    Text("已收入经验")
                }
            } else {
                Button(onClick = onMarkRead, modifier = Modifier.fillMaxWidth()) {
                    Text("读完，+${lesson.xp} XP")
                }
            }
        }
    }
}
