package com.stackforge.handbook.ui.screens.atlas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.domain.handbook.LanguageEntry
import com.stackforge.handbook.ui.components.AppEmptyState
import com.stackforge.handbook.ui.components.AppLoadingState
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.theme.LocalAppColors
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

@Composable
fun AtlasScreen(
    viewModel: AtlasViewModel,
    onOpenLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AtlasScaffold(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onFamilySelected = viewModel::onFamilySelected,
        onToggleBookmark = viewModel::onToggleBookmark,
        onOpenLanguage = onOpenLanguage,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AtlasScaffold(
    uiState: AtlasUiState,
    onQueryChange: (String) -> Unit,
    onFamilySelected: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = "语言图鉴") }
    ) { innerPadding ->
        if (uiState.isLoading) {
            AppLoadingState(message = "正在打开图鉴...", modifier = Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("搜索语言、范式或用途") }
                    )
                }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.families.forEach { family ->
                            FilterChip(
                                selected = family == uiState.family,
                                onClick = { onFamilySelected(family) },
                                label = { Text(family) }
                            )
                        }
                    }
                }
                if (uiState.errorMessage != null) {
                    item {
                        Text(text = uiState.errorMessage, color = colors.danger, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                item {
                    Text(
                        text = "${uiState.languages.size} 门",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary
                    )
                }
                if (uiState.languages.isEmpty()) {
                    item {
                        AppEmptyState(
                            title = "没有对上的语言",
                            subtitle = "换个词，或者把家族切回「全部」。",
                            modifier = Modifier.height(280.dp)
                        )
                    }
                } else {
                    items(uiState.languages, key = { language -> language.id }) { language ->
                        LanguageRow(
                            language = language,
                            bookmarked = language.id in uiState.bookmarkedIds,
                            onOpen = { onOpenLanguage(language.id) },
                            onToggleBookmark = { onToggleBookmark(language.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    language: LanguageEntry,
    bookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        color = colors.cardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(Color(language.accentHex), RoundedCornerShape(99.dp))
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp, top = 12.dp, bottom = 12.dp)) {
                Text(text = language.name, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Text(
                    text = "${language.family} · ${language.born}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent
                )
                Text(
                    text = language.blurb,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (bookmarked) "取消收藏" else "收藏",
                    tint = if (bookmarked) colors.accent else colors.inkMuted
                )
            }
        }
    }
}
