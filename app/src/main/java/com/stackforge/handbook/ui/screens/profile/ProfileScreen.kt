package com.stackforge.handbook.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.ui.components.AppLoadingState
import com.stackforge.handbook.ui.components.AppSectionCard
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.components.StatTile
import com.stackforge.handbook.ui.theme.LocalAppColors

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenLanguage: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = "我的锻炉") }
    ) { innerPadding ->
        if (uiState.isLoading) {
            AppLoadingState("翻开记录...", Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppSectionCard {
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
                Text(text = "${uiState.xp} XP", style = MaterialTheme.typography.labelMedium, color = colors.accent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("${uiState.lessonCount}/${uiState.lessonTotal}", "课文", Modifier.weight(1f))
                StatTile("${uiState.quizCount}/${uiState.quizTotal}", "测验", Modifier.weight(1f))
                StatTile(uiState.bookmarks.size.toString(), "收藏", Modifier.weight(1f))
            }
            AppSectionCard {
                Text(text = "收藏的语言", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                if (uiState.bookmarks.isEmpty()) {
                    Text(text = "图鉴里点一下书签，语言会留在这里。", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                } else {
                    uiState.bookmarks.forEach { language ->
                        Text(
                            text = "${language.name} · ${language.family}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenLanguage(language.id) }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
            uiState.errorMessage?.let { message ->
                Text(text = message, color = colors.danger, style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("外观与触感") }
            OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) { Text("重置锻造进度") }
        }
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("清掉进度？") },
            text = { Text("经验、收藏、已读课文和测验记录会回到零。主题和触感会留下。") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    viewModel.onResetProgress()
                }) { Text("重置") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("留下") }
            }
        )
    }
}
