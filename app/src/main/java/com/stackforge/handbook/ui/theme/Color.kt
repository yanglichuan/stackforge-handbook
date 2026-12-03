package com.stackforge.handbook.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens supplementing Material 3 [androidx.compose.material3.ColorScheme].
 */
@Immutable
data class AppColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val elevatedSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

/**
 * Predefined light and dark palette tokens with crisp contrast ratios.
 */
object AppPalette {
    val Light = AppColors(
        canvasBackground = Color(0xFFF4F1EA),
        cardSurface = Color(0xFFFFFBF5),
        cardBorder = Color(0xFFE4D8C8),
        elevatedSurface = Color(0xFFF3E7D6),
        inkPrimary = Color(0xFF1C1712),
        inkSecondary = Color(0xFF5E5348),
        inkMuted = Color(0xFF8A7B6C),
        accent = Color(0xFFC4521A),
        accentSoft = Color(0xFFF8E4D4),
        success = Color(0xFF1F7A4D),
        warning = Color(0xFFA15C07),
        danger = Color(0xFFB42318)
    )

    val Dark = AppColors(
        canvasBackground = Color(0xFF100E0C),
        cardSurface = Color(0xFF1C1814),
        cardBorder = Color(0xFF3A3128),
        elevatedSurface = Color(0xFF2A241E),
        inkPrimary = Color(0xFFF6F0E6),
        inkSecondary = Color(0xFFD2C4B4),
        inkMuted = Color(0xFF9A8B7A),
        accent = Color(0xFFFF8A3D),
        accentSoft = Color(0xFF3A2718),
        success = Color(0xFF3DDC97),
        warning = Color(0xFFFFC857),
        danger = Color(0xFFFF8B7B)
    )
}
