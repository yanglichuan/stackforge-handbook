package com.stackforge.handbook.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Science
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed navigation destinations registered in [AppNavHost].
 */
sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Atlas : AppRoute("atlas")
    data object Lab : AppRoute("lab")
    data object Profile : AppRoute("profile")
    data object Settings : AppRoute("settings")
    data object Language : AppRoute("language/{languageId}") {
        fun create(languageId: String): String = "language/$languageId"
    }
    data object Track : AppRoute("track/{trackId}") {
        fun create(trackId: String): String = "track/$trackId"
    }
}

/**
 * Top-level tabs shown in the bottom navigation bar.
 */
enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        route = AppRoute.Home,
        label = "工坊",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    ATLAS(
        route = AppRoute.Atlas,
        label = "图鉴",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    LAB(
        route = AppRoute.Lab,
        label = "实验",
        selectedIcon = Icons.Filled.Science,
        unselectedIcon = Icons.Outlined.Science
    ),
    PROFILE(
        route = AppRoute.Profile,
        label = "我的",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}
