package com.stackforge.handbook.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.stackforge.handbook.core.common.appViewModelFactory
import com.stackforge.handbook.core.di.AppContainer
import com.stackforge.handbook.ui.components.AppBottomBar
import com.stackforge.handbook.ui.screens.atlas.AtlasScreen
import com.stackforge.handbook.ui.screens.atlas.AtlasViewModel
import com.stackforge.handbook.ui.screens.home.HomeScreen
import com.stackforge.handbook.ui.screens.home.HomeViewModel
import com.stackforge.handbook.ui.screens.lab.LabScreen
import com.stackforge.handbook.ui.screens.lab.LabViewModel
import com.stackforge.handbook.ui.screens.language.LanguageDetailScreen
import com.stackforge.handbook.ui.screens.language.LanguageDetailViewModel
import com.stackforge.handbook.ui.screens.profile.ProfileScreen
import com.stackforge.handbook.ui.screens.profile.ProfileViewModel
import com.stackforge.handbook.ui.screens.settings.SettingsScreen
import com.stackforge.handbook.ui.screens.settings.SettingsViewModel
import com.stackforge.handbook.ui.screens.track.TrackScreen
import com.stackforge.handbook.ui.screens.track.TrackViewModel
import com.stackforge.handbook.ui.theme.LocalAppColors

/**
 * Root navigation container wiring the forge tabs and detail destinations.
 */
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelDestination.entries.any { destination ->
        destination.route.route == currentRoute
    }

    Scaffold(
        containerColor = LocalAppColors.current.canvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevelRoute) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navigateToTopLevel(navController, destination.route.route)
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            appContainer = appContainer,
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun AppNavGraph(
    appContainer: AppContainer,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Home.route,
        modifier = modifier
    ) {
        composable(AppRoute.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = appViewModelFactory {
                    HomeViewModel(appContainer.preferencesRepository)
                }
            )
            HomeScreen(
                viewModel = homeViewModel,
                onOpenTrack = { trackId -> navController.navigate(AppRoute.Track.create(trackId)) },
                onOpenLanguage = { languageId -> navController.navigate(AppRoute.Language.create(languageId)) },
                onOpenAtlas = { navigateToTopLevel(navController, AppRoute.Atlas.route) }
            )
        }
        composable(AppRoute.Atlas.route) {
            val atlasViewModel: AtlasViewModel = viewModel(
                factory = appViewModelFactory {
                    AtlasViewModel(appContainer.preferencesRepository)
                }
            )
            AtlasScreen(
                viewModel = atlasViewModel,
                onOpenLanguage = { languageId -> navController.navigate(AppRoute.Language.create(languageId)) }
            )
        }
        composable(AppRoute.Lab.route) {
            val labViewModel: LabViewModel = viewModel(
                factory = appViewModelFactory {
                    LabViewModel(appContainer.preferencesRepository)
                }
            )
            LabScreen(viewModel = labViewModel)
        }
        composable(AppRoute.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(
                factory = appViewModelFactory {
                    ProfileViewModel(appContainer.preferencesRepository)
                }
            )
            ProfileScreen(
                viewModel = profileViewModel,
                onOpenLanguage = { languageId -> navController.navigate(AppRoute.Language.create(languageId)) },
                onOpenSettings = { navController.navigate(AppRoute.Settings.route) }
            )
        }
        composable(AppRoute.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = appViewModelFactory {
                    SettingsViewModel(appContainer.preferencesRepository)
                }
            )
            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoute.Language.route,
            arguments = listOf(navArgument("languageId") { type = NavType.StringType })
        ) { entry ->
            val languageId = entry.arguments?.getString("languageId").orEmpty()
            val detailViewModel: LanguageDetailViewModel = viewModel(
                key = "language-$languageId",
                factory = appViewModelFactory {
                    LanguageDetailViewModel(languageId, appContainer.preferencesRepository)
                }
            )
            LanguageDetailScreen(
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = AppRoute.Track.route,
            arguments = listOf(navArgument("trackId") { type = NavType.StringType })
        ) { entry ->
            val trackId = entry.arguments?.getString("trackId").orEmpty()
            val trackViewModel: TrackViewModel = viewModel(
                key = "track-$trackId",
                factory = appViewModelFactory {
                    TrackViewModel(trackId, appContainer.preferencesRepository)
                }
            )
            TrackScreen(
                viewModel = trackViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private fun navigateToTopLevel(
    navController: NavHostController,
    targetRoute: String
) {
    navController.navigate(targetRoute) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
