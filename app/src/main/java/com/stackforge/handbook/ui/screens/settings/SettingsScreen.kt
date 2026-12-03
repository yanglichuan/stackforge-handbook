package com.stackforge.handbook.ui.screens.settings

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.BuildConfig
import com.stackforge.handbook.domain.model.ThemeMode
import com.stackforge.handbook.ui.components.AppSectionCard
import com.stackforge.handbook.ui.components.ForgeTopBar
import com.stackforge.handbook.ui.theme.LocalAppColors

/**
 * Entry composable for the starter settings tab.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScaffold(
        uiState = uiState,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        onHapticsToggled = viewModel::onHapticsToggled,
        onDismissError = viewModel::onDismissError,
        onBack = onBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScaffold(
    uiState: SettingsUiState,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
    onDismissError: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvasBackground,
        topBar = { ForgeTopBar(title = "外观与触感", onBack = onBack) }
    ) { innerPadding ->
        SettingsContent(
            uiState = uiState,
            onThemeModeSelected = onThemeModeSelected,
            onHapticsToggled = onHapticsToggled,
            onDismissError = onDismissError,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.errorMessage != null) {
            ErrorBannerCard(
                message = uiState.errorMessage,
                onDismiss = onDismissError
            )
        }
        ThemeSelectionCard(
            selectedMode = uiState.themeMode,
            onThemeModeSelected = onThemeModeSelected
        )
        InteractionSettingsCard(
            isHapticsEnabled = uiState.isHapticsEnabled,
            onHapticsToggled = onHapticsToggled
        )
        AboutCard()
    }
}

@Composable
private fun ErrorBannerCard(
    message: String,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.danger,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(text = "关闭")
            }
        }
    }
}

@Composable
private fun ThemeSelectionCard(
    selectedMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "外观主题",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        ThemeMode.entries.forEach { mode ->
            ThemeOptionRow(
                label = resolveThemeLabel(mode),
                isSelected = mode == selectedMode,
                onClick = { onThemeModeSelected(mode) }
            )
        }
    }
}

@Composable
private fun ThemeOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = isSelected, onClick = onClick)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = LocalAppColors.current.inkPrimary
        )
    }
}

@Composable
private fun InteractionSettingsCard(
    isHapticsEnabled: Boolean,
    onHapticsToggled: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "触感反馈",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "交互操作时提供轻微振动反馈",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }
            Switch(
                checked = isHapticsEnabled,
                onCheckedChange = onHapticsToggled
            )
        }
    }
}

@Composable
private fun AboutCard() {
    val colors = LocalAppColors.current
    AppSectionCard {
        Text(
            text = "全栈工坊",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "离线手册 · ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "语言图鉴、轨道课文、对照实验、测验和配方都在这台设备上。",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary
        )
    }
}

private fun resolveThemeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "跟随系统"
    ThemeMode.LIGHT -> "浅色模式"
    ThemeMode.DARK -> "深色模式"
}
