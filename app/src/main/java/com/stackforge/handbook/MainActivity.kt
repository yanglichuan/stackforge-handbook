package com.stackforge.handbook

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stackforge.handbook.domain.model.AppPreferences
import com.stackforge.handbook.ui.navigation.AppNavHost
import com.stackforge.handbook.ui.theme.AppTheme
import com.stackforge.handbook.ui.theme.rememberIsDarkTheme

/**
 * Single-activity Compose host providing edge-to-edge system bars, theme synchronization,
 * and global haptic feedback configuration.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appContainer = (application as MainApplication).container
        setContent {
            val preferences by appContainer.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = AppPreferences())
            val isDarkTheme = rememberIsDarkTheme(preferences.themeMode)

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val systemHaptics = LocalHapticFeedback.current
            val effectiveHaptics = if (preferences.isHapticsEnabled) {
                systemHaptics
            } else {
                NoOpHapticFeedback
            }

            CompositionLocalProvider(LocalHapticFeedback provides effectiveHaptics) {
                AppTheme(themeMode = preferences.themeMode) {
                    AppNavHost(appContainer = appContainer)
                }
            }
        }
    }
}

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}
