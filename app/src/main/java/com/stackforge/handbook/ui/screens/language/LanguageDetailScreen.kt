package com.stackforge.handbook.ui.screens.language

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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.domain.handbook.LanguageEntry
import com.stackforge.handbook.ui.components.AppEmptyState
import com.stackforge.handbook.ui.components.AppLoadingState
import com.stackforge.handbook.ui.components.AppSectionCard
import com.stackforge.handbook.ui.components.CodeCard
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.theme.LocalAppColors

@Composable
fun LanguageDetailScreen(
    viewModel: LanguageDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    val language = uiState.language
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = language?.name ?: "语言", onBack = onBack) }
    ) { innerPadding ->
        when {
            uiState.isLoading -> AppLoadingState("打开语言卡片...", Modifier.padding(innerPadding))
            language == null -> AppEmptyState(
                title = "没有这门语言",
                subtitle = "它不在图鉴里。回到列表再选一次。",
                actionLabel = "返回",
                onActionClick = onBack,
                modifier = Modifier.padding(innerPadding)
            )
            else -> LanguageDetailContent(
                language = language,
                bookmarked = uiState.bookmarked,
                errorMessage = uiState.errorMessage,
                onToggleBookmark = viewModel::onToggleBookmark,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun LanguageDetailContent(
    language: LanguageEntry,
    bookmarked: Boolean,
    errorMessage: String?,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppSectionCard {
            Text(text = language.family, style = MaterialTheme.typography.labelMedium, color = Color(language.accentHex))
            Text(text = language.name, style = MaterialTheme.typography.headlineMedium, color = colors.inkPrimary)
            Text(
                text = "${language.born} · ${language.paradigm}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = language.blurb, style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            if (bookmarked) {
                OutlinedButton(onClick = onToggleBookmark, modifier = Modifier.fillMaxWidth()) {
                    Text("已收藏，点按取下")
                }
            } else {
                Button(onClick = onToggleBookmark, modifier = Modifier.fillMaxWidth()) {
                    Text("收藏到我的架子")
                }
            }
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMessage, color = colors.danger, style = MaterialTheme.typography.bodyMedium)
            }
        }
        CodeCard(title = "见面", code = language.hello)
        CodeCard(title = language.snippetTitle, code = language.snippet)
        AppSectionCard {
            Text(text = "容易踩坑", style = MaterialTheme.typography.titleMedium, color = colors.warning)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = language.pitfall, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
        }
        AppSectionCard {
            Text(text = "它最拿手", style = MaterialTheme.typography.titleMedium, color = colors.success)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = language.shinesAt, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
        }
        Row(modifier = Modifier.height(8.dp)) {}
    }
}
