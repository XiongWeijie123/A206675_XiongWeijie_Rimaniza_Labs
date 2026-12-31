package com.example.ecotrack.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ecotrack.ui.screens.EntryDetailScreen
import com.example.ecotrack.ui.screens.GoalsScreen
import com.example.ecotrack.ui.screens.HomeScreen
import com.example.ecotrack.ui.screens.ProfileScreen
import com.example.ecotrack.ui.screens.StatsScreen
import com.example.ecotrack.viewmodel.EcoViewModel

/**
 * Lab 4 - Task 1: the single place where routes are mapped to screens.
 *
 * The [EcoViewModel] is passed in from the Activity, so every destination receives
 * exactly the same instance (that is the "shared ViewModel" part of the lab).
 */
@Composable
fun EcoNavHost(
    navController: NavHostController,
    viewModel: EcoViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = EcoDestinations.HOME,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220), initialOffsetX = { it / 12 })
        },
        exitTransition = { fadeOut(animationSpec = tween(160)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = {
            fadeOut(animationSpec = tween(160)) +
                slideOutHorizontally(animationSpec = tween(160), targetOffsetX = { it / 12 })
        }
    ) {
        composable(route = EcoDestinations.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onOpenStats = { navController.navigateToTopLevel(EcoDestinations.STATS) }
            )
        }

        composable(route = EcoDestinations.GOALS) {
            GoalsScreen(
                viewModel = viewModel,
                onOpenHome = { navController.navigateToTopLevel(EcoDestinations.HOME) }
            )
        }

        composable(route = EcoDestinations.STATS) {
            StatsScreen(
                viewModel = viewModel,
                onEntryClick = { entryId ->
                    navController.navigate(EcoDestinations.entryDetail(entryId))
                },
                onLogAction = { navController.navigateToTopLevel(EcoDestinations.HOME) }
            )
        }

        composable(
            route = EcoDestinations.ENTRY_DETAIL,
            arguments = listOf(
                navArgument(EcoDestinations.ENTRY_ID_ARG) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments
                ?.getInt(EcoDestinations.ENTRY_ID_ARG)
                ?: -1

            EntryDetailScreen(
                entry = viewModel.entryById(entryId),
                entryId = entryId,
                onBack = { navController.popBackStack() },
                onLogAnother = {
                    navController.navigate(EcoDestinations.HOME) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = EcoDestinations.PROFILE) {
            ProfileScreen(viewModel = viewModel)
        }
    }
}

/**
 * Tab switching that keeps the back stack sane: only one copy of each tab on the
 * stack, the graph start stays at the bottom, and each tab remembers its own
 * scroll position / state.
 */
fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
